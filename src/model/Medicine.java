package model;

public class Medicine extends Item {

    private String cureFor;

    public static final String[] POSSIBLE_SICKNESSES = {
        "Parasitic Infections",
        "Feline Upper Respiratory Infection",
        "Urinary Tract Infection"
    };

    // Value is how much the cat adds to the heart
    public Medicine(String name, int value, String description, String cureFor, String rarity, String spritePath) {
        super(name, value, description, rarity, spritePath);
        this.cureFor = cureFor;
    }

    @Override 
    public boolean use(Pet pet) {
        return pet.giveMedicine(this);
    }

    public String getCureFor() {
        return cureFor;
    }

    public static Medicine rollRandomMedicine() {
        int index = (int) (Math.random() * POSSIBLE_SICKNESSES.length);
        String cureFor = POSSIBLE_SICKNESSES[index];
        String name = "";
        String spritePath = "";

        if(index == 0) {
            name = "Anti-Parasitic Pill";
            spritePath = "../assets/images/items/medicine/anti_parasite_pill.png";
        } else if(index == 1) {
            name = "URI Cure";
            spritePath = "../assets/images/items/medicine/uri_medicine.png";
        } else {
            name = "UTI Cure";
            spritePath = "../assets/images/items/medicine/uti_medicine.png";
        }

        return new Medicine(name, 10, name, cureFor, "Rare", spritePath);

    }
}