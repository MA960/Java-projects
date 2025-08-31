import java.util.Date;
import java.util.Map;

public class Currency extends Asset {
    private String baseCurrency;
    private String quoteCurrency;

    // Constructor updated to take name (pair), prices, base, and quote currency
    public Currency(String name, Map<Date, Double> prices, String baseCurrency, String quoteCurrency) {
        super(name, prices);
        this.baseCurrency = baseCurrency;
        this.quoteCurrency = quoteCurrency;
    }

    public String getBaseCurrency() {
        return baseCurrency;
    }

    public String getQuoteCurrency() {
        return quoteCurrency;
    }

    // Specific methods for Currency can be added here if needed
}
