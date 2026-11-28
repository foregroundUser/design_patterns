package designPatterns.structural.flyweight.island3d;

final class Noise {
    private final long seed;

    Noise(long seed) {
        this.seed = seed;
    }

    double hash(int x, int y, int z) {
        long h = seed + x * 0x9E3779B97F4A7C15L + y * 0xC2B2AE3D27D4EB4FL + z * 0x165667B19E3779F9L;
        h = (h ^ (h >>> 30)) * 0xBF58476D1CE4E5B9L;
        h = (h ^ (h >>> 27)) * 0x94D049BB133111EBL;
        h ^= h >>> 31;
        return (h >>> 11) * 0x1.0p-53;
    }

    double noise2(double x, double y) {
        int ix = (int) Math.floor(x);
        int iy = (int) Math.floor(y);
        double tx = smooth(x - ix);
        double top = lerp(hash(ix, iy, 0), hash(ix + 1, iy, 0), tx);
        double bottom = lerp(hash(ix, iy + 1, 0), hash(ix + 1, iy + 1, 0), tx);
        return lerp(top, bottom, smooth(y - iy));
    }

    double fractal2(double x, double y, int octaves) {
        double sum = 0;
        double amplitude = 1;
        double frequency = 1;
        double total = 0;
        for (int i = 0; i < octaves; i++) {
            sum += noise2(x * frequency + i * 17.3, y * frequency - i * 9.1) * amplitude;
            total += amplitude;
            amplitude *= 0.5;
            frequency *= 2;
        }
        return sum / total;
    }

    private static double smooth(double t) {
        return t * t * (3 - 2 * t);
    }

    private static double lerp(double a, double b, double t) {
        return a + (b - a) * t;
    }
}
