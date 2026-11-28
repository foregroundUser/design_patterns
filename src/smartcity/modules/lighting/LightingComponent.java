package smartcity.modules.lighting;

import java.util.List;

/**
 * Pattern: Composite (Component)
 * Purpose: Common interface for a single lamp and for groups of lamps (streets, districts),
 * so the whole lighting hierarchy can be controlled with a single call.
 */
public interface LightingComponent {
    String getName();

    void turnOn();

    void turnOff();

    void setBrightness(int percent);

    List<Lamp> getLamps();

    void render(StringBuilder out, String indent);
}
