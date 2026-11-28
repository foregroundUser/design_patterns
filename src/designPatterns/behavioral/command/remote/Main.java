package designPatterns.behavioral.command.remote;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        Tv tv = new Tv();
        AirConditioner ac = new AirConditioner();

        RemoteControl remote = new RemoteControl(8);
        remote.setCommand(0, "TV yoqish", new TvOnCommand(tv));
        remote.setCommand(1, "TV o'chirish", new TvOffCommand(tv));
        remote.setCommand(2, "Ovoz +", new TvVolumeUpCommand(tv));
        remote.setCommand(3, "Ovoz -", new TvVolumeDownCommand(tv));
        remote.setCommand(4, "Konditsioner yoqish", new AcOnCommand(ac));
        remote.setCommand(5, "Konditsioner 18°C", new AcSetTemperatureCommand(ac, 18));
        remote.setCommand(6, "Kino rejimi", new MacroCommand(List.of(
                new TvOnCommand(tv),
                new TvVolumeUpCommand(tv),
                new AcOnCommand(ac),
                new AcSetTemperatureCommand(ac, 22)
        )));

        remote.printButtons();

        remote.press(0);
        remote.press(2);
        remote.press(2);
        remote.pressUndo();
        remote.press(4);
        remote.press(5);
        remote.pressUndo();
        remote.press(7);
        remote.press(1);

        remote.press(6);
        remote.pressUndo();
    }
}
