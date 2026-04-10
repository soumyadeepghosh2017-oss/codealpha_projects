
import java.util.*;
import java.time.LocalDateTime;
class Stock {
    private String symbol;
    private double price;

    public Stock(String symbol, double price) {
        this.symbol = symbol;
        this.price = price;
    }

    public String getSymbol() {
        return symbol;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }
}
class Transaction {
    String type;
    String stockSymbol;
    int quantity;
    double price;
    LocalDateTime time;

    public Transaction(String type, String stockSymbol, int quantity, double price) {
        this.type = type;
        this.stockSymbol = stockSymbol;
        this.quantity = quantity;
        this.price = price;
        this.time = LocalDateTime.now();
    }

    public String toString() {
        return type + " " + stockSymbol + " Quantity " + quantity +
               " Price " + price + " Time " + time;
    }
}
class Market {
    private Map<String, Stock> stocks = new HashMap<>();

    public void addStock(String symbol, double price) {
        stocks.put(symbol.toUpperCase(), new Stock(symbol.toUpperCase(), price));
    }

    public void displayMarket() {
        System.out.println("\nMarket Data");
        for (Stock s : stocks.values()) {
            System.out.println(s.getSymbol() + " Price " + s.getPrice());
        }
    }

    public Stock getStock(String symbol) {
        return stocks.get(symbol.toUpperCase());
    }
}
class User {
    private String name;
    private double balance;
    private Map<String, Integer> portfolio = new HashMap<>();
    private List<Transaction> history = new ArrayList<>();

    public User(String name, double balance) {
        this.name = name;
        this.balance = balance;
    }

    public void buyStock(Stock stock, int qty) {
        double cost = stock.getPrice() * qty;

        if (cost > balance) {
            System.out.println("Not enough balance");
            return;
        }

        balance -= cost;
        portfolio.put(stock.getSymbol(),
                portfolio.getOrDefault(stock.getSymbol(), 0) + qty);

        history.add(new Transaction("BUY", stock.getSymbol(), qty, stock.getPrice()));
        System.out.println("Stock bought successfully");
    }

    public void sellStock(Stock stock, int qty) {
        int owned = portfolio.getOrDefault(stock.getSymbol(), 0);

        if (owned < qty) {
            System.out.println("Not enough shares");
            return;
        }

        balance += stock.getPrice() * qty;
        portfolio.put(stock.getSymbol(), owned - qty);

        history.add(new Transaction("SELL", stock.getSymbol(), qty, stock.getPrice()));
        System.out.println("Stock sold successfully");
    }

    public void showPortfolio(Market market) {
        System.out.println("\nPortfolio");
        double total = balance;

        for (String symbol : portfolio.keySet()) {
            int qty = portfolio.get(symbol);
            double price = market.getStock(symbol).getPrice();
            double value = qty * price;

            System.out.println(symbol + " Quantity " + qty + " Value " + value);
            total += value;
        }

        System.out.println("Balance " + balance);
        System.out.println("Total Value " + total);
    }

    public void showHistory() {
        System.out.println("\nTransaction History");
        for (Transaction t : history) {
            System.out.println(t);
        }
    }
}
public class StockTradingApp {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        Market market = new Market();
        market.addStock("TCS", 3500);
        market.addStock("INFY", 1500);
        market.addStock("RELIANCE", 2800);

        System.out.print("Enter your name ");
        String name = sc.nextLine();

        System.out.print("Enter initial balance ");
        double balance = sc.nextDouble();

        User user = new User(name, balance);

        int choice;

        do {
            System.out.println("\nMenu");
            System.out.println("1 View Market");
            System.out.println("2 Buy Stock");
            System.out.println("3 Sell Stock");
            System.out.println("4 View Portfolio");
            System.out.println("5 Transaction History");
            System.out.println("6 Exit");
            System.out.print("Enter choice ");

            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    market.displayMarket();
                    break;

                case 2:
                    System.out.print("Enter stock symbol ");
                    String buySymbol = sc.next().toUpperCase();

                    Stock buyStock = market.getStock(buySymbol);
                    if (buyStock == null) {
                        System.out.println("Invalid stock symbol");
                        break;
                    }

                    System.out.print("Enter quantity ");
                    int buyQty = sc.nextInt();

                    if (buyQty <= 0) {
                        System.out.println("Invalid quantity");
                        break;
                    }

                    user.buyStock(buyStock, buyQty);
                    break;

                case 3:
                    System.out.print("Enter stock symbol ");
                    String sellSymbol = sc.next().toUpperCase();

                    Stock sellStock = market.getStock(sellSymbol);
                    if (sellStock == null) {
                        System.out.println("Invalid stock symbol");
                        break;
                    }

                    System.out.print("Enter quantity ");
                    int sellQty = sc.nextInt();

                    if (sellQty <= 0) {
                        System.out.println("Invalid quantity");
                        break;
                    }

                    user.sellStock(sellStock, sellQty);
                    break;

                case 4:
                    user.showPortfolio(market);
                    break;

                case 5:
                    user.showHistory();
                    break;

                case 6:
                    System.out.println("Exiting program");
                    break;

                default:
                    System.out.println("Invalid choice");
            }

        } while (choice != 6);

        sc.close();
    }
}