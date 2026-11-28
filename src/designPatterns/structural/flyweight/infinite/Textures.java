package designPatterns.structural.flyweight.infinite;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.Random;

// 16x16 pixel-art textures drawn in code, so the game ships without image files
final class Textures {
    private static final int SIZE = 16;

    private Textures() {
    }

    static BufferedImage grass() {
        return topped(dirtBase(new Random(1)), new Color(95, 159, 53), new Random(11), 18);
    }

    static BufferedImage snow() {
        return topped(dirtBase(new Random(5)), new Color(238, 244, 255), new Random(12), 6);
    }

    static BufferedImage dirt() {
        return dirtBase(new Random(2));
    }

    static BufferedImage stone() {
        return stoneBase(new Random(3));
    }

    static BufferedImage sand() {
        return speckled(new Color(219, 207, 142), new Color(194, 179, 116), new Random(7));
    }

    static BufferedImage coal() {
        BufferedImage img = stoneBase(new Random(6));
        Random rnd = new Random(16);
        Color ore = new Color(34, 34, 36);

        for (int i = 0; i < 6; i++) {
            int x = 1 + rnd.nextInt(SIZE - 4);
            int y = 1 + rnd.nextInt(SIZE - 4);
            for (int dx = 0; dx < 3; dx++) {
                for (int dy = 0; dy < 2; dy++) {
                    if (rnd.nextInt(4) > 0) {
                        img.setRGB(x + dx, y + dy, vary(ore, rnd, 8).getRGB());
                    }
                }
            }
        }
        return img;
    }

    static BufferedImage bedrock() {
        BufferedImage img = image();
        Random rnd = new Random(8);
        Color[] shades = {new Color(28, 28, 30), new Color(70, 70, 74), new Color(110, 110, 115)};

        for (int x = 0; x < SIZE; x++) {
            for (int y = 0; y < SIZE; y++) {
                img.setRGB(x, y, vary(shades[rnd.nextInt(shades.length)], rnd, 6).getRGB());
            }
        }
        return img;
    }

    static BufferedImage planks() {
        BufferedImage img = image();
        Random rnd = new Random(14);
        Color board = new Color(176, 132, 82);
        Color seam = new Color(120, 86, 50);

        for (int x = 0; x < SIZE; x++) {
            for (int y = 0; y < SIZE; y++) {
                int row = y / 4;
                boolean edge = y % 4 == 3 || (x + row * 6) % SIZE == 0;
                img.setRGB(x, y, vary(edge ? seam : board, rnd, 10).getRGB());
            }
        }
        return img;
    }

    static BufferedImage log() {
        BufferedImage img = image();
        Random rnd = new Random(9);
        Color bark = new Color(104, 78, 46);
        Color groove = new Color(76, 55, 31);

        for (int x = 0; x < SIZE; x++) {
            for (int y = 0; y < SIZE; y++) {
                boolean dark = x % 5 == 0 || (x + y / 6) % 7 == 3;
                img.setRGB(x, y, vary(dark ? groove : bark, rnd, 8).getRGB());
            }
        }
        return img;
    }

    static BufferedImage leaves() {
        BufferedImage img = image();
        Random rnd = new Random(10);
        Color green = new Color(58, 128, 42);
        Color shadow = new Color(38, 92, 30);

        for (int x = 0; x < SIZE; x++) {
            for (int y = 0; y < SIZE; y++) {
                int roll = rnd.nextInt(10);
                if (roll == 0) {
                    continue; // leave a hole so the sky peeks through
                }
                img.setRGB(x, y, vary(roll < 3 ? shadow : green, rnd, 20).getRGB());
            }
        }
        return img;
    }

    static BufferedImage water() {
        BufferedImage img = image();
        Random rnd = new Random(4);
        Color blue = new Color(52, 99, 214, 170);
        Color wave = new Color(120, 160, 240, 200);

        for (int x = 0; x < SIZE; x++) {
            for (int y = 0; y < SIZE; y++) {
                boolean onWave = y % 5 == (int) (Math.sin(x * 0.8) * 1.5 + 2);
                img.setRGB(x, y, (onWave ? wave : vary(blue, rnd, 10)).getRGB());
            }
        }
        return img;
    }

    static BufferedImage lamp() {
        BufferedImage img = image();
        Random rnd = new Random(13);
        Color frame = new Color(150, 104, 50);
        Color glow = new Color(255, 214, 110);
        Color hot = new Color(255, 246, 205);

        for (int x = 0; x < SIZE; x++) {
            for (int y = 0; y < SIZE; y++) {
                boolean edge = x == 0 || y == 0 || x == SIZE - 1 || y == SIZE - 1;
                boolean core = Math.abs(x - 7.5) + Math.abs(y - 7.5) < 5;
                Color c = edge ? frame : core ? vary(hot, rnd, 8) : vary(glow, rnd, 20);
                img.setRGB(x, y, c.getRGB());
            }
        }
        return img;
    }

    private static BufferedImage topped(BufferedImage img, Color top, Random rnd, int amount) {
        for (int x = 0; x < SIZE; x++) {
            int depth = 3 + rnd.nextInt(3);
            for (int y = 0; y < depth; y++) {
                img.setRGB(x, y, vary(top, rnd, amount).getRGB());
            }
        }
        return img;
    }

    private static BufferedImage dirtBase(Random rnd) {
        return speckled(new Color(134, 96, 67), new Color(103, 74, 51), rnd);
    }

    private static BufferedImage stoneBase(Random rnd) {
        BufferedImage img = speckled(new Color(125, 125, 125), new Color(108, 108, 108), rnd);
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

    private static BufferedImage speckled(Color base, Color speck, Random rnd) {
        BufferedImage img = image();
        for (int x = 0; x < SIZE; x++) {
            for (int y = 0; y < SIZE; y++) {
                Color c = rnd.nextInt(7) == 0 ? speck : vary(base, rnd, 12);
                img.setRGB(x, y, c.getRGB());
            }
        }
        return img;
    }

    private static BufferedImage image() {
        return new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_ARGB);
    }

    private static Color vary(Color c, Random rnd, int amount) {
        int d = rnd.nextInt(amount * 2 + 1) - amount;
        return new Color(clamp(c.getRed() + d), clamp(c.getGreen() + d), clamp(c.getBlue() + d), c.getAlpha());
    }

    private static int clamp(int value) {
        return Math.max(0, Math.min(255, value));
    }
}
