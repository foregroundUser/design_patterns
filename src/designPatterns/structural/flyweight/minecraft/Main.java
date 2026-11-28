package designPatterns.structural.flyweight.minecraft;

public class Main {
    public static void main(String[] args) {
        World world = new World();

        world.addBlock(0, 0, 0, "Grass");
        world.addBlock(1, 0, 0, "Grass");
        world.addBlock(2, 0, 0, "Stone");
        world.addBlock(3, 0, 0, "Grass");
        world.addBlock(4, 0, 0, "Dirt");

        System.out.println();
        world.render();

        Block grass1 = world.getBlock(0);
        Block grass2 = world.getBlock(1);
        Block stone = world.getBlock(2);
        Block grass3 = world.getBlock(3);

        System.out.println();
        System.out.println("grass1 == grass2: " + (grass1.getType() == grass2.getType()));
        System.out.println("grass1 == grass3: " + (grass1.getType() == grass3.getType()));
        System.out.println("grass1 == stone: " + (grass1.getType() == stone.getType()));
    }
}
