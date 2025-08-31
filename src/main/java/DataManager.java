import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.io.IOException;
import java.text.ParseException;
import java.util.LinkedHashMap;

// Enhanced DataManager to integrate with backend analytics
public class DataManager {

    // Static lists to store user's assets
    private static final List<InvestedAsset> investedAssets = new ArrayList<>();
    private static final List<String> interestedAssets = new ArrayList<>(); // Store names or unique identifiers
    
    // Backend integration components
    private static FileManager fileManager;
    private static PricePredictor pricePredictor;
    
    // Available assets from backend
    private static Map<String, Commodity> availableCommodities = new HashMap<>();
    private static Map<String, Currency> availableCurrencies = new HashMap<>();
    private static Map<String, Index> availableIndices = new HashMap<>();
    
    // Timeframes for analysis
    private static Map<String, Integer> timeframes;
    
    // Initialize the data manager with backend components
    static {
        try {
            fileManager = new FileManager();
            pricePredictor = new PricePredictor();
            
            // Load available assets
            loadAvailableAssets();
            
            // Get timeframes from PricePredictor
            timeframes = PricePredictor.getAvailableTimeframes();
            
        } catch (Exception e) {
            System.err.println("Error initializing DataManager: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // Load available assets from backend
    private static void loadAvailableAssets() {
        try {
            // Load commodities
            loadCommodity("gold");
            loadCommodity("silver");
            loadCommodity("platinum");
            
            // Load currencies
            loadCurrency("usd_pkr");
            loadCurrency("usd_aed");
            
            // Load indices
            loadIndex("sandp500");
            
        } catch (Exception e) {
            System.err.println("Error loading assets: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // Helper methods to load specific asset types
    private static void loadCommodity(String name) throws IOException, ParseException {
        Commodity commodity = fileManager.loadCommodity(name);
        availableCommodities.put(name, commodity);
    }
    
    private static void loadCurrency(String pair) throws IOException, ParseException {
        Currency currency = fileManager.loadCurrency(pair);
        availableCurrencies.put(pair, currency);
    }
    
    private static void loadIndex(String name) throws IOException, ParseException {
        Index index = fileManager.loadIndex(name);
        availableIndices.put(name, index);
    }
    
    // --- Invested Assets Methods ---
    public static void addInvestedAsset(InvestedAsset asset) {
        investedAssets.add(asset);
        System.out.println("Added Investment: " + asset);
    }

    public static List<InvestedAsset> getInvestedAssets() {
        return new ArrayList<>(investedAssets); // Return a copy to prevent external modification
    }

    // --- Interested Assets (Watchlist) Methods ---
    public static void addInterestedAsset(String assetName) {
        if (!interestedAssets.contains(assetName)) {
            interestedAssets.add(assetName);
            System.out.println("Added to Watchlist: " + assetName);
        }
    }

    public static List<String> getInterestedAssets() {
        return new ArrayList<>(interestedAssets); // Return a copy
    }
    
    // --- Backend Integration Methods ---
    
    // Get available commodities for dropdown
    public static String[] getAvailableCommodityNames() {
        return availableCommodities.keySet().toArray(new String[0]);
    }
    
    // Get available currencies for dropdown
    public static String[] getAvailableCurrencyPairs() {
        return availableCurrencies.keySet().toArray(new String[0]);
    }
    
    // Get available indices for dropdown
    public static String[] getAvailableIndexNames() {
        return availableIndices.keySet().toArray(new String[0]);
    }
    
    // Get timeframe names for dropdown
    public static String[] getTimeframeNames() {
        return timeframes.keySet().toArray(new String[0]);
    }
    
    // Get timeframe days for a given timeframe name
    public static int getTimeframeDays(String timeframeName) {
        return timeframes.getOrDefault(timeframeName, 30); // Default to 30 days
    }
    
    // Analyze commodity for UI display
    public static Map<String, Object> analyzeCommodity(String commodityName, String timeframeName) {
        Commodity commodity = availableCommodities.get(commodityName);
        if (commodity == null) {
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("error", "Commodity not found: " + commodityName);
            return errorResult;
        }
        
        int days = getTimeframeDays(timeframeName);
        return pricePredictor.analyzeAssetForUI(commodity, days);
    }
    
    // Analyze currency for UI display
    public static Map<String, Object> analyzeCurrency(String currencyPair, String timeframeName) {
        Currency currency = availableCurrencies.get(currencyPair);
        if (currency == null) {
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("error", "Currency pair not found: " + currencyPair);
            return errorResult;
        }
        
        int days = getTimeframeDays(timeframeName);
        return pricePredictor.analyzeAssetForUI(currency, days);
    }
    
    // Analyze index for UI display
    public static Map<String, Object> analyzeIndex(String indexName, String timeframeName) {
        Index index = availableIndices.get(indexName);
        if (index == null) {
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("error", "Index not found: " + indexName);
            return errorResult;
        }
        
        int days = getTimeframeDays(timeframeName);
        return pricePredictor.analyzeAssetForUI(index, days);
    }
    
    // Get conversion rates between commodities and currencies (mock implementation)
    public static double getConversionRate(String commodityName, String currencyCode) {
        // Mock conversion rates - in a real app, these would come from an API or database
        Map<String, Map<String, Double>> mockRates = new HashMap<>();
        
        Map<String, Double> goldRates = new HashMap<>();
        goldRates.put("USD", 106.64);
        goldRates.put("PKR", 1.36);
        goldRates.put("AED", 391.76);
        goldRates.put("EUR", 94.01);
        goldRates.put("GBP", 78.63);
        goldRates.put("JPY", 15349.14);
        mockRates.put("gold", goldRates);
        
        Map<String, Double> silverRates = new HashMap<>();
        silverRates.put("USD", 1.07);
        silverRates.put("PKR", 302.37);
        silverRates.put("AED", 3.93);
        silverRates.put("EUR", 0.94);
        silverRates.put("GBP", 0.787935);
        silverRates.put("JPY", 154.87);
        mockRates.put("silver", silverRates);
        
        Map<String, Double> platinumRates = new HashMap<>();
        platinumRates.put("USD", 34.78);
        platinumRates.put("PKR", 9846.37);
        platinumRates.put("AED", 127.76);
        platinumRates.put("EUR", 30.06);
        platinumRates.put("GBP", 25.65);
        platinumRates.put("JPY", 5068.11);
        mockRates.put("platinum", platinumRates);
        
        // Return the rate if available, otherwise default to 1.0
        return mockRates.getOrDefault(commodityName, new HashMap<>()).getOrDefault(currencyCode, 1.0);
    }
    
    // Get graph data for an asset
    public static List<Double> getGraphData(String assetType, String assetName, String timeframeName) {
        Asset asset = null;
        
        // Get the appropriate asset
        switch (assetType.toLowerCase()) {
            case "commodity":
                asset = availableCommodities.get(assetName);
                break;
            case "currency":
                asset = availableCurrencies.get(assetName);
                break;
            case "index":
                asset = availableIndices.get(assetName);
                break;
        }
        
        if (asset == null) {
            return new ArrayList<>(); // Return empty list if asset not found
        }
        
        // Analyze and get graph data
        int days = getTimeframeDays(timeframeName);
        Map<String, Object> analysis = pricePredictor.analyzeAssetForUI(asset, days);
        
        @SuppressWarnings("unchecked")
        List<Double> graphData = (List<Double>) analysis.getOrDefault("graphData", new ArrayList<>());
        return graphData;
    }
    
    // Method to simulate API-driven daily price updates
    public static void updateDailyPrices() {
        System.out.println("Updating daily prices from API...");
        // In a real implementation, this would call external APIs to fetch the latest prices
        // For now, we'll simulate this with a message
        System.out.println("Daily prices updated successfully.");
    }
}
