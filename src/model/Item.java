package model;
import java.io.Serializable;

public abstract class Item implements Serializable {

    private static final long serialVersionUID = 1L;
    
    private String name;
    private int value;
    private String description;
    private String rarity;
    private String spritePath;

    public Item(String name, int value, String description, String rarity, String spritePath) {
        this.name = name;
        this.value = value;
        this.description = description;
        this.rarity = rarity;
        this.spritePath = spritePath;
    }

    // true if successful, else false
    public abstract boolean use(Pet pet);

    public String getName() { return name; }
    public int getValue() { return value; }
    public String getDescription() { return description; }
    public String getRarity() { return rarity; }
    public String getSpritePath() { return spritePath; }
}