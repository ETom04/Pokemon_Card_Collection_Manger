import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

// menu for the Pokemon Card Collection Manager.

public class Main {
    private static final Scanner in = new Scanner(System.in);
    private static final String DATA_DIR = "data";

    public static void main(String[] args) {
	FileManager files = new FileManager(DATA_DIR);
	Collection col = files.load();
	System.out.println("Loaded " + col.getCards().size() + " card(s), " + col.getBinders().size() + " binder(s).");

	boolean running = true;
	while (running) {
	  try {
	      printMenu();
	      int choice = readInt("> ", 1, 9);
	      switch (choice) {
		  case 1: addCard(col); break;
                  case 2: removeCard(col); break;
                  case 3: search(col); break;
                  case 4: listSorted(col); break;
                  case 5: updateValue(col); break;
                  case 6: manageBinders(col); break;
                  case 7: report(col); break;
                  case 8: running = false; break;
                  case 9: refreshPrices(col); break;
              }
	  } catch (NoSuchElementException e) {
	      running = false; 
	  }
	}
	save(files, col);
	System.out.println("Goodbye!");
    }

    private static void printMenu() {
	System.out.println("\n=== Pokemon Collection Manager ===");
        System.out.println("1. Add card");
        System.out.println("2. Remove card");
        System.out.println("3. Search");
        System.out.println("4. Sort / List cards");
        System.out.println("5. Update card value");
        System.out.println("6. Manage binders");
        System.out.println("7. Report");
        System.out.println("8. Save & exit");
        System.out.println("9. Refresh prices online (pokemontcg.io)");
    }

    // --------------- menu actions ------------------

    private static void addCard(Collection col) {
	String type = readChoice("Card Type (pokemon/trainer/energy): ", "pokemon", "trainer", "energy");
	String name = readText("Name: ");
	String set = readText("Set: ");
	String number = readText("Card number (e.g. 125/197): ");
	String rarity = readText("Rarity: ");
	String cond = readChoice("Condition (M/NM/LP/MP/HP): ", "M", "NM", "LP", "MP", "HP");
	double paid = readMoney("Purchase price: $");
        double value = readMoney("Current Market value: $");
        int id = col.nextId();

   // A Card variable can hold any subclass
   	Card card;
	if (type.equals("Pokemon")) {
	    String pokemonType = readText("Type: ");
            int hp = readInt("HP: ", 1, 1000);
            String stage = readText("Stage (Basic/Stage 1/Stage 2): ");
            card = new PokemonCard(id, name, set, number, rarity, cond, paid, value, pokemonType, hp, stage);
        } else if (type.equals("trainer")) {
            String trainerType = readText("Trainer type (Item/Supporter/Stadium/Tool): ");
            card = new TrainerCard(id, name, set, number, rarity, cond, paid, value, trainerType);
        } else {
            String energyType = readText("Energy type: ");
            boolean basic = readChoice("Basic energy? (yes/no): ", "yes", "no").equals("yes");
            card = new EnergyCard(id, name, set, number, rarity, cond, paid, value, energyType, basic);
        }
        col.addCard(card);
        System.out.println("Card added.");
    }

    private static void removeCard(Collection col) {
	Card c = pickCard(col, "Enter card name, ID, or card number: ");
        if (c == null) return;
        c.displayInfo();
        if (readChoice("Remove this card? (yes/no): ", "yes", "no").equals("yes")) {
            col.removeCard(c);
            System.out.println("Card removed.");
        } else {
            System.out.println("Cancelled.");
        }
    }

    private static void search(Collection col) {
        String query = readText("Search by name or set: ");
        showList(col.search(query));
    }

    private static void listSorted(Collection col) {
        String how = readChoice("Sort by (name/value/rarity): ", "name", "value", "rarity");
        if (how.equals("name")) {
            showList(col.sorted(new CardComparators.ByName()));
        } else if (how.equals("value")) {
            showList(col.sorted(new CardComparators.ByValue()));
        } else {
            showList(col.sorted(new CardComparators.ByRarity()));
        }
    }

    private static void updateValue(Collection col) {
        Card c = pickCard(col, "Enter card name, ID, or card number: ");
        if (c == null) return;
        c.setMarketValue(readMoney("New market value: $"));
        System.out.println("Updated.");
        c.displayInfo();
    }

