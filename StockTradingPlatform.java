import java.io.*;
import java.util.*;

/*
 StockTradingPlatform.java
 Simple simulated market with buy/sell, portfolio stored in portfolio.csv
*/

public class StockTradingPlatform {
    private static final String PORTFOLIO_FILE = "portfolio.csv";
    private Map<String, Stock> market = new HashMap<>();
    private Map<String, Integer> portfolio = new HashMap<>();
    private double cash = 10000.0;
    private Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        new StockTradingPlatform().start();
    }

    void start() {
        seedMarket();
        loadPortfolio();
        menu();
        savePortfolio();
        System.out.println("Session ended. Portfolio saved.");
    }

    void seedMarket() {
        market.put("TCS", new Stock("TCS", 3200));
        market.put("INFY", new Stock("INFY", 1500));
        market.put("RELI", new Stock("RELI", 2600));
        market.put("HDFC", new Stock("HDFC", 2500));
    }

    void menu() {
        while (true) {
            System.out.println("\n--- Mini Stock Market ---");
            System.out.printf("Cash: ₹%.2f\n", cash);
            System.out.println("1. Show market");
            System.out.println("2. Buy");
            System.out.println("3. Sell");
            System.out.println("4. Portfolio");
            System.out.println("5. Simulate price change");
            System.out.println("6. Exit");
            System.out.print("Choose: ");
            String c = sc.nextLine().trim();
            switch (c) {
                case "1": showMarket(); break;
                case "2": buy(); break;
                case "3": sell(); break;
                case "4": showPortfolio(); break;
                case "5": simulatePriceChange(); break;
                case "6": return;
                default: System.out.println("Invalid.");
            }
        }
    }

    void showMarket() {
        System.out.println("Symbol\tPrice");
        market.values().forEach(s -> System.out.printf("%s\t₹%.2f\n", s.symbol, s.price));
    }

    void buy() {
        System.out.print("Symbol: ");
        String sym = sc.nextLine().trim().toUpperCase();
        Stock s = market.get(sym);
        if (s == null) { System.out.println("Unknown symbol."); return; }
        System.out.print("Quantity: ");
        try {
            int q = Integer.parseInt(sc.nextLine().trim());
            double cost = q * s.price;
            if (q <= 0) { System.out.println("Must be > 0."); return; }
            if (cost > cash) { System.out.println("Insufficient cash."); return; }
            cash -= cost;
            portfolio.put(sym, portfolio.getOrDefault(sym, 0) + q);
            System.out.printf("Bought %d of %s for ₹%.2f\n", q, sym, cost);
        } catch (NumberFormatException e) { System.out.println("Invalid number."); }
    }

    void sell() {
        System.out.print("Symbol: ");
        String sym = sc.nextLine().trim().toUpperCase();
        Integer own = portfolio.get(sym);
        if (own == null || own == 0) { System.out.println("You don't own that stock."); return; }
        System.out.print("Quantity to sell: ");
        try {
            int q = Integer.parseInt(sc.nextLine().trim());
            if (q <= 0 || q > own) { System.out.println("Invalid quantity."); return; }
            Stock s = market.get(sym);
            double earned = q * s.price;
            cash += earned;
            portfolio.put(sym, own - q);
            System.out.printf("Sold %d of %s for ₹%.2f\n", q, sym, earned);
        } catch (NumberFormatException e) { System.out.println("Invalid."); }
    }

    void showPortfolio() {
        System.out.println("--- Portfolio ---");
        double totalValue = cash;
        System.out.printf("Cash: ₹%.2f\n", cash);
        System.out.println("Symbol\tQty\tPrice\tValue");
        for (Map.Entry<String, Integer> e : portfolio.entrySet()) {
            String sym = e.getKey();
            int qty = e.getValue();
            if (qty == 0) continue;
            Stock s = market.get(sym);
            double value = qty * s.price;
            System.out.printf("%s\t%d\t₹%.2f\t₹%.2f\n", sym, qty, s.price, value);
            totalValue += value;
        }
        System.out.printf("Total portfolio value: ₹%.2f\n", totalValue);
    }

    void simulatePriceChange() {
        Random r = new Random();
        for (Stock s : market.values()) {
            double pct = (r.nextDouble() * 10) - 5; // -5% .. +5%
            s.price *= (1 + pct/100.0);
        }
        System.out.println("Market updated (small random changes).");
    }

    void savePortfolio() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(PORTFOLIO_FILE))) {
            pw.println(cash);
            for (Map.Entry<String, Integer> e : portfolio.entrySet()) {
                pw.println(e.getKey() + "," + e.getValue());
            }
        } catch (IOException e) { System.err.println("Save failed: " + e.getMessage()); }
    }

    void loadPortfolio() {
        File f = new File(PORTFOLIO_FILE);
        if (!f.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line = br.readLine();
            if (line != null) cash = Double.parseDouble(line);
            String l;
            while ((l = br.readLine()) != null) {
                String[] parts = l.split(",",2);
                if (parts.length == 2) portfolio.put(parts[0], Integer.parseInt(parts[1]));
            }
        } catch (Exception e) { System.err.println("Load failed: " + e.getMessage()); }
    }

    static class Stock {
        String symbol;
        double price;
        Stock(String s, double p) { symbol = s; price = p; }
    }
}
