package designPatterns.structural.flyweight.island3d;

// Flyweight: atlas tiles, physics flags and score are shared by every block of the kind.
// A block's position is not stored here - it is simply its index in World's cell array.
public final class BlockType {
    public static final int TEXTURE_BYTES_PER_TILE = 16 * 16 * 4;

    private final String name;
    private final int topTile;
    private final int sideTile;
    private final int bottomTile;
    private final boolean solid;
    private final boolean opaque;
    private final int points;

    public BlockType(String name, int topTile, int sideTile, int bottomTile, boolean solid, boolean opaque, int points) {
        this.name = name;
        this.topTile = topTile;
        this.sideTile = sideTile;
        this.bottomTile = bottomTile;
        this.solid = solid;
        this.opaque = opaque;
        this.points = points;
    }

    public int tileFor(int faceNormalY) {
        return faceNormalY > 0 ? topTile : faceNormalY < 0 ? bottomTile : sideTile;
    }

    public int getIconTile() {
        return sideTile;
    }

    // what it would cost if every block carried its own top/side/bottom textures
    public int getTextureBytes() {
        return TEXTURE_BYTES_PER_TILE * 3;
    }

    public String getName() {
        return name;
    }

    public boolean isSolid() {
        return solid;
    }

    public boolean isOpaque() {
        return opaque;
    }

    public int getPoints() {
        return points;
    }
}
