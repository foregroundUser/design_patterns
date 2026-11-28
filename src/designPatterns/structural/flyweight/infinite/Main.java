package designPatterns.structural.flyweight.infinite;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        long seed = args.length > 0 ? Long.parseLong(args[0]) : System.currentTimeMillis();
        System.out.println("Dunyo seed: " + seed);

        SwingUtilities.invokeLater(() -> {
            World world = new World(seed);
            GamePanel panel = new GamePanel(world);

            JFrame frame = new JFrame("Flyweight Infinity");
            frame.add(panel);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(false);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            panel.requestFocusInWindow();
            panel.start();
        });
    }
}
