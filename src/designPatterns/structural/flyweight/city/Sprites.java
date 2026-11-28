package designPatterns.structural.flyweight.city;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Random;

// Pixel art drawn in code, the way many old phone games packed their graphics: tiny images, reused everywhere
final class Sprites {
    private static final int T = 16;

    private Sprites() {
    }

    static BufferedImage road(int line) {
        BufferedImage img = noise(new Color(64, 66, 72), 6, 20);
        Color paint = new Color(236, 200, 70);
        for (int i = 0; i < T; i++) {
            if (i % 8 < 5) {
                if (line == 1) {
                    img.setRGB(T - 1, i, paint.getRGB());
                } else if (line == 2) {
                    img.setRGB(i, T - 1, paint.getRGB());
                }
            }
        }
        return img;
    }

    static BufferedImage crosswalk(boolean vertical) {
        BufferedImage img = noise(new Color(64, 66, 72), 6, 21);
        Color white = new Color(225, 225, 220);
        for (int x = 0; x < T; x++) {
            for (int y = 0; y < T; y++) {
                int stripe = vertical ? x : y;
                if (stripe % 4 < 2 && (vertical ? y : x) > 1 && (vertical ? y : x) < T - 2) {
                    img.setRGB(x, y, white.getRGB());
                }
            }
        }
        return img;
    }

    static BufferedImage sidewalk(boolean lamp) {
        BufferedImage img = noise(new Color(172, 170, 164), 8, 22);
        Color seam = new Color(140, 138, 132);
        for (int i = 0; i < T; i++) {
            img.setRGB(i, 0, seam.getRGB());
            img.setRGB(0, i, seam.getRGB());
            img.setRGB(i, 8, seam.getRGB());
            img.setRGB(8, i, seam.getRGB());
        }
        if (lamp) {
            Graphics2D g = img.createGraphics();
            g.setColor(new Color(40, 40, 46));
            g.fillOval(4, 4, 8, 8);
            g.setColor(new Color(255, 230, 140));
            g.fillOval(6, 6, 4, 4);
            g.dispose();
        }
        return img;
    }

    static BufferedImage parking() {
        BufferedImage img = noise(new Color(78, 80, 86), 6, 23);
        for (int i = 0; i < T; i++) {
            img.setRGB(i, 0, new Color(220, 220, 215).getRGB());
        }
        return img;
    }

    static BufferedImage plaza() {
        BufferedImage img = new BufferedImage(T, T, BufferedImage.TYPE_INT_ARGB);
        Random rnd = new Random(24);
        for (int x = 0; x < T; x++) {
            for (int y = 0; y < T; y++) {
                boolean dark = ((x / 4) + (y / 4)) % 2 == 0;
                img.setRGB(x, y, vary(dark ? new Color(196, 180, 146) : new Color(214, 202, 170), rnd, 6).getRGB());
            }
        }
        return img;
    }

    static BufferedImage tree() {
        BufferedImage img = noise(new Color(84, 150, 62), 14, 5);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(0, 0, 0, 60));
        g.fillOval(2, 3, 13, 13);
        g.setColor(new Color(40, 104, 40));
        g.fillOval(1, 1, 13, 13);
        g.setColor(new Color(62, 136, 52));
        g.fillOval(3, 2, 8, 8);
        g.setColor(new Color(96, 170, 70));
        g.fillOval(4, 3, 4, 4);
        g.dispose();
        return img;
    }

    static BufferedImage water() {
        BufferedImage img = new BufferedImage(T, T, BufferedImage.TYPE_INT_ARGB);
        Random rnd = new Random(25);
        for (int x = 0; x < T; x++) {
            for (int y = 0; y < T; y++) {
                boolean wave = (y + (int) (Math.sin(x * 0.8) * 1.5)) % 6 == 0;
                img.setRGB(x, y, (wave ? new Color(120, 170, 240) : vary(new Color(48, 104, 196), rnd, 8)).getRGB());
            }
        }
        return img;
    }

    static BufferedImage roof(Color color, long seed) {
        BufferedImage img = noise(color, 10, seed);
        Random rnd = new Random(seed);
        Graphics2D g = img.createGraphics();
        if (rnd.nextBoolean()) {
            // an air conditioner or a vent on the roof
            int x = 2 + rnd.nextInt(8);
            int y = 2 + rnd.nextInt(8);
            g.setColor(new Color(0, 0, 0, 70));
            g.fillRect(x + 1, y + 1, 5, 4);
            g.setColor(new Color(170, 172, 176));
            g.fillRect(x, y, 5, 4);
        }
        g.dispose();
        return img;
    }

    // top-down car facing east, 32x18 pixels
    static BufferedImage car(Color body, String model) {
        BufferedImage img = new BufferedImage(32, 18, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        Color glass = new Color(40, 56, 72);
        Color roof = body.darker();

        g.setColor(new Color(0, 0, 0, 80));
        g.fillRoundRect(1, 2, 31, 16, 6, 6);
        g.setColor(model.equals("police") ? new Color(30, 30, 36) : body);
        g.fillRoundRect(0, 1, 31, 16, 6, 6);
        if (model.equals("police")) {
            g.setColor(body);
            g.fillRect(8, 1, 16, 16);
        }

        int roofStart = model.equals("van") ? 4 : model.equals("sport") ? 11 : 9;
        int roofEnd = model.equals("van") ? 25 : model.equals("sport") ? 19 : 21;
        g.setColor(glass);
        g.fillRect(roofEnd, 3, 4, 12);
        g.fillRect(roofStart - 3, 4, 3, 10);
        g.setColor(model.equals("police") ? body : roof);
        g.fillRect(roofStart, 3, roofEnd - roofStart, 12);

        if (model.equals("sport")) {
            g.setColor(new Color(255, 255, 255, 200));
            g.fillRect(0, 7, 31, 1);
            g.fillRect(0, 10, 31, 1);
        } else if (model.equals("taxi")) {
            g.setColor(new Color(30, 30, 30));
            g.fillRect(13, 6, 5, 6);
            g.setColor(new Color(255, 240, 170));
            g.fillRect(14, 7, 3, 4);
        }

        g.setColor(new Color(255, 248, 200));
        g.fillRect(29, 2, 2, 3);
        g.fillRect(29, 13, 2, 3);
        g.setColor(new Color(200, 30, 30));
        g.fillRect(0, 2, 2, 3);
        g.fillRect(0, 13, 2, 3);
        g.dispose();
        return img;
    }

    // top-down person facing east, 12x12 pixels
    static BufferedImage ped(Color shirt, Color hair) {
        BufferedImage img = new BufferedImage(12, 12, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(0, 0, 0, 70));
        g.fillOval(3, 2, 8, 10);
        g.setColor(shirt);
        g.fillRoundRect(2, 1, 7, 10, 4, 4);
        g.setColor(new Color(232, 188, 150));
        g.fillOval(4, 3, 6, 6);
        g.setColor(hair);
        g.fillOval(3, 3, 5, 6);
        g.dispose();
        return img;
    }

    static BufferedImage noise(Color base, int amount, long seed) {
        BufferedImage img = new BufferedImage(T, T, BufferedImage.TYPE_INT_ARGB);
        Random rnd = new Random(seed);
        for (int x = 0; x < T; x++) {
            for (int y = 0; y < T; y++) {
                img.setRGB(x, y, vary(base, rnd, amount).getRGB());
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
