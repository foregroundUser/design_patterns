package designPatterns.behavioral.command.remote;

public class Tv {
    private boolean on;
    private int volume = 10;

    public void turnOn() {
        on = true;
        System.out.println("Televizor yoqildi");
    }

    public void turnOff() {
        on = false;
        System.out.println("Televizor o'chirildi");
    }

    public void setVolume(int volume) {
        this.volume = Math.max(0, Math.min(100, volume));
        System.out.println("Televizor ovozi: " + this.volume);
    }

    public int getVolume() {
        return volume;
    }

    public boolean isOn() {
        return on;
    }
}
