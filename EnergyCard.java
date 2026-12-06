public class EnergyCard extends Card {
    private final String energyType; //Fire, water, colorless, ...
    private final boolean basic;     // basic vs. special energy
    
    public EnergyCard(int id, String name, String setName, String cardNumber, String rarity, String condition, double purchasePrice, double marketValue, String energyType, boolean basic) {
	super(id, name, setName, cardNumber, rarity, condition, purchasePrice, marketValue);
    	this.energyType = energyType;
	this.basic = basic;
    }
    

    public String getCardType() { return "energy"; }

    public void displayInfo() {
	printCommon();

	String label;
	if (basic) {
	    label = "Basic";
	} else {
	    label = "Special";
	} 

	System.out.printf("   Energy: %s (%s)%n", energyType, label);
    }
    
    protected String extraFields() { return energyType + "|" + basic; }

    public String getEnergyType() { return energyType; }
    public boolean isBasic() { return basic; }
}
