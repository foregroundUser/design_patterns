package smartcity.ui;

import smartcity.core.CityController;
import smartcity.core.auth.AuthService;
import smartcity.core.auth.Permission;
import smartcity.core.auth.User;
import smartcity.core.proxy.AccessDeniedException;
import smartcity.core.proxy.CityAccessProxy;
import smartcity.modules.transport.TrafficMode;

import java.io.InputStream;
import java.io.PrintStream;
import java.util.List;
import java.util.Scanner;

public class ConsoleMenu {
    private record MenuItem(String key, String section, String title, Permission permission, Runnable action) {
    }

    private final Scanner scanner;
    private final PrintStream out;
    private final AuthService auth = new AuthService();
    private final List<MenuItem> items;
    private CityAccessProxy city;
    private boolean running = true;

    public ConsoleMenu(InputStream in, PrintStream out) {
        this.scanner = new Scanner(in);
        this.out = out;
        this.items = List.of(
                new MenuItem("1", "Shahar", "Shahar holati", Permission.VIEW_STATUS,
                        () -> out.print(city.getStatus())),
                new MenuItem("2", "Rejimlar", "Kunduzgi rejim", Permission.CHANGE_MODE,
                        () -> done(city::dayMode, "Kunduzgi rejim yoqildi")),
                new MenuItem("3", "Rejimlar", "Tungi rejim", Permission.CHANGE_MODE,
                        () -> done(city::nightMode, "Tungi rejim yoqildi")),
                new MenuItem("4", "Rejimlar", "Energiya tejash rejimi", Permission.CHANGE_MODE,
                        () -> done(city::ecoMode, "Energiya tejash rejimi yoqildi")),
                new MenuItem("5", "Rejimlar", "Favqulodda rejim", Permission.EMERGENCY,
                        () -> done(city::emergencyMode, "Favqulodda rejim yoqildi")),
                new MenuItem("6", "Yoritish", "Chiroqlar xaritasi", Permission.VIEW_STATUS,
                        () -> out.print(city.getLightingReport())),
                new MenuItem("7", "Yoritish", "Tumanni yoqish", Permission.CONTROL_LIGHTING,
                        () -> chooseDistrict(true)),
                new MenuItem("8", "Yoritish", "Tumanni o'chirish", Permission.CONTROL_LIGHTING,
                        () -> chooseDistrict(false)),
                new MenuItem("9", "Yoritish", "Yorqinlikni sozlash", Permission.CONTROL_LIGHTING,
                        this::chooseBrightness),
                new MenuItem("10", "Transport", "Svetoforlar", Permission.VIEW_STATUS,
                        () -> out.print(city.getTrafficReport())),
                new MenuItem("11", "Transport", "Svetofor rejimini o'zgartirish", Permission.CONTROL_TRAFFIC,
                        this::chooseTrafficMode),
                new MenuItem("12", "Xavfsizlik", "Kameralar holati", Permission.CONTROL_SECURITY,
                        () -> out.print(city.getSecurityReport())),
                new MenuItem("13", "Xavfsizlik", "Kameralarni yoqish", Permission.CONTROL_SECURITY,
                        () -> done(city::activateCameras, "Kameralar yoqildi")),
                new MenuItem("14", "Xavfsizlik", "Kameralarni o'chirish", Permission.CONTROL_SECURITY,
                        () -> done(city::deactivateCameras, "Kameralar o'chirildi")),
                new MenuItem("15", "Xavfsizlik", "Signalizatsiyani yoqish", Permission.EMERGENCY,
                        () -> done(city::triggerAlarm, "Signalizatsiya yoqildi")),
                new MenuItem("16", "Xavfsizlik", "Signalizatsiyani o'chirish", Permission.EMERGENCY,
                        () -> done(city::clearAlarm, "Signalizatsiya o'chirildi")),
                new MenuItem("17", "Energiya", "Energiya hisoboti", Permission.VIEW_ENERGY,
                        () -> out.print(city.getEnergyReport())),
                new MenuItem("18", "Tizim", "Hodisalar jurnali", Permission.VIEW_LOGS,
                        this::showEventLog),
                new MenuItem("19", "Tizim", "Foydalanuvchini almashtirish", null,
                        this::login));
    }

