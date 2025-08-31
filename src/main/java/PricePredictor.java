import java.util.*;
import java.util.stream.Collectors;

public class PricePredictor {

    // Made the analysis method non-static to be called on an instance
    // Changed parameter from TreeMap to Map for flexibility
    // Added Asset name parameter for clearer output
    public void analyzeAssetPrices(Asset asset, int daysBack) {
        Map<Date, Double> priceData = asset.getPriceHistory(); // Get prices from the asset
        String assetName = asset.getName();

        System.out.println("Analyzing: " + assetName);

        if (priceData == null || priceData.size() < 2) {
            System.out.println("Not enough data to analyze for " + assetName + ".");
            System.out.println("-----------------------------");
            return;
        }

        // Use TreeMap to ensure data is sorted by date for analysis
        TreeMap<Date, Double> sortedPriceData = new TreeMap<>(priceData);

        // Filter data for the specified time range (daysBack)
        TreeMap<Date, Double> filteredData = new TreeMap<>();
        if (daysBack > 0 && !sortedPriceData.isEmpty()) {
            Date lastDate = sortedPriceData.lastKey();
            Calendar cal = Calendar.getInstance();
            cal.setTime(lastDate);
            cal.add(Calendar.DATE, -daysBack);
            Date startDate = cal.getTime();
            
            // Get the portion of the map from startDate onwards
            filteredData.putAll(sortedPriceData.tailMap(startDate, true));
        } else {
            // If daysBack is 0 or less, use all data
            filteredData.putAll(sortedPriceData);
        }
        
        if (filteredData.size() < 2) {
            System.out.println("Not enough data in the selected time range (" + daysBack + " days) for " + assetName + ".");
             System.out.println("-----------------------------");
            return;
        }

        List<Date> dates = new ArrayList<>(filteredData.keySet());
        List<Double> prices = new ArrayList<>(filteredData.values());

        // --- Calculations --- 
        double sum = 0;
        for (double price : prices) sum += price;
        double avg = sum / prices.size();

        double variance = 0;
        for (double price : prices) variance += Math.pow(price - avg, 2);
        double stdDev = Math.sqrt(variance / prices.size());

        // Linear Regression Calculation
        List<Long> x = new ArrayList<>(); // Time variable (days since first date in filtered range)
        List<Double> y = prices; // Price variable
        long baseTime = dates.get(0).getTime(); // Milliseconds of the first date

        for (Date date : dates) {
            // Calculate days difference from the first date in the filtered set
            long days = (date.getTime() - baseTime) / (1000 * 60 * 60 * 24);
            x.add(days);
        }

        double xMean = x.stream().mapToLong(Long::longValue).average().orElse(0);
        double yMean = avg; // Already calculated

        double numerator = 0;   // Sum of products of deviations
        double denominator = 0; // Sum of squared deviations of x
        for (int i = 0; i < x.size(); i++) {
            numerator += (x.get(i) - xMean) * (y.get(i) - yMean);
            denominator += Math.pow(x.get(i) - xMean, 2);
        }

        // Slope (beta1) of the regression line
        double slope = (denominator == 0) ? 0 : numerator / denominator;

        // Percentage Change Calculation
        double firstPrice = prices.get(0);
        double lastPrice = prices.get(prices.size() - 1);
        double percentChange = (firstPrice == 0) ? 0 : ((lastPrice - firstPrice) / firstPrice) * 100;

        // Min and Max Price
        double minPrice = Collections.min(prices);
        double maxPrice = Collections.max(prices);

        // --- Output --- 
        System.out.printf("Analysis Period: %d days%n", daysBack > 0 ? daysBack : (int)((dates.get(dates.size()-1).getTime() - dates.get(0).getTime()) / (1000 * 60 * 60 * 24)) + 1);
        System.out.printf("Average Price: %.2f%n", avg);
        System.out.printf("Standard Deviation (Volatility): %.2f%n", stdDev);
        System.out.printf("Linear Regression Slope (Trend): %.6f%n", slope);
        System.out.printf("Period Percentage Change: %.2f%%%n", percentChange);
        System.out.printf("Period Minimum Price: %.2f%n", minPrice);
        System.out.printf("Period Maximum Price: %.2f%n", maxPrice);
        System.out.println("-----------------------------");
    }

    // Method to analyze a list of assets, as called from Main
    public void predictPrices(List<Asset> assets) {
        // Default analysis period (e.g., 30 days)
        int analysisDays = 30; 
        
        if (assets == null || assets.isEmpty()) {
            System.out.println("No assets provided for analysis.");
            return;
        }

        for (Asset asset : assets) {
            analyzeAssetPrices(asset, analysisDays);
        }
    }
    
