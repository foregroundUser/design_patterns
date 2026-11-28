package designPatterns.structural.composite.filesystem;

public interface FileSystem {
    void show(String indent);

    default void show() {
        show("");
    }
}
