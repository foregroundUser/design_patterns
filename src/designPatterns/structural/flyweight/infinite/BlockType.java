package designPatterns.structural.flyweight.infinite;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

// Flyweight: one instance per block kind, shared by every block of that kind in the whole world
public final class BlockType {
    private final String name;
    private final Color color;
    private final BufferedImage texture;
    private final boolean solid;
    private final int light;

    public BlockType(String name, Color color, BufferedImage texture, boolean solid, int light) {
        this.name = name;
        this.color = color;
        this.texture = texture;
        this.solid = solid;
        this.light = light;
    }

    public void draw(Graphics2D g, int px, int py, int size) {
        g.drawImage(texture, px, py, size, size, null);
    }

    public int getTextureBytes() {
        return texture.getWidth() * texture.getHeight() * 4;
    }

    public String getName() {
        return name;
    }

    public Color getColor() {
        return color;
    }

    public boolean isSolid() {
        return solid;
    }

    public int getLight() {
        return light;
    }
}
