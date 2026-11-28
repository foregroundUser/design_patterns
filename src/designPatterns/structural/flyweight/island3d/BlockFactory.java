package designPatterns.structural.flyweight.island3d;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class BlockFactory {
    private static final Map<String, BlockType> blockTypes = new LinkedHashMap<>();

    public static BlockType getBlockType(String name) {
        BlockType type = blockTypes.get(name);

        if (type == null) {
            type = switch (name) {
                case "Grass" -> new BlockType(name, TextureAtlas.GRASS_TOP, TextureAtlas.GRASS_SIDE, TextureAtlas.DIRT, true, true, 0);
                case "Dirt" -> new BlockType(name, TextureAtlas.DIRT, TextureAtlas.DIRT, TextureAtlas.DIRT, true, true, 0);
                case "Stone" -> new BlockType(name, TextureAtlas.STONE, TextureAtlas.STONE, TextureAtlas.STONE, true, true, 0);
                case "Sand" -> new BlockType(name, TextureAtlas.SAND, TextureAtlas.SAND, TextureAtlas.SAND, true, true, 0);
                case "Snow" -> new BlockType(name, TextureAtlas.SNOW_TOP, TextureAtlas.SNOW_SIDE, TextureAtlas.DIRT, true, true, 0);
                case "Log" -> new BlockType(name, TextureAtlas.LOG_TOP, TextureAtlas.LOG_SIDE, TextureAtlas.LOG_TOP, true, true, 0);
                case "Leaves" -> new BlockType(name, TextureAtlas.LEAVES, TextureAtlas.LEAVES, TextureAtlas.LEAVES, true, false, 0);
                case "Planks" -> new BlockType(name, TextureAtlas.PLANKS, TextureAtlas.PLANKS, TextureAtlas.PLANKS, true, true, 0);
                case "Coal" -> new BlockType(name, TextureAtlas.COAL, TextureAtlas.COAL, TextureAtlas.COAL, true, true, 5);
                case "Gold" -> new BlockType(name, TextureAtlas.GOLD, TextureAtlas.GOLD, TextureAtlas.GOLD, true, true, 25);
                case "Bedrock" -> new BlockType(name, TextureAtlas.BEDROCK, TextureAtlas.BEDROCK, TextureAtlas.BEDROCK, true, true, 0);
                default -> throw new IllegalArgumentException("Noma'lum blok turi: " + name);
            };
            blockTypes.put(name, type);
            System.out.println("[BlockFactory] Yangi BlockType yaratildi: " + name);
        }

        return type;
    }

    public static Collection<BlockType> getAll() {
        return Collections.unmodifiableCollection(blockTypes.values());
    }

    public static int getBlockTypeCount() {
        return blockTypes.size();
    }
}
