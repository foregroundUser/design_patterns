package smartcity.modules.lighting;

import java.util.ArrayList;
import java.util.List;

/**
 * Pattern: Composite (Composite)
 * Purpose: A container that holds lamps or other groups and forwards every command
 * to its children, so a district or a street is controlled exactly like a single lamp.
 */
public abstract class LightingGroup implements LightingComponent {
    private final String name;
    private final List<LightingComponent> children = new ArrayList<>();

    protected LightingGroup(String name) {
        this.name = name;
    }

    protected abstract String label();

    public void add(LightingComponent component) {
        children.add(component);
    }

    public void remove(LightingComponent component) {
        children.remove(component);
    }

    public List<LightingComponent> getChildren() {
        return List.copyOf(children);
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public void turnOn() {
        children.forEach(LightingComponent::turnOn);
    }

    @Override
    public void turnOff() {
        children.forEach(LightingComponent::turnOff);
    }

    @Override
    public void setBrightness(int percent) {
        children.forEach(child -> child.setBrightness(percent));
    }

    @Override
    public List<Lamp> getLamps() {
        return children.stream()
                .flatMap(child -> child.getLamps().stream())
                .toList();
    }

    @Override
    public void render(StringBuilder out, String indent) {
        out.append(indent).append("+ ").append(label()).append(": ").append(name).append('\n');
        children.forEach(child -> child.render(out, indent + "    "));
    }
}
