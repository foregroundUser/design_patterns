package smartcity.modules.transport;

public enum TrafficMode {
    NORMAL("Normal"),
    BLINKING_YELLOW("Sariq miltillash"),
    ALL_RED("Hammasi qizil");

    private final String title;

    TrafficMode(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }
}