    public void start() {
        out.println("==========================================");
        out.println("          🏙  SmartCity System");
        out.println("==========================================");
        login();
        while (running) {
            printMenu();
            String choice = readLine("Tanlang: ");
            if (choice == null) {
                break;
            }
            handle(choice.trim());
        }
        out.println("Xayr! 👋");
    }

    private void login() {
        out.println();
        out.println("Foydalanuvchilar: admin/admin123, operator/op123, mehmon uchun bo'sh qoldiring");
        while (running) {
            String username = readLine("Login: ");
            if (username == null) {
                return;
            }
            username = username.trim();
            if (username.isEmpty()) {
                connect(auth.guest());
                return;
            }
            String password = readLine("Parol: ");
            if (password == null) {
                return;
            }
            var user = auth.login(username, password.trim());
            if (user.isPresent()) {
                connect(user.get());
                return;
            }
            out.println("❌ Login yoki parol noto'g'ri, qaytadan urinib ko'ring");
        }
    }

    private void connect(User user) {
        city = new CityAccessProxy(CityController.getInstance(), user);
        out.println("✅ Xush kelibsiz, " + user);
    }

    private void printMenu() {
        User user = city.getUser();
        out.println();
        out.println("========== Foydalanuvchi: " + user + " ==========");
        String section = "";
        for (MenuItem item : items) {
            if (!isVisible(item, user)) {
                continue;
            }
            if (!item.section().equals(section)) {
                section = item.section();
                out.println("--- " + section + " ---");
            }
            out.printf("%3s. %s%n", item.key(), item.title());
        }
        out.println("  0. Chiqish");
    }

    private static boolean isVisible(MenuItem item, User user) {
        return item.permission() == null || user.getRole().has(item.permission());
    }

    private void handle(String choice) {
        if (choice.equals("0")) {
            running = false;
            return;
        }
        MenuItem item = items.stream().filter(i -> i.key().equals(choice)).findFirst().orElse(null);
        if (item == null) {
            out.println("⚠️ Bunday band yo'q: " + choice);
            return;
        }
        out.println();
        try {
            item.action().run();
        } catch (AccessDeniedException e) {
            out.println("❌ " + e.getMessage());
        } catch (IllegalArgumentException | IllegalStateException e) {
            out.println("⚠️ " + e.getMessage());
        }
    }

    private void done(Runnable operation, String message) {
        operation.run();
        out.println("✅ " + message);
    }

    private void chooseDistrict(boolean turnOn) {
        List<String> districts = city.getDistrictNames();
        for (int i = 0; i < districts.size(); i++) {
            out.printf("  %d. %s%n", i + 1, districts.get(i));
        }
        Integer index = readInt("Tuman raqami: ", 1, districts.size());
        if (index == null) {
            return;
        }
        String name = districts.get(index - 1);
        if (turnOn) {
            done(() -> city.turnOnDistrict(name), name + " tumani yoqildi");
        } else {
            done(() -> city.turnOffDistrict(name), name + " tumani o'chirildi");
        }
    }

    private void chooseBrightness() {
        Integer percent = readInt("Yorqinlik (0-100): ", 0, 100);
        if (percent != null) {
            done(() -> city.setBrightness(percent), "Yorqinlik " + percent + "% ga o'rnatildi");
        }
    }

    private void chooseTrafficMode() {
        TrafficMode[] modes = TrafficMode.values();
        for (int i = 0; i < modes.length; i++) {
            out.printf("  %d. %s%n", i + 1, modes[i].getTitle());
        }
        Integer index = readInt("Rejim raqami: ", 1, modes.length);
        if (index != null) {
            TrafficMode mode = modes[index - 1];
            done(() -> city.setTrafficMode(mode), "Svetoforlar: " + mode.getTitle());
        }
    }

    private void showEventLog() {
        List<String> entries = city.getEventLog();
        if (entries.isEmpty()) {
            out.println("Jurnal bo'sh");
        }
        entries.forEach(out::println);
    }

    private String readLine(String prompt) {
        out.print(prompt);
        if (!scanner.hasNextLine()) {
            running = false;
            return null;
        }
        return scanner.nextLine();
    }

    private Integer readInt(String prompt, int min, int max) {
        while (true) {
            String line = readLine(prompt);
            if (line == null) {
                return null;
            }
            try {
                int value = Integer.parseInt(line.trim());
                if (value >= min && value <= max) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
            }
            out.printf("⚠️ %d dan %d gacha raqam kiriting%n", min, max);
        }
    }
}
