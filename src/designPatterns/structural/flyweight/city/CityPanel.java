package designPatterns.structural.flyweight.city;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.geom.AffineTransform;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class CityPanel extends JPanel {
    static final int TILE = 32;
    private static final int WIDTH = 1280;
    private static final int HEIGHT = 720;
    private static final int MINI = 170;
    private static final double DAY_LENGTH = 240;
    private static final String[] TRAFFIC = {"Sedan", "Sedan", "Taxi", "Sport", "Van"};
    private static final Font BIG = new Font(Font.MONOSPACED, Font.BOLD, 26);
    private static final Font FONT = new Font(Font.MONOSPACED, Font.BOLD, 15);
    private static final Font SMALL = new Font(Font.MONOSPACED, Font.BOLD, 12);
    private static final Color GOLD = new Color(255, 214, 80);
    private static final Color MONEY = new Color(120, 230, 110);

    private static final class Popup {
        final String text;
        final Color color;
        final double x;
        final double y;
        double age;

        Popup(String text, Color color, double x, double y) {
            this.text = text;
            this.color = color;
            this.x = x;
            this.y = y;
        }
    }

    private final CityMap map;
    private final Random random = new Random();
    private final List<Car> cars = new ArrayList<>();
    private final List<Ped> peds = new ArrayList<>();
    private final List<double[]> cash = new ArrayList<>();
    private final List<Popup> popups = new ArrayList<>();
    private final List<double[]> lights = new ArrayList<>();
    private final Set<Integer> keys = new HashSet<>();
    private final Set<Integer> justPressed = new HashSet<>();
    private final BufferedImage lightMap = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_ARGB);
    private final BufferedImage minimap = new BufferedImage(MINI, MINI, BufferedImage.TYPE_INT_RGB);
    private final BufferedImage playerSprite = Sprites.ped(new Color(255, 140, 30), new Color(30, 20, 15));
    private final Timer timer = new Timer(15, e -> tick());

    private double px = 2.5;
    private double py = 6.5;
    private double playerAngle;
    private Car vehicle;
    private int money = 250;
    private int wanted;
    private double escapeTime;
    private double bustTime;
    private Mission mission;
    private double time = DAY_LENGTH * 10 / 24;
    private double camX;
    private double camY;
    private double minimapTimer;
    private String message = "";
    private double messageTime;
    private double titleTime = 10;
    private boolean showFlyweight = true;
    private int visibleTiles;
    private long lastFrame;
    private double fps = 60;
    private double clock;

    public CityPanel(long seed) {
        map = new CityMap(seed);
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setFocusable(true);
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (keys.add(e.getKeyCode())) {
                    justPressed.add(e.getKeyCode());
                }
                titleTime = Math.min(titleTime, 0.4);
            }

            @Override
            public void keyReleased(KeyEvent e) {
                keys.remove(e.getKeyCode());
            }
        });
    }

    public void start() {
        camX = px * TILE - WIDTH / 2.0;
        camY = py * TILE - HEIGHT / 2.0;
        lastFrame = System.nanoTime();
        timer.start();
    }

    // ---------------------------------------------------------------- update

    private void tick() {
        long now = System.nanoTime();
        double raw = (now - lastFrame) / 1e9;
        double dt = Math.min(raw, 1 / 30.0);
        lastFrame = now;
        fps += (1 / Math.max(raw, 1e-4) - fps) * 0.05;
        clock += dt;
        time += dt * (down(KeyEvent.VK_T) ? 30 : 1);
        titleTime -= dt;
        messageTime -= dt;

        if (justPressed.contains(KeyEvent.VK_E) || justPressed.contains(KeyEvent.VK_ENTER)) {
            enterOrExit();
        }
        if (justPressed.contains(KeyEvent.VK_F)) {
            showFlyweight = !showFlyweight;
        }
        justPressed.clear();

        updatePlayer(dt);
        updateCars(dt);
        updatePeds(dt);
        updatePolice(dt);
        updateCash();
        updateMission(dt);
        popups.removeIf(p -> (p.age += dt) > 1.4);

        double lead = vehicle == null ? 0 : 6;
        double targetX = (px + (vehicle == null ? 0 : vehicle.vx * lead / 10)) * TILE - WIDTH / 2.0;
        double targetY = (py + (vehicle == null ? 0 : vehicle.vy * lead / 10)) * TILE - HEIGHT / 2.0;
        camX += (targetX - camX) * Math.min(1, dt * 5);
        camY += (targetY - camY) * Math.min(1, dt * 5);

        minimapTimer -= dt;
        if (minimapTimer <= 0) {
            minimapTimer = 0.25;
            redrawMinimap();
        }
        repaint();
    }

    private boolean down(int... codes) {
        for (int code : codes) {
            if (keys.contains(code)) {
                return true;
            }
        }
        return false;
    }

    private void updatePlayer(double dt) {
        double ix = (down(KeyEvent.VK_D, KeyEvent.VK_RIGHT) ? 1 : 0) - (down(KeyEvent.VK_A, KeyEvent.VK_LEFT) ? 1 : 0);
        double iy = (down(KeyEvent.VK_S, KeyEvent.VK_DOWN) ? 1 : 0) - (down(KeyEvent.VK_W, KeyEvent.VK_UP) ? 1 : 0);

        if (vehicle != null) {
            double throttle = vehicle.health > 0 ? -iy : 0;
            double impact = vehicle.drive(map, dt, throttle, ix, down(KeyEvent.VK_SPACE));
            if (impact > 5) {
                vehicle.health = Math.max(0, vehicle.health - impact * 1.5);
                popup("BAM!", Color.WHITE, vehicle.x, vehicle.y);
                if (vehicle.health == 0) {
                    say("Mashina buzildi! E bilan tushing");
                }
            }
            px = vehicle.x;
            py = vehicle.y;
            return;
        }

        double length = Math.hypot(ix, iy);
        if (length == 0) {
            return;
        }
        double speed = down(KeyEvent.VK_SHIFT) ? 6 : 3.6;
        double nx = px + ix / length * speed * dt;
        double ny = py + iy / length * speed * dt;
        if (!Car.circleHitsSolid(map, nx, py, 0.25)) {
            px = nx;
        }
        if (!Car.circleHitsSolid(map, px, ny, 0.25)) {
            py = ny;
        }
        playerAngle = Math.atan2(iy, ix);
    }

    private void enterOrExit() {
        if (vehicle != null) {
            double side = vehicle.angle - Math.PI / 2;
            for (int attempt = 0; attempt < 2; attempt++, side += Math.PI) {
                double ox = vehicle.x + Math.cos(side) * 0.9;
                double oy = vehicle.y + Math.sin(side) * 0.9;
                if (!Car.circleHitsSolid(map, ox, oy, 0.25)) {
                    px = ox;
                    py = oy;
                    break;
                }
            }
            vehicle.hasDriver = false;
            vehicle = null;
            return;
        }

        Car nearest = null;
        double best = 1.7;
        for (Car car : cars) {
            double d = Math.hypot(car.x - px, car.y - py);
            if (d < best) {
                best = d;
                nearest = car;
            }
        }
        if (nearest == null) {
            return;
        }
        if (nearest.hasDriver) {
            // the driver jumps out and runs away
            Ped driver = new Ped(PedFactory.get(PedFactory.NAMES[random.nextInt(PedFactory.NAMES.length)]), nearest.x, nearest.y + 0.8, Car.SOUTH);
            driver.scare(random.nextInt(4));
            peds.add(driver);
            addWanted(nearest.police ? 2 : 1, nearest.police ? "Politsiya mashinasini o'g'irladingiz!" : "Mashina o'g'irlandi!");
        }
        nearest.traffic = false;
        nearest.hasDriver = true;
        vehicle = nearest;
        say(nearest.type.getName() + " - W/S gaz/tormoz, A/D rul, Space drift");
    }

    private void updateCars(double dt) {
        cars.removeIf(car -> car != vehicle && Math.hypot(car.x - px, car.y - py) > 44);
        int traffic = 0;
        for (Car car : cars) {
            if (!car.police) {
                traffic++;
            }
        }
        for (int i = traffic; i < 28; i++) {
            spawnCar(TRAFFIC[random.nextInt(TRAFFIC.length)], false);
        }

        for (Car car : cars) {
            if (car == vehicle) {
                continue;
            }
            if (car.police && car.hasDriver && wanted > 0) {
                car.chase(map, dt, px, py);
            } else if (car.traffic) {
                car.followLane(map, dt, blockedAhead(car), random);
            } else {
                car.drive(map, dt, 0, 0, true);
            }
        }

        for (int i = 0; i < cars.size(); i++) {
            for (int j = i + 1; j < cars.size(); j++) {
                collide(cars.get(i), cars.get(j));
            }
        }
    }

    private boolean blockedAhead(Car car) {
        double fx = Math.cos(car.angle);
        double fy = Math.sin(car.angle);
        for (Car other : cars) {
            if (other != car && isAhead(fx, fy, other.x - car.x, other.y - car.y, 2.3, 0.75)) {
                return true;
            }
        }
        for (Ped ped : peds) {
            if (isAhead(fx, fy, ped.x - car.x, ped.y - car.y, 1.6, 0.6)) {
                return true;
            }
        }
        return vehicle == null && isAhead(fx, fy, px - car.x, py - car.y, 1.8, 0.6);
    }

    private static boolean isAhead(double fx, double fy, double dx, double dy, double reach, double width) {
        double along = dx * fx + dy * fy;
        double across = Math.abs(dx * fy - dy * fx);
        return along > 0 && along < reach && across < width;
    }

    private void collide(Car a, Car b) {
        double dx = b.x - a.x;
        double dy = b.y - a.y;
        double d = Math.hypot(dx, dy);
        if (d >= Car.RADIUS * 2 || d == 0 || (a.traffic && b.traffic)) {
            return;
        }
        double nx = dx / d;
        double ny = dy / d;
        double push = (Car.RADIUS * 2 - d) / 2;
        a.x -= nx * push;
        a.y -= ny * push;
        b.x += nx * push;
        b.y += ny * push;

        double va = a.vx * nx + a.vy * ny;
        double vb = b.vx * nx + b.vy * ny;
        double closing = va - vb;
        if (closing <= 0) {
            return;
        }
        a.vx += (vb - va) * nx * 0.7;
        a.vy += (vb - va) * ny * 0.7;
        b.vx += (va - vb) * nx * 0.7;
        b.vy += (va - vb) * ny * 0.7;

        if (closing > 2.5) {
            a.traffic = false;
            b.traffic = false;
        }
        if ((a == vehicle || b == vehicle) && closing > 3) {
            Car other = a == vehicle ? b : a;
            vehicle.health = Math.max(0, vehicle.health - closing * 2);
            popup("BAM!", Color.WHITE, other.x, other.y);
            if (other.police && wanted < 5) {
                addWanted(1, "Politsiyani urib yubordingiz!");
            }
        }
    }

    private void spawnCar(String typeName, boolean police) {
        for (int attempt = 0; attempt < 10; attempt++) {
            double a = random.nextDouble() * Math.PI * 2;
            double r = police ? 22 + random.nextDouble() * 6 : 16 + random.nextDouble() * 16;
            int blockX = Math.floorDiv((int) (px + Math.cos(a) * r), CityMap.BLOCK);
            int blockY = Math.floorDiv((int) (py + Math.sin(a) * r), CityMap.BLOCK);
            int dir = random.nextInt(4);
            double along = 3 + random.nextDouble() * 9;
            boolean vertical = dir == Car.NORTH || dir == Car.SOUTH;
            double x = blockX * CityMap.BLOCK + (vertical ? CityMap.laneOffset(dir) : along);
            double y = blockY * CityMap.BLOCK + (vertical ? along : CityMap.laneOffset(dir));

            if (Math.hypot(x - px, y - py) < 14 || occupied(x, y)) {
                continue;
            }
            Car car = Car.traffic(CarFactory.get(typeName), x, y, dir);
            if (police) {
                car.traffic = false;
                car.police = true;
                car.angle = Math.atan2(py - y, px - x);
            }
            cars.add(car);
            return;
        }
    }

    private boolean occupied(double x, double y) {
        for (Car car : cars) {
            if (Math.hypot(car.x - x, car.y - y) < 2.5) {
                return true;
            }
        }
        return false;
    }

    private void updatePeds(double dt) {
        peds.removeIf(ped -> Math.hypot(ped.x - px, ped.y - py) > 40);
        for (int i = peds.size(); i < 34; i++) {
            double[] spot = randomWalkway(12, 28);
            if (spot != null) {
                String name = PedFactory.NAMES[random.nextInt(PedFactory.NAMES.length)];
                peds.add(new Ped(PedFactory.get(name), spot[0], spot[1], random.nextInt(4)));
            }
        }

        for (Ped ped : peds) {
            ped.update(map, dt, random);
            for (Car car : cars) {
                double dx = ped.x - car.x;
                double dy = ped.y - car.y;
                double d = Math.hypot(dx, dy);
                double speed = car.speed();
                if (d < 2.2 && speed > 5 && car == vehicle) {
                    ped.scare(awayDir(dx, dy));
                }
                if (d < 0.62 && speed > 1.5) {
                    ped.x += dx / Math.max(d, 0.01) * 0.5;
                    ped.y += dy / Math.max(d, 0.01) * 0.5;
                    ped.scare(awayDir(dx, dy));
                    if (car == vehicle && !ped.knocked) {
                        ped.knocked = true;
                        addWanted(1, "Piyodani urib yubordingiz! Ehtiyot bo'ling");
                    }
                }
            }
        }
    }

    private static int awayDir(double dx, double dy) {
        if (Math.abs(dx) > Math.abs(dy)) {
            return dx > 0 ? Car.EAST : Car.WEST;
        }
        return dy > 0 ? Car.SOUTH : Car.NORTH;
    }

    private void updatePolice(double dt) {
        int chasing = 0;
        double nearest = Double.MAX_VALUE;
        for (Car car : cars) {
            if (car.police && car.hasDriver && car != vehicle) {
                chasing++;
                nearest = Math.min(nearest, Math.hypot(car.x - px, car.y - py));
            }
        }
        if (wanted == 0) {
            bustTime = 0;
            return;
        }
        for (int i = chasing; i < Math.min(6, wanted * 2); i++) {
            spawnCar("Police", true);
        }

        double mySpeed = vehicle == null ? 0 : vehicle.speed();
        bustTime = nearest < 1.5 && mySpeed < 1.2 ? bustTime + dt : Math.max(0, bustTime - dt);
        if (bustTime > 1.6) {
            int fine = money * 3 / 10;
            money -= fine;
            wanted = 0;
            bustTime = 0;
            if (vehicle != null) {
                enterOrExit();
            }
            say("QO'LGA TUSHDINGIZ!  Jarima: -$" + fine);
            return;
        }

        escapeTime = nearest > 18 ? escapeTime + dt : 0;
        if (escapeTime > 9) {
            escapeTime = 0;
            wanted--;
            say(wanted == 0 ? "Politsiyadan qutuldingiz!" : "Qidiruv kamaydi");
        }
    }

    private void addWanted(int stars, String text) {
        wanted = Math.min(5, wanted + stars);
        escapeTime = 0;
        say(text);
    }

    private void updateCash() {
        cash.removeIf(c -> Math.hypot(c[0] - px, c[1] - py) > 45);
        while (cash.size() < 14) {
            double[] spot = randomWalkway(8, 30);
            if (spot == null) {
                break;
            }
            cash.add(new double[]{spot[0], spot[1], 20 + random.nextInt(9) * 10});
        }
        cash.removeIf(c -> {
            if (Math.hypot(c[0] - px, c[1] - py) > 0.9) {
                return false;
            }
            money += (int) c[2];
            popup("+$" + (int) c[2], MONEY, c[0], c[1]);
            return true;
        });
    }

    private void updateMission(double dt) {
        if (mission == null) {
            mission = newMission();
            say("Yangi topshiriq: " + mission.title);
            return;
        }
        if (mission.pickedUp) {
            mission.timeLeft -= dt;
            if (mission.timeLeft <= 0) {
                say("Vaqt tugadi! Topshiriq bajarilmadi");
                mission = null;
                return;
            }
        }
        if (Math.hypot(mission.targetX() - px, mission.targetY() - py) > 1.3) {
            return;
        }
        if (!mission.pickedUp) {
            mission.pickedUp = true;
            say("Yuk olindi! Vaqt ketdi - manzilga shoshiling");
        } else {
            int bonus = (int) (mission.timeLeft * 4);
            money += mission.reward + bonus;
            popup("+$" + (mission.reward + bonus), GOLD, px, py);
            say("Topshiriq bajarildi!  +$" + mission.reward + "  bonus +$" + bonus);
            mission = null;
        }
    }

    private Mission newMission() {
        int b = CityMap.BLOCK;
        int pickBlockX = Math.floorDiv((int) px, b) + random.nextInt(5) - 2;
        int pickBlockY = Math.floorDiv((int) py, b) + random.nextInt(5) - 2;
        int dropBlockX = pickBlockX + (random.nextBoolean() ? 1 : -1) * (2 + random.nextInt(4));
        int dropBlockY = pickBlockY + (random.nextBoolean() ? 1 : -1) * (1 + random.nextInt(4));
        return new Mission(Mission.TITLES[random.nextInt(Mission.TITLES.length)],
                pickBlockX * b + 2.5, pickBlockY * b + 4 + random.nextInt(8) + 0.5,
                dropBlockX * b + 2.5, dropBlockY * b + 4 + random.nextInt(8) + 0.5);
    }

    private double[] randomWalkway(double min, double max) {
        for (int attempt = 0; attempt < 20; attempt++) {
            double a = random.nextDouble() * Math.PI * 2;
            double r = min + random.nextDouble() * (max - min);
            int tx = (int) Math.floor(px + Math.cos(a) * r);
            int ty = (int) Math.floor(py + Math.sin(a) * r);
            if (map.tileAt(tx, ty).isWalkway()) {
                return new double[]{tx + 0.5, ty + 0.5};
            }
        }
        return null;
    }

    private void say(String text) {
        message = text;
        messageTime = 3.5;
    }

    private void popup(String text, Color color, double x, double y) {
        popups.add(new Popup(text, color, x, y));
    }

    private double hour() {
        return (time / DAY_LENGTH * 24) % 24;
    }

    private double daylight() {
        return Math.max(0, Math.min(1, Math.sin((hour() - 6) / 12 * Math.PI) * 1.6 + 0.3));
    }

    // ---------------------------------------------------------------- drawing

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics;
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int ox = (int) Math.floor(camX);
        int oy = (int) Math.floor(camY);
        double night = 1 - daylight();
        lights.clear();

        drawGround(g, ox, oy, night);
        drawCash(g, ox, oy);
        drawMissionMarker(g, ox, oy);
        for (Ped ped : peds) {
            drawSprite(g, ped.type.getSprite(), ped.x, ped.y, ped.angle(), 1.6, ox, oy);
        }
        for (Car car : cars) {
            drawCar(g, car, ox, oy, night);
        }
        if (vehicle == null) {
            drawSprite(g, playerSprite, px, py, playerAngle, 1.8, ox, oy);
            lights.add(new double[]{px * TILE - ox, py * TILE - oy, 2.5 * TILE, 0});
        }
        drawLighting(g, night);
        drawPopups(g, ox, oy);
        drawHud(g);
        if (titleTime > 0) {
            drawTitle(g);
        }
    }

    private void drawGround(Graphics2D g, int ox, int oy, double night) {
        int x0 = Math.floorDiv(ox, TILE);
        int y0 = Math.floorDiv(oy, TILE);
        int x1 = Math.floorDiv(ox + WIDTH, TILE);
        int y1 = Math.floorDiv(oy + HEIGHT, TILE);
        visibleTiles = (x1 - x0 + 1) * (y1 - y0 + 1);

        for (int ty = y0 - 1; ty <= y1; ty++) {
            for (int tx = x0; tx <= x1; tx++) {
                TileType tile = map.tileAt(tx, ty);
                int sx = tx * TILE - ox;
                int sy = ty * TILE - oy;
                tile.draw(g, sx, sy, TILE);
                if (tile.getLight() > 0) {
                    lights.add(new double[]{sx + TILE / 2.0, sy + TILE / 2.0, tile.getLight() * TILE, 1});
                }
            }
        }

        // front walls under each building make the flat map look three-dimensional
        for (int ty = y0 - 1; ty <= y1; ty++) {
            for (int tx = x0; tx <= x1; tx++) {
                TileType tile = map.tileAt(tx, ty);
                if (!tile.isBuilding() || map.tileAt(tx, ty + 1).isBuilding()) {
                    continue;
                }
                int sx = tx * TILE - ox;
                int sy = (ty + 1) * TILE - oy;
                g.setColor(tile.getMapColor().darker());
                g.fillRect(sx, sy, TILE, 12);
                boolean lit = map.hash(tx, ty, 9) < 0.55;
                g.setColor(night > 0.4 ? (lit ? new Color(255, 214, 120) : new Color(30, 36, 48)) : new Color(130, 160, 190));
                g.fillRect(sx + 5, sy + 3, 8, 6);
                g.fillRect(sx + 19, sy + 3, 8, 6);
                if (night > 0.4 && lit) {
                    lights.add(new double[]{sx + TILE / 2.0, sy + 6, TILE * 1.1, 1});
                }
            }
        }
    }

    private void drawCash(Graphics2D g, int ox, int oy) {
        g.setFont(SMALL);
        for (double[] c : cash) {
            int sx = (int) (c[0] * TILE) - ox;
            int sy = (int) (c[1] * TILE) - oy + (int) (Math.sin(clock * 4 + c[0]) * 3);
            g.setColor(new Color(0, 0, 0, 80));
            g.fillOval(sx - 8, sy + 4, 16, 6);
            g.setColor(new Color(60, 170, 70));
            g.fillRoundRect(sx - 9, sy - 6, 18, 11, 3, 3);
            g.setColor(new Color(200, 255, 190));
            g.drawString("$", sx - 3, sy + 3);
        }
    }

    private void drawMissionMarker(Graphics2D g, int ox, int oy) {
        if (mission == null) {
            return;
        }
        int sx = (int) (mission.targetX() * TILE) - ox;
        int sy = (int) (mission.targetY() * TILE) - oy;
        Color color = mission.pickedUp ? new Color(90, 230, 110) : GOLD;
        int pulse = (int) (Math.sin(clock * 5) * 5);
        g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 70));
        g.fillOval(sx - 22 - pulse, sy - 22 - pulse, 44 + pulse * 2, 44 + pulse * 2);
        g.setStroke(new BasicStroke(3));
        g.setColor(color);
        g.drawOval(sx - 16, sy - 16, 32, 32);
        g.fillPolygon(new int[]{sx - 8, sx + 8, sx}, new int[]{sy - 38 + pulse, sy - 38 + pulse, sy - 24 + pulse}, 3);
    }

    private void drawCar(Graphics2D g, Car car, int ox, int oy, double night) {
        drawSprite(g, car.type.getSprite(), car.x, car.y, car.angle, 1, ox, oy);
        int sx = (int) (car.x * TILE) - ox;
        int sy = (int) (car.y * TILE) - oy;
        double fx = Math.cos(car.angle);
        double fy = Math.sin(car.angle);

        if (car.police && car.hasDriver) {
            boolean blink = wanted > 0 && (int) (clock * 6) % 2 == 0;
            AffineTransform old = g.getTransform();
            g.translate(sx, sy);
            g.rotate(car.angle);
            g.setColor(blink ? new Color(255, 40, 40) : new Color(40, 90, 255));
            g.fillRect(-2, -6, 4, 6);
            g.setColor(blink ? new Color(40, 90, 255) : new Color(255, 40, 40));
            g.fillRect(-2, 0, 4, 6);
            g.setTransform(old);
            if (wanted > 0) {
                lights.add(new double[]{sx, sy, TILE * 2.2, blink ? 2 : 3});
            }
        }
        if (car.health < 35) {
            g.setColor(new Color(60, 60, 60, 140));
            int puff = (int) (clock * 20) % 10;
            g.fillOval(sx - 6 - puff / 2, sy - 14 - puff, 12 + puff, 12 + puff);
        }
        if (night > 0.3 && car.hasDriver) {
            lights.add(new double[]{sx + fx * TILE * 1.8, sy + fy * TILE * 1.8, TILE * 2.0, 4});
        }
    }

    private void drawSprite(Graphics2D g, BufferedImage sprite, double x, double y, double angle, double scale, int ox, int oy) {
        AffineTransform old = g.getTransform();
        g.translate(x * TILE - ox, y * TILE - oy);
        g.rotate(angle);
        g.scale(scale, scale);
        g.drawImage(sprite, -sprite.getWidth() / 2, -sprite.getHeight() / 2, null);
        g.setTransform(old);
    }

    private void drawLighting(Graphics2D g, double night) {
        double darkness = night * 0.8;
        if (darkness < 0.03) {
            return;
        }
        Graphics2D light = lightMap.createGraphics();
        light.setComposite(AlphaComposite.Src);
        light.setColor(new Color(4, 8, 24, (int) (darkness * 255)));
        light.fillRect(0, 0, WIDTH, HEIGHT);
        light.setComposite(AlphaComposite.DstOut);
        for (double[] l : lights) {
            float r = (float) l[2];
            light.setPaint(new RadialGradientPaint(new Point2D.Double(l[0], l[1]), r, new float[]{0f, 0.5f, 1f},
                    new Color[]{Color.BLACK, new Color(0, 0, 0, 190), new Color(0, 0, 0, 0)}));
            light.fillOval((int) (l[0] - r), (int) (l[1] - r), (int) (r * 2), (int) (r * 2));
        }
        light.dispose();
        g.drawImage(lightMap, 0, 0, null);

        Color[] tints = {new Color(255, 200, 140), new Color(255, 190, 90), new Color(255, 40, 40), new Color(40, 90, 255), new Color(255, 250, 200)};
        for (double[] l : lights) {
            Color c = tints[(int) l[3]];
            float r = (float) (l[2] * 0.7);
            g.setPaint(new RadialGradientPaint(new Point2D.Double(l[0], l[1]), r, new float[]{0f, 1f},
                    new Color[]{new Color(c.getRed(), c.getGreen(), c.getBlue(), (int) (55 * darkness + (l[3] >= 2 ? 40 : 0))), new Color(c.getRed(), c.getGreen(), c.getBlue(), 0)}));
            g.fillOval((int) (l[0] - r), (int) (l[1] - r), (int) (r * 2), (int) (r * 2));
        }
    }

    private void drawPopups(Graphics2D g, int ox, int oy) {
        g.setFont(BIG);
        for (Popup p : popups) {
            int alpha = (int) (255 * Math.max(0, 1 - p.age / 1.4));
            int sx = (int) (p.x * TILE) - ox - g.getFontMetrics().stringWidth(p.text) / 2;
            int sy = (int) (p.y * TILE) - oy - (int) (p.age * 40) - 10;
            g.setColor(new Color(0, 0, 0, alpha));
            g.drawString(p.text, sx + 2, sy + 2);
            g.setColor(new Color(p.color.getRed(), p.color.getGreen(), p.color.getBlue(), alpha));
            g.drawString(p.text, sx, sy);
        }
    }

    private void drawHud(Graphics2D g) {
        g.setFont(BIG);
        text(g, String.format("$%,d", money), 22, 42, MONEY);
        for (int i = 0; i < 5; i++) {
            boolean on = i < wanted;
            boolean flash = on && escapeTime < 0.1 && (int) (clock * 4) % 2 == 0;
            star(g, 34 + i * 30, 70, on ? (flash ? Color.WHITE : GOLD) : new Color(0, 0, 0, 90));
        }
        int h = (int) hour();
        int m = (int) ((hour() - h) * 60);
        g.setFont(FONT);
        text(g, String.format("%02d:%02d", h, m), 22, 108, Color.WHITE);

        if (vehicle != null) {
            g.setFont(BIG);
            text(g, String.format("%3d km/soat", (int) (vehicle.speed() * 12)), WIDTH - 230, HEIGHT - 52, Color.WHITE);
            g.setColor(new Color(0, 0, 0, 140));
            g.fillRect(WIDTH - 230, HEIGHT - 38, 180, 10);
            g.setColor(vehicle.health > 35 ? MONEY : new Color(240, 80, 60));
            g.fillRect(WIDTH - 230, HEIGHT - 38, (int) (180 * vehicle.health / 100), 10);
        } else {
            for (Car car : cars) {
                if (Math.hypot(car.x - px, car.y - py) < 1.7) {
                    g.setFont(FONT);
                    String hint = "[E] " + car.type.getName() + " ga o'tirish";
                    text(g, hint, (WIDTH - g.getFontMetrics().stringWidth(hint)) / 2, HEIGHT / 2 + 60, Color.WHITE);
                    break;
                }
            }
        }

        if (mission != null) {
            g.setFont(FONT);
            String step = mission.pickedUp
                    ? String.format("Manzilga yetkaz  (%d s)", (int) mission.timeLeft)
                    : "Yukni olish uchun sariq belgiga bor";
            panel(g, 14, 124, 400, 56);
            text(g, mission.title + "  $" + mission.reward, 26, 146, GOLD);
            text(g, step, 26, 168, mission.pickedUp && mission.timeLeft < 15 ? new Color(255, 110, 90) : Color.WHITE);
            drawArrow(g);
        }

        drawMinimap(g);
        if (showFlyweight) {
            drawFlyweight(g);
        }

        if (messageTime > 0) {
            g.setFont(BIG);
            int w = g.getFontMetrics().stringWidth(message);
            int alpha = (int) (255 * Math.min(1, messageTime));
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha / 255f));
            panel(g, (WIDTH - w) / 2 - 16, 26, w + 32, 44);
            text(g, message, (WIDTH - w) / 2, 58, Color.WHITE);
            g.setComposite(AlphaComposite.SrcOver);
        }

        g.setFont(SMALL);
        text(g, "WASD: yurish/haydash  E: mashinaga o'tirish  Shift: yugurish  Space: drift  F: flyweight  T: vaqt", 14, HEIGHT - 10, new Color(220, 220, 220));
    }

    private void drawArrow(Graphics2D g) {
        double dx = mission.targetX() - px;
        double dy = mission.targetY() - py;
        double distance = Math.hypot(dx, dy);
        double angle = Math.atan2(dy, dx);
        int cx = WIDTH / 2 + (int) (Math.cos(angle) * 90);
        int cy = HEIGHT / 2 + (int) (Math.sin(angle) * 90);

        AffineTransform old = g.getTransform();
        g.translate(cx, cy);
        g.rotate(angle);
        g.setColor(new Color(0, 0, 0, 120));
        g.fillPolygon(new int[]{16, -8, -2, -8}, new int[]{2, -9, 2, 13}, 4);
        g.setColor(mission.pickedUp ? new Color(90, 230, 110) : GOLD);
        g.fillPolygon(new int[]{14, -10, -4, -10}, new int[]{0, -11, 0, 11}, 4);
        g.setTransform(old);
        g.setFont(SMALL);
        text(g, (int) distance + " m", cx - 14, cy + 28, Color.WHITE);
    }

    private void redrawMinimap() {
        int scale = 2;
        int span = MINI / scale;
        int left = (int) Math.floor(px) - span / 2;
        int top = (int) Math.floor(py) - span / 2;
        Graphics2D g = minimap.createGraphics();
        for (int y = 0; y < span; y++) {
            for (int x = 0; x < span; x++) {
                g.setColor(map.tileAt(left + x, top + y).getMapColor());
                g.fillRect(x * scale, y * scale, scale, scale);
            }
        }
        g.dispose();
    }

    private void drawMinimap(Graphics2D g) {
        int mx = WIDTH - MINI - 16;
        int my = 16;
        int scale = 2;
        g.setColor(new Color(0, 0, 0, 160));
        g.fillRect(mx - 4, my - 4, MINI + 8, MINI + 8);
        g.drawImage(minimap, mx, my, null);
        java.awt.Shape clip = g.getClip();
        g.clipRect(mx, my, MINI, MINI);

        double cx = mx + MINI / 2.0;
        double cy = my + MINI / 2.0;
        for (double[] c : cash) {
            g.setColor(MONEY);
            g.fillRect((int) (cx + (c[0] - px) * scale) - 1, (int) (cy + (c[1] - py) * scale) - 1, 3, 3);
        }
        for (Car car : cars) {
            if (car.police && car.hasDriver && car != vehicle) {
                g.setColor((int) (clock * 6) % 2 == 0 ? Color.RED : Color.BLUE);
                g.fillOval((int) (cx + (car.x - px) * scale) - 3, (int) (cy + (car.y - py) * scale) - 3, 7, 7);
            }
        }
        g.setClip(clip);

        if (mission != null) {
            double tx = Math.max(mx + 4, Math.min(mx + MINI - 4, cx + (mission.targetX() - px) * scale));
            double ty = Math.max(my + 4, Math.min(my + MINI - 4, cy + (mission.targetY() - py) * scale));
            g.setColor(mission.pickedUp ? new Color(90, 230, 110) : GOLD);
            g.fillOval((int) tx - 5, (int) ty - 5, 10, 10);
        }
        g.setColor(Color.WHITE);
        g.fillOval((int) cx - 4, (int) cy - 4, 8, 8);
        g.setColor(Color.BLACK);
        g.drawOval((int) cx - 4, (int) cy - 4, 8, 8);
    }

    private void drawFlyweight(Graphics2D g) {
        int carBytes = 32 * 18 * 4;
        int pedBytes = 12 * 12 * 4;
        long without = (long) visibleTiles * 16 * 16 * 4 + (long) cars.size() * carBytes + (long) peds.size() * pedBytes;
        long with = TileFactory.totalImageBytes() + (long) CarFactory.count() * carBytes + (long) PedFactory.count() * pedBytes;
        String[] lines = {
                "FLYWEIGHT  [F]",
                String.format("Ekrandagi plitkalar: %4d -> TileType: %d", visibleTiles, TileFactory.count()),
                String.format("Mashinalar:          %4d -> CarType:  %d", cars.size(), CarFactory.count()),
                String.format("Piyodalar:           %4d -> PedType:  %d", peds.size(), PedFactory.count()),
                String.format("Rasmlar: flyweight'siz %.0f KB, bilan %.0f KB", without / 1024.0, with / 1024.0),
                "Xarita saqlanmaydi: plitka = f(x, y)",
                String.format("FPS: %.0f", fps)
        };
        g.setFont(SMALL);
        int top = HEIGHT - 34 - lines.length * 17;
        panel(g, 14, top - 18, 410, lines.length * 17 + 12);
        for (int i = 0; i < lines.length; i++) {
            text(g, lines[i], 24, top + i * 17, i == 0 ? GOLD : i == 4 ? MONEY : Color.WHITE);
        }
    }

    private void drawTitle(Graphics2D g) {
        float alpha = (float) Math.min(1, titleTime / 0.4);
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        g.setColor(new Color(8, 10, 20, 225));
        g.fillRect(0, 0, WIDTH, HEIGHT);

        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 96));
        String title = "SHAHAR";
        int w = g.getFontMetrics().stringWidth(title);
        text(g, title, (WIDTH - w) / 2, 250, GOLD);
        g.setFont(BIG);
        String sub = "cheksiz ko'chalar";
        text(g, sub, (WIDTH - g.getFontMetrics().stringWidth(sub)) / 2, 300, Color.WHITE);

        g.setFont(FONT);
        String[] help = {
                "WASD - yurish va haydash        E - mashinaga o'tirish / tushish",
                "Space - drift (qo'l tormozi)     Shift - yugurish",
                "Pul tering, topshiriqlarni bajaring, politsiyadan qoching!",
                "",
                "Boshlash uchun istalgan tugmani bosing"
        };
        for (int i = 0; i < help.length; i++) {
            int lw = g.getFontMetrics().stringWidth(help[i]);
            text(g, help[i], (WIDTH - lw) / 2, 380 + i * 28, i == help.length - 1 && (int) (clock * 2) % 2 == 0 ? GOLD : new Color(210, 210, 220));
        }
        g.setComposite(AlphaComposite.SrcOver);
    }

    private void star(Graphics2D g, int cx, int cy, Color color) {
        Polygon star = new Polygon();
        for (int i = 0; i < 10; i++) {
            double r = i % 2 == 0 ? 12 : 5;
            double a = -Math.PI / 2 + i * Math.PI / 5;
            star.addPoint(cx + (int) (Math.cos(a) * r), cy + (int) (Math.sin(a) * r));
        }
        g.setColor(new Color(0, 0, 0, 150));
        g.translate(2, 2);
        g.fillPolygon(star);
        g.translate(-2, -2);
        g.setColor(color);
        g.fillPolygon(star);
    }

    private void panel(Graphics2D g, int x, int y, int w, int h) {
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRoundRect(x, y, w, h, 10, 10);
    }

    private void text(Graphics2D g, String text, int x, int y, Color color) {
        g.setColor(new Color(0, 0, 0, 200));
        g.drawString(text, x + 2, y + 2);
        g.setColor(color);
        g.drawString(text, x, y);
    }
}