    // Overloaded method to allow specifying analysis period
    public void predictPrices(List<Asset> assets, int daysBack) {
        if (assets == null || assets.isEmpty()) {
            System.out.println("No assets provided for analysis.");
            return;
        }
        
        for (Asset asset : assets) {
            analyzeAssetPrices(asset, daysBack);
        }
    }
    
    // New method to analyze a single asset and return analysis results as a map
    // This will be used by the UI to display results
    public Map<String, Object> analyzeAssetForUI(Asset asset, int daysBack) {
        Map<String, Object> results = new HashMap<>();
        Map<Date, Double> priceData = asset.getPriceHistory();
        
        results.put("assetName", asset.getName());
        
        if (priceData == null || priceData.size() < 2) {
            results.put("error", "Not enough data to analyze");
            return results;
        }
        
        // Use TreeMap to ensure data is sorted by date for analysis
        TreeMap<Date, Double> sortedPriceData = new TreeMap<>(priceData);
        
        // Filter data for the specified time range (daysBack)
        TreeMap<Date, Double> filteredData = new TreeMap<>();
        if (daysBack > 0 && !sortedPriceData.isEmpty()) {
            Date lastDate = sortedPriceData.lastKey();
            Calendar cal = Calendar.getInstance();
            cal.setTime(lastDate);
            cal.add(Calendar.DATE, -daysBack);
            Date startDate = cal.getTime();
            
            // Get the portion of the map from startDate onwards
            filteredData.putAll(sortedPriceData.tailMap(startDate, true));
        } else {
            // If daysBack is 0 or less, use all data
            filteredData.putAll(sortedPriceData);
        }
        
        if (filteredData.size() < 2) {
            results.put("error", "Not enough data in the selected time range");
            return results;
        }
        
        List<Date> dates = new ArrayList<>(filteredData.keySet());
        List<Double> prices = new ArrayList<>(filteredData.values());
        
        // --- Calculations --- 
        double sum = 0;
        for (double price : prices) sum += price;
        double avg = sum / prices.size();
        
        double variance = 0;
        for (double price : prices) variance += Math.pow(price - avg, 2);
        double stdDev = Math.sqrt(variance / prices.size());
        
        // Linear Regression Calculation
        List<Long> x = new ArrayList<>();
        List<Double> y = prices;
        long baseTime = dates.get(0).getTime();
        
        for (Date date : dates) {
            long days = (date.getTime() - baseTime) / (1000 * 60 * 60 * 24);
            x.add(days);
        }
        
        double xMean = x.stream().mapToLong(Long::longValue).average().orElse(0);
        double yMean = avg;
        
        double numerator = 0;
        double denominator = 0;
        for (int i = 0; i < x.size(); i++) {
            numerator += (x.get(i) - xMean) * (y.get(i) - yMean);
            denominator += Math.pow(x.get(i) - xMean, 2);
        }
        
        double slope = (denominator == 0) ? 0 : numerator / denominator;
        
        double firstPrice = prices.get(0);
        double lastPrice = prices.get(prices.size() - 1);
        double percentChange = (firstPrice == 0) ? 0 : ((lastPrice - firstPrice) / firstPrice) * 100;
        
        double minPrice = Collections.min(prices);
        double maxPrice = Collections.max(prices);
        
        // Calculate daily price change (for the most recent day)
        double dailyChange = 0.0;
        if (prices.size() >= 2) {
            double previousDayPrice = prices.get(prices.size() - 2);
            double currentDayPrice = prices.get(prices.size() - 1);
            dailyChange = currentDayPrice - previousDayPrice;
        }
        
        // Store results in the map
        results.put("analysisPeriod", daysBack);
        results.put("averagePrice", avg);
        results.put("standardDeviation", stdDev);
        results.put("slope", slope);
        results.put("percentChange", percentChange);
        results.put("minPrice", minPrice);
        results.put("maxPrice", maxPrice);
        results.put("trend", percentChange >= 0 ? "↑" : "↓");
        results.put("graphData", new ArrayList<>(prices)); // For graph display
        results.put("dailyChange", dailyChange); // Add daily price change
        
        return results;
    }
    
    // Get available timeframes for UI dropdowns
    public static Map<String, Integer> getAvailableTimeframes() {
        Map<String, Integer> timeframes = new LinkedHashMap<>();
        timeframes.put("1 Day", 1);
        timeframes.put("1 Week", 7);
        timeframes.put("1 Month", 30);
        timeframes.put("6 Months", 180);
        timeframes.put("1 Year", 365);
        timeframes.put("5 Years", 1825);
        return timeframes;
    }
}
