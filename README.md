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
| 🧩 **Classes and Objects** | MINGWIT is built from classes that each represent one part of the game, such as `Pet`, `Player`, `Item`, `ItemStack`, `SaveFile`, and the screen panels. Objects are created from these classes while the game runs. For example, when the player makes a new pet, `Window` creates a `Pet` object with its name and a `Player` object, then stores both in a `SaveFile` object. Fish caught in `FishingPanel` are created as `Fish` objects through `Fish.roll()`, and each one has its own name, rarity, and feed amount. |
| ⚙️ **Methods** | Methods define what each object can do. `Pet` has `feed()`, `giveWater()`, and `giveMedicine()` to care for the pet. `Player` has `addCoins()`, `addScore()`, and `addItem()` to track progress. The panels handle user actions with methods like `sellClicked()`, `useClicked()`, and `catchFish()`. Static methods are used for shared helpers that don't need an object, such as `SceneManager.goTo()`, `SoundManager.playSfx()`, `SaveStorage.saveAll()`, and `SpriteLoader.loadImage()`. |
| 🩹 **Encapsulation** | All attributes in Mingwit are private, like the `hunger`, `hydration`, and `energy` of `Pet` and the `coins` and `inventory` of `Player`. Other classes can only read them through public getters like `getHunger()` and `getCoins()`, and can only change them through methods like `feed()`, `addCoins()`, and `removeQuantity()`. This lets each class enforce its own rules, such as keeping hunger within a valid range. Internal logic is also kept private, such as `triggerBite()` and `resetFishingState()` in `FishingPanel`, so other classes can't call it. |
| 🧬 **Inheritance** | `Fish` and `Medication` both inherit from the abstract class `Item`. They reuse its `name`, `value`, and `description` attributes and add their own fields: `Fish` adds `rarity` and `feedAmount`, and `Medication` adds `dosage` and `schedule`. The game also inherits from Java Swing. `Window` extends `JFrame`, and every screen, including `MainMenuPanel`, `GamePanel`, `FishingPanel`, and `InventoryPanel`, extends `JPanel`. They get built-in window and drawing behavior without rewriting it. |
| 🎭  **Polymorphism** | `Fish` and `Medication` both override the `use(Pet pet)` method from `Item`. A fish feeds the pet, while a medication heals it and records a dose. `ItemStack` simply calls `item.use(pet)`, and Java picks the correct version at runtime. Because of this, one inventory list can hold both types of items. Each panel also overrides `paintComponent()` to draw its own screen, and `MainMenuPanel` calls `onPlayClicked()` through the `MenuListener` interface without knowing that `Window` is the class handling it. |
| 🪄 **Abstraction** | The abstract class `Item` declares `use(Pet pet)` without implementing it. That leaves the details to its subclasses. The interfaces `MenuListener` and `OnPetCreated` only state which methods a class must provide. Helper classes hide complicated work behind simple calls: `SceneManager` handles screen switching, `SaveStorage` handles file saving and loading, `SoundManager` handles audio, and `MouseHitbox` handles click detection. The `FishingState` enumeration reduces fishing to three clear states: waiting for a cast, waiting for a bite, and reeling |
| 🚨 **Exception Handling** | Exception handling protects the game from crashing when external resources fail. `SaveStorage.loadAll()` and `saveAll()` read and write the save file at `SAVE_FILE_PATH`, so they catch an `IOException` when the file is missing or damaged and return empty save slots instead. `SpriteLoader.loadImage()` catches errors when an image file can't be found. `SoundManager.playMusic()` and `playSfx()` catch audio errors like `LineUnavailableException`. If a sound fails, the game keeps running without it. |
| 	🗃️ **Arrays / Data Handling** | Mingwit uses arrays for fixed-size data and collections for data that changes size. Arrays include `SaveFile[]` saves, which holds the save slots, `JButton[]` `slotButtons` in `SavePanel`, and `BufferedImage[] frames` in `SpriteAnimation`, which stores animation frames. Collections include the player's inventory, a `List<ItemStack>`, and `List<MouseHitbox> slotHitboxes` for the clickable inventory slots. `InventoryPanel` also keeps a `Map<String, BufferedImage> itemSpriteCache`, so item images load once and are reused. Game data is kept between sessions by saving the `SaveFile` array through `SaveStorage`. |

## 📊 UML Diagram
![Project Snapshot](./assets/images/readme/uml_diagram.png)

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
