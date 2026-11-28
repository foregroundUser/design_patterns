package designPatterns.structural.flyweight.island3d;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;

public class World {
    public static final int SIZE = 160;
    public static final int HEIGHT = 64;
    public static final int WATER_LEVEL = 14;
    public static final float WATER_SURFACE = WATER_LEVEL + 0.6f;

    public record Hit(int x, int y, int z, int prevX, int prevY, int prevZ) {
    }

    // The extrinsic state (x, y, z) is the index itself - each cell only holds a reference to a shared BlockType
    private final BlockType[] cells = new BlockType[SIZE * HEIGHT * SIZE];
    private final int[] ground = new int[SIZE * SIZE];
    private final boolean[] trees = new boolean[SIZE * SIZE];
    private final Map<BlockType, Integer> counts = new IdentityHashMap<>();
    private final Noise noise;
    private int blockCount;

    public World(long seed) {
        noise = new Noise(seed);
    }

    public void generate() {
        BlockType grass = BlockFactory.getBlockType("Grass");
        BlockType dirt = BlockFactory.getBlockType("Dirt");
        BlockType stone = BlockFactory.getBlockType("Stone");
        BlockType sand = BlockFactory.getBlockType("Sand");
        BlockType snow = BlockFactory.getBlockType("Snow");
        BlockType coal = BlockFactory.getBlockType("Coal");
        BlockType gold = BlockFactory.getBlockType("Gold");
        BlockType bedrock = BlockFactory.getBlockType("Bedrock");

        for (int x = 0; x < SIZE; x++) {
            for (int z = 0; z < SIZE; z++) {
                int h = terrainHeight(x, z);
                ground[x + z * SIZE] = h;
                boolean beach = h <= WATER_LEVEL + 1;
                BlockType top = beach ? sand : h >= 40 ? snow : h >= 32 ? stone : grass;
                BlockType filler = beach ? sand : top == stone ? stone : dirt;

                for (int y = 0; y <= h; y++) {
                    BlockType type;
                    if (y == 0) {
                        type = bedrock;
                    } else if (y == h) {
                        type = top;
                    } else if (y > h - 4) {
                        type = filler;
                    } else {
                        double roll = noise.hash(x, y, z);
                        type = roll < 0.004 ? gold : roll < 0.016 ? coal : stone;
                    }
                    set(x, y, z, type);
                }
            }
        }
        plantTrees();
    }

    private int terrainHeight(int x, int z) {
        double dx = x / (double) SIZE - 0.5;
        double dz = z / (double) SIZE - 0.5;
        double edge = Math.sqrt(dx * dx + dz * dz) * 2; // 0 in the middle, 1 at the border
        double falloff = 1 - smoothstep(0.5, 0.97, edge);
        double hills = noise.fractal2(x * 0.025, z * 0.025, 5);
        double peaks = Math.pow(noise.noise2(x * 0.012 + 50, z * 0.012 + 50), 2.2);
        return (int) (8 + (hills * 20 + peaks * 38) * falloff);
    }

    private void plantTrees() {
        BlockType grass = BlockFactory.getBlockType("Grass");
        BlockType log = BlockFactory.getBlockType("Log");
        BlockType leaves = BlockFactory.getBlockType("Leaves");

        for (int x = 3; x < SIZE - 3; x++) {
            for (int z = 3; z < SIZE - 3; z++) {
                int h = groundAt(x, z);
                if (get(x, h, z) != grass || noise.hash(x, 7, z) > 0.03 || treeNearby(x, z, 3)) {
                    continue;
                }
                trees[x + z * SIZE] = true;
                int trunk = 4 + (int) (noise.hash(x, 8, z) * 3);
                int top = h + trunk;

                for (int y = top - 1; y <= top + 2; y++) {
                    int radius = y >= top + 1 ? 1 : 2;
                    for (int dx = -radius; dx <= radius; dx++) {
                        for (int dz = -radius; dz <= radius; dz++) {
                            boolean corner = Math.abs(dx) == radius && Math.abs(dz) == radius;
                            if ((!corner || noise.hash(x + dx, y, z + dz) < 0.4) && get(x + dx, y, z + dz) == null) {
                                set(x + dx, y, z + dz, leaves);
                            }
                        }
                    }
                }
                for (int y = h + 1; y <= top; y++) {
                    set(x, y, z, log);
                }
            }
        }
    }

