package designPatterns.structural.flyweight.island3d;

import com.jme3.asset.AssetManager;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.math.FastMath;
import com.jme3.math.Vector3f;
import com.jme3.scene.Mesh;
import com.jme3.scene.VertexBuffer;
import com.jme3.scene.shape.Box;
import com.jme3.scene.shape.Cylinder;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class GemFactory {
    private final AssetManager assetManager;
    private final Map<String, GemType> gemTypes = new HashMap<>();

    public GemFactory(AssetManager assetManager) {
        this.assetManager = assetManager;
    }

    public GemType getGemType(String name) {
        GemType type = gemTypes.get(name);

        if (type == null) {
            type = switch (name) {
                case "Coin" -> create(name, 10, new ColorRGBA(1f, 0.78f, 0.15f, 1f), new Cylinder(2, 24, 0.32f, 0.08f, true));
                case "Emerald" -> create(name, 50, new ColorRGBA(0.1f, 0.95f, 0.4f, 1f), new Box(0.18f, 0.3f, 0.18f));
                case "Diamond" -> create(name, 200, new ColorRGBA(0.35f, 0.85f, 1f, 1f), octahedron(0.34f, 0.5f));
                default -> throw new IllegalArgumentException("Noma'lum kristall: " + name);
            };
            gemTypes.put(name, type);
            System.out.println("[GemFactory] Yangi GemType yaratildi: " + name);
        }

        return type;
    }

    public Collection<GemType> getAll() {
        return Collections.unmodifiableCollection(gemTypes.values());
    }

    private GemType create(String name, int points, ColorRGBA color, Mesh mesh) {
        Material material = new Material(assetManager, "Common/MatDefs/Light/Lighting.j3md");
        material.setBoolean("UseMaterialColors", true);
        material.setColor("Diffuse", color);
        material.setColor("Ambient", color.mult(0.6f));
        material.setColor("Specular", ColorRGBA.White);
        material.setFloat("Shininess", 64f);
        material.setColor("GlowColor", color.mult(0.55f));
        return new GemType(name, points, color, mesh, material);
    }

    // a flat-shaded double pyramid: every face gets its own vertices so lighting stays crisp
    private static Mesh octahedron(float radius, float height) {
        Vector3f top = new Vector3f(0, height, 0);
        Vector3f bottom = new Vector3f(0, -height, 0);
        Vector3f[] ring = new Vector3f[4];
        for (int i = 0; i < 4; i++) {
            float a = i * FastMath.HALF_PI;
            ring[i] = new Vector3f(FastMath.cos(a) * radius, 0, FastMath.sin(a) * radius);
        }

        float[] positions = new float[8 * 3 * 3];
        float[] normals = new float[positions.length];
        int p = 0;
        for (int i = 0; i < 4; i++) {
            Vector3f a = ring[i];
            Vector3f b = ring[(i + 1) % 4];
            for (Vector3f[] face : new Vector3f[][]{{top, b, a}, {bottom, a, b}}) {
                Vector3f normal = face[1].subtract(face[0]).cross(face[2].subtract(face[0])).normalizeLocal();
                for (Vector3f v : face) {
                    positions[p] = v.x;
                    positions[p + 1] = v.y;
                    positions[p + 2] = v.z;
                    normals[p] = normal.x;
                    normals[p + 1] = normal.y;
                    normals[p + 2] = normal.z;
                    p += 3;
                }
            }
        }

        int[] indices = new int[24];
        for (int i = 0; i < indices.length; i++) {
            indices[i] = i;
        }

        Mesh mesh = new Mesh();
        mesh.setBuffer(VertexBuffer.Type.Position, 3, positions);
        mesh.setBuffer(VertexBuffer.Type.Normal, 3, normals);
        mesh.setBuffer(VertexBuffer.Type.Index, 3, indices);
        mesh.updateBound();
        return mesh;
    }
}
