package smartcity.modules.energy;

import smartcity.modules.device.Device;

import java.util.List;
import java.util.Locale;

public class EnergySystem {
    private final EnergyMonitor monitor;
    private boolean ecoMode;

    public EnergySystem(EnergyMonitor monitor) {
        this.monitor = monitor;
    }

    public double consumptionKwh(List<? extends Device> devices) {
        return monitor.getHourlyConsumptionKwh(devices);
    }

    public boolean isEcoMode() {
        return ecoMode;
    }

    public void setEcoMode(boolean ecoMode) {
        this.ecoMode = ecoMode;
    }

    public String report(List<? extends Device> lighting, List<? extends Device> transport,
                         List<? extends Device> security) {
        double lightingKwh = consumptionKwh(lighting);
        double transportKwh = consumptionKwh(transport);
        double securityKwh = consumptionKwh(security);
        return String.format(Locale.ROOT,
                "Yoritish:    %6.2f kWh/soat%n"
                        + "Transport:   %6.2f kWh/soat%n"
                        + "Xavfsizlik:  %6.2f kWh/soat%n"
                        + "-----------------------------%n"
                        + "Jami:        %6.2f kWh/soat%n"
                        + "Tejash rejimi: %s%n",
                lightingKwh, transportKwh, securityKwh,
                lightingKwh + transportKwh + securityKwh,
                ecoMode ? "yoqilgan 🌱" : "o'chiq");
    }
}
