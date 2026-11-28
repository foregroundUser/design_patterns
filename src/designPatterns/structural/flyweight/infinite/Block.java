package designPatterns.structural.flyweight.infinite;

import java.awt.Graphics2D;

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

    public void render(Graphics2D g, int tileSize, int offsetX, int offsetY) {
        type.draw(g, x * tileSize - offsetX, y * tileSize - offsetY, tileSize);
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getZ() {
        return z;
    }

    public BlockType getType() {
        return type;
    }
}
