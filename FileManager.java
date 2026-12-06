import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.Scanner;

// Saves/loads the collectionas plain text
// collection.txt: one card per line, first field is the card type
// binders.txt:    "B|name|pageLimit" defines a binder, "C|name|cardId" puts a card in it.

public class FileManager {
    private final File cardsFile;
    private final File bindersFile;

    public FileManager(String dir) {
	File folder = new File(dir);
	folder.mkdir();
	cardsFile = new File(dir + "/collection.txt");
	bindersFile = new File(dir + "/binders.txt");
    }

    // ------------ saving -----------------
    
    public void save(Collection col) throws FileNotFoundException {
	PrintWriter out = new PrintWriter(cardsFile);
	for (Card c : col.getCards()) {
	    out.println(c.toFileLine());
	}
	out.close();

	out = new PrintWriter(bindersFile);
	for (Binder b : col.getBinders()) {
	    out.println("B|" + b.getName() + "|" + b.getPageLimit());
	    for (Card c : b.getCards()) {
		out.println("C|" + b.getName() + "|" + c.getId());
	    }
	}
	out.close();
     }

    // ----------- loading -----------

    public Collection load() {
	Collection col = new Collection();
	try {
	    loadCards(col);
	    loadBinders(col);
	} catch (FileNotFoundException e) {
	    System.out.println("Could not read save files: " + e.getMessage());
	}
	return col;
    }

    private void loadCards(Collection col) throws FileNotFoundException {
	if (!cardsfile.exists()) return;

	Scanner in = new Scanner(cardsFile);
	while (in.hasNextLine()) {
	    String line = in.nextLine();
	    if (line.isBlank()) continue;
	    try {
		col.addCard(parseCard(line));
	    } catch (Exception e) {
		System.out.println("Skipping bad line in collection.txt: " + line);
	    }
	 }
	 in.close();
    }

    private void loadBinders(Collection col) throws FileNotFoundException {
	if (!bindersFile.exists()) return;

	Scanner in = new Scanner(bindersFile);
	while (in.hasNextLine()) {
	    String line = in.nextLine();
	    if (line.isBlank()) continue;
	    try {
		String[] f = line.split("\\|", -1);
		if (f[0].equals("B")) {
		    col.createBinder(f[1], Integer.parseInt(f[2]));
		} else if (f[0].equals("C")) {
		    Binder b = col.getBinder(f[1]);
		    Card c = col.findById(Integer.parseInt(f[2]));
		    b.addCard(c);
		}
	    } catch (Exception e) {
		System.out.println("Skipping bad line in binders.txt: " + line);
	    } 
	}
        in.close();
    }	
    
    static Card parseCard(String line) {
	String[] f = line.split("\\|", -1);
	String type = f[0];
	int id = Integer.parseInt(f[1]);
	double paid = Double.parseDouble(f[7]);
	double value = Double.parseDouble(f[8]);

	if (type.equals("pokemon")) {
	    return new PokemonCard(id, f[2], f[3], f[4], f[5], f[6], paid, value, f[9], Integer.parseInt(f[10]), f[11]); 
	} else if (type.equals("trainer")) {
	    return new TrainerCard(id, f[2], f[3], f[4], f[5], f[6], paid, value, f[9]);
	} else if (type.equals("energy")) {
	    return new EnergyCard(id, f[2], f[3], f[4], f[5], f[6], paid, value, f[9], Boolean.parseBoolean(f[10]));
	} else {
	    throw new IllegalArgumentException("Unknown card type " + type);
	}
    }
}
