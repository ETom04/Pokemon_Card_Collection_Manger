import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// A binder holds references to cards that also live in the Collection.
public class Binder {
  public static final int CARDS_PER_PAGE = 9;
  
  private final String name;
  private final int pageLimit;
  private final ArrayList<Card> cards = new ArrayList<>();

  public Binder(String name, int pageLimit) {
    this.name = name;
    this.pageLimit = pageLimit;
  }
  
  public boolean contains(Card c) { return cards.contains(c); }

  public int capacity() {return pageLimit * CARDS_PER_PAGE; }
  public boolean isFull() { return cards.size() >= capacity(); }
  public boolean conatins(Card c) { return cards.contains(c); }

  // returns false if the binder is full or already holds this card.
  public boolean addCard(Card c) {
    if (isFull() || contains(c)) return false;
    return cards.add(c);
  }

  public boolean removeCard(Card c) { return cards.remove(c); }

  public String getName() { return name; }
  public int getPageLimit() { return pageLimit; }
  public List<Card> getCards() { return Collections.unmodifiableList(cards); }

} 
