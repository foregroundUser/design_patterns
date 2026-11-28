package designPatterns.structural.flyweight.city;

import java.awt.Color;
import java.util.HashMap;
import java.util.Map;

public class CarFactory {
    private static final Map<String, CarType> carTypes = new HashMap<>();

    public static CarType get(String name) {
        CarType type = carTypes.get(name);

        if (type == null) {
            // maxSpeed and cruise are in tiles per second
            type = switch (name) {
                case "Sedan" -> new CarType(name, Sprites.car(new Color(60, 110, 200), "sedan"), 14, 9, 2.6, 0.02, 4.0);
                case "Sport" -> new CarType(name, Sprites.car(new Color(210, 40, 40), "sport"), 20, 14, 3.0, 0.05, 5.0);
                case "Taxi" -> new CarType(name, Sprites.car(new Color(245, 196, 40), "taxi"), 13, 8, 2.6, 0.02, 4.0);
                case "Van" -> new CarType(name, Sprites.car(new Color(230, 230, 225), "van"), 10, 6, 2.0, 0.01, 3.2);
                case "Police" -> new CarType(name, Sprites.car(new Color(245, 245, 245), "police"), 17, 12, 2.9, 0.03, 4.5);
                default -> throw new IllegalArgumentException("Noma'lum mashina: " + name);
            };
            carTypes.put(name, type);
            System.out.println("[CarFactory] Yangi CarType yaratildi: " + name);
        }

        return type;
    }

    public static int count() {
        return carTypes.size();
    }
}
