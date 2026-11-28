package designPatterns.structural.flyweight.city;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

// Flyweight: one picture and one set of rules per kind of ground, shared by every tile of the endless city
public final class TileType {
    private final String name;
    private final BufferedImage image;
    private final Color mapColor;
    private final boolean solid;
    private final boolean walkway;
    private final boolean building;
    private final int light;

    public TileType(String name, BufferedImage image, Color mapColor, boolean solid, boolean walkway, boolean building, int light) {
        this.name = name;
        this.image = image;
        this.mapColor = mapColor;
        this.solid = solid;
        this.walkway = walkway;
        this.building = building;
        this.light = light;
    }

    public void draw(Graphics2D g, int px, int py, int size) {
        g.drawImage(image, px, py, size, size, null);
    }

    public int getImageBytes() {
        return image.getWidth() * image.getHeight() * 4;
    }

    public String getName() {
        return name;
    }

    public Color getMapColor() {
        return mapColor;
    }

    public boolean isSolid() {
        return solid;
    }

    public boolean isWalkway() {
        return walkway;
    }

    public boolean isBuilding() {
        return building;
    }

    public int getLight() {
        return light;
    }
}
