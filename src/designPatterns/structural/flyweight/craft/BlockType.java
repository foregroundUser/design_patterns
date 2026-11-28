package designPatterns.structural.flyweight.craft;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

// Flyweight: one instance per block kind, shared by every block of that kind
public final class BlockType {
    private final String name;
    private final Color color;
    private final BufferedImage texture;

    public BlockType(String name, Color color, BufferedImage texture) {
        this.name = name;
        this.color = color;
        this.texture = texture;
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
}
