package designPatterns.structural.flyweight.infinite;

final class TerrainGenerator {
    static final int SEA_LEVEL = 50;
    private static final int SNOW_LINE = SEA_LEVEL - 18;

    private final Noise terrain;
    private final Noise underground;

    TerrainGenerator(long seed) {
        terrain = new Noise(seed);
        underground = new Noise(seed * 31 + 7);
    }

    int surfaceAt(int x) {
        double hills = terrain.fractal1(x * 0.02, 4);
        double mountains = Math.pow(terrain.noise1(x * 0.004 + 1000), 3);
        return (int) (SEA_LEVEL + 10 - hills * 24 - mountains * 30);
    }

    void generate(Chunk chunk) {
        int startX = chunk.getIndex() * Chunk.WIDTH;

        for (int localX = 0; localX < Chunk.WIDTH; localX++) {
            int x = startX + localX;
            int surface = surfaceAt(x);

            for (int y = Math.max(0, surface); y < World.HEIGHT; y++) {
                String type = pickBlock(x, y, surface);
                if (type != null) {
                    place(chunk, startX, x, y, type, true);
                }
            }
            for (int y = SEA_LEVEL; y < surface; y++) {
                place(chunk, startX, x, y, "Water", true);
            }
        }

        // trees near the edges can hang leaves over into this chunk
        for (int x = startX - 2; x < startX + Chunk.WIDTH + 2; x++) {
            if (hasTree(x)) {
                plantTree(chunk, startX, x);
            }
        }
    }

    private String pickBlock(int x, int y, int surface) {
        int depth = y - surface;
        boolean beach = surface >= SEA_LEVEL - 1;

        if (y >= World.HEIGHT - 1 || (y >= World.HEIGHT - 3 && terrain.hash(x, y) < 0.5)) {
            return "Bedrock";
        }
        if (depth > 3 && surface <= SEA_LEVEL && isCave(x, y)) {
            return null;
        }
        if (depth == 0) {
            return beach ? "Sand" : surface < SNOW_LINE ? "Snow" : "Grass";
        }
        if (depth <= 3) {
            return beach ? "Sand" : "Dirt";
        }
        if (underground.noise2(x * 0.3 + 500, y * 0.3) > 0.8) {
            return "Coal";
        }
        return "Stone";
    }

    private boolean isCave(int x, int y) {
        double n = underground.noise2(x * 0.07, y * 0.1) * 0.7 + underground.noise2(x * 0.15, y * 0.2) * 0.3;
        return n > 0.6;
    }

    private boolean hasTree(int x) {
        if (terrain.hash(x, 999) > 0.12 || terrain.hash(x - 1, 999) <= 0.12) {
            return false;
        }
        int surface = surfaceAt(x);
        return surface < SEA_LEVEL - 1 && surface >= SNOW_LINE;
    }

    private void plantTree(Chunk chunk, int startX, int x) {
        int ground = surfaceAt(x);
        int top = ground - 4 - (int) (terrain.hash(x, 777) * 3);

        for (int y = top - 2; y <= top + 1; y++) {
            int radius = y < top ? 1 : 2;
            for (int dx = -radius; dx <= radius; dx++) {
                boolean corner = Math.abs(dx) == 2 && y == top + 1;
                if (!corner || terrain.hash(x + dx, y) < 0.5) {
                    place(chunk, startX, x + dx, y, "Leaves", false);
                }
            }
        }
        for (int y = ground - 1; y >= top; y--) {
            place(chunk, startX, x, y, "Log", true);
        }
    }

    private void place(Chunk chunk, int startX, int x, int y, String type, boolean overwrite) {
        int localX = x - startX;
        if (localX < 0 || localX >= Chunk.WIDTH || y < 0 || y >= World.HEIGHT) {
            return;
        }
        if (overwrite || chunk.get(localX, y) == null) {
            chunk.set(localX, y, new Block(x, y, 0, BlockFactory.getBlockType(type)));
        }
    }
}
