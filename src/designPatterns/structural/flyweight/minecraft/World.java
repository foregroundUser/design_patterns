package designPatterns.structural.flyweight.minecraft;

import java.util.ArrayList;
import java.util.List;

public class World {
    private final List<Block> blocks = new ArrayList<>();

    public void addBlock(int x, int y, int z, String typeName) {
        BlockType type = BlockFactory.getBlockType(typeName);
        blocks.add(new Block(x, y, z, type));
    }

    public void render() {
        for (Block block : blocks) {
            block.render();
        }
        System.out.println();
        System.out.println("Total blocks: " + blocks.size());
        System.out.println("Unique BlockType objects: " + BlockFactory.getBlockTypeCount());
    }

    public Block getBlock(int index) {
        return blocks.get(index);
    }
}
