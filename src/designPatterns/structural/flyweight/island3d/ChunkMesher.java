package designPatterns.structural.flyweight.island3d;

import com.jme3.scene.Mesh;
import com.jme3.scene.VertexBuffer;

import java.util.Arrays;

// Turns a 16x16 column of cells into one mesh: only faces that touch air are emitted,
// and every vertex gets a little ambient occlusion so corners and crevices read as 3D
final class ChunkMesher {
    static final int CHUNK = 16;

    // face = {normal, origin, u, v} with u x v == normal, so the quad winds counter-clockwise
    private static final int[][][] FACES = {
            {{0, 1, 0}, {0, 1, 0}, {0, 0, 1}, {1, 0, 0}},
            {{0, -1, 0}, {0, 0, 0}, {1, 0, 0}, {0, 0, 1}},
            {{1, 0, 0}, {1, 0, 0}, {0, 1, 0}, {0, 0, 1}},
            {{-1, 0, 0}, {0, 0, 0}, {0, 0, 1}, {0, 1, 0}},
            {{0, 0, 1}, {0, 0, 1}, {1, 0, 0}, {0, 1, 0}},
            {{0, 0, -1}, {0, 0, 0}, {0, 1, 0}, {1, 0, 0}},
    };
    private static final int[][] CORNERS = {{0, 0}, {1, 0}, {1, 1}, {0, 1}};
    private static final float[] AO_LIGHT = {0.45f, 0.65f, 0.82f, 1f};

    private final World world;
    private float[] positions = new float[4096];
    private float[] normals = new float[4096];
    private float[] uvs = new float[4096];
    private float[] colors = new float[4096];
    private int[] indices = new int[4096];
    private int vertexCount;
    private int indexCount;

    ChunkMesher(World world) {
        this.world = world;
    }

    Mesh build(int chunkX, int chunkZ) {
        vertexCount = 0;
        indexCount = 0;
        int x0 = chunkX * CHUNK;
        int z0 = chunkZ * CHUNK;

        for (int y = 0; y < World.HEIGHT; y++) {
            for (int z = z0; z < z0 + CHUNK; z++) {
                for (int x = x0; x < x0 + CHUNK; x++) {
                    BlockType type = world.get(x, y, z);
                    if (type != null) {
                        addBlock(type, x, y, z);
                    }
                }
            }
        }
        if (vertexCount == 0) {
            return null;
        }

        Mesh mesh = new Mesh();
        mesh.setBuffer(VertexBuffer.Type.Position, 3, Arrays.copyOf(positions, vertexCount * 3));
        mesh.setBuffer(VertexBuffer.Type.Normal, 3, Arrays.copyOf(normals, vertexCount * 3));
        mesh.setBuffer(VertexBuffer.Type.TexCoord, 2, Arrays.copyOf(uvs, vertexCount * 2));
        mesh.setBuffer(VertexBuffer.Type.Color, 4, Arrays.copyOf(colors, vertexCount * 4));
        mesh.setBuffer(VertexBuffer.Type.Index, 3, Arrays.copyOf(indices, indexCount));
        mesh.updateBound();
        return mesh;
    }

    private void addBlock(BlockType type, int x, int y, int z) {
        for (int[][] face : FACES) {
            int[] n = face[0];
            int nx = x + n[0];
            int ny = y + n[1];
            int nz = z + n[2];
            if (world.isOpaque(nx, ny, nz)) {
                continue; // hidden face, never drawn
            }
            if (!type.isOpaque() && world.get(nx, ny, nz) == type && n[1] == 0) {
                continue; // skip walls between two leaves blocks
            }
            addFace(type, face, x, y, z, nx, ny, nz);
        }
    }

    private void addFace(BlockType type, int[][] face, int x, int y, int z, int nx, int ny, int nz) {
        int[] n = face[0];
        int[] o = face[1];
        int[] u = face[2];
        int[] v = face[3];
        float[] tile = TextureAtlas.uv(type.tileFor(n[1]));
        int[] ao = new int[4];
        int start = vertexCount;

        ensureCapacity();
        for (int i = 0; i < 4; i++) {
            int a = CORNERS[i][0];
            int b = CORNERS[i][1];
            float px = o[0] + u[0] * a + v[0] * b;
            float py = o[1] + u[1] * a + v[1] * b;
            float pz = o[2] + u[2] * a + v[2] * b;

            int su = a == 1 ? 1 : -1;
            int sv = b == 1 ? 1 : -1;
            boolean side1 = world.isOpaque(nx + u[0] * su, ny + u[1] * su, nz + u[2] * su);
            boolean side2 = world.isOpaque(nx + v[0] * sv, ny + v[1] * sv, nz + v[2] * sv);
            boolean corner = world.isOpaque(nx + u[0] * su + v[0] * sv, ny + u[1] * su + v[1] * sv, nz + u[2] * su + v[2] * sv);
            ao[i] = side1 && side2 ? 0 : 3 - ((side1 ? 1 : 0) + (side2 ? 1 : 0) + (corner ? 1 : 0));

            // sides use height for the texture's vertical axis so grass edges stay on top
            float texU = n[1] != 0 ? px : n[0] != 0 ? pz : px;
            float texV = n[1] != 0 ? pz : py;

            int p = vertexCount * 3;
            positions[p] = x + px;
            positions[p + 1] = y + py;
            positions[p + 2] = z + pz;
            normals[p] = n[0];
            normals[p + 1] = n[1];
            normals[p + 2] = n[2];
            uvs[vertexCount * 2] = tile[0] + (tile[2] - tile[0]) * texU;
            uvs[vertexCount * 2 + 1] = tile[1] + (tile[3] - tile[1]) * texV;
            float light = AO_LIGHT[ao[i]];
            int c = vertexCount * 4;
            colors[c] = light;
            colors[c + 1] = light;
            colors[c + 2] = light;
            colors[c + 3] = 1f;
            vertexCount++;
        }

        // flip the diagonal when it would make the occlusion gradient look lopsided
        if (ao[0] + ao[2] >= ao[1] + ao[3]) {
            quad(start, 0, 1, 2, 3);
        } else {
            quad(start, 1, 2, 3, 0);
        }
    }

    private void quad(int start, int a, int b, int c, int d) {
        indices[indexCount++] = start + a;
        indices[indexCount++] = start + b;
        indices[indexCount++] = start + c;
        indices[indexCount++] = start + a;
        indices[indexCount++] = start + c;
        indices[indexCount++] = start + d;
    }

    private void ensureCapacity() {
        if ((vertexCount + 4) * 4 > colors.length) {
            positions = Arrays.copyOf(positions, positions.length * 2);
            normals = Arrays.copyOf(normals, normals.length * 2);
            uvs = Arrays.copyOf(uvs, uvs.length * 2);
            colors = Arrays.copyOf(colors, colors.length * 2);
        }
        if (indexCount + 6 > indices.length) {
            indices = Arrays.copyOf(indices, indices.length * 2);
        }
    }
}
