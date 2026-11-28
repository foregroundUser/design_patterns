package designPatterns.behavioral.command.remote;

public class NoCommand implements Command {
    @Override
    public void execute() {
        System.out.println("Bu tugmaga buyruq biriktirilmagan");
    }

    @Override
    public void undo() {
    }
}
