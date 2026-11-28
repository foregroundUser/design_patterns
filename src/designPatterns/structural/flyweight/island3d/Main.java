package designPatterns.structural.flyweight.island3d;

import com.jme3.system.AppSettings;

import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) throws Exception {
        // On macOS the OpenGL window must live on the process' first thread,
        // so if we were started without -XstartOnFirstThread we restart ourselves with it
        if (needsFirstThread()) {
            System.exit(relaunch(args));
        }

        long seed = args.length > 0 ? Long.parseLong(args[0]) : System.currentTimeMillis();
        System.out.println("Orol seed: " + seed);

        AppSettings settings = new AppSettings(true);
        settings.setTitle("Flyweight Island 3D");
        settings.setResolution(1280, 720);
        settings.setSamples(4);
        settings.setVSync(true);
        settings.setGammaCorrection(true);

        IslandGame game = new IslandGame(seed);
        game.setSettings(settings);
        game.setShowSettings(false);
        game.setPauseOnLostFocus(false);
        game.start();
    }

    private static boolean needsFirstThread() {
        boolean mac = System.getProperty("os.name").toLowerCase().contains("mac");
        return mac && System.getenv("JAVA_STARTED_ON_FIRST_THREAD_" + ProcessHandle.current().pid()) == null;
    }

    private static int relaunch(String[] args) throws Exception {
        List<String> command = new ArrayList<>();
        command.add(ProcessHandle.current().info().command().orElse("java"));
        command.add("-XstartOnFirstThread");
        command.add("--enable-native-access=ALL-UNNAMED");
        command.add("-cp");
        command.add(System.getProperty("java.class.path"));
        command.add(Main.class.getName());
        command.addAll(List.of(args));
        return new ProcessBuilder(command).inheritIO().start().waitFor();
    }
}
