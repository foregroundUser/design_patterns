package designPatterns.structural.flyweight.city;

import java.util.Random;

final class Ped {
    static final double RADIUS = 0.22;

    final PedType type;
    double x;
    double y;
    double walk;
    double panic;
    boolean knocked;
    private int dir;

    Ped(PedType type, double x, double y, int dir) {
        this.type = type;
        this.x = x;
        this.y = y;
        this.dir = dir;
    }

    void update(CityMap map, double dt, Random random) {
        panic = Math.max(0, panic - dt);
        double speed = type.getSpeed() * (panic > 0 ? 2.6 : 1);
        double nx = x + Car.DX[dir] * speed * dt;
        double ny = y + Car.DY[dir] * speed * dt;
        double lookX = nx + Car.DX[dir] * 0.4;
        double lookY = ny + Car.DY[dir] * 0.4;

        if (!map.at(lookX, lookY).isWalkway() || random.nextDouble() < dt * 0.12) {
            dir = random.nextInt(4); // try another way next frame
            return;
        }
        x = nx;
        y = ny;
        walk += dt * speed;
    }

    void scare(int awayDir) {
        panic = 3;
        dir = awayDir;
    }

    double angle() {
        return Math.atan2(Car.DY[dir], Car.DX[dir]);
    }
}
