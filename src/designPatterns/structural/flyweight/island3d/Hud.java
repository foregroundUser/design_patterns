package designPatterns.structural.flyweight.island3d;

import com.jme3.asset.AssetManager;
import com.jme3.font.BitmapFont;
import com.jme3.font.BitmapText;
import com.jme3.material.Material;
import com.jme3.material.RenderState;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;
import com.jme3.renderer.Camera;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;
import com.jme3.scene.VertexBuffer;
import com.jme3.scene.shape.Quad;
import com.jme3.texture.Texture2D;

import java.util.ArrayList;
import java.util.List;

final class Hud {
    private static final ColorRGBA GOLD = new ColorRGBA(1f, 0.85f, 0.3f, 1f);
    private static final int SLOT = 52;

    private static final class Popup {
        final BitmapText text;
        final Vector3f position;
        float age;

        Popup(BitmapText text, Vector3f position) {
            this.text = text;
            this.position = position;
        }
    }

    private final Node gui;
    private final BitmapFont font;
    private final AssetManager assetManager;
    private final int width;
    private final int height;
    private final List<Popup> popups = new ArrayList<>();

    private final BitmapText stats;
    private final BitmapText flyweight;
    private final BitmapText nearest;
    private final BitmapText message;
    private final BitmapText slotName;
    private final Geometry flyweightPanel;
    private final Geometry slotHighlight;
    private final String[] hotbar;
    private final int hotbarX;
    private float messageTime;

    Hud(AssetManager assetManager, Node gui, BitmapFont font, int width, int height, Texture2D atlas, String[] hotbar) {
        this.assetManager = assetManager;
        this.gui = gui;
        this.font = font;
        this.width = width;
        this.height = height;
        this.hotbar = hotbar;

        gui.attachChild(panel(12, height - 172, 330, 160, 0.45f));
        stats = text(26, height - 22, 1.15f, ColorRGBA.White);

        flyweightPanel = panel(width - 392, height - 392, 380, 380, 0.45f);
        gui.attachChild(flyweightPanel);
        flyweight = text(width - 378, height - 22, 0.95f, ColorRGBA.White);

        BitmapText crosshair = text(0, 0, 1.6f, ColorRGBA.White);
        crosshair.setText("+");
        crosshair.setLocalTranslation((width - crosshair.getLineWidth()) / 2, (height + crosshair.getLineHeight()) / 2, 1);

        nearest = text(0, 150, 1.0f, new ColorRGBA(0.75f, 0.95f, 1f, 1f));
        message = text(0, height / 2f + 120, 1.6f, GOLD);

        hotbarX = (width - hotbar.length * SLOT) / 2;
        gui.attachChild(panel(hotbarX - 8, 14, hotbar.length * SLOT + 16, SLOT + 16, 0.5f));
        slotHighlight = panel(hotbarX - 2, 20, SLOT, SLOT, 0.85f);
        slotHighlight.getMaterial().setColor("Color", new ColorRGBA(1, 1, 1, 0.85f));
        gui.attachChild(slotHighlight);

        Material iconMaterial = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
        iconMaterial.setTexture("ColorMap", atlas);
        iconMaterial.getAdditionalRenderState().setBlendMode(RenderState.BlendMode.Alpha);
        for (int i = 0; i < hotbar.length; i++) {
            // every icon is its own quad, but they all share one material and one texture
            Quad quad = new Quad(SLOT - 12, SLOT - 12);
            float[] uv = TextureAtlas.uv(BlockFactory.getBlockType(hotbar[i]).getIconTile());
            quad.setBuffer(VertexBuffer.Type.TexCoord, 2, new float[]{uv[0], uv[1], uv[2], uv[1], uv[2], uv[3], uv[0], uv[3]});
            Geometry icon = new Geometry("icon-" + hotbar[i], quad);
            icon.setMaterial(iconMaterial);
            icon.setLocalTranslation(hotbarX + i * SLOT + 4, 26, 2);
            gui.attachChild(icon);

            BitmapText number = text(hotbarX + i * SLOT + 2, 20 + SLOT - 4, 0.75f, ColorRGBA.White);
            number.setText(String.valueOf(i + 1));
        }
        slotName = text(0, SLOT + 52, 1.0f, ColorRGBA.White);
        select(0);
    }

    void showStats(int score, int combo, int collected, int total, float seconds, int fps) {
        stats.setText(String.format("FLYWEIGHT ISLAND 3D%n%nOchko:      %,d%nKombo:      x%d%nKristallar: %d / %d%nVaqt:       %02d:%02d%nFPS:        %d",
                score, combo, collected, total, (int) seconds / 60, (int) seconds % 60, fps));
    }

    void showFlyweight(String text) {
        flyweight.setText(text);
    }

    void toggleFlyweight() {
        boolean visible = flyweight.getCullHint() != Spatial.CullHint.Always;
        Spatial.CullHint hint = visible ? Spatial.CullHint.Always : Spatial.CullHint.Inherit;
        flyweight.setCullHint(hint);
        flyweightPanel.setCullHint(hint);
    }

    void showNearest(String text) {
        nearest.setText(text);
        nearest.setLocalTranslation((width - nearest.getLineWidth()) / 2, 150, 1);
    }

    void select(int slot) {
        slotHighlight.setLocalTranslation(hotbarX + slot * SLOT - 2, 20, 1);
        slotName.setText(hotbar[slot]);
        slotName.setLocalTranslation((width - slotName.getLineWidth()) / 2, SLOT + 52, 1);
    }

    void message(String text, float seconds) {
        message.setText(text);
        message.setLocalTranslation((width - message.getLineWidth()) / 2, height / 2f + 120, 1);
        messageTime = seconds;
    }

    void popup(Vector3f position, String label, ColorRGBA color) {
        BitmapText text = text(0, 0, 1.4f, color);
        text.setText(label);
        popups.add(new Popup(text, position.clone()));
    }

    void update(float tpf, Camera cam) {
        messageTime -= tpf;
        message.setAlpha(Math.max(0, Math.min(1, messageTime)));

        popups.removeIf(popup -> {
            popup.age += tpf;
            if (popup.age > 1.2f) {
                popup.text.removeFromParent();
                return true;
            }
            Vector3f screen = cam.getScreenCoordinates(popup.position.add(0, popup.age * 1.5f, 0));
            boolean behind = screen.z < 0 || screen.z > 1;
            popup.text.setCullHint(behind ? Spatial.CullHint.Always : Spatial.CullHint.Inherit);
            popup.text.setLocalTranslation(screen.x - popup.text.getLineWidth() / 2, screen.y, 3);
            popup.text.setAlpha(1 - popup.age / 1.2f);
            return false;
        });
    }

    private BitmapText text(float x, float y, float scale, ColorRGBA color) {
        BitmapText text = new BitmapText(font);
        text.setSize(font.getCharSet().getRenderedSize() * scale);
        text.setColor(color);
        text.setLocalTranslation(x, y, 1);
        gui.attachChild(text);
        return text;
    }

    private Geometry panel(float x, float y, float w, float h, float alpha) {
        Geometry panel = new Geometry("panel", new Quad(w, h));
        Material material = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
        material.setColor("Color", new ColorRGBA(0, 0, 0, alpha));
        material.getAdditionalRenderState().setBlendMode(RenderState.BlendMode.Alpha);
        panel.setMaterial(material);
        panel.setLocalTranslation(x, y, 0);
        return panel;
    }
}