    private boolean treeNearby(int x, int z, int radius) {
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (inside(x + dx, 0, z + dz) && trees[x + dx + (z + dz) * SIZE]) {
                    return true;
                }
            }
        }
        return false;
    }

    public BlockType get(int x, int y, int z) {
        return inside(x, y, z) ? cells[index(x, y, z)] : null;
    }

    public void set(int x, int y, int z, BlockType type) {
        if (!inside(x, y, z)) {
            return;
        }
        int i = index(x, y, z);
        BlockType old = cells[i];
        if (old != null) {
            blockCount--;
            counts.computeIfPresent(old, (t, n) -> n == 1 ? null : n - 1);
        }
        cells[i] = type;
        if (type != null) {
            blockCount++;
            counts.merge(type, 1, Integer::sum);
        }
    }

    // invisible walls around the map and solid ground under it
    public boolean isSolid(int x, int y, int z) {
        if (x < 0 || z < 0 || x >= SIZE || z >= SIZE || y < 0) {
            return true;
        }
        BlockType type = get(x, y, z);
        return type != null && type.isSolid();
    }

    public boolean isOpaque(int x, int y, int z) {
        if (y < 0) {
            return true;
        }
        BlockType type = get(x, y, z);
        return type != null && type.isOpaque();
    }

    // Amanatides-Woo voxel traversal: walks the grid cell by cell along the view ray
    public Hit raycast(float ox, float oy, float oz, float dx, float dy, float dz, float maxDistance) {
        int x = (int) Math.floor(ox);
        int y = (int) Math.floor(oy);
        int z = (int) Math.floor(oz);
        int stepX = dx > 0 ? 1 : -1;
        int stepY = dy > 0 ? 1 : -1;
        int stepZ = dz > 0 ? 1 : -1;
        float deltaX = dx == 0 ? Float.MAX_VALUE : Math.abs(1 / dx);
        float deltaY = dy == 0 ? Float.MAX_VALUE : Math.abs(1 / dy);
        float deltaZ = dz == 0 ? Float.MAX_VALUE : Math.abs(1 / dz);
        float maxX = dx == 0 ? Float.MAX_VALUE : (dx > 0 ? x + 1 - ox : ox - x) * deltaX;
        float maxY = dy == 0 ? Float.MAX_VALUE : (dy > 0 ? y + 1 - oy : oy - y) * deltaY;
        float maxZ = dz == 0 ? Float.MAX_VALUE : (dz > 0 ? z + 1 - oz : oz - z) * deltaZ;
        int px = x;
        int py = y;
        int pz = z;
        float travelled = 0;

        while (travelled <= maxDistance) {
            if (get(x, y, z) != null) {
                return new Hit(x, y, z, px, py, pz);
            }
            px = x;
            py = y;
            pz = z;
            if (maxX < maxY && maxX < maxZ) {
                x += stepX;
                travelled = maxX;
                maxX += deltaX;
            } else if (maxY < maxZ) {
                y += stepY;
                travelled = maxY;
                maxY += deltaY;
            } else {
                z += stepZ;
                travelled = maxZ;
                maxZ += deltaZ;
            }
        }
        return null;
    }

    public int groundAt(int x, int z) {
        return ground[x + z * SIZE];
    }

    public boolean hasTree(int x, int z) {
        return trees[x + z * SIZE];
    }

    public int getBlockCount() {
        return blockCount;
    }

    public int getCellCount() {
        return cells.length;
    }

    public Map<BlockType, Integer> getCounts() {
        return Collections.unmodifiableMap(counts);
    }

    public double random(int x, int y, int z) {
        return noise.hash(x, y, z);
    }

    private static boolean inside(int x, int y, int z) {
        return x >= 0 && y >= 0 && z >= 0 && x < SIZE && y < HEIGHT && z < SIZE;
    }

    private static int index(int x, int y, int z) {
        return (y * SIZE + z) * SIZE + x;
    }

    private static double smoothstep(double from, double to, double value) {
        double t = Math.max(0, Math.min(1, (value - from) / (to - from)));
        return t * t * (3 - 2 * t);
    }
}
