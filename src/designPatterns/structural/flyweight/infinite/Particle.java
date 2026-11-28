package designPatterns.structural.flyweight.infinite;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.Random;

// Debris from a broken block. It reuses the block's BlockType for its color - Flyweight again
final class Particle {
    private final BlockType type;
    private final float shade;
    private double x;
    private double y;
    private double vx;
    private double vy;
    private double life;

    Particle(double x, double y, BlockType type, Random random) {
        this.x = x;
        this.y = y;
        this.type = type;
        vx = (random.nextDouble() - 0.5) * 8;
        vy = -random.nextDouble() * 9 - 2;
        life = 0.5 + random.nextDouble() * 0.5;
        shade = 0.7f + random.nextFloat() * 0.5f;
    }

    boolean update(double dt) {
        vy += 30 * dt;
        x += vx * dt;
        y += vy * dt;
        life -= dt;
        return life > 0;
    }

    void draw(Graphics2D g, int tile, int offsetX, int offsetY) {
        Color c = type.getColor();
        g.setColor(new Color(tint(c.getRed()), tint(c.getGreen()), tint(c.getBlue())));
        int size = (int) Math.max(2, 7 * Math.min(1, life * 2));
        g.fillRect((int) (x * tile) - offsetX - size / 2, (int) (y * tile) - offsetY - size / 2, size, size);
    }

    private int tint(int channel) {
        return Math.min(255, (int) (channel * shade));
    }
}
