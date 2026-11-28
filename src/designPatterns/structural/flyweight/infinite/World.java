package designPatterns.structural.flyweight.infinite;

import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;

public class World {
    public static final int HEIGHT = 96;

    private final Map<Integer, Chunk> chunks = new HashMap<>();
    // IdentityHashMap compares keys with ==, so it counts blocks per shared BlockType object
    private final Map<BlockType, Integer> typeCounts = new IdentityHashMap<>();
    private final TerrainGenerator generator;
    private int blockCount;

    public World(long seed) {
        generator = new TerrainGenerator(seed);
    }

    public void addBlock(int x, int y, int z, String typeName) {
        if (y < 0 || y >= HEIGHT) {
            return;
        }
        Chunk chunk = chunkAt(x);
        int localX = Math.floorMod(x, Chunk.WIDTH);
        Block block = new Block(x, y, z, BlockFactory.getBlockType(typeName));

        forget(chunk.get(localX, y));
        chunk.set(localX, y, block);
        remember(block);
        chunk.markModified();
    }

    public Block removeBlock(int x, int y) {
        Block block = getBlock(x, y);
        if (block != null) {
            Chunk chunk = chunkAt(x);
            chunk.set(Math.floorMod(x, Chunk.WIDTH), y, null);
            chunk.markModified();
            forget(block);
        }
        return block;
    }

    public Block getBlock(int x, int y) {
        if (y < 0 || y >= HEIGHT) {
            return null;
        }
        return chunkAt(x).get(Math.floorMod(x, Chunk.WIDTH), y);
    }

    public BlockType getType(int x, int y) {
        Block block = getBlock(x, y);
        return block == null ? null : block.getType();
    }

    public boolean isSolid(int x, int y) {
        if (y >= HEIGHT) {
            return true;
        }
        BlockType type = getType(x, y);
        return type != null && type.isSolid();
    }

    public int surfaceAt(int x) {
        return generator.surfaceAt(x);
    }

    // Untouched chunks far from the player can be dropped: the generator rebuilds them identically
    public void unloadFarChunks(int playerX, int keepRadius) {
        int center = Math.floorDiv(playerX, Chunk.WIDTH);
        chunks.values().removeIf(chunk -> {
            boolean far = Math.abs(chunk.getIndex() - center) > keepRadius && !chunk.isModified();
            if (far) {
                chunk.forEach(this::forget);
            }
            return far;
        });
    }

    public int getBlockCount() {
        return blockCount;
    }

    public int getChunkCount() {
        return chunks.size();
    }

    public Map<BlockType, Integer> getTypeCounts() {
        return Collections.unmodifiableMap(typeCounts);
    }

    private Chunk chunkAt(int x) {
        int index = Math.floorDiv(x, Chunk.WIDTH);
        Chunk chunk = chunks.get(index);
        if (chunk == null) {
            chunk = new Chunk(index);
            generator.generate(chunk);
            chunk.forEach(this::remember);
            chunks.put(index, chunk);
        }
        return chunk;
    }

    private void remember(Block block) {
        blockCount++;
        typeCounts.merge(block.getType(), 1, Integer::sum);
    }

    private void forget(Block block) {
        if (block == null) {
            return;
        }
        blockCount--;
        typeCounts.computeIfPresent(block.getType(), (type, count) -> count == 1 ? null : count - 1);
    }
}
