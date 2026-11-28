package designPatterns.behavioral.command.remote;

public class TvVolumeUpCommand implements Command {
    private static final int STEP = 5;
    private final Tv tv;
    private int previousVolume;

    public TvVolumeUpCommand(Tv tv) {
        this.tv = tv;
    }

    @Override
    public void execute() {
        previousVolume = tv.getVolume();
        tv.setVolume(previousVolume + STEP);
    }

    @Override
    public void undo() {
        tv.setVolume(previousVolume);
    }
}
