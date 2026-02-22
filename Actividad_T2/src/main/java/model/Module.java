package model;

public record Module(int id, String name) {
    @Override public String toString() { return name; }
}
