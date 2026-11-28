package designPatterns.structural.flyweight.city;

import java.util.Random;

// Context: position, velocity and driver state of one car; model data comes from the shared CarType
final class Car {
    static final int NORTH = 0;
    static final int EAST = 1;
    static final int SOUTH = 2;
    static final int WEST = 3;
    static final int[] DX = {0, 1, 0, -1};
    static final int[] DY = {-1, 0, 1, 0};
    static final double RADIUS = 0.42;

    final CarType type;
    double x;
    double y;
    double angle;
    double vx;
    double vy;
    boolean traffic;
    boolean hasDriver = true;
    boolean police;
    double health = 100;
    double stuck;
    double reverseTime;

    private int dir;
    private double cruise;
    private double turnAt = Double.NaN;
    private int nextDir;
    private long lastJunction = Long.MIN_VALUE;

    Car(CarType type, double x, double y, double angle) {
        this.type = type;
        this.x = x;
        this.y = y;
        this.angle = angle;
    }

    static Car traffic(CarType type, double x, double y, int dir) {
        Car car = new Car(type, x, y, Math.atan2(DY[dir], DX[dir]));
        car.traffic = true;
        car.dir = dir;
        return car;
    }

    double speed() {
        return Math.hypot(vx, vy);
    }

    // arcade top-down physics: split velocity into forward and sideways parts,
    // sideways part dies out quickly (tyre grip) unless the handbrake lets the car drift
    double drive(CityMap map, double dt, double throttle, double steer, boolean handbrake) {
        double fx = Math.cos(angle);
        double fy = Math.sin(angle);
        double forward = vx * fx + vy * fy;
        double side = -vx * fy + vy * fx;

        if (throttle > 0) {
            forward += throttle * type.getAcceleration() * dt;
        } else if (throttle < 0) {
            forward += throttle * type.getAcceleration() * (forward > 0 ? 1.8 : 0.6) * dt;
        } else {
            forward *= Math.pow(0.45, dt);
        }
        if (handbrake) {
            forward *= Math.pow(0.35, dt);
        }
        forward = Math.max(-type.getMaxSpeed() * 0.4, Math.min(type.getMaxSpeed(), forward));
        side *= Math.pow(handbrake ? 0.5 : type.getGrip(), dt);

        double steering = Math.max(-1, Math.min(1, forward / 3));
        angle += steer * type.getTurnRate() * (handbrake ? 1.5 : 1) * steering * dt;

        fx = Math.cos(angle);
        fy = Math.sin(angle);
        vx = fx * forward - fy * side;
        vy = fy * forward + fx * side;
        return move(map, dt);
    }

    void followLane(CityMap map, double dt, boolean blocked, Random random) {
        double target = blocked ? 0 : type.getCruise();
        cruise += Math.max(-8 * dt, Math.min(3 * dt, target - cruise));
        x += DX[dir] * cruise * dt;
        y += DY[dir] * cruise * dt;
        vx = DX[dir] * cruise;
        vy = DY[dir] * cruise;
        angle = Math.atan2(DY[dir], DX[dir]);

        int b = CityMap.BLOCK;
        int tx = (int) Math.floor(x);
        int ty = (int) Math.floor(y);
        boolean inJunction = Math.floorMod(tx, b) < 2 && Math.floorMod(ty, b) < 2;
        long junction = ((long) Math.floorDiv(tx, b) << 32) ^ (Math.floorDiv(ty, b) & 0xffffffffL);

        if (inJunction && junction != lastJunction) {
            lastJunction = junction;
            double roll = random.nextDouble();
            nextDir = roll < 0.55 ? dir : roll < 0.8 ? (dir + 1) % 4 : (dir + 3) % 4;
            if (nextDir != dir) {
                boolean vertical = dir == NORTH || dir == SOUTH;
                int base = vertical ? Math.floorDiv(ty, b) * b : Math.floorDiv(tx, b) * b;
                turnAt = base + CityMap.laneOffset(nextDir);
            }
        }

        if (!Double.isNaN(turnAt)) {
            boolean vertical = dir == NORTH || dir == SOUTH;
            double along = vertical ? y : x;
            int sign = vertical ? DY[dir] : DX[dir];
            if ((sign > 0 && along >= turnAt) || (sign < 0 && along <= turnAt)) {
                if (vertical) {
                    y = turnAt;
                } else {
                    x = turnAt;
                }
                dir = nextDir;
                turnAt = Double.NaN;
            }
        }
    }

    void chase(CityMap map, double dt, double targetX, double targetY) {
        double desired = Math.atan2(targetY - y, targetX - x);
        double diff = Math.atan2(Math.sin(desired - angle), Math.cos(desired - angle));
        double distance = Math.hypot(targetX - x, targetY - y);

        if (reverseTime > 0) {
            reverseTime -= dt;
            drive(map, dt, -1, -Math.signum(diff), false);
            return;
        }
        double throttle = distance > 4 ? 1 : 0.5;
        drive(map, dt, throttle, Math.max(-1, Math.min(1, diff * 2.5)), Math.abs(diff) > 1.2 && speed() > 6);

        stuck = speed() < 0.6 ? stuck + dt : 0;
        if (stuck > 1.2) {
            stuck = 0;
            reverseTime = 0.9;
        }
    }

    // move one axis at a time so the car slides along walls instead of sticking to them
    private double move(CityMap map, double dt) {
        double impact = 0;
        x += vx * dt;
        if (hitsWall(map)) {
            x -= vx * dt;
            impact = Math.max(impact, Math.abs(vx));
            vx *= -0.3;
        }
        y += vy * dt;
        if (hitsWall(map)) {
            y -= vy * dt;
            impact = Math.max(impact, Math.abs(vy));
            vy *= -0.3;
        }
        return impact;
    }

    boolean hitsWall(CityMap map) {
        return circleHitsSolid(map, x, y, RADIUS);
    }

    static boolean circleHitsSolid(CityMap map, double cx, double cy, double r) {
        for (int tx = (int) Math.floor(cx - r); tx <= (int) Math.floor(cx + r); tx++) {
            for (int ty = (int) Math.floor(cy - r); ty <= (int) Math.floor(cy + r); ty++) {
                if (!map.tileAt(tx, ty).isSolid()) {
                    continue;
                }
                double nx = Math.max(tx, Math.min(cx, tx + 1));
                double ny = Math.max(ty, Math.min(cy, ty + 1));
                if ((cx - nx) * (cx - nx) + (cy - ny) * (cy - ny) < r * r) {
                    return true;
                }
            }
        }
        return false;
    }
}
