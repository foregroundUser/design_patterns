package smartcity.modules.lighting;

public class District extends LightingGroup {
    public District(String name) {
        super(name);
    }

    @Override
    protected String label() {
        return "Tuman";
    }
}
