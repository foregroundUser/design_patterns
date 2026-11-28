package designPatterns.structural.flyweight.craft;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        World world = new World(40, 20);
        world.generateTerrain(42);

        List<Block> grass = world.getBlocksOf("Grass");
        Block first = grass.get(0);
        Block last = grass.get(grass.size() - 1);
        Block stone = world.getBlocksOf("Stone").get(0);

        System.out.println();
        System.out.println("Bloklar soni: " + world.getBlockCount());
        System.out.println("Noyob BlockType: " + BlockFactory.getBlockTypeCount());
        System.out.println("Birinchi Grass == oxirgi Grass: " + (first.getType() == last.getType()));
        System.out.println("Grass == Stone: " + (first.getType() == stone.getType()));

        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Flyweight Craft");
            GamePanel panel = new GamePanel(world);
            frame.add(panel);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(false);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            panel.requestFocusInWindow();
        });
    }
}
