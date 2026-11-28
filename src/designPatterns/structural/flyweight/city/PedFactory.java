package designPatterns.structural.flyweight.city;

import java.awt.Color;
import java.util.HashMap;
import java.util.Map;

public class PedFactory {
    static final String[] NAMES = {"Student", "Ofisxodim", "Sportchi", "Sotuvchi", "Turist", "Nafaqaxo'r"};
    private static final Map<String, PedType> pedTypes = new HashMap<>();

    public static PedType get(String name) {
        PedType type = pedTypes.get(name);

        if (type == null) {
            type = switch (name) {
                case "Student" -> new PedType(name, Sprites.ped(new Color(60, 140, 220), new Color(40, 30, 20)), 1.6);
                case "Ofisxodim" -> new PedType(name, Sprites.ped(new Color(40, 40, 50), new Color(20, 20, 20)), 1.4);
                case "Sportchi" -> new PedType(name, Sprites.ped(new Color(230, 70, 60), new Color(90, 60, 30)), 2.4);
                case "Sotuvchi" -> new PedType(name, Sprites.ped(new Color(240, 200, 60), new Color(60, 40, 20)), 1.3);
                case "Turist" -> new PedType(name, Sprites.ped(new Color(80, 190, 120), new Color(200, 170, 90)), 1.2);
                case "Nafaqaxo'r" -> new PedType(name, Sprites.ped(new Color(150, 110, 170), new Color(210, 210, 210)), 0.9);
                default -> throw new IllegalArgumentException("Noma'lum piyoda: " + name);
            };
            pedTypes.put(name, type);
            System.out.println("[PedFactory] Yangi PedType yaratildi: " + name);
        }

        return type;
    }

    public static int count() {
        return pedTypes.size();
    }
}
