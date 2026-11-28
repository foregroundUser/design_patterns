package designPatterns.structural.flyweight.minecraft;

import java.util.HashMap;
import java.util.Map;

public class BlockFactory {
    private static final Map<String, BlockType> blockTypes = new HashMap<>();

    public static BlockType getBlockType(String name) {
        BlockType type = blockTypes.get(name);

        if (type == null) {
            type = switch (name) {
                case "Grass" -> new BlockType("Grass", "grass.png", "Green");
                case "Stone" -> new BlockType("Stone", "stone.png", "Gray");
                case "Dirt" -> new BlockType("Dirt", "dirt.png", "Brown");
                case "Water" -> new BlockType("Water", "water.png", "Blue");
                default -> throw new IllegalArgumentException("Unknown block type: " + name);
            };
            blockTypes.put(name, type);
            System.out.println("New BlockType created: " + name);
        }

        return type;
    }

    public static int getBlockTypeCount() {
        return blockTypes.size();
    }
}
