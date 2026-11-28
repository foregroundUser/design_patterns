package designPatterns.structural.flyweight.city;

import java.awt.image.BufferedImage;

// Flyweight: sprite and driving characteristics of a car model
public final class CarType {
    private final String name;
    private final BufferedImage sprite;
    private final double maxSpeed;
    private final double acceleration;
    private final double turnRate;
    private final double grip;
    private final double cruise;

    public CarType(String name, BufferedImage sprite, double maxSpeed, double acceleration, double turnRate, double grip, double cruise) {
        this.name = name;
        this.sprite = sprite;
        this.maxSpeed = maxSpeed;
        this.acceleration = acceleration;
        this.turnRate = turnRate;
        this.grip = grip;
        this.cruise = cruise;
    }

    public String getName() {
        return name;
    }

    public BufferedImage getSprite() {
        return sprite;
    }

    public double getMaxSpeed() {
        return maxSpeed;
    }

    public double getAcceleration() {
        return acceleration;
    }

    public double getTurnRate() {
        return turnRate;
    }

    public double getGrip() {
        return grip;
    }

    public double getCruise() {
        return cruise;
    }
}
