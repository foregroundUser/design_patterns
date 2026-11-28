package designPatterns.structural.flyweight.infinite;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

public class GamePanel extends JPanel {
    static final int TILE = 32;
    private static final int WIDTH = 1280;
    private static final int HEIGHT = 720;
    private static final double DAY_LENGTH = 180;
    private static final double REACH = 6;
    // rough heap size of one Block object: header + 3 ints + a reference
    private static final int BLOCK_BYTES = 32;
    private static final String[] HOTBAR = {"Grass", "Dirt", "Stone", "Sand", "Wood", "Leaves", "Snow", "Lamp", "Water"};
    private static final Font FONT = new Font(Font.MONOSPACED, Font.BOLD, 14);
    private static final Font SMALL = new Font(Font.MONOSPACED, Font.BOLD, 12);

    private static final class Toast {
        final BlockType type;
        double age;

        Toast(BlockType type) {
            this.type = type;
        }
    }

    private final World world;
    private final Player player = new Player();
    private final Set<Integer> keys = new HashSet<>();
    private final List<Particle> particles = new ArrayList<>();
    private final List<Toast> toasts = new ArrayList<>();
    private final List<int[]> lamps = new ArrayList<>();
    private final BufferedImage lightMap = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_ARGB);
    private final Noise backdrop = new Noise(2024);
    private final int[][] stars = new int[140][2];
    private final Map<BlockType, Color> xrayColors = new IdentityHashMap<>();
    private final Random random = new Random();
    private final Timer timer = new Timer(15, e -> tick());

    private double camX;
    private double camY;
    private double time = DAY_LENGTH * 0.05;
    private double toolCooldown;
    private double unloadTimer;
    private double fps = 60;
    private long lastFrame;
    private int selected;
    private int mouseX = -1;
    private int mouseY = -1;
    private boolean mining;
    private boolean building;
    private boolean xray;

    public GamePanel(World world) {
        this.world = world;
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setFocusable(true);

        for (int[] star : stars) {
            star[0] = random.nextInt(WIDTH);
            star[1] = random.nextInt(HEIGHT / 2);
        }

        BlockFactory.setListener(type -> toasts.add(new Toast(type)));
        spawnPlayer();
        installInput();
    }

    public void start() {
        lastFrame = System.nanoTime();
        timer.start();
    }

    private void spawnPlayer() {
        int x = 0;
        while (world.surfaceAt(x) >= TerrainGenerator.SEA_LEVEL - 1) {
            x++; // start on dry land, not in a lake
        }
        player.x = x + 0.2;
        player.y = world.surfaceAt(x) - Player.HEIGHT - 0.05;
        camX = player.centerX() * TILE - WIDTH / 2.0;
        camY = player.centerY() * TILE - HEIGHT / 2.0;
    }

    private void installInput() {
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                keys.add(e.getKeyCode());
                if (e.getKeyCode() >= KeyEvent.VK_1 && e.getKeyCode() <= KeyEvent.VK_9) {
                    selected = e.getKeyCode() - KeyEvent.VK_1;
                } else if (e.getKeyCode() == KeyEvent.VK_F) {
                    xray = !xray;
                }
            }

            @Override
            public void keyReleased(KeyEvent e) {
                keys.remove(e.getKeyCode());
            }
        });

        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                mining |= SwingUtilities.isLeftMouseButton(e);
                building |= SwingUtilities.isRightMouseButton(e);
                toolCooldown = 0;
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) {
                    mining = false;
                }
                if (SwingUtilities.isRightMouseButton(e)) {
                    building = false;
                }
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                mouseX = e.getX();
                mouseY = e.getY();
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                mouseMoved(e);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                mouseX = -1;
            }

            @Override
            public void mouseWheelMoved(MouseWheelEvent e) {
                selected = Math.floorMod(selected + e.getWheelRotation(), HOTBAR.length);
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
        addMouseWheelListener(mouse);
    }

    private void tick() {
        long now = System.nanoTime();
        double raw = (now - lastFrame) / 1e9;
        double dt = Math.min(raw, 1 / 30.0);
        lastFrame = now;
        fps += (1 / Math.max(raw, 1e-4) - fps) * 0.05;

        time += dt * (pressed(KeyEvent.VK_T) ? 25 : 1);
        player.update(world, dt,
                pressed(KeyEvent.VK_A) || pressed(KeyEvent.VK_LEFT),
                pressed(KeyEvent.VK_D) || pressed(KeyEvent.VK_RIGHT),
                pressed(KeyEvent.VK_SPACE) || pressed(KeyEvent.VK_W) || pressed(KeyEvent.VK_UP));
        followPlayer(dt);
        useTool(dt);
        particles.removeIf(p -> !p.update(dt));
        toasts.removeIf(t -> (t.age += dt) > 4.5);

        unloadTimer += dt;
        if (unloadTimer > 2) {
            unloadTimer = 0;
            world.unloadFarChunks((int) player.x, 5);
        }
        repaint();
    }

    private boolean pressed(int key) {
        return keys.contains(key);
    }

    private void followPlayer(double dt) {
        double k = Math.min(1, dt * 7);
        camX += (player.centerX() * TILE - WIDTH / 2.0 - camX) * k;
        camY += (player.centerY() * TILE - HEIGHT / 2.0 - camY) * k;
        camY = Math.max(0, Math.min(camY, World.HEIGHT * TILE - HEIGHT));
    }

    private void useTool(double dt) {
        toolCooldown -= dt;
        if (mouseX < 0 || toolCooldown > 0 || !(mining || building)) {
            return;
        }
        int tx = tileX(mouseX);
        int ty = tileY(mouseY);
        if (!inReach(tx, ty)) {
            return;
        }

        Block block = world.getBlock(tx, ty);
        if (mining && block != null && !block.getType().getName().equals("Bedrock")) {
            world.removeBlock(tx, ty);
            for (int i = 0; i < 14; i++) {
                particles.add(new Particle(tx + 0.5, ty + 0.5, block.getType(), random));
            }
            toolCooldown = 0.14;
        } else if (building && (block == null || !block.getType().isSolid()) && !player.overlaps(tx, ty)) {
            world.addBlock(tx, ty, 0, HOTBAR[selected]);
            toolCooldown = 0.16;
        }
    }

    private int tileX(int screenX) {
        return (int) Math.floor((screenX + camX) / TILE);
    }

    private int tileY(int screenY) {
        return (int) Math.floor((screenY + camY) / TILE);
    }

    private boolean inReach(int tx, int ty) {
        double dx = tx + 0.5 - player.centerX();
        double dy = ty + 0.5 - player.centerY();
        return dx * dx + dy * dy <= REACH * REACH;
    }

    private double daylight() {
        double phase = (time / DAY_LENGTH) % 1;
        return clamp(Math.sin(phase * Math.PI * 2) * 1.6 + 0.35);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics;
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int ox = (int) Math.floor(camX);
        int oy = (int) Math.floor(camY);
        double daylight = daylight();

        drawSky(g, daylight);
        drawRidge(g, 0.15, 40, 190, 260, mix(new Color(20, 26, 48), new Color(126, 160, 200), daylight));
        drawRidge(g, 0.35, 90, 120, 170, mix(new Color(14, 22, 30), new Color(78, 122, 96), daylight));
        drawBlocks(g, ox, oy);
        for (Particle particle : particles) {
            particle.draw(g, TILE, ox, oy);
        }
        drawPlayer(g, ox, oy);
        drawLighting(g, daylight, ox, oy);
        drawCursor(g, ox, oy);
        drawHud(g, daylight);
        drawToasts(g);
        drawHotbar(g);
    }

    private void drawSky(Graphics2D g, double daylight) {
        double warm = Math.max(0, 1 - Math.abs(daylight - 0.4) * 3); // sunrise and sunset glow
        Color top = mix(new Color(6, 8, 26), new Color(84, 146, 240), daylight);
        Color bottom = mix(mix(new Color(18, 22, 52), new Color(186, 222, 255), daylight), new Color(255, 150, 90), warm * 0.55);
        g.setPaint(new GradientPaint(0, 0, top, 0, HEIGHT, bottom));
        g.fillRect(0, 0, WIDTH, HEIGHT);

        int starAlpha = (int) (clamp(1 - daylight * 1.8) * 255);
        if (starAlpha > 0) {
            g.setColor(new Color(255, 255, 255, starAlpha));
            for (int[] star : stars) {
                g.fillRect(Math.floorMod(star[0] - (int) (camX * 0.02), WIDTH), star[1], 2, 2);
            }
        }

        double phase = (time / DAY_LENGTH) % 1;
        drawSkyBody(g, phase, new Color(255, 236, 140), 56);
        drawSkyBody(g, (phase + 0.5) % 1, new Color(225, 230, 245), 40);
    }

    private void drawSkyBody(Graphics2D g, double phase, Color color, int size) {
        if (phase > 0.5) {
            return; // below the horizon
        }
        int x = (int) (WIDTH * 0.1 + phase * 2 * WIDTH * 0.8);
        int y = (int) (HEIGHT * 0.75 - Math.sin(phase * Math.PI * 2) * HEIGHT * 0.6);
        g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 50));
        g.fillRect(x - size / 3, y - size / 3, size + size * 2 / 3, size + size * 2 / 3);
        g.setColor(color);
        g.fillRect(x, y, size, size);
    }

    private void drawRidge(Graphics2D g, double parallax, double seedOffset, int amplitude, double scale, Color color) {
        int base = (int) ((TerrainGenerator.SEA_LEVEL * TILE - camY) * parallax + HEIGHT * 0.62 * (1 - parallax));
        Polygon ridge = new Polygon();
        ridge.addPoint(0, HEIGHT);
        for (int sx = 0; sx <= WIDTH; sx += 8) {
            double n = backdrop.fractal1((sx + camX * parallax) / scale + seedOffset, 4);
            int y = base - (int) (n * amplitude);
            ridge.addPoint(sx, y);
            ridge.addPoint(sx + 8, y); // flat steps keep the blocky look
        }
        ridge.addPoint(WIDTH, HEIGHT);
        g.setColor(color);
        g.fillPolygon(ridge);
    }

    private void drawBlocks(Graphics2D g, int ox, int oy) {
        lamps.clear();
        int x0 = Math.floorDiv(ox, TILE);
        int x1 = Math.floorDiv(ox + WIDTH, TILE);
        int y0 = Math.floorDiv(oy, TILE);
        int y1 = Math.floorDiv(oy + HEIGHT, TILE);
        int margin = 6; // lamps just off screen still light the edges
        Color wall = new Color(38, 32, 28);

        for (int tx = x0 - margin; tx <= x1 + margin; tx++) {
            int surface = world.surfaceAt(tx);
            for (int ty = Math.max(0, y0 - margin); ty <= Math.min(World.HEIGHT - 1, y1 + margin); ty++) {
                Block block = world.getBlock(tx, ty);
                boolean visible = tx >= x0 && tx <= x1 && ty >= y0 && ty <= y1;
                int sx = tx * TILE - ox;
                int sy = ty * TILE - oy;

                if (visible && ty > surface && (block == null || !block.getType().isSolid())) {
                    g.setColor(wall);
                    g.fillRect(sx, sy, TILE, TILE);
                }
                if (block == null) {
                    continue;
                }
                if (block.getType().getLight() > 0) {
                    lamps.add(new int[]{sx + TILE / 2, sy + TILE / 2, block.getType().getLight()});
                }
                if (visible) {
                    block.render(g, TILE, ox, oy);
                    if (xray) {
                        g.setColor(xrayColor(block.getType(), 130));
                        g.fillRect(sx, sy, TILE, TILE);
                    }
                }
            }
        }
    }

    private void drawPlayer(Graphics2D g, int ox, int oy) {
        int px = (int) Math.round(player.x * TILE) - ox;
        int py = (int) Math.round(player.y * TILE) - oy;
        int w = (int) (Player.WIDTH * TILE);
        int h = (int) (Player.HEIGHT * TILE);
        int swing = (int) (Math.sin(player.walkTime * 12) * 5);
        boolean right = player.facingRight;

        g.setColor(new Color(52, 58, 78));
        g.fillRect(px + 2, py + h - 18 - Math.max(0, swing), 7, 18);
        g.fillRect(px + w - 9, py + h - 18 - Math.max(0, -swing), 7, 18);
        g.setColor(new Color(60, 40, 25));
        g.fillRect(px + 2, py + h - 4 - Math.max(0, swing), 7, 4);
        g.fillRect(px + w - 9, py + h - 4 - Math.max(0, -swing), 7, 4);

        g.setColor(new Color(120, 80, 40));
        g.fillRect(right ? px - 4 : px + w, py + 21, 4, 14);

        g.setColor(new Color(230, 120, 40));
        g.fillRect(px, py + 19, w, 22);
        g.setColor(new Color(90, 60, 30));
        g.fillRect(px, py + 36, w, 3);
        g.setColor(new Color(200, 100, 30));
        g.fillRect(px + w / 2 - 2 + swing / 2, py + 21, 5, 15);

        g.setColor(new Color(236, 192, 150));
        g.fillRect(px + 1, py + 3, w - 2, 16);
        g.setColor(new Color(30, 30, 40));
        g.fillRect(right ? px + w - 6 : px + 4, py + 9, 2, 3);

        g.setColor(new Color(40, 120, 200));
        g.fillRect(px, py, w, 6);
        g.fillRect(right ? px + w - 2 : px - 4, py + 4, 6, 3);
    }

    private void drawLighting(Graphics2D g, double daylight, int ox, int oy) {
        double night = (1 - daylight) * 0.85;
        double depth = player.centerY() - world.surfaceAt((int) Math.floor(player.centerX()));
        double cave = clamp((depth - 3) / 10) * 0.94;
        double darkness = Math.max(night, cave);
        if (darkness < 0.02) {
            return;
        }

        Graphics2D light = lightMap.createGraphics();
        light.setComposite(AlphaComposite.Src);
        light.setColor(new Color(3, 5, 16, (int) (darkness * 255)));
        light.fillRect(0, 0, WIDTH, HEIGHT);
        light.setComposite(AlphaComposite.DstOut);
        punchLight(light, (int) (player.centerX() * TILE) - ox, (int) (player.centerY() * TILE) - oy, 5 * TILE);
        for (int[] lamp : lamps) {
            punchLight(light, lamp[0], lamp[1], lamp[2] * TILE);
        }
        light.dispose();
        g.drawImage(lightMap, 0, 0, null);

        for (int[] lamp : lamps) {
            float r = lamp[2] * TILE * 0.7f;
            g.setPaint(new RadialGradientPaint(new Point2D.Float(lamp[0], lamp[1]), r, new float[]{0f, 1f},
                    new Color[]{new Color(255, 190, 90, (int) (70 * darkness)), new Color(255, 190, 90, 0)}));
            g.fillOval((int) (lamp[0] - r), (int) (lamp[1] - r), (int) (r * 2), (int) (r * 2));
        }
    }

    private void punchLight(Graphics2D g, int x, int y, float radius) {
        g.setPaint(new RadialGradientPaint(new Point2D.Float(x, y), radius, new float[]{0f, 0.45f, 1f},
                new Color[]{Color.BLACK, new Color(0, 0, 0, 210), new Color(0, 0, 0, 0)}));
        g.fillOval((int) (x - radius), (int) (y - radius), (int) (radius * 2), (int) (radius * 2));
    }

    private void drawCursor(Graphics2D g, int ox, int oy) {
        if (mouseX < 0) {
            return;
        }
        int tx = tileX(mouseX);
        int ty = tileY(mouseY);
        int sx = tx * TILE - ox;
        int sy = ty * TILE - oy;
        boolean reachable = inReach(tx, ty);

        if (reachable && world.getBlock(tx, ty) == null) {
            Composite old = g.getComposite();
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.4f));
            BlockFactory.getBlockType(HOTBAR[selected]).draw(g, sx, sy, TILE);
            g.setComposite(old);
        }
        g.setStroke(new BasicStroke(2));
        g.setColor(reachable ? Color.WHITE : new Color(255, 80, 80, 160));
        g.drawRect(sx + 1, sy + 1, TILE - 2, TILE - 2);
    }

    private void drawHud(Graphics2D g, double daylight) {
        int blocks = world.getBlockCount();
        int types = BlockFactory.getBlockTypeCount();
        int textureBytes = BlockFactory.getBlockType("Grass").getTextureBytes();
        long without = (long) blocks * (textureBytes + BLOCK_BYTES);
        long with = (long) types * textureBytes + (long) blocks * BLOCK_BYTES;
        double saved = without == 0 ? 0 : 100.0 * (without - with) / without;
        int px = (int) Math.floor(player.centerX());

        String[] lines = {
                "FLYWEIGHT INFINITY",
                String.format("X: %d  Y: %d  Chunk: %d", px, (int) player.centerY(), Math.floorDiv(px, Chunk.WIDTH)),
                String.format("Yuklangan chunklar:   %d", world.getChunkCount()),
                String.format("Xotiradagi bloklar:   %,d", blocks),
                String.format("BlockType obyektlari: %d", types),
                String.format("Flyweight'siz:   %s", size(without)),
                String.format("Flyweight bilan: %s  (-%.1f%%)", size(with), saved),
                String.format("FPS: %.0f   %s", fps, daylight > 0.3 ? "Kunduz" : "Tun")
        };
        Color[] colors = {new Color(255, 221, 87), Color.WHITE, Color.WHITE, Color.WHITE, new Color(120, 200, 255),
                new Color(255, 120, 110), new Color(130, 230, 120), Color.LIGHT_GRAY};

        g.setFont(FONT);
        panel(g, 10, 10, 360, lines.length * 20 + 14);
        for (int i = 0; i < lines.length; i++) {
            shadowText(g, lines[i], 22, 32 + i * 20, colors[i]);
        }

        if (xray) {
            drawXrayLegend(g, 10, lines.length * 20 + 34);
        }
    }

    private void drawXrayLegend(Graphics2D g, int x, int y) {
        int rows = BlockFactory.getBlockTypeCount();
        panel(g, x, y, 360, rows * 24 + 40);
        g.setFont(SMALL);
        shadowText(g, "RENTGEN: bir rang = bitta obyekt", x + 12, y + 20, new Color(255, 221, 87));

        int row = 0;
        for (BlockType type : BlockFactory.getAll()) {
            int ry = y + 32 + row++ * 24;
            type.draw(g, x + 12, ry, 18);
            g.setColor(xrayColor(type, 255));
            g.fillRect(x + 34, ry + 4, 10, 10);
            int count = world.getTypeCounts().getOrDefault(type, 0);
            String text = String.format("%-7s %,8d blok -> @%x", type.getName(), count, System.identityHashCode(type));
            shadowText(g, text, x + 52, ry + 14, Color.WHITE);
        }
    }

    private void drawToasts(Graphics2D g) {
        g.setFont(SMALL);
        for (int i = 0; i < toasts.size(); i++) {
            Toast toast = toasts.get(i);
            float alpha = (float) clamp(Math.min(toast.age * 4, (4.5 - toast.age) * 2));
            int slide = (int) ((1 - clamp(toast.age * 4)) * 60);
            int x = WIDTH - 330 + slide;
            int y = 12 + i * 48;

            Composite old = g.getComposite();
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            panel(g, x, y, 318, 40);
            toast.type.draw(g, x + 8, y + 6, 28);
            shadowText(g, "BlockFactory: yangi obyekt", x + 46, y + 17, new Color(255, 221, 87));
            shadowText(g, toast.type.getName() + " yaratildi (1 marta)", x + 46, y + 33, Color.WHITE);
            g.setComposite(old);
        }
    }

    private void drawHotbar(Graphics2D g) {
        int slot = 48;
        int startX = (WIDTH - HOTBAR.length * slot) / 2;
        int y = HEIGHT - slot - 34;

        panel(g, startX - 6, y - 6, HOTBAR.length * slot + 12, slot + 12);
        g.setFont(SMALL);
        for (int i = 0; i < HOTBAR.length; i++) {
            int x = startX + i * slot;
            BlockFactory.getBlockType(HOTBAR[i]).draw(g, x + 8, y + 8, slot - 16);
            g.setStroke(new BasicStroke(i == selected ? 3 : 1));
            g.setColor(i == selected ? Color.WHITE : Color.GRAY);
            g.drawRect(x + 2, y + 2, slot - 4, slot - 4);
            shadowText(g, String.valueOf(i + 1), x + 5, y + 15, Color.WHITE);
        }

        String name = HOTBAR[selected];
        shadowText(g, name, (WIDTH - g.getFontMetrics().stringWidth(name)) / 2, y - 12, Color.WHITE);

        String help = "A/D: yurish   Space: sakrash   LKM: qazish   PKM: qurish   1-9: blok   F: rentgen   T: vaqt";
        shadowText(g, help, (WIDTH - g.getFontMetrics().stringWidth(help)) / 2, HEIGHT - 10, new Color(230, 230, 230));
    }

    private void panel(Graphics2D g, int x, int y, int w, int h) {
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRoundRect(x, y, w, h, 10, 10);
    }

    private void shadowText(Graphics2D g, String text, int x, int y, Color color) {
        g.setColor(new Color(0, 0, 0, 200));
        g.drawString(text, x + 2, y + 2);
        g.setColor(color);
        g.drawString(text, x, y);
    }

    // Keyed by object identity: two blocks get the same color only if they point to the same BlockType
    private Color xrayColor(BlockType type, int alpha) {
        Color c = xrayColors.computeIfAbsent(type, t -> Color.getHSBColor((xrayColors.size() * 0.618f) % 1f, 0.8f, 1f));
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), alpha);
    }

    private static Color mix(Color a, Color b, double t) {
        return new Color(
                (int) (a.getRed() + (b.getRed() - a.getRed()) * t),
                (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    private static double clamp(double value) {
        return Math.max(0, Math.min(1, value));
    }

    private static String size(long bytes) {
        return bytes >= 1024 * 1024
                ? String.format("%.2f MB", bytes / (1024.0 * 1024))
                : String.format("%.1f KB", bytes / 1024.0);
    }
}
