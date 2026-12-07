public class PokemonCard extends Card {
    private final String pokemonType;
    private final int hp;
    private final String stage;

    protected String extraFields() {
    return pokemonType + "|" + hp + "|" + stage;
}

    public PokemonCard(int id, String name, String setName, String cardNumber, String rarity, String condition, double purchasePrice, double marketValue, String pokemonType, int hp, String stage) {
	super(id, name, setName, cardNumber, rarity, condition, purchasePrice, marketValue);
	this.pokemonType = pokemonType;
	this.hp = hp;
	this.stage = stage;
    }

    public String getCardType() { return "pokemon"; }

    public void displayInfo() {
	printCommon();
	System.out.printf("   Type: %s   HP: %d   Stage: %s%n", pokemonType, hp, stage);
    }

    protected String extrafields() { return pokemonType + "|" + hp + "|" + stage; }

    public String getPokemonType() { return pokemonType; }
    public int getHp() { return hp; }
    public String getStage() { return stage; }
}
