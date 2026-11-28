package designPatterns.structural.flyweight.infinite;

import java.util.function.Consumer;

// A 16-block wide vertical slice of the world
final class Chunk {
    static final int WIDTH = 16;

    private final int index;
    private final Block[][] blocks = new Block[World.HEIGHT][WIDTH];
    private boolean modified;

    Chunk(int index) {
        this.index = index;
    }

    Block get(int localX, int y) {
        return blocks[y][localX];
    }

    void set(int localX, int y, Block block) {
        blocks[y][localX] = block;
    }

    void forEach(Consumer<Block> action) {
        for (Block[] row : blocks) {
            for (Block block : row) {
                if (block != null) {
                    action.accept(block);
                }
            }
        }
    }

    int getIndex() {
        return index;
    }

    boolean isModified() {
        return modified;
    }

    void markModified() {
        modified = true;
    }
}
