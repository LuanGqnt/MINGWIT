package model;
import java.io.Serializable;
import javax.swing.Timer;

import util.SoundManager;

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
    private int sicknessCounter = 10;
    private String sickness = "";

    private Timer decayTimer;

    private String spritePath;
    private String sadSpritePath;

    public Pet(String name, String spritePath, String sadSpritePath) {
        this.name = name;
        this.hunger = 50;
        this.hydration = 50;
        this.health = 100;
        this.energy = 50;
        this.sickness = "";
        this.spritePath = spritePath;
        this.sadSpritePath = sadSpritePath;
    }

    public boolean feed(int feedAmount, int heartAmount) {
        if (hunger >= 100)
            return false;

        setHunger(getHunger() + feedAmount);
        setEnergy(getEnergy() + feedAmount - 5);
        setHealth(getHealth() + heartAmount);
        SoundManager.playSfx("../assets/sfx/cat/cat_eating.wav", 0.0f);
        return true;
    }

    public boolean hydrate(int hydrateAmount, int heartAmount) {
        if(hydration >= 100)
            return false;

        setHydration(getHydration() + hydrateAmount);
        setEnergy(getEnergy() + hydrateAmount - 5);
        setHealth(getHealth() + heartAmount);
        SoundManager.playSfx("../assets/sfx/cat/cat_drinking_short.wav", 0.0f);
        return true;
    }

    public boolean giveMedicine(Medicine medicine) {
        if(!getSickness().equals(medicine.getCureFor()))
            return false;

        setSickness("");
        setHealth(getHealth() + 20);;
        SoundManager.playSfx("../assets/sfx/cat/cat_gulp_med.wav", 0.0f);
        return true;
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

    public void setSickness(String sickness) {
        this.sickness = sickness;
    }
    public String getSickness() {
        return sickness;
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
        setHunger(getHunger() - amount * 2);
        setHydration(getHydration() - amount);
        setEnergy(getEnergy() - amount);

        // Lose health if thirsty and hungry
        if (getHunger() <= 0 || getHydration() <= 0 || isSick()) {
            setHealth(getHealth() - amount * 4);
        }

        if (!isSick()) {
            sicknessCounter--;
            if (sicknessCounter <= 0) {
                sicknessCounter = 10;
                if (Math.random() < 0.5) {
                    int index = (int) (Math.random() * POSSIBLE_SICKNESSES.length);
                    setSickness(POSSIBLE_SICKNESSES[index]);
                    System.out.println("GOT " + sickness);
                }
            }
        }
    }

    public boolean isSick() {
        return sickness != "";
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