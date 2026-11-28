package smartcity.core;

public enum CityMode {
    DAY("Kunduzgi ☀️"),
    NIGHT("Tungi 🌙"),
    ECO("Energiya tejash 🌱"),
    EMERGENCY("Favqulodda 🚨");

    private final String title;

    CityMode(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }
}
