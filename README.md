# The Lost Lantern

A top-down role-playing game in plain Java. It uses no game engine and no library, only what comes with the JDK.

[Project page](https://erikonis.github.io/projects/java-rpg/) with a film and an explanation of how it works.

![The hero fights in the forest and against the Ember Spirit](docs/pictures/play.gif)

The lantern of Willow Village has gone out. Something came out of the old mine and carried its flame away. The way to bring it back leads through a forest, past two locked gates and down to the spirit that guards it.

| | |
| --- | --- |
| ![Elder Genji explains what happened](docs/pictures/conversation.png) | ![The inventory with sword, shield and potions](docs/pictures/inventory.png) |
| ![The entrance of the mine, lit only by the hero](docs/pictures/mine.png) | ![The Ember Spirit throws fire](docs/pictures/boss.png) |

## Play

You need Java 17 or newer. Clone the repository, then build and start the game:

```sh
./mvnw package
java -jar target/lost-lantern.jar
```

On Windows, use `mvnw.cmd package` for the first line. The game is a single file. It was tested on Linux; Windows and macOS have the same Java, but nobody has tried them yet.

| Key | Action |
| --- | --- |
| <kbd>W</kbd> <kbd>A</kbd> <kbd>S</kbd> <kbd>D</kbd> or arrows | Move |
| <kbd>Space</kbd> or <kbd>J</kbd> | Attack |
| <kbd>E</kbd> or <kbd>Enter</kbd> | Talk, open, use |
| <kbd>Shift</kbd> or <kbd>K</kbd> | Roll. Nothing can hit you while you roll |
| <kbd>Q</kbd> | Drink a potion |
| <kbd>I</kbd> or <kbd>Tab</kbd> | Inventory |
| <kbd>M</kbd> | Map |
| <kbd>Esc</kbd> | Pause, save, settings |
| <kbd>F11</kbd> | Full screen |

The game saves at doors, chests and statues, and when you close the window. The saved game and the settings are in the folder `.lost-lantern` in your home directory.

## What is in it

- Seven connected maps: a village with three houses, a forest, a mine and the hall of the spirit
- Seven kinds of enemies with five behaviours: some chase, some charge, some dive, some keep their distance and shoot
- Swords, a shield, potions, keys, chests, and a merchant who buys and sells
- Experience that raises health and strength
- People whose words depend on what you have done, a main quest and a side quest
- Darkness below the ground, with light around the hero, crystals and fire
- Music and sounds with separate volumes

## How it is built

The rules of the game know nothing about windows, keys or pictures. Every step, 60 times per second, the world receives what the player wants to do and answers with a list of events. The display shows the world and turns the events into sounds, numbers and smoke.

```mermaid
flowchart LR
    Keys --> Controls --> Screens
    Screens -- intent --> World
    World -- events --> Screens
    Maps[Map files] --> World
    Story[Story files] --> World
    World --> View --> Window
    Screens --> Audio
```

| Package | Contents |
| --- | --- |
| [`rpg.world`](src/main/java/rpg/world) | Levels, movement, collision, combat, behaviour of the enemies, search for paths |
| [`rpg.item`](src/main/java/rpg/item) | Items and the inventory |
| [`rpg.story`](src/main/java/rpg/story) | Conversations, conditions and goals |
| [`rpg.save`](src/main/java/rpg/save) | Saved game and settings |
| [`rpg.view`](src/main/java/rpg/view) | Ground, figures, light, particles and the pixel font |
| [`rpg.screen`](src/main/java/rpg/screen) | Title, pause, inventory, shop, map and the other screens |
| [`rpg.audio`](src/main/java/rpg/audio) | Music and sounds |

Some decisions behind it:

- **Fixed steps.** The world always advances by 1/60 of a second. The speed of the game does not depend on the computer, and a test can repeat a game exactly.
- **Maps and story are text.** A [map file](src/main/resources/maps/forest.txt) looks like the map, with one character per cell. A [story file](src/main/resources/story/conversations.txt) contains who says what under which condition. Both can be changed without touching the code.
- **Enemies share one class.** Numbers such as health and speed are in a [table](src/main/java/rpg/world/EnemyType.java). Behaviour is a separate object that an enemy receives.
- **Paths around obstacles.** An enemy that loses sight of the hero follows with the A* algorithm.
- **Borders of paths and lakes.** Which of 47 pictures a cell needs follows from its eight neighbours, so the maps only say where the water is.

## Tests

`./mvnw test` runs them. One test plays the whole story: a [bot](src/test/java/rpg/Bot.java) finds its way, talks, fights and lights the lantern. Others check that every place on every map can be reached, that every condition in the story can come true, and that a saved game continues as it was.

## The first version

I started this project in June 2025, after my first year of computer science, to practise what I had learned. That version had one map, collision, keys and doors. It is kept under the tag [`v0.1`](https://github.com/erikonis/RPG-2D-game-java/tree/v0.1), and its [diary](docs/first-version/DevLogs.txt) is still here. The present version is a new program that replaces it.

## Credits

Graphics, music and sounds come from the [Ninja Adventure Asset Pack](https://pixel-boy.itch.io/ninja-adventure-asset-pack) by Pixel-boy and AAA, released under [CC0](src/main/resources/LICENSE-graphics-and-sound.txt). Some letters of the font were redrawn to be easier to read.
