package smartcity.modules.lighting;

public class Street extends LightingGroup {
    public Street(String name) {
        super(name);
    }

    @Override
    protected String label() {
        return "Ko'cha";
    }
}
