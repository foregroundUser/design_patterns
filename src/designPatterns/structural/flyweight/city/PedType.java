package designPatterns.structural.flyweight.city;

import java.awt.image.BufferedImage;

public final class PedType {
    private final String name;
    private final BufferedImage sprite;
    private final double speed;

    public PedType(String name, BufferedImage sprite, double speed) {
        this.name = name;
        this.sprite = sprite;
        this.speed = speed;
    }

    public String getName() {
        return name;
    }

    public BufferedImage getSprite() {
        return sprite;
    }

    public double getSpeed() {
        return speed;
    }
}
