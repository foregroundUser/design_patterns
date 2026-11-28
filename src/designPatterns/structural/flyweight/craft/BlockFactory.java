package designPatterns.structural.flyweight.craft;

import java.awt.Color;
import java.util.HashMap;
import java.util.Map;

public class BlockFactory {
    private static final Map<String, BlockType> blockTypes = new HashMap<>();

    public static BlockType getBlockType(String name) {
        BlockType type = blockTypes.get(name);

        if (type == null) {
            type = switch (name) {
                case "Grass" -> new BlockType("Grass", new Color(95, 159, 53), Textures.grass());
                case "Dirt" -> new BlockType("Dirt", new Color(134, 96, 67), Textures.dirt());
                case "Stone" -> new BlockType("Stone", new Color(125, 125, 125), Textures.stone());
                case "Water" -> new BlockType("Water", new Color(52, 99, 214), Textures.water());
                default -> throw new IllegalArgumentException("Noma'lum blok turi: " + name);
            };
            blockTypes.put(name, type);
            System.out.println("[BlockFactory] Yangi BlockType yaratildi: " + name);
        }

        return type;
    }

    public static int getBlockTypeCount() {
        return blockTypes.size();
    }
}
