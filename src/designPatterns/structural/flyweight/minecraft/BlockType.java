package designPatterns.structural.flyweight.minecraft;

public class BlockType {
    private final String name;
    private final String texture;
    private final String color;

    public BlockType(String name, String texture, String color) {
        this.name = name;
        this.texture = texture;
        this.color = color;
    }

    public void render(int x, int y, int z) {
        System.out.println(name + " [" + x + ", " + y + ", " + z + "] texture: " + texture + ", color: " + color);
    }

    public String getName() {
        return name;
    }
}
