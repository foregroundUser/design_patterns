package designPatterns.structural.flyweight.infinite;

import java.awt.Color;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

public class BlockFactory {
    private static final Map<String, BlockType> blockTypes = new LinkedHashMap<>();
    private static Consumer<BlockType> listener = type -> {
    };

    public static BlockType getBlockType(String name) {
        BlockType type = blockTypes.get(name);

        if (type == null) {
            type = create(name);
            blockTypes.put(name, type);
            System.out.println("[BlockFactory] Yangi BlockType yaratildi: " + name);
            listener.accept(type);
        }

        return type;
    }

    private static BlockType create(String name) {
        return switch (name) {
            case "Grass" -> new BlockType(name, new Color(95, 159, 53), Textures.grass(), true, 0);
            case "Dirt" -> new BlockType(name, new Color(134, 96, 67), Textures.dirt(), true, 0);
            case "Stone" -> new BlockType(name, new Color(125, 125, 125), Textures.stone(), true, 0);
            case "Sand" -> new BlockType(name, new Color(219, 207, 142), Textures.sand(), true, 0);
            case "Snow" -> new BlockType(name, new Color(238, 244, 255), Textures.snow(), true, 0);
            case "Wood" -> new BlockType(name, new Color(176, 132, 82), Textures.planks(), true, 0);
            case "Log" -> new BlockType(name, new Color(104, 78, 46), Textures.log(), false, 0);
            case "Leaves" -> new BlockType(name, new Color(58, 128, 42), Textures.leaves(), false, 0);
            case "Coal" -> new BlockType(name, new Color(40, 40, 42), Textures.coal(), true, 0);
            case "Bedrock" -> new BlockType(name, new Color(55, 55, 60), Textures.bedrock(), true, 0);
            case "Lamp" -> new BlockType(name, new Color(255, 214, 110), Textures.lamp(), true, 6);
            case "Water" -> new BlockType(name, new Color(52, 99, 214), Textures.water(), false, 0);
            default -> throw new IllegalArgumentException("Noma'lum blok turi: " + name);
        };
    }

    public static void setListener(Consumer<BlockType> listener) {
        BlockFactory.listener = listener;
    }

    public static Collection<BlockType> getAll() {
        return Collections.unmodifiableCollection(blockTypes.values());
    }

    public static int getBlockTypeCount() {
        return blockTypes.size();
    }
}
