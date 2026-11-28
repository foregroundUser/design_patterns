package designPatterns.structural.flyweight.craft;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.util.Random;

public class GamePanel extends JPanel {
    static final int TILE = 32;
    // rough size of one Block object on the heap: header + 3 ints + reference
    private static final int BLOCK_BYTES = 32;
    private static final String[] HOTBAR = {"Grass", "Dirt", "Stone", "Water"};

    private final World world;
    private final double[] cloudX = new double[6];
    private final int[] cloudY = new int[6];
    private int selected;
    private int hoverX = -1;
    private int hoverY = -1;

    public GamePanel(World world) {
        this.world = world;
        setPreferredSize(new Dimension(world.getWidth() * TILE, world.getHeight() * TILE));
        setFocusable(true);

        Random rnd = new Random();
        for (int i = 0; i < cloudX.length; i++) {
            cloudX[i] = rnd.nextInt(world.getWidth() * TILE);
            cloudY[i] = 20 + rnd.nextInt(90);
        }

        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                useTool(e);
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                trackHover(e);
                useTool(e);
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                trackHover(e);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hoverX = -1;
                hoverY = -1;
            }

            @Override
            public void mouseWheelMoved(MouseWheelEvent e) {
                selected = Math.floorMod(selected + e.getWheelRotation(), HOTBAR.length);
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
        addMouseWheelListener(mouse);

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                int key = e.getKeyCode();
                if (key >= KeyEvent.VK_1 && key <= KeyEvent.VK_4) {
                    selected = key - KeyEvent.VK_1;
                } else if (key == KeyEvent.VK_R) {
                    world.generateTerrain(System.nanoTime());
                    System.out.println("[World] Yangi dunyo: " + world.getBlockCount()
                            + " blok, BlockType'lar hali ham " + BlockFactory.getBlockTypeCount() + " ta");
                }
            }
        });

        new Timer(16, e -> {
            moveClouds();
            repaint();
        }).start();
    }

    private void useTool(MouseEvent e) {
        int x = e.getX() / TILE;
        int y = e.getY() / TILE;

        if (SwingUtilities.isLeftMouseButton(e)) {
            world.removeBlock(x, y);
        } else if (SwingUtilities.isRightMouseButton(e) && world.getBlock(x, y) == null) {
            world.addBlock(x, y, 0, HOTBAR[selected]);
        }
    }

    private void trackHover(MouseEvent e) {
        hoverX = e.getX() / TILE;
        hoverY = e.getY() / TILE;
    }

    private void moveClouds() {
        int limit = world.getWidth() * TILE;
        for (int i = 0; i < cloudX.length; i++) {
            cloudX[i] += 0.2 + i * 0.05;
            if (cloudX[i] > limit) {
                cloudX[i] = -120;
            }
        }
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics;
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        drawSky(g);
        world.render(g, TILE);
        drawHover(g);
        drawStats(g);
        drawHotbar(g);
    }

    private void drawSky(Graphics2D g) {
        g.setPaint(new GradientPaint(0, 0, new Color(108, 170, 255), 0, getHeight(), new Color(200, 228, 255)));
        g.fillRect(0, 0, getWidth(), getHeight());

        g.setColor(new Color(255, 255, 255, 220));
        for (int i = 0; i < cloudX.length; i++) {
            int x = (int) cloudX[i];
            int y = cloudY[i];
            g.fillRect(x, y, 96, 16);
            g.fillRect(x + 16, y - 12, 56, 12);
        }
    }

    private void drawHover(Graphics2D g) {
        if (!world.isInside(hoverX, hoverY)) {
            return;
        }
        int px = hoverX * TILE;
        int py = hoverY * TILE;

        if (world.getBlock(hoverX, hoverY) == null) {
            Composite old = g.getComposite();
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.45f));
            BlockFactory.getBlockType(HOTBAR[selected]).draw(g, px, py, TILE);
            g.setComposite(old);
        }

        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(2));
        g.drawRect(px + 1, py + 1, TILE - 2, TILE - 2);
    }

    private void drawStats(Graphics2D g) {
        int blocks = world.getBlockCount();
        int types = BlockFactory.getBlockTypeCount();
        int textureBytes = BlockFactory.getBlockType("Grass").getTextureBytes();
        long without = (long) blocks * (textureBytes + BLOCK_BYTES);
        long with = (long) types * textureBytes + (long) blocks * BLOCK_BYTES;

        String hovered = "-";
        Block block = world.getBlock(hoverX, hoverY);
        if (block != null) {
            // identityHashCode shows which object it is: every Grass prints the same id
            hovered = String.format("%s (%d, %d, %d) -> BlockType@%x", block.getType().getName(),
                    block.getX(), block.getY(), block.getZ(), System.identityHashCode(block.getType()));
        }

        String[] lines = {
                "FLYWEIGHT CRAFT",
                "Bloklar:              " + blocks,
                "BlockType obyektlari: " + types,
                "Flyweight'siz xotira: " + kb(without),
                "Flyweight bilan:      " + kb(with),
                "Sichqoncha ostida:    " + hovered
        };

        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 14));
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRoundRect(10, 10, 470, lines.length * 20 + 14, 10, 10);

        for (int i = 0; i < lines.length; i++) {
            Color color = i == 0 ? new Color(255, 221, 87) : i == 4 ? new Color(130, 230, 120) : Color.WHITE;
            shadowText(g, lines[i], 22, 32 + i * 20, color);
        }
    }

    private void drawHotbar(Graphics2D g) {
        int slot = 52;
        int startX = (getWidth() - HOTBAR.length * slot) / 2;
        int y = getHeight() - slot - 34;

        g.setColor(new Color(0, 0, 0, 160));
        g.fillRect(startX - 6, y - 6, HOTBAR.length * slot + 12, slot + 12);

        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 12));
        for (int i = 0; i < HOTBAR.length; i++) {
            int x = startX + i * slot;
            BlockFactory.getBlockType(HOTBAR[i]).draw(g, x + 8, y + 8, slot - 16);

            g.setStroke(new BasicStroke(i == selected ? 3 : 1));
            g.setColor(i == selected ? Color.WHITE : Color.GRAY);
            g.drawRect(x + 2, y + 2, slot - 4, slot - 4);
            shadowText(g, String.valueOf(i + 1), x + 6, y + 16, Color.WHITE);
        }

        String help = HOTBAR[selected] + "  |  LKM: buzish  PKM: qo'yish  1-4/g'ildirak: tanlash  R: yangi dunyo";
        int width = g.getFontMetrics().stringWidth(help);
        shadowText(g, help, (getWidth() - width) / 2, getHeight() - 12, Color.WHITE);
    }

    private void shadowText(Graphics2D g, String text, int x, int y, Color color) {
        g.setColor(new Color(0, 0, 0, 200));
        g.drawString(text, x + 2, y + 2);
        g.setColor(color);
        g.drawString(text, x, y);
    }

    private static String kb(long bytes) {
        return String.format("%.1f KB", bytes / 1024.0);
    }
}
