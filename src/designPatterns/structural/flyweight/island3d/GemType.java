package designPatterns.structural.flyweight.island3d;

import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.scene.Mesh;

// Flyweight for collectibles: hundreds of gems on the map, but only one mesh and one material per kind
public final class GemType {
    private final String name;
    private final int points;
    private final ColorRGBA color;
    private final Mesh mesh;
    private final Material material;

    public GemType(String name, int points, ColorRGBA color, Mesh mesh, Material material) {
        this.name = name;
        this.points = points;
        this.color = color;
        this.mesh = mesh;
        this.material = material;
    }

    public String getName() {
        return name;
    }

    public int getPoints() {
        return points;
    }

    public ColorRGBA getColor() {
        return color;
    }

    public Mesh getMesh() {
        return mesh;
    }

    public Material getMaterial() {
        return material;
    }
}
