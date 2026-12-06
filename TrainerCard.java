public class TrainerCard extends Card {
    private final String trainerType;  // Item, Supporter, Stadium, Tool
    
    public TrainerCard(int id, String name, String setName, String cardNumber, String rarity, String condition, double purchasePrice, double marketValue, String trainerType) {
	 super(id, name, setName, cardNumber, rarity, condition, purchasePrice, marketValue);
	 this.trainerType = trainerType;
    }

    public String getCardType() { return "trainer"; }

    public void displayInfo() {
	printCommon();
	System.out.printf("     Trainer type: %s%n", trainerType);
    } 

    protected string extraFields() { return trainerType; }
    public String getTrainerType() {return trainerType; }
}
