import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;


// Owns ever Card and Binder, Callers use it's methods never the raw lists
public class Collection {
  
  
  // A smal holder for the number shown by the report menu option
  public static class Report {
      private final int totalCards;
      private final double totalValue;
      private final double totalSpent;

      public Report(int totalCards, double totalValue, double totalSpent) {
	  this.totalCards = totalCards;
	  this.totalValue = totalValue;
	  this.totalSpent = totalSpent;
      }

      public int getTotalCards() { return totalCards; }
      public double getTotalValue() { return totalValue; }
      public double getTotalSpent() { return totalSpent; }
      public double getProfit() {return totalValue - totalSpent; }
  }

  private final ArrayList<Card> cards = new ArrayList<>();
  private final ArrayList<Binder> binders = new ArrayList<>();
  private int nextId = 1;
  
  // --------- Cards ----------
  // it hands out 1, 2, 3, ... for each time it is called
  public int nextId() {
      int id = nextId;
      nextId++;
      return id;
  }

  public void addCard(Card c) {
      cards.add(c);
      if (c.getId() >= nextId) {  // keeps new ids above any loaded id
          nextId = c.getId() + 1;
      }
  }

  // Removes the card from every binder first, the from the collection
  public boolean removeCard(Card c) {
      for (Binder b : binders) {
	  b.removeCard(c);
      }
      return cards.remove(c);
  }

  // return the card with this id, or null if there isn't one
  public Card findById(int id) {
      for (Card c : cards) {
	  if (c.getId() == id) return c;
      }
      return null;
  }

  // Matches by id, exact name or card number
  public List<Card> find(String key) {
      String k = key.trim();
      List<Card> results = new ArrayList<>();
      for (Card c : cards) {
	  if (String.valueOf(c.getId()).equals(k)
		  || c.getName().equalsIgnoreCase(k)
		  || c.getCardNumber().equalsIgnoreCase(k)) {
	      results.add(c);
	  }
      }
      return results;
  }

  // Case search on name or set
  public List<Card> search(String query) {
      String q = query.trim().toLowerCase();
      List<Card> results = new ArrayList<>();
      for (Card c : cards) {
	  if (c.getName().toLowerCase().contains(q) || c.getSetName().toLowerCase().contains(q)) {
	      results.add(c);
	  }
      }
      return results;
  }

  // Returns a sorted copy, so the stored order is not changed
  public List<Card> sorted(Comparator<Card> order) {
      List<Card> copy = new ArrayList<>(cards);
      Collections.sort(copy, order);
      return copy;
  }

  public List<Card> getCards() { return Collections.unmodifiableList(cards); }

  // -------- Binders ---------
  public Binder createBinder(String name, int pageLimit) {
      if (getBinder(name) != null) {
	  throw new IllegalArgumentException("Binder already exists");
      }
      Binder b = new Binder(name, pageLimit);
      binders.add(b);
      return b;
  }

  // returns the binder with this name or null if there isn't one
  public Binder getBinder(String name) {
      for (Binder b : binders) {
	  if (b.getName().equalsIgnoreCase(name.trim())) return b;
      }
      return null;
  }

  public List<Binder> getBinders() { return Collections.unmodifiableList(binders); }

  // --------- Report ----------
  public Report report() {
      double value = 0;
      double spent = 0;
      for (Card c : cards) {
	  value += c.getEstimatedValue();
	  spent += c.getPurchasePrice();
      }
      return new Report(cards.size(), value, spent);
  }

  // -------- online price refresh --------
  // updates market values from the service. a failure skips that card only.
  public int refreshPrices(PriceService service) {
      int updated = 0;
      for (Card c : cards) {
	  try {
	      double price = service.fetchMarketPrice(c);
	      if (price >= 0) {
		  double old = c.getMarketValue();
		  c.setMarketValue(price);
		  System.out.printf("  %-28s $%.2f -> $%.2f%n", c.getName(), old, price);
		  updated++;
	      } else { 
		  System.out.printf(" %s: no price found, kept $%.2f%n", c.getName(), c.getMarketValue());
	      }
	  } catch (PriceLookupException e) {
	      System.out.println("  " + c.getName() + ": skipped (" + e.getMessage() + ")");
	  } 
      }
      return updated;
  }
}

