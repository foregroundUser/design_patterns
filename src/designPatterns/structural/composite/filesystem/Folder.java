package designPatterns.structural.composite.filesystem;

import java.util.ArrayList;
import java.util.List;

public class Folder implements FileSystem {
    private final String name;
    private final List<FileSystem> items = new ArrayList<>();

    public Folder(String name) {
        this.name = name;
    }

    public void add(FileSystem item) {
        items.add(item);
    }

    public void remove(FileSystem item) {
        items.remove(item);
    }

    @Override
    public void show(String indent) {
        System.out.println(indent + "+ " + name);
        for (FileSystem item : items) {
            item.show(indent + "    ");
        }
    }
}
