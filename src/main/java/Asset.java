import java.util.Date;
import java.util.Map;
import java.util.TreeMap;

public abstract class Asset {
    protected String name;
    protected Map<Date, Double> prices; // Stores historical price data

    // Constructor updated to accept name and loaded price map
    public Asset(String name, Map<Date, Double> prices) {
        this.name = name;
        // Ensure the map is mutable and sorted (TreeMap)
        this.prices = (prices != null) ? new TreeMap<>(prices) : new TreeMap<>();
    }

    public String getName() {
        return name;
    }

    public Map<Date, Double> getPriceHistory() {
        // Return a copy to prevent external modification
        return new TreeMap<>(this.prices);
    }

    // Add a method to add or update a single price point (optional, useful for future updates)
    public void addOrUpdatePrice(Date date, double price) {
        this.prices.put(date, price);
    }

    // toString method for basic representation
    @Override
    public String toString() {
        return "Asset{" +
               "name=\'" + name + "\', " +
               "dataPoints=" + prices.size() +
               "}";
    }
    
    // Abstract method placeholder if specific asset types need custom logic beyond basic data holding
    // For now, loading is handled by FileManager, analysis by PricePredictor
    // public abstract void performTypeSpecificAction(); 
}
