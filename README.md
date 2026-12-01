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
![Project Snapshot](./assets/images/readme/uml_white.png)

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
