import java.util.Comparator;

public class CardComparators {
  // A to Z, ignoring upper/lower case
  public static class ByName implements Comparator<Card> {
      public int compare(Card a, Card b) {
	    return a.getName().compareToIgnoreCase(b.getName());
      }
  }

  // Highest value first
  public static class ByValue implements Comparator<Card> {
      public int compare(Card a, Card b) {
	  return Double.compare(b.getEstimatedValue(), a.getEstimatedValue());
      }
  }

  // Rarest First; if two cards have the same rarity then sort by name
  public static class ByRarity implements Comparator<Card> {
      private static final String[] ORDER = { "common", "uncommon", "rare","double rare" , "ultra rare", "illustration rare", "special illustration rare", "hyper rare" };

      public int compare(Card a, Card b) {
	  int rankA = rank(a.getRarity());
	  int rankB = rank(b.getRarity());
	  if (rankA != rankB) {
	      return Integer.compare(rankB, rankA); //Higher rank first
	  } 
	  return a.getName().compareToIgnoreCase(b.getName()); //Tie Breaker
      }

      //Position in ORDER, if the rarity isn't in the list it will sort last
      private int rank(String rarity) {
	  String r = rarity.trim().toLowerCase();
	  for (int i = 0; i < ORDER.length; i++) {
	      if (ORDER[i].equals(r)) return i;
	  }
	  return -1;
      }
    }
}
