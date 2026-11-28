package designPatterns.structural.flyweight.city;

import java.awt.Color;
import java.util.HashMap;
import java.util.Map;

public class TileFactory {
    private static final Map<String, TileType> tileTypes = new HashMap<>();

    public static TileType get(String name) {
        TileType type = tileTypes.get(name);

        if (type == null) {
            type = switch (name) {
                case "Road" -> new TileType(name, Sprites.road(0), new Color(70, 72, 78), false, false, false, 0);
                case "RoadV" -> new TileType(name, Sprites.road(1), new Color(70, 72, 78), false, false, false, 0);
                case "RoadH" -> new TileType(name, Sprites.road(2), new Color(70, 72, 78), false, false, false, 0);
                case "CrossV" -> new TileType(name, Sprites.crosswalk(true), new Color(90, 92, 98), false, true, false, 0);
                case "CrossH" -> new TileType(name, Sprites.crosswalk(false), new Color(90, 92, 98), false, true, false, 0);
                case "Sidewalk" -> new TileType(name, Sprites.sidewalk(false), new Color(160, 160, 155), false, true, false, 0);
                case "Lamp" -> new TileType(name, Sprites.sidewalk(true), new Color(160, 160, 155), false, true, false, 5);
                case "Alley" -> new TileType(name, Sprites.noise(new Color(86, 84, 88), 10, 3), new Color(100, 98, 102), false, true, false, 0);
                case "Parking" -> new TileType(name, Sprites.parking(), new Color(96, 98, 104), false, true, false, 0);
                case "Plaza" -> new TileType(name, Sprites.plaza(), new Color(200, 186, 150), false, true, false, 0);
                case "Grass" -> new TileType(name, Sprites.noise(new Color(84, 150, 62), 14, 5), new Color(84, 150, 62), false, true, false, 0);
                case "Tree" -> new TileType(name, Sprites.tree(), new Color(46, 110, 44), true, false, false, 0);
                case "Water" -> new TileType(name, Sprites.water(), new Color(52, 110, 200), true, false, false, 0);
                case "RoofRed" -> roof(name, new Color(168, 74, 62));
                case "RoofBlue" -> roof(name, new Color(70, 98, 150));
                case "RoofGray" -> roof(name, new Color(128, 130, 136));
                case "RoofBrown" -> roof(name, new Color(132, 100, 72));
                case "RoofTower" -> roof(name, new Color(60, 70, 88));
                default -> throw new IllegalArgumentException("Noma'lum plitka: " + name);
            };
            tileTypes.put(name, type);
            System.out.println("[TileFactory] Yangi TileType yaratildi: " + name);
        }

        return type;
    }

    private static TileType roof(String name, Color color) {
        return new TileType(name, Sprites.roof(color, name.hashCode()), color.darker(), true, false, true, 0);
    }

    public static int count() {
        return tileTypes.size();
    }

    public static int totalImageBytes() {
        int total = 0;
        for (TileType type : tileTypes.values()) {
            total += type.getImageBytes();
        }
        return total;
    }
}
