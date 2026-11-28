package smartcity.core.builders;

import smartcity.modules.transport.TrafficLight;

/**
 * Pattern: Builder
 * Purpose: A traffic light has many settings (location, three durations, pedestrian button).
 * The builder sets them step by step with readable names, applies defaults
 * and validates everything before the object is created.
 */
public class TrafficLightBuilder {
    private final String id;
    private String location;
    private int redSeconds = 30;
    private int greenSeconds = 25;
    private int yellowSeconds = 5;
    private boolean pedestrianButton;

    public TrafficLightBuilder(String id) {
        this.id = id;
    }

    public TrafficLightBuilder location(String location) {
        this.location = location;
        return this;
    }

    public TrafficLightBuilder redDuration(int seconds) {
        this.redSeconds = positive(seconds, "Qizil");
        return this;
    }

    public TrafficLightBuilder greenDuration(int seconds) {
        this.greenSeconds = positive(seconds, "Yashil");
        return this;
    }

    public TrafficLightBuilder yellowDuration(int seconds) {
        this.yellowSeconds = positive(seconds, "Sariq");
        return this;
    }

    public TrafficLightBuilder withPedestrianButton() {
        this.pedestrianButton = true;
        return this;
    }

    public TrafficLight build() {
        if (location == null || location.isBlank()) {
            throw new IllegalStateException("Svetofor " + id + " uchun joylashuv ko'rsatilmagan");
        }
        return new TrafficLight(id, location, redSeconds, greenSeconds, yellowSeconds, pedestrianButton);
    }

    private static int positive(int seconds, String color) {
        if (seconds <= 0) {
            throw new IllegalArgumentException(color + " chiroq vaqti musbat bo'lishi kerak: " + seconds);
        }
        return seconds;
    }
}
