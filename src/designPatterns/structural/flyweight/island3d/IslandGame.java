package designPatterns.structural.flyweight.island3d;

import com.jme3.app.SimpleApplication;
import com.jme3.input.KeyInput;
import com.jme3.input.MouseInput;
import com.jme3.input.controls.ActionListener;
import com.jme3.input.controls.AnalogListener;
import com.jme3.input.controls.KeyTrigger;
import com.jme3.input.controls.MouseAxisTrigger;
import com.jme3.input.controls.MouseButtonTrigger;
import com.jme3.light.AmbientLight;
import com.jme3.light.DirectionalLight;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.math.FastMath;
import com.jme3.math.Quaternion;
import com.jme3.math.Vector2f;
import com.jme3.math.Vector3f;
import com.jme3.post.FilterPostProcessor;
import com.jme3.post.filters.BloomFilter;
import com.jme3.post.filters.FXAAFilter;
import com.jme3.renderer.queue.RenderQueue;
import com.jme3.scene.Geometry;
import com.jme3.scene.Mesh;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;
import com.jme3.scene.VertexBuffer;
import com.jme3.scene.debug.WireBox;
import com.jme3.scene.shape.Sphere;
import com.jme3.shadow.DirectionalLightShadowFilter;
import com.jme3.shadow.EdgeFilteringMode;
import com.jme3.texture.Texture2D;
import com.jme3.water.WaterFilter;

