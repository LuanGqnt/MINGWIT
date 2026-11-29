import java.util.Random;

public class Fish extends Item {
    private String rarity;
    private int feedAmount;
    private String spritePath;

    private static final Random random = new Random();

    public Fish(String name, int value, String description, int feedAmount, String rarity, String spritePath) {
        super(name, value, description);
        this.rarity = rarity;
        this.feedAmount = feedAmount;
        this.spritePath = spritePath;
    }

    @Override 
    public boolean use(Pet pet) {
        return pet.feed(feedAmount);
    }

    public String getRarity() { return rarity; }
    public String getSpritePath() { return spritePath; }

    public static Fish rollRandomFish() {
        int roll = random.nextInt(100); // 0 to 99

        if (roll < 35) {
            return new Fish("Brown Fish", 10, "Common", 20, "Common", "../assets/images/fish/brown_fish.png");
        } else if (roll < 63) {
            return new Fish("Blue Fish", 18, "Common", 20, "Common", "../assets/images/fish/blue_fish.png");
        } else if (roll < 83) {
            return new Fish("Green Fish", 35, "Uncommon", 30, "Uncommon", "../assets/images/fish/green_fish.png");
        } else if (roll < 95) {
            return new Fish("Orange Fish", 80, "Rare", 30, "Rare", "../assets/images/fish/orange_fish.png");
        } else {
            return new Fish("Purple Fish", 180, "Epic", 30, "Epic", "../assets/images/fish/purple_fish.png");
        }
    }
}