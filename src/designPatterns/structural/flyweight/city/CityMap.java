package designPatterns.structural.flyweight.city;

// The endless city is never stored: every tile is computed from its coordinates.
// Each city block is 14x14 tiles - a 2-lane road on the top and left edges, sidewalks, then a lot.
final class CityMap {
    static final int BLOCK = 14;

    private final long seed;

    CityMap(long seed) {
        this.seed = seed;
    }

    TileType tileAt(int x, int y) {
        int bx = Math.floorMod(x, BLOCK);
        int by = Math.floorMod(y, BLOCK);
        int blockX = Math.floorDiv(x, BLOCK);
        int blockY = Math.floorDiv(y, BLOCK);

        boolean roadV = bx < 2;
        boolean roadH = by < 2;
        if (roadV && roadH) {
            return TileFactory.get("Road");
        }
        if (roadV) {
            if (by == 2 || by == BLOCK - 1) {
                return TileFactory.get("CrossV");
            }
            return TileFactory.get(bx == 0 ? "RoadV" : "Road");
        }
        if (roadH) {
            if (bx == 2 || bx == BLOCK - 1) {
                return TileFactory.get("CrossH");
            }
            return TileFactory.get(by == 0 ? "RoadH" : "Road");
        }
        boolean edgeX = bx == 2 || bx == BLOCK - 1;
        boolean edgeY = by == 2 || by == BLOCK - 1;
        if (edgeX && edgeY) {
            return TileFactory.get("Lamp");
        }
        if (edgeX || edgeY) {
            return TileFactory.get("Sidewalk");
        }
        return lot(x, y, bx, by, blockX, blockY);
    }

    private TileType lot(int x, int y, int bx, int by, int blockX, int blockY) {
        double kind = hash(blockX, blockY, 1);

        if (kind < 0.12) {
            if (bx == 7 || by == 7) {
                return TileFactory.get("Plaza");
            }
            return TileFactory.get(hash(x, y, 2) < 0.2 ? "Tree" : "Grass");
        }
        if (kind < 0.2) {
            double d = Math.hypot(bx - 7.5, by - 7.5);
            if (d < 3.2) {
                return TileFactory.get("Water");
            }
            return TileFactory.get(d > 4.3 && hash(x, y, 3) < 0.3 ? "Tree" : "Grass");
        }
        if (kind < 0.32) {
            return TileFactory.get("Parking");
        }
        if (kind < 0.4) {
            return TileFactory.get("RoofTower");
        }
        if (bx == 7 || by == 7) {
            return TileFactory.get("Alley");
        }

        String[] roofs = {"RoofRed", "RoofBlue", "RoofGray", "RoofBrown"};
        int quadrant = (bx > 7 ? 1 : 0) + (by > 7 ? 2 : 0);
        return TileFactory.get(roofs[(int) (hash(blockX * 4 + quadrant, blockY, 4) * roofs.length)]);
    }

    TileType at(double x, double y) {
        return tileAt((int) Math.floor(x), (int) Math.floor(y));
    }

    // lane centers: right-hand traffic, north/east use the second lane of a road
    static double laneOffset(int dir) {
        return dir == Car.NORTH || dir == Car.EAST ? 1.5 : 0.5;
    }

    double hash(int x, int y, int salt) {
        long h = seed + x * 0x9E3779B97F4A7C15L + y * 0xC2B2AE3D27D4EB4FL + salt * 0x165667B19E3779F9L;
        h = (h ^ (h >>> 30)) * 0xBF58476D1CE4E5B9L;
        h = (h ^ (h >>> 27)) * 0x94D049BB133111EBL;
        h ^= h >>> 31;
        return (h >>> 11) * 0x1.0p-53;
    }
}
