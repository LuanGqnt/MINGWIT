![Project Banner](./assets/images/readme/banner_mingwit.gif)

# 🐟 MINGWIT

A Java-based virtual pet game that turns everyday pet care into a fun, interactive experience. Create and customize your own pet, keep it fed, hydrated, and medicated, and go fishing to catch fish of different rarities, and earning points along the way!

> **Note:** The medication feature is for gameplay purposes only and does not provide real veterinary or medical advice.

## ✨ Features

- 🐱 **Pet Profile & Customization** – Create a pet (name, color, age).
- 🍗 **Food & Water Tracker** – Record what and how much your pet eats and drinks, compared against daily targets.
- 💊 **Medication Tracker** – Add medications with dosage, doses per day, and treatment duration. Mark them as completed.
- 📋 **Daily Care Checklist** – See which care tasks are still pending for the day.
- 🎣 **Mini Fishing Game** – Reel in fish of different rarities to earn points.
- 📥 **Save & Load** – Progress is saved locally; no internet connection require.

## 🚀 Getting Started

- Follow the instructions below to get a local copy of **Mingwit** up and running.

### Windows Command Prompt (`cmd.exe`)
   ```cmd
   cd src
   dir /s /b *.java > sources.txt && javac -d out @sources.txt && del sources.txt
   java -cp out Mingwit
   ```

#### One-Liner (Compile & Run)
```cmd
cd src && dir /s /b *.java > sources.txt && javac -d out @sources.txt && del sources.txt && java -cp out Mingwit
```

---

### Windows PowerShell
   ```powershell
   cd src
   javac -d out (Get-ChildItem -Path . -Filter *.java -Recurse).FullName
   java -cp out Mingwit
   ```

#### One-Liner (Compile & Run)
```powershell
cd src; javac -d out (Get-ChildItem -Path . -Filter *.java -Recurse).FullName; if ($?) { java -cp out Mingwit }
```

---

### macOS / Linux (`bash` / `zsh`)
   ```bash
   cd src/
   javac -d out $(find . -name "*.java")
   java -cp out Mingwit
   ```

#### One-Liner (Compile & Run)
```bash
cd src/ && javac -d out $(find . -name "*.java") && java -cp out Mingwit
```

## 🎮 Sample Gameplay
<table align="center">
  <tr>
    <td align="center" width="50%">
      <img src="./assets/images/readme/main_menu.png" width="100%" alt="Menu">
      <br>
      <strong>Menu</strong>
    </td>
    <td align="center" width="50%">
      <img src="./assets/images/readme/pet_create.png" width="100%" alt="Screenshot 2">
      <br>
      <strong>Create Pet</strong>
    </td>
  </tr>
  <tr>
    <td align="center" width="50%">
      <img src="./assets/images/readme/sick.png" width="100%" alt="Screenshot 3">
      <br>
      <strong>Pet Home</strong>
    </td>
    <td align="center" width="50%">
      <img src="./assets/images/readme/inventory.png" width="100%" alt="Screenshot 4">
      <br>
      <strong>Inventory</strong>
    </td>
  </tr>
    <tr>
    <td align="center" width="50%">
      <img src="./assets/images/readme/fishing_game.png" width="100%" alt="Screenshot 5">
      <br>
      <strong>Fishing Game</strong>
    </td>
    <td align="center" width="50%">
      <img src="./assets/images/readme/checklist.png" width="100%" alt="Screenshot 6">
      <br>
      <strong>Checklist</strong>
    </td>
  </tr>
</table>

## ☕ Java and OOP Concepts Used

