package designPatterns.structural.flyweight.island3d;

import com.jme3.texture.Image;
import com.jme3.texture.Texture;
import com.jme3.texture.Texture2D;
import com.jme3.texture.plugins.AWTLoader;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.Random;

// All block textures live in one 64x64 image, so the whole terrain uses a single material
final class TextureAtlas {
    static final int GRASS_TOP = 0;
    static final int GRASS_SIDE = 1;
    static final int DIRT = 2;
    static final int STONE = 3;
    static final int SAND = 4;
    static final int SNOW_TOP = 5;
    static final int SNOW_SIDE = 6;
    static final int LOG_SIDE = 7;
    static final int LOG_TOP = 8;
    static final int LEAVES = 9;
    static final int PLANKS = 10;
    static final int COAL = 11;
    static final int BEDROCK = 12;
    static final int GOLD = 13;

    static final int TILES_PER_ROW = 4;
    private static final int TILE = 16;

    private final BufferedImage image = new BufferedImage(TILE * TILES_PER_ROW, TILE * TILES_PER_ROW, BufferedImage.TYPE_INT_ARGB);

    TextureAtlas() {
        Color grass = new Color(98, 164, 56);
        Color dirt = new Color(134, 96, 67);
        Color stone = new Color(128, 128, 128);
        Color snow = new Color(240, 246, 255);

        speckled(GRASS_TOP, grass, new Color(78, 138, 44), 1);
        speckled(GRASS_SIDE, dirt, new Color(103, 74, 51), 2);
        topStrip(GRASS_SIDE, grass, 3);
        speckled(DIRT, dirt, new Color(103, 74, 51), 4);
        speckled(STONE, stone, new Color(108, 108, 108), 5);
        cracks(STONE, 6);
        speckled(SAND, new Color(222, 210, 148), new Color(198, 184, 120), 7);
        speckled(SNOW_TOP, snow, new Color(214, 226, 245), 8);
        speckled(SNOW_SIDE, dirt, new Color(103, 74, 51), 9);
        topStrip(SNOW_SIDE, snow, 10);
        bark(LOG_SIDE, 11);
        rings(LOG_TOP, 12);
        leaves(LEAVES, 13);
        planks(PLANKS, 14);
        speckled(COAL, stone, new Color(108, 108, 108), 15);
        ore(COAL, new Color(30, 30, 32), 16);
        speckled(BEDROCK, new Color(60, 60, 64), new Color(25, 25, 28), 17);
        speckled(GOLD, stone, new Color(108, 108, 108), 18);
        ore(GOLD, new Color(250, 208, 60), 19);
    }

    Texture2D createTexture() {
        Image img = new AWTLoader().load(image, true);
        Texture2D texture = new Texture2D(img);
        texture.setMagFilter(Texture.MagFilter.Nearest);
        texture.setMinFilter(Texture.MinFilter.NearestNoMipMaps);
        texture.setWrap(Texture.WrapMode.EdgeClamp);
        return texture;
    }

    // UV rectangle of a tile: {u0, v0, u1, v1}, v grows upwards
    static float[] uv(int tile) {
        float size = 1f / TILES_PER_ROW;
        float inset = size * 0.002f;
        int col = tile % TILES_PER_ROW;
        int row = tile / TILES_PER_ROW;
        float u0 = col * size;
        float v1 = 1f - row * size;
        return new float[]{u0 + inset, v1 - size + inset, u0 + size - inset, v1 - inset};
    }

    private void speckled(int tile, Color base, Color speck, long seed) {
        Random rnd = new Random(seed);
        forEachPixel(tile, (x, y) -> rnd.nextInt(7) == 0 ? speck : vary(base, rnd, 12));
    }

    private void topStrip(int tile, Color color, long seed) {
        Random rnd = new Random(seed);
        for (int x = 0; x < TILE; x++) {
            int depth = 3 + rnd.nextInt(3);
            for (int y = 0; y < depth; y++) {
                set(tile, x, y, vary(color, rnd, 14));
            }
        }
    }

    private void cracks(int tile, long seed) {
        Random rnd = new Random(seed);
        Color crack = new Color(92, 92, 92);
        for (int i = 0; i < 5; i++) {
            int x = rnd.nextInt(TILE);
            int y = rnd.nextInt(TILE);
            for (int step = 0; step < 4; step++) {
                set(tile, x, y, crack);
                x = Math.min(TILE - 1, x + rnd.nextInt(2));
                y = Math.min(TILE - 1, y + rnd.nextInt(2));
            }
        }
    }

    private void bark(int tile, long seed) {
        Random rnd = new Random(seed);
        Color bark = new Color(104, 78, 46);
        Color groove = new Color(74, 54, 30);
        forEachPixel(tile, (x, y) -> vary(x % 4 == 0 || (x + y / 5) % 7 == 3 ? groove : bark, rnd, 8));
    }

    private void rings(int tile, long seed) {
        Random rnd = new Random(seed);
        Color light = new Color(176, 138, 86);
        Color dark = new Color(130, 98, 58);
        forEachPixel(tile, (x, y) -> {
            int ring = (int) Math.hypot(x - 7.5, y - 7.5);
            boolean edge = x == 0 || y == 0 || x == TILE - 1 || y == TILE - 1;
            return vary(edge ? new Color(104, 78, 46) : ring % 3 == 0 ? dark : light, rnd, 8);
        });
    }

    private void leaves(int tile, long seed) {
        Random rnd = new Random(seed);
        Color green = new Color(58, 132, 44);
        Color shadow = new Color(36, 94, 30);
        forEachPixel(tile, (x, y) -> {
            int roll = rnd.nextInt(10);
            return roll == 0 ? new Color(0, 0, 0, 0) : vary(roll < 3 ? shadow : green, rnd, 20);
        });
    }

    private void planks(int tile, long seed) {
        Random rnd = new Random(seed);
        Color board = new Color(176, 132, 82);
        Color seam = new Color(118, 84, 48);
        forEachPixel(tile, (x, y) -> vary(y % 4 == 3 || (x + (y / 4) * 6) % TILE == 0 ? seam : board, rnd, 10));
    }

    private void ore(int tile, Color color, long seed) {
        Random rnd = new Random(seed);
        for (int i = 0; i < 6; i++) {
            int x = 1 + rnd.nextInt(TILE - 4);
            int y = 1 + rnd.nextInt(TILE - 4);
            for (int dx = 0; dx < 3; dx++) {
                for (int dy = 0; dy < 2; dy++) {
                    if (rnd.nextInt(4) > 0) {
                        set(tile, x + dx, y + dy, vary(color, rnd, 14));
                    }
                }
            }
        }
    }

    private interface Painter {
        Color paint(int x, int y);
    }

    private void forEachPixel(int tile, Painter painter) {
        for (int y = 0; y < TILE; y++) {
            for (int x = 0; x < TILE; x++) {
                set(tile, x, y, painter.paint(x, y));
            }
        }
    }

    private void set(int tile, int x, int y, Color color) {
        int ox = (tile % TILES_PER_ROW) * TILE;
        int oy = (tile / TILES_PER_ROW) * TILE;
        image.setRGB(ox + x, oy + y, color.getRGB());
    }

    private static Color vary(Color c, Random rnd, int amount) {
        int d = rnd.nextInt(amount * 2 + 1) - amount;
        return new Color(clamp(c.getRed() + d), clamp(c.getGreen() + d), clamp(c.getBlue() + d), c.getAlpha());
    }

    private static int clamp(int value) {
        return Math.max(0, Math.min(255, value));
    }
}
