package designPatterns.structural.flyweight.craft;

import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class World {
    private final int width;
    private final int height;
    private final Block[][] grid;
    private int blockCount;

    public World(int width, int height) {
        this.width = width;
        this.height = height;
        this.grid = new Block[height][width];
    }

    public void addBlock(int x, int y, int z, String typeName) {
        if (!isInside(x, y)) {
            return;
        }
        if (grid[y][x] == null) {
            blockCount++;
        }
        grid[y][x] = new Block(x, y, z, BlockFactory.getBlockType(typeName));
    }

    public void removeBlock(int x, int y) {
        if (isInside(x, y) && grid[y][x] != null) {
            grid[y][x] = null;
            blockCount--;
        }
    }

    public void generateTerrain(long seed) {
        clear();
        Random rnd = new Random(seed);
        double phase = rnd.nextDouble() * 100;
        int seaLevel = height / 2 + 3;

        for (int x = 0; x < width; x++) {
            double hills = Math.sin((x + phase) * 0.18) * 2.5 + Math.sin((x + phase) * 0.07) * 3;
            int surface = (int) (height / 2 + 2 + hills);
            int dirtDepth = 3 + rnd.nextInt(2);

            for (int y = surface; y < height; y++) {
                if (y == surface) {
                    addBlock(x, y, 0, surface > seaLevel ? "Dirt" : "Grass");
                } else if (y <= surface + dirtDepth) {
                    addBlock(x, y, 0, "Dirt");
                } else {
                    addBlock(x, y, 0, "Stone");
                }
            }

            // valleys below sea level turn into lakes
            for (int y = seaLevel; y < surface; y++) {
                addBlock(x, y, 0, "Water");
            }
        }
    }

    public void render(Graphics2D g, int tileSize) {
        for (Block[] row : grid) {
            for (Block block : row) {
                if (block != null) {
                    block.render(g, tileSize);
                }
            }
        }
    }

    public List<Block> getBlocksOf(String typeName) {
        List<Block> result = new ArrayList<>();
        for (Block[] row : grid) {
            for (Block block : row) {
                if (block != null && block.getType().getName().equals(typeName)) {
                    result.add(block);
                }
            }
        }
        return result;
    }

    public Block getBlock(int x, int y) {
        return isInside(x, y) ? grid[y][x] : null;
    }

    public boolean isInside(int x, int y) {
        return x >= 0 && y >= 0 && x < width && y < height;
    }

    public int getBlockCount() {
        return blockCount;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    private void clear() {
        for (Block[] row : grid) {
            java.util.Arrays.fill(row, null);
        }
        blockCount = 0;
    }
}