| Concept | Where it is used |
|---|---|
| 🧩 **Classes and Objects** | Game parts are classes like `Pet`, `Player`, `Item`, and `SaveFile`. New objects are made when a pet is created or an item is caught. |
| ⚙️ **Methods** | `Pet` uses `feed()`, `hydrate()`, and `giveMedicine()`. Static methods like `SceneManager.goTo()` and `SoundManager.playSfx()` handle shared tasks.|
| 🩹 **Encapsulation** |Fields like the pet's `health` and `hunger` are private. They can only be changed through getters, setters, and methods like `feed()`. |
| 🧬 **Inheritance** | `Fish`, `Water`, and `Medicine` extend `Item`. `Window` extends `JFrame`, and all panels extend `JPanel`. |
| 🎭  **Polymorphism** | 	Each item overrides `use(Pet)`: `Fish` feeds, `Water` hydrates, and `Medicine` cures. `ItemStack` calls `item.use(pet)`, and Java picks the right one. |
| 🪄 **Abstraction** | The abstract `Item` class and the `MenuListener` and `OnPetCreated` interfaces define behavior without details. `SaveStorage` and `SoundManager` hide complex work. |
| 🚨 **Exception Handling** | `SaveStorage` catches file errors when loading saves. `SpriteLoader` and `SoundManager` catch missing-file and audio errors so the game doesn't crash. |
| 	🗃️ **Arrays / Data Handling** | Arrays store save slots `(SaveFile[])` and animation frames. A `List<ItemStack>` holds the inventory, and a `Map` tracks quests. |

