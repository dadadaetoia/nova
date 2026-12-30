package dev.nova;

public class Module {
    public final String name;
    public int key;
    public boolean on;
    boolean wasDown;

    Module(String name, int key) {
        this.name = name;
        this.key = key;
    }
}
