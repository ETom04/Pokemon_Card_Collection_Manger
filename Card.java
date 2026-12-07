
public abstract class Card {
  private final int id;
  private String name;
  private String setName;
  private String cardNumber;
  private String rarity;
  private String condition; // M, NM, LP, MP, HP
  private double purchasePrice; 
  private double marketValue; // near Mint market price
  

  protected Card(int id, String name, String setName, String cardNumber, String rarity, String condition, double purchasePrice, double marketValue) {
      this.id = id;
      this.name = name;
      this.setName = setName;
      this.cardNumber = cardNumber;
      this.rarity = rarity;
      this.condition = condition;
      this.purchasePrice = purchasePrice;
      this.marketValue = marketValue;
  }

  // short type label used for the card types (pokemon, trainer, energy) 
  public abstract String getCardType();

  // prints the card's details
  public abstract void displayInfo();
  
  // Type specific fields for the save file
  protected abstract String extraFields();

  // one line for collection.txt
  public String toFileLine() {
    return String.join("|", getCardType(), String.valueOf(id), name, setName, cardNumber, rarity, condition, String.valueOf(purchasePrice), String.valueOf(marketValue), extraFields());
  }

  // Market value adjusted for condition
  public double getEstimatedValue() {
    return marketValue * conditionMultiplier(condition);
  }

  public double getProfit() {
    return getEstimatedValue() - purchasePrice;
  }

  public static double conditionMultiplier(String cond) {
    return switch (cond.toUpperCase()) {
	case "M", "NM" -> 1.00;
	case "LP" -> 0.85;
	case "MP" -> 0.70;
	case "HP" -> 0.50;
	default -> 1.00;
    };
  }
  
  protected void printCommon() {
    System.out.printf("[%d] %s (%s)%n", id, name, getCardType().toUpperCase());
    System.out.printf("  Set: %s  No: %s  Rarity: %s  Condition: %s%n", setName, cardNumber, rarity, condition);
    System.out.printf("  Paid: $%.2f   Market: $%.2f  Est. Value: $%.2f%n", purchasePrice, marketValue, getEstimatedValue());
  }

  // getters / setters
  public int getId() { return id; }
  public String getName() { return name; }
  public String getSetName() { return setName; }
  public String getCardNumber() { return cardNumber; }
  public String getRarity() { return rarity; }
  public String getCondition() { return condition; }
  public double getPurchasePrice() { return purchasePrice; }
  public double getMarketValue() { return marketValue; }

  public void setMarketValue(double marketValue) {
    if (marketValue < 0) throw new IllegalArgumentException("Value cannot be negative");
    this.marketValue = marketValue;
  }
}


