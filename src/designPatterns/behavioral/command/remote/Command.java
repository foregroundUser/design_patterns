package designPatterns.behavioral.command.remote;

public interface Command {
    void execute();

    void undo();
}
