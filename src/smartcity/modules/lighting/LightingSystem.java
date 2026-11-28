package smartcity.modules.lighting;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LightingSystem {
    private final List<District> districts = new ArrayList<>();

    public void addDistrict(District district) {
        districts.add(district);
    }

    public List<District> getDistricts() {
        return List.copyOf(districts);
    }

    public Optional<District> findDistrict(String name) {
        return districts.stream()
                .filter(district -> district.getName().equalsIgnoreCase(name.trim()))
                .findFirst();
    }

    public void turnOnAll() {
        districts.forEach(District::turnOn);
    }

    public void turnOffAll() {
        districts.forEach(District::turnOff);
    }

    public void setBrightness(int percent) {
        districts.forEach(district -> district.setBrightness(percent));
    }

    public List<Lamp> getLamps() {
        return districts.stream()
                .flatMap(district -> district.getLamps().stream())
                .toList();
    }

    public long countLampsOn() {
        return getLamps().stream().filter(Lamp::isOn).count();
    }

    public String render() {
        StringBuilder out = new StringBuilder();
        districts.forEach(district -> district.render(out, ""));
        return out.toString();
    }
}
