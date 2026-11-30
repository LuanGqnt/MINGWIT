import java.io.Serializable;
import javax.swing.Timer;

public class Pet implements Serializable {

    private static final long serialVersionUID = 1L;

    private String name;
    private int health; // 0 = gonna leave, 100 = healthy
    private int hunger; // 0 = starving, 100 = full
    private int hydration; // 0 = dehydrated, 100 = fully hydrated
    private int energy; // 0 = exhausted, 100 = energetic

    public static final String[] POSSIBLE_SICKNESSES = {
        "Parasitic Infections",
        "Feline Upper Respiratory Infection",
        "Urinary Tract Infection"
    };
    private int sicknessCounter = 5;
    private String currentSickness = null;

    private Timer decayTimer;

    private String spritePath;
    private String sadSpritePath;

    public Pet(String name, String spritePath, String sadSpritePath) {
        this.name = name;
        this.hunger = 50;
        this.hydration = 50;
        this.health = 100;
        this.energy = 50;
        this.spritePath = spritePath;
        this.sadSpritePath = sadSpritePath;
    }

    public boolean feed(int feedAmount) {
        if (hunger >= 100)
            return false;

        hunger = clamp(hunger + feedAmount);
        energy = clamp(energy + 10);
        SoundManager.playSfx("../assets/sfx/cat_eating.wav", 0.0f);
        return true;
    }

    public String giveWater() {
        int oldHydration = hydration;
        hydration = clamp(hydration + 25);
        SoundManager.playSfx("../assets/sfx/cat_drinking_short.wav", 0.0f);
        if (hydration == 100 && oldHydration < 100) {
            return name + " is fully hydrated!";
        }
        return "";
    }

    public String giveMedicine(Medication medication) {
        int oldEnergy = energy;
        energy = clamp(energy + 30);
        SoundManager.playSfx("../assets/sfx/cat_gulp_med.wav", 0.0f);
        if (energy == 100 && oldEnergy < 100) {
            if (medication != null) {
                return name + " took " + medication.getName() + " and is now fully energized!";
            }
            return name + " took medicine and is now fully energized!";
        }

        if (medication != null) {
            return name + " took " + medication.getName() + ".";
        }
        return name + " took some medicine.";
    }

    

    private int clamp(int value) {
        return Math.max(0, Math.min(100, value));
    }

    public int getHealth() {
        return health;
    }
    public void setHealth(int health) {
        this.health = Math.max(0, Math.min(100, health));
    }

    public String getName() {
        return name;
    }

    public int getHunger() {
        return hunger;
    }
    public void setHunger(int hunger) {
        this.hunger = Math.max(0, Math.min(100, hunger));
    }

    public void setHydration(int hydration) {
        this.hydration = Math.max(0, Math.min(100, hydration));
    }
    public int getHydration() {
        return hydration;
    }

    public int getEnergy() {
        return energy;
    }
    public void setEnergy(int energy) {
        this.energy = Math.max(0, Math.min(100, energy));
    }

    public String getCurrentSickness() {
        return currentSickness;
    }

    public String getSpritePath() {
        return spritePath;
    }
    public String getSadSpritePath() {
        return sadSpritePath;
    }

    public void startDecay(int delayMs, int amount, Runnable onTick) {
        stopDecay();
        decayTimer = new Timer(delayMs, e -> {
            decayStats(amount);
            if (onTick != null) {
                onTick.run();
            }
        });
        decayTimer.start();
    }

    public void stopDecay() {
        if (decayTimer != null) {
            decayTimer.stop();
            decayTimer = null;
        }
    }

    public void decayStats(int amount) {
        setHunger(Math.max(0, getHunger() - amount * 2));
        setHydration(Math.max(0, getHydration() - amount));
        setEnergy(Math.max(0, getEnergy() - amount));

        // Lose health if thirsty and hungry
        if (getHunger() <= 0 || getHydration() <= 0 || isSick()) {
            setHealth(Math.max(0, getHealth() - amount * 4));
        }

        if (!isSick()) {
            sicknessCounter--;
            if (sicknessCounter <= 0) {
                sicknessCounter = 5;
                if (Math.random() < 0.5) {
                    int index = (int) (Math.random() * POSSIBLE_SICKNESSES.length);
                    currentSickness = POSSIBLE_SICKNESSES[index];
                    System.out.println("GOT " + currentSickness);
                }
            }
        }
    }

    public boolean isSick() {
        return currentSickness != null;
    }

    public boolean isSad() {
        return isSick() || health < 45 || hunger < 45 || hydration < 45 || energy < 45;
    }

    @Override
    public String toString() {
        return name + " | Hunger: " + hunger +
                " | Hydration: " + hydration + " | Energy: " + energy;
    }
}