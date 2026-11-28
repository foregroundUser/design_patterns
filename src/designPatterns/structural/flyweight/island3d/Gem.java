package designPatterns.structural.flyweight.island3d;

import com.jme3.math.FastMath;
import com.jme3.math.Vector3f;
import com.jme3.renderer.queue.RenderQueue;
import com.jme3.scene.Geometry;

// Context: own position and animation phase, shared mesh/material through GemType
public class Gem {
    private final GemType type;
    private final Geometry geometry;
    private final Vector3f base;
    private final float phase;

    public Gem(GemType type, Vector3f base, float phase) {
        this.type = type;
        this.base = base;
        this.phase = phase;
        geometry = new Geometry(type.getName(), type.getMesh());
        geometry.setMaterial(type.getMaterial());
        geometry.setShadowMode(RenderQueue.ShadowMode.Cast);
        geometry.setLocalTranslation(base);
    }

    public void animate(float time, float tpf) {
        geometry.setLocalTranslation(base.x, base.y + FastMath.sin(time * 2.2f + phase) * 0.15f, base.z);
        geometry.rotate(0, tpf * 2f, 0);
    }

    public GemType getType() {
        return type;
    }

    public Geometry getGeometry() {
        return geometry;
    }

    public Vector3f getPosition() {
        return base;
    }
}