## 📊 UML Diagram
```mermaid
---
config:
  layout: elk
  theme: redux-color
  class:
    hideEmptyMembersBox: true
---
classDiagram
direction TB

namespace src {
    class Mingwit {
        +main(String[] args) void$
    }

    class Window {
        -CardLayout cardLayout
        -JPanel mainContainer
        -SaveFile[] saves
        -SavePanel savePanel
        -Timer autosaveTimer
        -PetCreationPanel petCreationPanel
        -GamePanel gamePanel
        -FishingPanel fishingPanel
        +Window()
        +onPlayClicked() void
        +onSettingsClicked() void
        -onSlotSelected(int) void
        -onPetCreated(int, String, String, String) void
        -loadGame(SaveFile) void
        -startAutosaveTimer() void
        -applyAppIcon(String) void
    }

    class SceneManager {
        -CardLayout cardLayout$
        -JPanel container$
        +init(CardLayout, JPanel) void$
        +goTo(String) void$
    }

    class MainMenuPanel {
        -BufferedImage bgSprite
        -BufferedImage startButtonSprite
        -BufferedImage settingsSprite
        -BufferedImage exitSprite
        -SpriteAnimation catAnimation
        +MainMenuPanel(MenuListener)
        -createStyledButton(BufferedImage) JButton
        #paintComponent(Graphics) void
    }

    class MenuListener {
        <<interface>>
        +onPlayClicked() void
        +onSettingsClicked() void
    }

    class SavePanel {
        -SaveFile[] saves
        -JButton[] slotButtons
        -JButton[] deleteButtons
        -IntConsumer onDeleteSlot
        -BufferedImage bgSprite
        -BufferedImage slotButtonSprite
        -BufferedImage backButtonSprite
        -BufferedImage deleteButtonSprite
        +SavePanel(SaveFile[], IntConsumer, Runnable)
        +SavePanel(SaveFile[], IntConsumer, Runnable, IntConsumer)
        +refresh() void
        #paintComponent(Graphics) void
    }

    class SettingsPanel {
        -BufferedImage toggleOnSprite
        -BufferedImage toggleOffSprite
        -BufferedImage resetToDefaultSprite
        -BufferedImage backButtonSprite
        -BufferedImage bgSprite
        -BufferedImage panelSprite
        -JToggleButton masterButton
        -JToggleButton musicButton
        -JToggleButton sfxButton
        -String returnScene
        +SettingsPanel()
        +setReturnScene(String) void
        -loadFromSoundManager() void
        -createStyledButton(BufferedImage) JButton
        -createToggleButton() JToggleButton
        -updateToggleAppearance(JToggleButton) void
        #paintComponent(Graphics) void
    }

    class PetCreationPanel {
        -BufferedImage bgSprite
        -BufferedImage panelSprite
        -int slotIndex
        -JLabel titleLabel
        -JTextField nameField
        -String selectedPetType
        +PetCreationPanel(OnPetCreated, Runnable)
        -createPet(OnPetCreated) void
        -createImageToggleButton(BufferedImage, Runnable) JToggleButton
        -getSpritePaths(String) String[]
        +setSlotIndex(int) void
        #paintComponent(Graphics) void
    }

    class OnPetCreated {
        <<interface>>
        +accept(int, String, String, String) void
    }

    class GamePanel {
        -Pet pet
        -SpriteAnimation catAnimation
        -SpriteAnimation sadCatAnimation
        -InventoryPanel inventoryPanel
        -ChecklistPanel checklistPanel
        -BufferedImage bgSprite
        -HudStatSprites healthHud
        -HudStatSprites hungerHud
        -HudStatSprites hydrationHud
        -HudStatSprites energyHud
        -BufferedImage hugBackground
        -BufferedImage homeButtonSprite
        -BufferedImage checklistButtonSprite
        -boolean DEBUG_HITBOX
        -BufferedImage doorSprite
        -MouseHitbox doorHitbox
        -BufferedImage inventoryBagOpen
        -BufferedImage inventoryBagClose
        -MouseHitbox inventoryBagHitbox
        +GamePanel(Player, Pet, SavePanel)
        -setupKeyBindings() void
        -toggleInventory() void
        -toggleChecklist() void
        -drawHudRow(Graphics2D, HudStatSprites, double, int, int, int, int) void
        -createStyledButton(BufferedImage) JButton
        -drawSicknessTag(Graphics2D, String) void
        #paintComponent(Graphics) void
    }

    class Player {
        -String name
        -int score
        -List~ItemStack~ inventory
        -Map~String, Boolean~ questChecklist
        -long lastQuestResetMillis
        +Player(String)
        +addScore(int) void
        +getName() String
        +getScore() int
        +getInventory() List~ItemStack~
        +getInventorySlot(int) ItemStack
        +addItem(Item) void
        +removeItemStackQuantity(ItemStack) void
        -initQuests() void
        -getCurrentResetWindowMillis() long
        +checkAndResetQuests() void
        +completeQuest(String) void
        +isQuestCompleted(String) boolean
        +getQuestChecklist() Map
        +areAllQuestsCompleted() boolean
    }

    class Pet {
        -String name
        -int health
        -int hunger
        -int hydration
        -int energy
        -int sicknessCounter
        -String sickness
        -Timer decayTimer
        -String spritePath
        -String sadSpritePath
        +Pet(String, String, String)
        +feed(int, int) boolean
        +hydrate(int, int) boolean
        +giveMedicine(Medicine) boolean
        +getHealth() int
        +setHealth(int) void
        +getName() String
        +getHunger() int
        +setHunger(int) void
        +setHydration(int) void
        +getHydration() int
        +getEnergy() int
        +setEnergy(int) void
        +setSickness(String) void
        +getSickness() String
        +getSpritePath() String
        +getSadSpritePath() String
        +startDecay(int, int, Runnable) void
        +stopDecay() void
        +decayStats(int) void
        +isSick() boolean
        +isSad() boolean
        +toString() String
    }

    class ChecklistPanel {
        -Player player
        -Runnable onClose
        -BufferedImage checkedSprite
        -BufferedImage uncheckedSprite
        -BufferedImage closeButtonSprite
        -BufferedImage bgSprite
        -JButton closeButton
        +ChecklistPanel(Player)
        +ChecklistPanel(Player, Runnable)
        -createCloseButton() JButton
        -closePanel() void
        +refresh() void
        +doLayout() void
        #paintComponent(Graphics) void
    }

    class Item {
        <<abstract>>
        -String name
        -int value
        -String description
        -String rarity
        -String spritePath
        +Item(String, int, String, String, String)
        +use(Pet) boolean*
        +getName() String
        +getValue() int
        +getDescription() String
        +getRarity() String
        +getSpritePath() String
    }

    class Fish {
        -int feedAmount
        -int value
        +Fish(String, int, String, int, String, String)
        +use(Pet) boolean
        +getFeedAmount() int
        +rollRandomFish() Fish$
    }

    class Medicine {
        -String cureFor
        +Medicine(String, int, String, String, String, String)
        +use(Pet) boolean
        +getCureFor() String
        +rollRandomMedicine() Medicine$
    }

    class Water {
        -int hydrateAmount
        -int value
        +Water(String, int, String, int, String, String)
        +use(Pet) boolean
        +getHydrateAmount() int
        +rollRandomWater() Water$
    }

    class ItemStack {
        -Item item
        -int quantity
        +ItemStack(Item, int)
        +addQuantity(int) void
        +removeQuantity(int) void
        +use(Pet) boolean
        +getItem() Item
        +getQuantity() int
    }

    class InventoryPanel {
        -Player player
        -Pet pet
        -Runnable onInventoryChanged
        -Runnable onClose
        -int rows
        -int cols
        -BufferedImage bgSprite
        -BufferedImage inventorySlotsSprite
        -BufferedImage useButtonSprite
        -BufferedImage closeButtonSprite
        -JButton closeButton
        -JPanel actionButtonPanel
        -ItemStack selectedStack
        +InventoryPanel(Player, Pet, int, int, Runnable)
        -updateCloseButtonBounds() void
        +doLayout() void
        -closeClicked() void
        -initSlotHitboxes() void
        -onSlotClicked(int) void
        -useClicked() void
        +refresh() void
        -getItemSprite(String) BufferedImage
        -createStyledButton(BufferedImage) JButton
        -buildTooltipLines(Item) List
        -drawHoverTooltip(Graphics2D) void
        #paintComponent(Graphics) void
    }

    class FishingPanel {
        -Player player
        -Random random
        -BufferedImage rodSprite
        -BufferedImage baitSprite
        -BufferedImage backButtonSprite
        -SpriteAnimation oceanAnimation
        -CatchOverlayPanel catchOverlay
        -FishingState currentState
        -String statusMessage
        -Timer biteTimer
        -int mouseX
        -int mouseY
        +FishingPanel(Player)
        -handleCanvasClick(int, int) void
        -createStyledButton(BufferedImage) JButton
        -triggerBite() void
        -catchItem() void
        -showCatchOverlay(Item) void
        -hideCatchOverlay() void
        -resetFishingState() void
        #paintComponent(Graphics) void
    }

    class CatchOverlayPanel {
        -String fishName
        -String rarity
        -BufferedImage fishImage
        -JButton okButton
        +CatchOverlayPanel(String, String, BufferedImage, ActionListener)
        -getRarityColor() Color
        +doLayout() void
        #paintComponent(Graphics) void
    }

    class SaveFile {
        -Player player
        -Pet pet
        +SaveFile(Player, Pet)
        +isEmpty() boolean
        +getPlayer() Player
        +getPet() Pet
    }

    class SaveStorage {
        +loadAll() SaveFile[]$
        +saveAll(SaveFile[]) void$
    }

    class SoundManager {
        -Clip musicClip$
        +setMasterVolume(int) void$
        +getMasterVolume() int$
        +setMusicVolume(int) void$
        +getMusicVolume() int$
        +setSfxVolume(int) void$
        +getSfxVolume() int$
        +setMuted(boolean) void$
        +isMuted() boolean$
        +resetToDefaults() void$
        -clamp(int) int$
        +playSfx(String, float) void$
        +stopAllSfx() void$
        +playMusic(String, float) void$
        +stopMusic() void$
        -updateMusicVolume() void$
        -volumeToDb(int) float$
        -setClipVolume(Clip, float) void$
    }

    class SpriteLoader {
        +loadImage(String) BufferedImage$
        +loadAnimationFromFolder(String, int, int, boolean, int, int, Component) SpriteAnimation$
        -resolvePath(String) File$
        -compareNatural(String, String) int$
        +scaleImage(BufferedImage, float) BufferedImage$
        +loadAnimation(String, int, int, int, int, boolean, int, int, Component) SpriteAnimation$
        -resizeFrame(BufferedImage, int, int) BufferedImage$
    }

    class SpriteAnimation {
        -BufferedImage[] frames
        -int frameDurationMs
        -boolean loop
        -Component targetComponent
        -Timer timer
        -int currentIndex
        -boolean finished
        +SpriteAnimation(BufferedImage[], int, boolean, Component)
        -tick() void
        +play() void
        +stop() void
        +reset() void
        +draw(Graphics, int, int) void
        +isFinished() boolean
        +isPlaying() boolean
    }

    class MouseHitbox {
        -Rectangle bounds
        -Runnable onClick
        -boolean hovering
        -String hoverEnterSfx
        -String hoverExitSfx
        -BooleanSupplier blockClicks
        +MouseHitbox(int, int, int, int, Runnable)
        +setBlockClicks(BooleanSupplier) MouseHitbox
        +setHoverSounds(String, String) MouseHitbox
        +isClickBlocked() boolean
        +getBounds() Rectangle
        +isHovering() boolean
        +contains(Point) boolean
        +updateHover(Point, Component) boolean
        +clearHover(Component) void
        +handleClick(Point) boolean
        +drawDebug(Graphics2D) void
        +createMouseAdapter(Component, MouseHitbox) MouseAdapter
    }

    class FontManager {
        +Font PIXELIFY_SANS$
        +pixelFont(int, float) Font$
    }

    class HudStatSprites {
        ~BufferedImage full
        ~BufferedImage half
        ~BufferedImage empty
        ~int spriteW
        ~int spriteH
        ~HudStatSprites(String, int, int)
    }

    class FishingState {
        <<enumeration>>
        WAITING_FOR_CAST
        WAITING_FOR_BITE
        REELING
    }
    class JFrame
    class JPanel
    class Serializable {
        <<interface>>
    }
}

Window --|> JFrame
Window ..|> MenuListener
MainMenuPanel --|> JPanel
SavePanel --|> JPanel
SettingsPanel --|> JPanel
PetCreationPanel --|> JPanel
GamePanel --|> JPanel
ChecklistPanel --|> JPanel
InventoryPanel --|> JPanel
FishingPanel --|> JPanel
Item <|-- Fish
Item <|-- Medicine
Item <|-- Water
SaveFile ..|> Serializable
Player ..|> Serializable
Pet ..|> Serializable
ItemStack ..|> Serializable
Item ..|> Serializable
Mingwit ..> Window : starts
Window ..> SceneManager : navigates
Window ..> MainMenuPanel : creates
Window --> "0..1" SavePanel : savePanel
Window ..> SettingsPanel : creates
Window --> "0..1" PetCreationPanel : petCreationPanel
Window --> "0..1" GamePanel : gamePanel
Window --> "0..1" FishingPanel : fishingPanel
MainMenuPanel ..> MenuListener : callback parameter
PetCreationPanel ..> OnPetCreated : callback parameter
Window ..> OnPetCreated : supplies callback
Window --> "0..*" SaveFile : saves
SavePanel --> "0..*" SaveFile : saves
SaveFile --> "0..1" Player : player
SaveFile --> "0..1" Pet : pet
Window ..> SaveStorage : loads / saves
SaveStorage ..> SaveFile : persistence parameter and return type
GamePanel ..> Player : constructor parameter
GamePanel ..> SavePanel : constructor parameter
GamePanel --> "0..1" Pet : pet
GamePanel --> "0..1" InventoryPanel : inventoryPanel
GamePanel --> "0..1" ChecklistPanel : checklistPanel
GamePanel --> "0..1" SpriteAnimation : catAnimation
GamePanel --> "0..1" SpriteAnimation : sadCatAnimation
GamePanel --> "0..1" HudStatSprites : healthHud
GamePanel --> "0..1" HudStatSprites : hungerHud
GamePanel --> "0..1" HudStatSprites : hydrationHud
GamePanel --> "0..1" HudStatSprites : energyHud
GamePanel --> "0..1" MouseHitbox : doorHitbox
GamePanel --> "0..1" MouseHitbox : inventoryBagHitbox
ChecklistPanel --> "0..1" Player : player
InventoryPanel --> "0..1" Player : player
InventoryPanel --> "0..1" Pet : pet
InventoryPanel --> "0..1" ItemStack : selectedStack
InventoryPanel ..> Item : tooltip parameter
InventoryPanel ..> MouseHitbox : input handling
Player --> "0..*" ItemStack : inventory
Player ..> Item : addItem parameter
ItemStack --> "0..1" Item : item
Item ..> Pet : use parameter
ItemStack ..> Pet : delegates item use
Fish ..> Pet : feeds
Medicine ..> Pet : treats
Water ..> Pet : hydrates
Pet ..> Medicine : giveMedicine parameter
FishingPanel --> "0..1" Player : player
FishingPanel ..> Fish : generates catches
FishingPanel ..> Water : generates rewards
FishingPanel ..> Medicine : generates rewards
FishingPanel ..> Item : overlay parameter
FishingPanel --> "0..1" CatchOverlayPanel : catchOverlay
FishingPanel --> "0..1" SpriteAnimation : oceanAnimation
FishingPanel --> "0..1" FishingState : currentState
Window ..> SoundManager : audio
GamePanel ..> SoundManager : audio
FishingPanel ..> SoundManager : audio
SettingsPanel ..> SoundManager : audio settings
GamePanel ..> SpriteLoader : loads assets
FishingPanel ..> SpriteLoader : loads assets
SpriteLoader ..> SpriteAnimation : returns animations
MainMenuPanel --> "0..1" SpriteAnimation : catAnimation
GamePanel ..> FontManager : fonts
SavePanel ..> FontManager : fonts
```

