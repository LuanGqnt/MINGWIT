package model;
public class Water extends Item {
    private int hydrateAmount;
    private int value;

    // Value is how much the cat adds to the heart
    public Water(String name, int value, String description, int hydrateAmount, String rarity, String spritePath) {
        super(name, value, description, rarity, spritePath);
        this.hydrateAmount = hydrateAmount;
        this.value = value;
    }

    @Override 
    public boolean use(Pet pet) {
        return pet.hydrate(hydrateAmount, this.value);
    }

    public int getHydrateAmount() {
        return hydrateAmount;
    }

    public static Water rollRandomWater() {
        return new Water("Water", 5, "Uncommon", 15, "Uncommon", "../assets/images/items/water.png");
    }
}