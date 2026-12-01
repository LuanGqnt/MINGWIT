import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Player implements Serializable {

    private static final long serialVersionUID = 1L;

    private String name;
    private int score;
    private List<ItemStack> inventory;

    public static final String QUEST_FISHING = "Play Fishing Game";
    public static final String QUEST_FOOD = "Give Food";
    public static final String QUEST_WATER = "Give Water";
    public static final String QUEST_MEDICINE = "Give Medicine";

    private final Map<String, Boolean> questChecklist = new LinkedHashMap<>();
    private long lastQuestResetMillis = 0L;

    public Player(String name) {
        this.name = name;
        this.score = 0;
        this.inventory = new ArrayList<>();

        initQuests();
    }

    public void addScore(int points) {
        if (points > 0) score += points;
    }

    public String getName() { return name; }
    public int getScore()   { return score; }
    public List<ItemStack> getInventory() { return inventory; }

    public ItemStack getInventorySlot(int slot) {
        if (slot < 0 || slot >= inventory.size()) {
            return null;
        }

        return inventory.get(slot);
    }

    public void addItem(Item newItem) {
        for (ItemStack slot : inventory) {
            if (slot.getItem().getName().equals(newItem.getName())) {
                slot.addQuantity(1);
                return;
            }
        }

        inventory.add(new ItemStack(newItem, 1));
    }

    public void removeItemStackQuantity(ItemStack stack) {
        for (int i = 0; i < inventory.size(); i++) {
            ItemStack stack_ = inventory.get(i);

            if (stack_ == stack) {
                stack.removeQuantity(1);

                if (stack.getQuantity() <= 0) {
                    inventory.remove(i);
                }
                return;
            }
        }
    }

    private void initQuests() {
        questChecklist.clear();
        questChecklist.put(QUEST_FISHING, false);
        questChecklist.put(QUEST_FOOD, false);
        questChecklist.put(QUEST_WATER, false);
        questChecklist.put(QUEST_MEDICINE, false);
        lastQuestResetMillis = getCurrentResetWindowMillis();
    }

    /**
     * Finds the most recent reset boundary (6:00 AM, 12:00 PM, or 6:00 PM)
     * at or before the current local time.
     */
    private long getCurrentResetWindowMillis() {
        ZoneId zone = ZoneId.systemDefault();
        LocalDateTime now = LocalDateTime.now(zone);
        LocalDate today = now.toLocalDate();

        LocalDateTime sixAm = today.atTime(LocalTime.of(6, 0));
        LocalDateTime twelvePm = today.atTime(LocalTime.of(12, 0));
        LocalDateTime sixPm = today.atTime(LocalTime.of(18, 0));

        LocalDateTime activeWindow;
        if (!now.isBefore(sixPm)) {
            activeWindow = sixPm;
        } else if (!now.isBefore(twelvePm)) {
            activeWindow = twelvePm;
        } else if (!now.isBefore(sixAm)) {
            activeWindow = sixAm;
        } else {
            // Between 12:00 AM and 5:59 AM -> belongs to yesterday's 6:00 PM window
            activeWindow = today.minusDays(1).atTime(LocalTime.of(18, 0));
        }

        return activeWindow.atZone(zone).toInstant().toEpochMilli();
    }

    /**
     * Resets all quests if a 6am, 12pm, or 6pm boundary has passed since the last check.
     */
    public void checkAndResetQuests() {
        long currentWindow = getCurrentResetWindowMillis();
        if (lastQuestResetMillis < currentWindow) {
            for (String key : questChecklist.keySet()) {
                questChecklist.put(key, false);
            }
            lastQuestResetMillis = currentWindow;
        }
    }

    public void completeQuest(String questName) {
        checkAndResetQuests();
        if (questChecklist.containsKey(questName)) {
            questChecklist.put(questName, true);
        }
    }

    public boolean isQuestCompleted(String questName) {
        checkAndResetQuests();
        return questChecklist.getOrDefault(questName, false);
    }

    public Map<String, Boolean> getQuestChecklist() {
        checkAndResetQuests();
        return new LinkedHashMap<>(questChecklist);
    }

    public boolean areAllQuestsCompleted() {
        checkAndResetQuests();
        return !questChecklist.containsValue(false);
    }
}