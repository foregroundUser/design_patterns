package designPatterns.structural.flyweight.minecraft;

public class Block {
    private final int x;
    private final int y;
    private final int z;
    private final BlockType type;

    public Block(int x, int y, int z, BlockType type) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.type = type;
    }

    public void render() {
        type.render(x, y, z);
    }

    public BlockType getType() {
        return type;
    }
}