import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class IslandGame extends SimpleApplication implements ActionListener, AnalogListener {
    private static final String[] HOTBAR = {"Grass", "Dirt", "Stone", "Sand", "Planks", "Log", "Leaves", "Snow"};
    private static final int CHUNKS = World.SIZE / ChunkMesher.CHUNK;
    private static final float REACH = 6f;
    private static final ColorRGBA HORIZON = new ColorRGBA(0.72f, 0.84f, 0.98f, 1f);
    private static final ColorRGBA ZENITH = new ColorRGBA(0.22f, 0.45f, 0.9f, 1f);

    private final long seed;
    private final World world;
    private final Player player = new Player();
    private final Map<Integer, Geometry> chunks = new HashMap<>();
    private final List<Gem> gems = new ArrayList<>();
    private final Node scene = new Node("scene");
    private final Node terrain = new Node("terrain");
    private final Node gemNode = new Node("gems");

    private GemFactory gemFactory;
    private ChunkMesher mesher;
    private Material blockMaterial;
    private DirectionalLight sun;
    private Geometry sky;
    private Geometry sunDisc;
    private Geometry selection;
    private Hud hud;
    private World.Hit target;

    private float yaw = FastMath.PI * 0.25f;
    private float pitch = 0.15f;
    private boolean forward;
    private boolean back;
    private boolean left;
    private boolean right;
    private boolean jump;
    private boolean sprint;
    private int selected;
    private int score;
    private int combo = 1;
    private float comboTimer;
    private float playTime;
    private float clock;
    private int collected;
    private int totalGems;
    private boolean won;

    public IslandGame(long seed) {
        this.seed = seed;
        this.world = new World(seed);
    }

    @Override
    public void simpleInitApp() {
        setDisplayFps(false);
        setDisplayStatView(false);
        flyCam.setEnabled(false);
        inputManager.setCursorVisible(false);
        cam.setFrustumPerspective(72f, (float) cam.getWidth() / cam.getHeight(), 0.05f, 700f);
        viewPort.setBackgroundColor(HORIZON);

        world.generate();
        mesher = new ChunkMesher(world);
        gemFactory = new GemFactory(assetManager);
        Texture2D atlas = new TextureAtlas().createTexture();
        blockMaterial = createBlockMaterial(atlas);

        rootNode.attachChild(scene);
        scene.attachChild(terrain);
        scene.attachChild(gemNode);
        terrain.setShadowMode(RenderQueue.ShadowMode.CastAndReceive);

        for (int cx = 0; cx < CHUNKS; cx++) {
            for (int cz = 0; cz < CHUNKS; cz++) {
                rebuildChunk(cx, cz);
            }
        }

        setupLights();
        setupSky();
        spawnGems();
        setupSelection();
        setupInput();
        spawnPlayer();
        setupPostEffects();

        hud = new Hud(assetManager, guiNode, guiFont, cam.getWidth(), cam.getHeight(), atlas, HOTBAR);
        hud.message("Butun oroldagi " + totalGems + " ta kristallni ter!", 5f);
    }

    private Material createBlockMaterial(Texture2D atlas) {
        Material material = new Material(assetManager, "Common/MatDefs/Light/Lighting.j3md");
        material.setTexture("DiffuseMap", atlas);
        material.setBoolean("UseVertexColor", true);
        material.setFloat("AlphaDiscardThreshold", 0.5f);
        material.setBoolean("UseFog", true);
        material.setColor("FogColor", HORIZON);
        material.setVector2("LinearFog", new Vector2f(70, 220));
        return material;
    }

    private void rebuildChunk(int cx, int cz) {
        if (cx < 0 || cz < 0 || cx >= CHUNKS || cz >= CHUNKS) {
            return;
        }
        int key = cx + cz * CHUNKS;
        Mesh mesh = mesher.build(cx, cz);
        Geometry geometry = chunks.get(key);

        if (mesh == null) {
            if (geometry != null) {
                geometry.removeFromParent();
                chunks.remove(key);
            }
            return;
        }
        if (geometry == null) {
            geometry = new Geometry("chunk-" + cx + "-" + cz, mesh);
            geometry.setMaterial(blockMaterial); // one material for the whole island
            terrain.attachChild(geometry);
            chunks.put(key, geometry);
        } else {
            geometry.setMesh(mesh);
        }
    }

    private void setupLights() {
        sun = new DirectionalLight(new Vector3f(-0.45f, -0.7f, -0.55f).normalizeLocal(), new ColorRGBA(1f, 0.93f, 0.8f, 1f).multLocal(1.25f));
        rootNode.addLight(sun);
        rootNode.addLight(new AmbientLight(new ColorRGBA(0.5f, 0.58f, 0.75f, 1f).multLocal(0.75f)));
    }

    // a big inside-out sphere painted with a vertical gradient, plus a glowing sun disc
    private void setupSky() {
        Sphere dome = new Sphere(24, 32, 500f, false, true);
        FloatBuffer positions = dome.getFloatBuffer(VertexBuffer.Type.Position);
        int count = positions.limit() / 3;
        float[] colors = new float[count * 4];
        for (int i = 0; i < count; i++) {
            float up = positions.get(i * 3 + 2) / 500f;
            float t = FastMath.pow(Math.max(0, up), 0.55f);
            ColorRGBA c = new ColorRGBA().interpolateLocal(HORIZON, ZENITH, t);
            if (up < 0) {
                c.interpolateLocal(new ColorRGBA(0.45f, 0.6f, 0.8f, 1f), Math.min(1, -up * 3));
            }
            colors[i * 4] = c.r;
            colors[i * 4 + 1] = c.g;
            colors[i * 4 + 2] = c.b;
            colors[i * 4 + 3] = 1f;
        }
        dome.setBuffer(VertexBuffer.Type.Color, 4, colors);

        Material skyMaterial = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
        skyMaterial.setBoolean("VertexColor", true);
        sky = new Geometry("sky", dome);
        sky.setMaterial(skyMaterial);
        sky.rotate(-FastMath.HALF_PI, 0, 0);
        sky.setQueueBucket(RenderQueue.Bucket.Sky);
        sky.setCullHint(Spatial.CullHint.Never);
        scene.attachChild(sky);

        Material sunMaterial = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
        sunMaterial.setColor("Color", new ColorRGBA(1f, 0.95f, 0.75f, 1f));
        sunMaterial.setColor("GlowColor", new ColorRGBA(1f, 0.85f, 0.5f, 1f));
        sunDisc = new Geometry("sun", new Sphere(12, 12, 18f));
        sunDisc.setMaterial(sunMaterial);
        sunDisc.setQueueBucket(RenderQueue.Bucket.Sky);
        sunDisc.setCullHint(Spatial.CullHint.Never);
        scene.attachChild(sunDisc);
    }

    private void spawnGems() {
        Random random = new Random(seed ^ 0x5EEDL);
        int step = 7;

        for (int gx = 0; gx < World.SIZE / step; gx++) {
            for (int gz = 0; gz < World.SIZE / step; gz++) {
                int x = gx * step + random.nextInt(step);
                int z = gz * step + random.nextInt(step);
                if (x < 2 || z < 2 || x >= World.SIZE - 2 || z >= World.SIZE - 2) {
                    continue;
                }
                int h = world.groundAt(x, z);
                if (h <= World.WATER_LEVEL || world.get(x, h + 1, z) != null) {
                    continue; // nothing in the sea or inside tree trunks
                }

                String kind;
                if (h >= 32) {
                    kind = random.nextFloat() < 0.6f ? "Diamond" : "Emerald";
                } else if (nearTree(x, z) && random.nextFloat() < 0.55f) {
                    kind = "Emerald";
                } else {
                    kind = random.nextFloat() < 0.05f ? "Diamond" : "Coin";
                }
                Gem gem = new Gem(gemFactory.getGemType(kind), new Vector3f(x + 0.5f, h + 1.7f, z + 0.5f), random.nextFloat() * 6f);
                gems.add(gem);
                gemNode.attachChild(gem.getGeometry());
            }
        }
        totalGems = gems.size();
    }

    private boolean nearTree(int x, int z) {
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                int tx = x + dx;
                int tz = z + dz;
                if (tx >= 0 && tz >= 0 && tx < World.SIZE && tz < World.SIZE && world.hasTree(tx, tz)) {
                    return true;
                }
            }
        }
        return false;
    }

    private void setupSelection() {
        Material material = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
        material.setColor("Color", new ColorRGBA(0, 0, 0, 1));
        selection = new Geometry("selection", new WireBox(0.505f, 0.505f, 0.505f));
        selection.setMaterial(material);
        rootNode.attachChild(selection);
    }

    private void spawnPlayer() {
        int center = World.SIZE / 2;
        for (int radius = 0; radius < World.SIZE / 2; radius++) {
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    int x = center + dx;
                    int z = center + dz;
                    int h = world.groundAt(x, z);
                    if (h > World.WATER_LEVEL + 1 && h < 30 && world.get(x, h + 1, z) == null && world.get(x, h + 2, z) == null) {
                        player.position.set(x + 0.5f, h + 1.01f, z + 0.5f);
                        return;
                    }
                }
            }
        }
    }

    private void setupPostEffects() {
        FilterPostProcessor fpp = new FilterPostProcessor(assetManager);
        int samples = settings.getSamples();
        if (samples > 1) {
            fpp.setNumSamples(samples);
        }

        DirectionalLightShadowFilter shadows = new DirectionalLightShadowFilter(assetManager, 2048, 3);
        shadows.setLight(sun);
        shadows.setLambda(0.6f);
        shadows.setShadowIntensity(0.45f);
        shadows.setShadowZExtend(160f);
        shadows.setEdgeFilteringMode(EdgeFilteringMode.PCFPOISSON);
        fpp.addFilter(shadows);

        WaterFilter water = new WaterFilter(scene, sun.getDirection());
        water.setWaterHeight(World.WATER_SURFACE);
        water.setWaterColor(new ColorRGBA(0.05f, 0.4f, 0.55f, 1f));
        water.setDeepWaterColor(new ColorRGBA(0.02f, 0.14f, 0.3f, 1f));
        water.setWaterTransparency(0.12f);
        water.setMaxAmplitude(0.25f);
        water.setWaveScale(0.006f);
        water.setSpeed(0.6f);
        water.setShoreHardness(0.8f);
        water.setFoamHardness(0.7f);
        water.setFoamIntensity(0.5f);
        water.setRefractionStrength(0.15f);
        water.setUnderWaterFogDistance(30f);
        fpp.addFilter(water);

        BloomFilter bloom = new BloomFilter(BloomFilter.GlowMode.Objects);
        bloom.setBloomIntensity(1.8f);
        bloom.setExposurePower(2.5f);
        fpp.addFilter(bloom);

        fpp.addFilter(new FXAAFilter());
        viewPort.addProcessor(fpp);
    }

    private void setupInput() {
        map("Forward", new KeyTrigger(KeyInput.KEY_W));
        map("Back", new KeyTrigger(KeyInput.KEY_S));
        map("Left", new KeyTrigger(KeyInput.KEY_A));
        map("Right", new KeyTrigger(KeyInput.KEY_D));
        map("Jump", new KeyTrigger(KeyInput.KEY_SPACE));
        map("Sprint", new KeyTrigger(KeyInput.KEY_LSHIFT));
        map("Flyweight", new KeyTrigger(KeyInput.KEY_F));
        map("Break", new MouseButtonTrigger(MouseInput.BUTTON_LEFT));
        map("Place", new MouseButtonTrigger(MouseInput.BUTTON_RIGHT));
        for (int i = 0; i < HOTBAR.length; i++) {
            map("Slot" + i, new KeyTrigger(KeyInput.KEY_1 + i));
        }
        map("LookLeft", new MouseAxisTrigger(MouseInput.AXIS_X, true));
        map("LookRight", new MouseAxisTrigger(MouseInput.AXIS_X, false));
        map("LookUp", new MouseAxisTrigger(MouseInput.AXIS_Y, false));
        map("LookDown", new MouseAxisTrigger(MouseInput.AXIS_Y, true));
        map("WheelUp", new MouseAxisTrigger(MouseInput.AXIS_WHEEL, false));
        map("WheelDown", new MouseAxisTrigger(MouseInput.AXIS_WHEEL, true));
    }

    private void map(String name, com.jme3.input.controls.Trigger trigger) {
        inputManager.addMapping(name, trigger);
        inputManager.addListener(this, name);
    }

    @Override
    public void onAction(String name, boolean pressed, float tpf) {
        switch (name) {
            case "Forward" -> forward = pressed;
            case "Back" -> back = pressed;
            case "Left" -> left = pressed;
            case "Right" -> right = pressed;
            case "Jump" -> jump = pressed;
            case "Sprint" -> sprint = pressed;
            case "Flyweight" -> {
                if (pressed) {
                    hud.toggleFlyweight();
                }
            }
            case "Break" -> {
                if (pressed) {
                    breakBlock();
                }
            }
            case "Place" -> {
                if (pressed) {
                    placeBlock();
                }
            }
            default -> {
                if (pressed && name.startsWith("Slot")) {
                    selected = Integer.parseInt(name.substring(4));
                    hud.select(selected);
                }
            }
        }
    }

    @Override
    public void onAnalog(String name, float value, float tpf) {
        float sensitivity = 2.2f;
        switch (name) {
            case "LookLeft" -> yaw += value * sensitivity;
            case "LookRight" -> yaw -= value * sensitivity;
            case "LookUp" -> pitch -= value * sensitivity;
            case "LookDown" -> pitch += value * sensitivity;
            case "WheelUp", "WheelDown" -> {
                selected = Math.floorMod(selected + (name.equals("WheelUp") ? -1 : 1), HOTBAR.length);
                hud.select(selected);
            }
            default -> {
            }
        }
        pitch = FastMath.clamp(pitch, -1.5f, 1.5f);
    }

    private void breakBlock() {
        if (target == null) {
            return;
        }
        BlockType type = world.get(target.x(), target.y(), target.z());
        if (type == null || type.getName().equals("Bedrock")) {
            return;
        }
        world.set(target.x(), target.y(), target.z(), null);
        refreshAround(target.x(), target.z());

        if (type.getPoints() > 0) {
            score += type.getPoints();
            hud.popup(new Vector3f(target.x() + 0.5f, target.y() + 0.8f, target.z() + 0.5f), "+" + type.getPoints() + " " + type.getName(), new ColorRGBA(1f, 0.85f, 0.35f, 1f));
        }
    }

    private void placeBlock() {
        if (target == null) {
            return;
        }
        int x = target.prevX();
        int y = target.prevY();
        int z = target.prevZ();
        if (world.get(x, y, z) != null || player.overlaps(x, y, z) || y >= World.HEIGHT) {
            return;
        }
        world.set(x, y, z, BlockFactory.getBlockType(HOTBAR[selected]));
        refreshAround(x, z);
    }

    // a block also changes the ambient occlusion of its neighbors, which may sit in the next chunk
    private void refreshAround(int x, int z) {
        int c = ChunkMesher.CHUNK;
        List<Integer> done = new ArrayList<>();
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                int cx = Math.floorDiv(x + dx, c);
                int cz = Math.floorDiv(z + dz, c);
                int key = cx + cz * CHUNKS;
                if (!done.contains(key)) {
                    done.add(key);
                    rebuildChunk(cx, cz);
                }
            }
        }
    }

    @Override
    public void simpleUpdate(float rawTpf) {
        float tpf = Math.min(rawTpf, 0.05f);
        clock += tpf;
        if (!won) {
            playTime += tpf;
        }

        Vector3f ahead = new Vector3f(FastMath.sin(yaw), 0, FastMath.cos(yaw));
        Vector3f side = new Vector3f(FastMath.cos(yaw), 0, -FastMath.sin(yaw));
        Vector3f wish = ahead.mult((forward ? 1 : 0) - (back ? 1 : 0)).addLocal(side.mult((left ? 1 : 0) - (right ? 1 : 0)));
        if (wish.lengthSquared() > 0) {
            wish.normalizeLocal();
        }
        player.update(world, tpf, wish, jump, sprint);
        if (player.position.y < -10) {
            spawnPlayer();
        }

        cam.setLocation(player.eye());
        cam.setRotation(new Quaternion().fromAngles(pitch, yaw, 0));
        sky.setLocalTranslation(cam.getLocation());
        sunDisc.setLocalTranslation(cam.getLocation().add(sun.getDirection().negate().multLocal(420f)));

        updateTarget();
        collectGems(tpf);

        comboTimer -= tpf;
        if (comboTimer <= 0) {
            combo = 1;
        }

        hud.showStats(score, combo, collected, totalGems, playTime, (int) timer.getFrameRate());
        hud.showFlyweight(flyweightReport());
        hud.showNearest(won ? "" : nearestGem());
        hud.update(tpf, cam);
    }

    private void updateTarget() {
        Vector3f eye = cam.getLocation();
        Vector3f dir = cam.getDirection();
        target = world.raycast(eye.x, eye.y, eye.z, dir.x, dir.y, dir.z, REACH);
        if (target == null) {
            selection.setCullHint(Spatial.CullHint.Always);
        } else {
            selection.setCullHint(Spatial.CullHint.Inherit);
            selection.setLocalTranslation(target.x() + 0.5f, target.y() + 0.5f, target.z() + 0.5f);
        }
    }

    private void collectGems(float tpf) {
        Vector3f body = player.center();
        gems.removeIf(gem -> {
            gem.animate(clock, tpf);
            if (gem.getPosition().distanceSquared(body) > 1.6f * 1.6f) {
                return false;
            }
            combo = comboTimer > 0 ? Math.min(combo + 1, 5) : 1;
            comboTimer = 3.5f;
            int points = gem.getType().getPoints() * combo;
            score += points;
            collected++;
            gem.getGeometry().removeFromParent();
            hud.popup(gem.getPosition(), "+" + points + (combo > 1 ? "  x" + combo : ""), gem.getType().getColor());
            return true;
        });

        if (!won && collected == totalGems) {
            won = true;
            hud.message(String.format("HAMMASI TERILDI!  Ochko: %,d  Vaqt: %02d:%02d", score, (int) playTime / 60, (int) playTime % 60), 30f);
        }
    }

    private String nearestGem() {
        Gem best = null;
        float bestDistance = Float.MAX_VALUE;
        Vector3f me = player.position;
        for (Gem gem : gems) {
            float d = gem.getPosition().distanceSquared(me);
            if (d < bestDistance) {
                bestDistance = d;
                best = gem;
            }
        }
        if (best == null) {
            return "";
        }

        Vector3f to = best.getPosition().subtract(me);
        float angle = FastMath.atan2(to.x, to.z) - yaw;
        angle = (angle + FastMath.PI * 3) % FastMath.TWO_PI - FastMath.PI;
        String where = Math.abs(angle) < FastMath.QUARTER_PI ? "oldinda"
                : Math.abs(angle) > FastMath.PI * 0.75f ? "orqada"
                : angle > 0 ? "chapda" : "o'ngda";
        return String.format("Eng yaqin kristall: %s, %d m, %s", best.getType().getName(), (int) FastMath.sqrt(bestDistance), where);
    }

    private String flyweightReport() {
        int blocks = world.getBlockCount();
        int types = BlockFactory.getBlockTypeCount();
        long without = (long) blocks * (BlockType.TEXTURE_BYTES_PER_TILE * 3L + 32);
        long with = (long) types * BlockType.TEXTURE_BYTES_PER_TILE * 3L + (long) world.getCellCount() * 4;

        StringBuilder text = new StringBuilder("FLYWEIGHT  (F - yashirish)\n\n");
        text.append(String.format("Bloklar: %,d  ->  %d BlockType%n", blocks, types));
        for (BlockType type : BlockFactory.getAll()) {
            text.append(String.format("  %-8s %,9d  @%x%n", type.getName(), world.getCounts().getOrDefault(type, 0), System.identityHashCode(type)));
        }
        text.append(String.format("%nKristallar: %d  ->  %d GemType%n", gems.size(), gemFactory.getAll().size()));
        text.append(String.format("Flyweight'siz: %s%n", size(without)));
        text.append(String.format("Flyweight bilan: %s", size(with)));
        return text.toString();
    }

    private static String size(long bytes) {
        return bytes >= 1024 * 1024 * 1024
                ? String.format("%.2f GB", bytes / (1024.0 * 1024 * 1024))
                : String.format("%.1f MB", bytes / (1024.0 * 1024));
    }
}
