import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class FileManager {
    // Date format used in JSON keys
    private static final SimpleDateFormat JSON_DATE_FORMAT = new SimpleDateFormat("MM/dd/yyyy");
    
    // List of possible resource directories to search
    private static final List<String> RESOURCE_DIRS = new ArrayList<>();
    static {
        // Add all possible resource locations to check
        RESOURCE_DIRS.add("resources");                    // Project root resources
        RESOURCE_DIRS.add("src/main/resources");           // Maven standard
        RESOURCE_DIRS.add("build/resources");              // NetBeans build folder
        RESOURCE_DIRS.add("build/classes/resources");      // NetBeans classes folder
        RESOURCE_DIRS.add("../resources");                 // One level up
        RESOURCE_DIRS.add("../../resources");              // Two levels up
        RESOURCE_DIRS.add(".");                            // Current directory
    }
    
    private final ObjectMapper objectMapper;

    public FileManager() {
        this.objectMapper = new ObjectMapper();
        // Configure ObjectMapper to format dates as strings in the specified format
        this.objectMapper.setDateFormat(JSON_DATE_FORMAT);
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT); // Pretty print JSON
        
        // Print current working directory for debugging
        System.out.println("Current working directory: " + System.getProperty("user.dir"));
    }

    // Helper method to find the resource file in multiple possible locations
    private Path findResourceFile(String filename) {
        // First try to find the file in the possible resource directories
        for (String dir : RESOURCE_DIRS) {
            Path path = Paths.get(dir, filename);
            if (Files.exists(path)) {
                System.out.println("Found resource file at: " + path.toAbsolutePath());
                return path;
            }
        }
        
        // If not found in standard locations, try absolute paths for common NetBeans structures
        String userDir = System.getProperty("user.dir");
        List<String> absolutePaths = new ArrayList<>();
        absolutePaths.add(Paths.get(userDir, "resources", filename).toString());
        absolutePaths.add(Paths.get(userDir, "build", "resources", filename).toString());
        absolutePaths.add(Paths.get(userDir, "build", "classes", "resources", filename).toString());
        absolutePaths.add(Paths.get(userDir, "src", "main", "resources", filename).toString());
        
        for (String path : absolutePaths) {
            Path absolutePath = Paths.get(path);
            if (Files.exists(absolutePath)) {
                System.out.println("Found resource file at absolute path: " + absolutePath);
                return absolutePath;
            }
        }
        
        // If still not found, return the default path (which will trigger the warning)
        System.err.println("Resource file not found in any location: " + filename);
        System.err.println("Searched in: " + RESOURCE_DIRS);
        System.err.println("Also searched in absolute paths: " + absolutePaths);
        return Paths.get("resources", filename);
    }

    // Loads price data from a JSON file
    public Map<Date, Double> loadPricesFromJSON(String filename) throws IOException, ParseException {
        Path filePath = findResourceFile(filename);
        Map<Date, Double> prices = new TreeMap<>();

        if (!Files.exists(filePath)) {
            System.err.println("Warning: Data file not found: " + filePath);
            return prices; // Return empty map if file doesn't exist
        }

        // Read the JSON file content as a String
        String jsonContent = new String(Files.readAllBytes(filePath));

        // Define the type for deserialization: Map<String, Double>
        TypeReference<HashMap<String, Double>> typeRef = new TypeReference<HashMap<String, Double>>() {};

        // Deserialize the JSON string into a Map<String, Double>
        Map<String, Double> rawPrices = objectMapper.readValue(jsonContent, typeRef);

        // Convert the Map<String, Double> to Map<Date, Double>
        for (Map.Entry<String, Double> entry : rawPrices.entrySet()) {
            try {
                Date date = JSON_DATE_FORMAT.parse(entry.getKey());
                prices.put(date, entry.getValue());
            } catch (ParseException e) {
                System.err.println("Skipping invalid date format: " + entry.getKey() + " in file " + filename);
            }
        }

        return prices;
    }

    // Saves price data to a JSON file
    public void savePricesToJSON(String filename, Map<Date, Double> prices) throws IOException {
        // Use the first resource directory as the default save location
        Path filePath = Paths.get(RESOURCE_DIRS.get(0), filename);

        // Ensure the resource directory exists
        Files.createDirectories(filePath.getParent());

        // Convert Map<Date, Double> to Map<String, Double> for JSON serialization
        Map<String, Double> stringKeyedPrices = prices.entrySet().stream()
                .collect(Collectors.toMap(
                        entry -> JSON_DATE_FORMAT.format(entry.getKey()), // Format Date to String
                        Map.Entry::getValue,
                        (v1, v2) -> v1, // In case of duplicate keys (shouldn't happen with TreeMap)
                        TreeMap::new // Keep order if needed, though JSON objects are unordered
                ));

        // Serialize the Map<String, Double> to JSON and write to file
        objectMapper.writeValue(filePath.toFile(), stringKeyedPrices);
    }

    // --- Methods for specific asset types ---

    public Commodity loadCommodity(String name) throws IOException, ParseException {
        String filename = String.format("commodities_%s.json", name);
        Map<Date, Double> prices = loadPricesFromJSON(filename);
        return new Commodity(name, prices);
    }

    public Currency loadCurrency(String pair) throws IOException, ParseException {
        String filename = String.format("currency_%s.json", pair);
        Map<Date, Double> prices = loadPricesFromJSON(filename);
        // Assuming pair format is BASE_QUOTE, e.g., USD_PKR
        String[] parts = pair.split("_");
        String base = (parts.length > 0) ? parts[0] : pair;
        String quote = (parts.length > 1) ? parts[1] : "";
        return new Currency(pair, prices, base, quote);
    }

    public Index loadIndex(String name) throws IOException, ParseException {
        String filename = String.format("index_%s.json", name);
        Map<Date, Double> prices = loadPricesFromJSON(filename);
        return new Index(name, prices);
    }
}
