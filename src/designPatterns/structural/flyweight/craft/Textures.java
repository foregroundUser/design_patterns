package designPatterns.structural.flyweight.craft;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.Random;

// Draws 16x16 pixel-art textures in code, so the game needs no image files
final class Textures {
    private static final int SIZE = 16;

    private Textures() {
    }

    static BufferedImage dirt() {
        return dirtBase(new Random(2));
    }

    static BufferedImage grass() {
        BufferedImage img = dirtBase(new Random(1));
        Random rnd = new Random(11);
        Color green = new Color(95, 159, 53);

        for (int x = 0; x < SIZE; x++) {
            int depth = 3 + rnd.nextInt(3);
            for (int y = 0; y < depth; y++) {
                img.setRGB(x, y, vary(green, rnd, 18).getRGB());
            }
        }
        return img;
    }

    static BufferedImage stone() {
        BufferedImage img = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_ARGB);
        Random rnd = new Random(3);
        Color gray = new Color(125, 125, 125);

        for (int x = 0; x < SIZE; x++) {
            for (int y = 0; y < SIZE; y++) {
                img.setRGB(x, y, vary(gray, rnd, 14).getRGB());
            }
        }

        int crack = new Color(88, 88, 88).getRGB();
        for (int i = 0; i < 5; i++) {
            int x = rnd.nextInt(SIZE);
            int y = rnd.nextInt(SIZE);
            for (int step = 0; step < 4; step++) {
                img.setRGB(x, y, crack);
                x = Math.min(SIZE - 1, x + rnd.nextInt(2));
                y = Math.min(SIZE - 1, y + rnd.nextInt(2));
            }
        }
        return img;
    }

    static BufferedImage water() {
        BufferedImage img = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_ARGB);
        Random rnd = new Random(4);
        Color blue = new Color(52, 99, 214, 190);
        Color wave = new Color(120, 160, 240, 210);

        for (int x = 0; x < SIZE; x++) {
            for (int y = 0; y < SIZE; y++) {
                boolean onWave = y % 5 == (int) (Math.sin(x * 0.8) * 1.5 + 2);
                img.setRGB(x, y, (onWave ? wave : vary(blue, rnd, 10)).getRGB());
            }
        }
        return img;
    }

    private static BufferedImage dirtBase(Random rnd) {
        BufferedImage img = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_ARGB);
        Color brown = new Color(134, 96, 67);
        Color pebble = new Color(103, 74, 51);

        for (int x = 0; x < SIZE; x++) {
            for (int y = 0; y < SIZE; y++) {
                Color c = rnd.nextInt(8) == 0 ? pebble : vary(brown, rnd, 12);
                img.setRGB(x, y, c.getRGB());
            }
        }
        return img;
    }

    private static Color vary(Color c, Random rnd, int amount) {
        int d = rnd.nextInt(amount * 2 + 1) - amount;
        return new Color(clamp(c.getRed() + d), clamp(c.getGreen() + d), clamp(c.getBlue() + d), c.getAlpha());
    }

    private static int clamp(int value) {
        return Math.max(0, Math.min(255, value));
    }
}
