package smartcity.core.adapters;

/**
 * Pattern: Adapter (Adaptee)
 * Purpose: Simulates an external vendor library that cannot be modified.
 * It works with a raw array of loads and returns whole watts,
 * which does not match the city's EnergyMonitor interface.
 */
public class ThirdPartyPowerMeter {
    public int measureTotalWatts(double[] loadsInWatts) {
        double total = 0;
        for (double load : loadsInWatts) {
            total += load;
        }
        return (int) Math.round(total);
    }
}
