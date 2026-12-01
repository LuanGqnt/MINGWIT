package model;
import java.util.Random;

public class Fish extends Item {
    private int feedAmount;
    private int value;

    private static final Random random = new Random();

    // Value is how much the cat adds to the heart
    public Fish(String name, int value, String description, int feedAmount, String rarity, String spritePath) {
        super(name, value, description, rarity, spritePath);
        this.feedAmount = feedAmount;
        this.value = value;
    }

    @Override 
    public boolean use(Pet pet) {
        return pet.feed(feedAmount, this.value);
    }

    public int getFeedAmount() {
        return feedAmount;
    }

    public static Fish rollRandomFish() {
        int roll = random.nextInt(100); // 0 to 99

        if (roll < 35) {
            return new Fish("Brown Fish", 5, "Common", 10, "Common", "../assets/images/items/fish/brown_fish.png");
        } else if (roll < 63) {
            return new Fish("Blue Fish", 5, "Common", 10, "Common", "../assets/images/items/fish/blue_fish.png");
        } else if (roll < 83) {
            return new Fish("Green Fish", 10, "Uncommon", 15, "Uncommon", "../assets/images/items/fish/green_fish.png");
        } else if (roll < 95) {
            return new Fish("Orange Fish", 15, "Rare", 20, "Rare", "../assets/images/items/fish/orange_fish.png");
        } else {
            return new Fish("Purple Fish", 50, "Epic", 40, "Epic", "../assets/images/items/fish/purple_fish.png");
        }
    }
}