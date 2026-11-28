package designPatterns.behavioral.command.remote;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;

public class RemoteControl {
    private final Command[] buttons;
    private final String[] labels;
    private final Deque<Command> history = new ArrayDeque<>();

    public RemoteControl(int buttonCount) {
        buttons = new Command[buttonCount];
        labels = new String[buttonCount];
        Arrays.fill(buttons, new NoCommand());
        Arrays.fill(labels, "bo'sh");
    }

    public void setCommand(int slot, String label, Command command) {
        buttons[slot] = command;
        labels[slot] = label;
    }

    public void press(int slot) {
        System.out.println("\n[" + slot + "] \"" + labels[slot] + "\" tugmasi bosildi");
        Command command = buttons[slot];
        command.execute();
        if (!(command instanceof NoCommand)) {
            history.push(command);
        }
    }

    public void pressUndo() {
        System.out.println("\n[UNDO] tugmasi bosildi");
        if (history.isEmpty()) {
            System.out.println("Bekor qilinadigan amal yo'q");
            return;
        }
        history.pop().undo();
    }

    public void printButtons() {
        System.out.println("===== PULT =====");
        for (int i = 0; i < buttons.length; i++) {
            System.out.println("[" + i + "] " + labels[i]);
        }
        System.out.println("================");
    }
}