<details> 
<summary> 🗃️ Project Structure</summary>

``` bash
📁 Mingwit/
├── 📁 assets/
│   ├── 📁 images/
│   ├── 📁 music/
│   └── 📁 sfx/
├── 📁 src/
│   ├── ☕ Mingwit.java
│   ├── 📁 model/
│   ├── 📁 panel/
│   └── 📁 util/
├── 📄 .gitignore
├── 📄 CODEOWNERS
├── 🖼️ icon.png
├── 💾 mingwit_saves.dat 
├── 📄 README.md
└── 🖼️ UML Diagram.png

📁 assets/            — game sprites (images/), background music (music/), and sound effects (sfx/)
📁 src/               — all Java source files for the game
💾 mingwit_saves.dat  — save data created automatically when you play
```
</details>


<details>
<summary> 📥 Installation </summary>

Follow the instructions below to get a local copy of **Mingwit** up and running.

   ```bash
   git clone https://github.com/LuanGqnt/MINGWIT.git
   cd MINGWIT
   ```
</details>

<details>
<summary> 📝 Prerequisites </summary>

- **Java Development Kit (JDK):** Make sure you have a JDK (JDK 17 or higher recommended) installed with `javac` available on your `PATH`.
  - Verify your installation by running:
    ```bash
    javac --version
    ```
  - If not installed, download a JDK such as [Eclipse Temurin (Adoptium)](https://adoptium.net/) or install via Homebrew on macOS (`brew install --cask temurin`).

</details>



## 👥  Team

| <h1 align="center">  🤖 Androids</h1> |
|--| 
![Project Screenshot](./assets/images/readme/team.jpg)

<table align="center">
  <tr>
    <td align="center" width="33%">
      <strong>Luis Andrei C. Gequinto</strong><br>
      Project Leader & Lead Programmer<br><br>
<a href="https://github.com/LuanGqnt">
  <img src="https://img.shields.io/badge/GITHUB-LuanGqnt-780606?style=for-the-badge&logo=github&logoColor=white&labelColor=600505" alt="GitHub">
</a>
    </td>
    <td align="center" width="33%">
      <strong>Yasmeen E. Ricafrente</strong><br>
      Composer, Programmer, & Documentation<br><br>
<a href="https://github.com/yaelzki">
  <img src="https://img.shields.io/badge/GITHUB-yaelzki-000435?style=for-the-badge&logo=github&logoColor=white&labelColor=33365D" alt="GitHub">
</a>
    </td>
    <td align="center" width="33%">
      <strong>Greisa Gwyneth A. Salamo</strong><br>
      Art, Lead UI Design & Programmer<br><br>
<a href="https://github.com/wailvr">
  <img src="https://img.shields.io/badge/GITHUB-wailvr-F88379?style=for-the-badge&logo=github&logoColor=white&labelColor=C76661" alt="GitHub">
</a>
    </td>
  </tr>
</table>

<p align="center">
  <img src="./assets/images/readme/gif-pasabog.gif" width="100%" alt="Project Banner">
</p>

## 🙏 Acknowledgments

The team would like to express its heartfelt gratitude to our Object-Oriented Programming (OOP) instructor Ms. Fatima Marie Agdon, for sharing their knowledge, guidance, and expertise in helping us understand and apply OOP concepts throughout the development of this project.

> ### Support our professor by checking out her GitHub! 💖
<p align="center">
  <a href="https://github.com/morepancakestacks">
    <img src="https://img.shields.io/badge/GITHUB-morepancakestacks-FF69B4?style=for-the-badge&logo=github&logoColor=white&labelColor=CC548F" alt="GitHub">
  </a>
</p>

We would also like to thank our team and peers for their cooperation, encouragement, and valuable support. Our deepest appreciation goes to our families and friends for their patience, understanding, and continuous motivation.

Above all, we give thanks and glory to our Lord Jesus Christ, for His endless blessings, strength, wisdom, and guidance throughout this journey.

And to the everyone, who has been part of making this project possible, Thank you! ❤️🐾