    private static void manageBinders(Collection col) {
        System.out.println("\n-- Binders --");
        for (Binder b : col.getBinders()) {
            System.out.printf("  %s (%d/%d cards)%n", b.getName(), b.getCards().size(), b.capacity());
        }
        System.out.println("1. Create binder  2. Add card  3. Remove card  4. View binder  5. Back");
        int choice = readInt("> ", 1, 5);

        if (choice == 1) {
            String name = readText("Binder name: ");
            int pages = readInt("Page limit (9 cards per page): ", 1, 500);
            try {
                col.createBinder(name, pages);
                System.out.println("Binder created.");
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        } else if (choice >= 2 && choice <= 4) {
            Binder binder = col.getBinder(readText("Binder name: "));
            if (binder == null) {
                System.out.println("No such binder.");
                return;
            }
            if (choice == 4) {
                showList(binder.getCards());
                return;
            }
            Card c = pickCard(col, "Card (name, ID, or number): ");
            if (c == null) return;
            if (choice == 2) {
                boolean added = binder.addCard(c);
                System.out.println(added ? "Added." : "Binder is full or already has that card.");
            } else {
                boolean removed = binder.removeCard(c);
                System.out.println(removed ? "Removed from binder." : "That card isn't in this binder.");
            }
        }
    }

    private static void report(Collection col) {
        Collection.Report r = col.report();
        System.out.println("\n=== Report ===");
        System.out.println("Total cards:  " + r.getTotalCards());
        System.out.printf("Total value:  $%.2f%n", r.getTotalValue());
        System.out.printf("Total spent:  $%.2f%n", r.getTotalSpent());
        String sign = r.getProfit() < 0 ? "-" : "+";
        System.out.printf("Profit/Loss:  %s$%.2f%n", sign, Math.abs(r.getProfit()));
    }

    private static void refreshPrices(Collection col) {
        if (col.getCards().isEmpty()) {
            System.out.println("No cards to refresh.");
            return;
        }
        System.out.println("Fetching prices (needs internet; ~2s per card without an API key)...");
        int updated = col.refreshPrices(new PokemonTcgApiClient());
        System.out.println(updated + " card(s) updated. Other cards keep their saved value.");
    }

    // ---------------- helpers ----------------

    private static void save(FileManager files, Collection col) {
        try {
            files.save(col);
            System.out.println("Saved.");
        } catch (java.io.FileNotFoundException e) {
            System.out.println("Could not save: " + e.getMessage());
        }
    }

    private static void showList(List<Card> cards) {
        if (cards.isEmpty()) {
            System.out.println("No cards found.");
            return;
        }
        System.out.println(cards.size() + " card(s):");
        for (Card c : cards) {
            c.displayInfo();   // each card prints itself in its own way
        }
    }

    // Looks a card up by name/ID/number; asks which one if several match. Returns null if none. */
    private static Card pickCard(Collection col, String prompt) {
        List<Card> matches = col.find(readText(prompt));
        if (matches.isEmpty()) {
            System.out.println("No matching card.");
            return null;
        }
        if (matches.size() == 1) {
            return matches.get(0);
        }
        System.out.println("Multiple matches:");
        for (Card c : matches) {
            c.displayInfo();
        }
        int id = readInt("Enter the # of the card you want: ", 1, Integer.MAX_VALUE);
        for (Card c : matches) {
            if (c.getId() == id) return c;
        }
        System.out.println("That ID wasn't in the list.");
        return null;
    }

    // Reads a non-empty line. '|' is our file separator, so it is replaced with '/'. */
    private static String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = in.nextLine().trim().replace('|', '/');
            if (!s.isEmpty()) return s;
            System.out.println("Please enter a value.");
        }
    }

    // Keeps asking until the user types a whole number from min to max. */
    private static int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            try {
                int value = Integer.parseInt(in.nextLine().trim());
                if (value >= min && value <= max) return value;
            } catch (NumberFormatException e) {
                // fall through and ask again
            }
            System.out.println("Enter a whole number from " + min + " to " + (max == Integer.MAX_VALUE ? "any" : String.valueOf(max)) + ".");
        }
    }

    // Reads a dollar amount like 12.50 or $1,200.00. */
    private static double readMoney(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                double value = Double.parseDouble(in.nextLine().trim().replace("$", "").replace(",", ""));
                if (value >= 0) return value;
            } catch (NumberFormatException e) {
                // fall through and ask again
            }
            System.out.println("Enter a dollar amount like 12.50.");
        }
    }

    private static String readChoice(String prompt, String... options) {
        while (true) {
            System.out.print(prompt);
            String s = in.nextLine().trim();
            for (String option : options) {
                if (option.equalsIgnoreCase(s)) return option;
            }
            System.out.println("Choose one of: " + String.join(", ", options));
        }
    }
}

