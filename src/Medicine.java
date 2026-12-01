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
        System.out.println(pet.getSickness().trim());
        System.out.println(getCureFor().trim());
        System.out.println(pet.getSickness().equals(getCureFor()));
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
            spritePath = "../assets/images/medicine/anti_parasite_pill.png";
        } else if(index == 1) {
            name = "URI Cure";
            spritePath = "../assets/images/medicine/uri_medicine.png";
        } else {
            name = "UTI Cure";
            spritePath = "../assets/images/medicine/uti_medicine.png";
        }

        return new Medicine(name, 10, name, cureFor, "Rare", spritePath);

    }
}