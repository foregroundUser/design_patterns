package designPatterns.structural.flyweight.island3d;

import com.jme3.math.Vector3f;

final class Player {
    static final float WIDTH = 0.6f;
    static final float HEIGHT = 1.8f;
    static final float EYE = 1.62f;
    private static final float HALF = WIDTH / 2;
    private static final float EPS = 1e-3f;

    // feet position: x/z is the center, y is the bottom
    final Vector3f position = new Vector3f();
    final Vector3f velocity = new Vector3f();
    boolean onGround;
    boolean swimming;

    void update(World world, float tpf, Vector3f wish, boolean jump, boolean sprint) {
        swimming = position.y + 0.9f < World.WATER_SURFACE;
        float speed = swimming ? 3.2f : sprint ? 8.5f : 5.2f;
        float grip = Math.min(1, tpf * (onGround || swimming ? 14 : 4));
        velocity.x += (wish.x * speed - velocity.x) * grip;
        velocity.z += (wish.z * speed - velocity.z) * grip;

        if (swimming) {
            velocity.y = Math.max(velocity.y - 6 * tpf, -2.5f);
            if (jump) {
                velocity.y = 3.8f;
            }
        } else {
            velocity.y -= 26 * tpf;
            if (jump && onGround) {
                velocity.y = 8.6f;
            }
        }
        velocity.y = Math.max(velocity.y, -18);

        boolean blocked = moveX(world, velocity.x * tpf) | moveZ(world, velocity.z * tpf);
        if (blocked && (onGround || swimming) && wish.lengthSquared() > 0) {
            velocity.y = 7.2f; // auto-jump onto one-block steps
        }
        moveY(world, velocity.y * tpf);
    }

    Vector3f eye() {
        return position.add(0, EYE, 0);
    }

    Vector3f center() {
        return position.add(0, HEIGHT / 2, 0);
    }

    boolean overlaps(int x, int y, int z) {
        return x < position.x + HALF && x + 1 > position.x - HALF
                && z < position.z + HALF && z + 1 > position.z - HALF
                && y < position.y + HEIGHT && y + 1 > position.y;
    }

    boolean collides(World world) {
        for (int x = floor(position.x - HALF); x <= floor(position.x + HALF - EPS); x++) {
            for (int y = floor(position.y); y <= floor(position.y + HEIGHT - EPS); y++) {
                for (int z = floor(position.z - HALF); z <= floor(position.z + HALF - EPS); z++) {
                    if (world.isSolid(x, y, z)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private boolean moveX(World world, float dx) {
        if (dx == 0) {
            return false;
        }
        position.x += dx;
        if (!collides(world)) {
            return false;
        }
        position.x = dx > 0 ? floor(position.x + HALF) - HALF - EPS : floor(position.x - HALF) + 1 + HALF + EPS;
        velocity.x = 0;
        return true;
    }

    private boolean moveZ(World world, float dz) {
        if (dz == 0) {
            return false;
        }
        position.z += dz;
        if (!collides(world)) {
            return false;
        }
        position.z = dz > 0 ? floor(position.z + HALF) - HALF - EPS : floor(position.z - HALF) + 1 + HALF + EPS;
        velocity.z = 0;
        return true;
    }

    private void moveY(World world, float dy) {
        position.y += dy;
        onGround = false;
        if (!collides(world)) {
            return;
        }
        if (dy > 0) {
            position.y = floor(position.y + HEIGHT) - HEIGHT - EPS;
        } else {
            position.y = floor(position.y) + 1 + EPS;
            onGround = true;
        }
        velocity.y = 0;
    }

    private static int floor(float value) {
        return (int) Math.floor(value);
    }
}
