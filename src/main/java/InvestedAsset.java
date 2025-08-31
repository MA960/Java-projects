import java.time.LocalDate;

public class InvestedAsset {
    private String category;
    private String name;
    private double buyingPrice;
    private double quantity;
    private LocalDate date;
    
    public InvestedAsset(String category, String name, double buyingPrice, double quantity, LocalDate date) {
        this.category = category;
        this.name = name;
        this.buyingPrice = buyingPrice;
        this.quantity = quantity;
        this.date = date;
    }
    
    // Getters
    public String category() { return category; }
    public String name() { return name; }
    public double buyingPrice() { return buyingPrice; }
    public double quantity() { return quantity; }
    public LocalDate date() { return date; }
    
    @Override
    public String toString() {
        return "InvestedAsset{" +
               "category='" + category + '\'' +
               ", name='" + name + '\'' +
               ", buyingPrice=" + buyingPrice +
               ", quantity=" + quantity +
               ", date=" + date +
               '}';
    }
}
