package designPatterns.structural.flyweight.infinite;

final class Player {
    static final double WIDTH = 0.6;
    static final double HEIGHT = 1.8;
    private static final double EPS = 1e-4;

    double x;
    double y;
    double vx;
    double vy;
    double walkTime;
    boolean onGround;
    boolean inWater;
    boolean facingRight = true;

    void update(World world, double dt, boolean left, boolean right, boolean jump) {
        BlockType around = world.getType((int) Math.floor(centerX()), (int) Math.floor(y + HEIGHT * 0.7));
        inWater = around != null && around.getName().equals("Water");

        int dir = (right ? 1 : 0) - (left ? 1 : 0);
        if (dir != 0) {
            facingRight = dir > 0;
        }
        vx = dir * (inWater ? 3.5 : 6.5);

        if (inWater) {
            vy = Math.min(vy + 10 * dt, 3);
            if (jump) {
                vy = -5;
            }
        } else {
            vy += 38 * dt;
            if (jump && onGround) {
                vy = -13.5;
            }
        }
        vy = Math.min(vy, 24);

        boolean blocked = moveX(world, vx * dt);
        if (blocked && (onGround || inWater)) {
            vy = -10; // auto-jump onto one-block steps
        }
        moveY(world, vy * dt);
        walkTime = onGround && dir != 0 ? walkTime + dt : 0;
    }

    boolean overlaps(int tx, int ty) {
        return tx < x + WIDTH && tx + 1 > x && ty < y + HEIGHT && ty + 1 > y;
    }

    double centerX() {
        return x + WIDTH / 2;
    }

    double centerY() {
        return y + HEIGHT / 2;
    }

    private boolean moveX(World world, double dx) {
        if (dx == 0) {
            return false;
        }
        x += dx;
        if (!collides(world)) {
            return false;
        }
        x = dx > 0 ? Math.floor(x + WIDTH) - WIDTH - EPS : Math.floor(x) + 1 + EPS;
        vx = 0;
        return true;
    }

    private void moveY(World world, double dy) {
        y += dy;
        onGround = false;
        if (!collides(world)) {
            return;
        }
        if (dy > 0) {
            y = Math.floor(y + HEIGHT) - HEIGHT - EPS;
            onGround = true;
        } else {
            y = Math.floor(y) + 1 + EPS;
        }
        vy = 0;
    }

    boolean collides(World world) {
        for (int tx = (int) Math.floor(x); tx <= (int) Math.floor(x + WIDTH - EPS); tx++) {
            for (int ty = (int) Math.floor(y); ty <= (int) Math.floor(y + HEIGHT - EPS); ty++) {
                if (world.isSolid(tx, ty)) {
                    return true;
                }
            }
        }
        return false;
    }
}
