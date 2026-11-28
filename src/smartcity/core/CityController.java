package smartcity.core;

import smartcity.core.adapters.EnergyMeterAdapter;
import smartcity.core.adapters.ThirdPartyPowerMeter;
import smartcity.core.builders.TrafficLightBuilder;
import smartcity.core.factories.CameraCreator;
import smartcity.core.factories.LampCreator;
import smartcity.core.singleton.EventLog;
import smartcity.modules.device.Device;
import smartcity.modules.energy.EnergySystem;
import smartcity.modules.lighting.District;
import smartcity.modules.lighting.LightingSystem;
import smartcity.modules.lighting.Street;
import smartcity.modules.security.SecuritySystem;
import smartcity.modules.transport.TrafficMode;
import smartcity.modules.transport.TransportSystem;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Pattern: Singleton
 * Purpose: The city has exactly one central controller, so every part of the program
 * works with the same consistent city state.
 *
 * Pattern: Facade
 * Purpose: Hides four subsystems (lighting, transport, security, energy) behind simple
 * operations such as nightMode(). The UI never talks to the subsystems directly.
 */
public final class CityController implements CityOperations {
    private static final int LAMPS_PER_STREET = 2;
    private static final int ECO_BRIGHTNESS = 50;

    private static CityController instance;

    private LightingSystem lighting;
    private TransportSystem transport;
    private SecuritySystem security;
    private EnergySystem energy;
    private CityMode mode;

    private CityController() {
        init();
    }

    public static synchronized CityController getInstance() {
        if (instance == null) {
            instance = new CityController();
        }
        return instance;
    }

    public synchronized void reset() {
        init();
    }

    private void init() {
        lighting = createLighting();
        transport = createTransport();
        security = createSecurity();
        energy = new EnergySystem(new EnergyMeterAdapter(new ThirdPartyPowerMeter()));
        security.activateCameras();
        mode = CityMode.DAY;
    }

    private static LightingSystem createLighting() {
        LampCreator lamps = new LampCreator();
        LightingSystem system = new LightingSystem();
        system.addDistrict(createDistrict(lamps, "Chilonzor", "Bunyodkor", "Qatortol"));
        system.addDistrict(createDistrict(lamps, "Yunusobod", "Amir Temur", "Bodomzor"));
        return system;
    }

    private static District createDistrict(LampCreator lamps, String name, String... streets) {
        District district = new District(name);
        for (String streetName : streets) {
            Street street = new Street(streetName);
            for (int i = 0; i < LAMPS_PER_STREET; i++) {
                street.add(lamps.create(streetName));
            }
            district.add(street);
        }
        return district;
    }

    private static TransportSystem createTransport() {
        TransportSystem system = new TransportSystem();
        system.addTrafficLight(new TrafficLightBuilder("T-1")
                .location("Amir Temur / Bodomzor")
                .redDuration(30)
                .greenDuration(25)
                .withPedestrianButton()
                .build());
        system.addTrafficLight(new TrafficLightBuilder("T-2")
                .location("Bunyodkor / Qatortol")
                .redDuration(40)
                .greenDuration(35)
                .yellowDuration(4)
                .build());
        system.addTrafficLight(new TrafficLightBuilder("T-3")
                .location("Chilonzor metro")
                .withPedestrianButton()
                .build());
        return system;
    }

    private static SecuritySystem createSecurity() {
        CameraCreator cameras = new CameraCreator();
        SecuritySystem system = new SecuritySystem();
        system.addCamera(cameras.create("Chilonzor metro"));
        system.addCamera(cameras.create("Amir Temur xiyoboni"));
        system.addCamera(cameras.create("Yunusobod bozori"));
        return system;
    }

    LightingSystem lighting() {
        return lighting;
    }

    TransportSystem transport() {
        return transport;
    }

    SecuritySystem security() {
        return security;
    }

    EnergySystem energy() {
        return energy;
    }

    double currentConsumptionKwh() {
        List<Device> devices = new ArrayList<>();
        devices.addAll(lighting.getLamps());
        devices.addAll(transport.getTrafficLights());
        devices.addAll(security.getCameras());
        return energy.consumptionKwh(devices);
    }

    @Override
    public CityMode getMode() {
        return mode;
    }

    @Override
    public String getStatus() {
        return String.format(Locale.ROOT,
                "Rejim:          %s%n"
                        + "Chiroqlar:      %d/%d yoqiq%n"
                        + "Svetoforlar:    %d ta, %s%n"
                        + "Kameralar:      %d/%d faol%n"
                        + "Signalizatsiya: %s%n"
                        + "Sarf:           %.2f kWh/soat%n",
                mode.getTitle(),
                lighting.countLampsOn(), lighting.getLamps().size(),
                transport.getTrafficLights().size(), transport.getMode().getTitle(),
                security.countActiveCameras(), security.getCameras().size(),
                security.isAlarmOn() ? "YOQILGAN 🚨" : "o'chiq",
                currentConsumptionKwh());
    }

    @Override
    public List<String> getDistrictNames() {
        return lighting.getDistricts().stream().map(District::getName).toList();
    }

    @Override
    public String getLightingReport() {
        return lighting.render();
    }

    @Override
    public String getTrafficReport() {
        return transport.render();
    }

    @Override
    public String getSecurityReport() {
        return security.render();
    }

    @Override
    public String getEnergyReport() {
        return energy.report(lighting.getLamps(), transport.getTrafficLights(), security.getCameras());
    }

    @Override
    public List<String> getEventLog() {
        return EventLog.getInstance().getEntries();
    }

    @Override
    public void dayMode() {
        lighting.turnOffAll();
        lighting.setBrightness(100);
        transport.setMode(TrafficMode.NORMAL);
        security.clearAlarm();
        energy.setEcoMode(false);
        mode = CityMode.DAY;
    }

    @Override
    public void nightMode() {
        lighting.setBrightness(100);
        lighting.turnOnAll();
        transport.setMode(TrafficMode.BLINKING_YELLOW);
        security.activateCameras();
        energy.setEcoMode(false);
        mode = CityMode.NIGHT;
    }

    @Override
    public void ecoMode() {
        lighting.setBrightness(ECO_BRIGHTNESS);
        lighting.turnOnAll();
        transport.setMode(TrafficMode.NORMAL);
        energy.setEcoMode(true);
        mode = CityMode.ECO;
    }

    @Override
    public void emergencyMode() {
        lighting.setBrightness(100);
        lighting.turnOnAll();
        transport.setMode(TrafficMode.ALL_RED);
        security.activateCameras();
        security.triggerAlarm();
        energy.setEcoMode(false);
        mode = CityMode.EMERGENCY;
    }

    @Override
    public void turnOnDistrict(String name) {
        requireDistrict(name).turnOn();
    }

    @Override
    public void turnOffDistrict(String name) {
        requireDistrict(name).turnOff();
    }

    private District requireDistrict(String name) {
        return lighting.findDistrict(name)
                .orElseThrow(() -> new IllegalArgumentException("Tuman topilmadi: " + name));
    }

    @Override
    public void setBrightness(int percent) {
        lighting.setBrightness(percent);
    }

    @Override
    public void setTrafficMode(TrafficMode trafficMode) {
        transport.setMode(trafficMode);
    }

    @Override
    public void activateCameras() {
        security.activateCameras();
    }

    @Override
    public void deactivateCameras() {
        security.deactivateCameras();
    }

    @Override
    public void triggerAlarm() {
        security.triggerAlarm();
    }

    @Override
    public void clearAlarm() {
        security.clearAlarm();
    }
}
