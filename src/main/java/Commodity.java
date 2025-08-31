import java.util.Date;
import java.util.Map;

public class Commodity extends Asset {
    // Constructor now takes name and the pre-loaded price map
    public Commodity(String name, Map<Date, Double> prices) {
        super(name, prices);
    }

    // Specific methods for Commodity can be added here if needed in the future
    // For now, it inherits all functionality from Asset
}
