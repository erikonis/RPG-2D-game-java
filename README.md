# The Lost Lantern

A top-down role-playing game in plain Java. It uses no game engine and no library, only what comes with the JDK.

**[Play it in the browser](https://erikonis.github.io/play/lost-lantern/)** or read on the [project page](https://erikonis.github.io/projects/java-rpg/) how it works.

[![Build](https://github.com/erikonis/RPG-2D-game-java/actions/workflows/build.yml/badge.svg)](https://github.com/erikonis/RPG-2D-game-java/actions)

![The hero fights in the forest and against the Ember Spirit](docs/pictures/play.gif)

The lantern of Willow Village has gone out. Something came out of the old mine and carried its flame away. The way to bring it back leads through a forest, past two locked gates and down to the spirit that guards it.

| | |
| --- | --- |
| ![Elder Genji explains what happened](docs/pictures/conversation.png) | ![The inventory with sword, shield and potions](docs/pictures/inventory.png) |
| ![The entrance of the mine, lit only by the hero](docs/pictures/mine.png) | ![The Ember Spirit throws fire](docs/pictures/boss.png) |

## Play

In the [browser](https://erikonis.github.io/play/lost-lantern/), nothing has to be installed.

On a computer with Java 17 or newer, download `lost-lantern.jar` from the [latest version](https://github.com/erikonis/RPG-2D-game-java/releases/latest) and start it with `java -jar lost-lantern.jar`. To build it yourself:

```sh
./mvnw package
java -jar target/lost-lantern.jar
```

On Windows, use `mvnw.cmd package` for the first line. The game is a single file. It was played on Linux. On Windows and macOS, the automatic tests pass, among them a complete game played by a bot.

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

### In the browser

The same classes also run in a web page, without a server program and without Java:

```sh
./mvnw -f browser/pom.xml package
```

The folder `browser/target/lost-lantern` then contains the whole page, about 2.4 MB. Any web server can deliver it, for example `python3 -m http.server -d browser/target/lost-lantern`. It does not work when the file is opened directly, because browsers then refuse to load the maps and pictures. To put it into another page:

```html
<iframe src="lost-lantern/" title="The Lost Lantern" allow="fullscreen; gamepad" style="width: 100%; aspect-ratio: 700 / 442; border: 0"></iframe>
```

With the address `lost-lantern/#play` the game starts without a further click, for example after a button of the other page. The game pauses when it loses the focus or when the tab is hidden. The browser keeps the saved game. Phones get buttons on the screen, and a gamepad with the usual layout works as well: stick or cross to move, lower button to use, left to attack, right to roll, upper to drink, shoulders for inventory and map, start for pause. It was tested only with a simulated gamepad. In another page it needs `allow="fullscreen; gamepad"`.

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

### The version for the browser

[TeaVM](https://teavm.org) translates the compiled classes into JavaScript. The folder [`browser`](browser) contains only what a browser does differently:

- [`rpg.browser.awt`](browser/src/main/java/rpg/browser/awt) is the small part of `java.awt` that the game uses, drawn on a canvas. The compiler puts it in the place of the original, so the drawing code of the game is the same.
- [`Page`](browser/src/main/java/rpg/browser/Page.java) replaces the window, [`WebAudio`](browser/src/main/java/rpg/browser/WebAudio.java) the speakers and [`StoredText`](browser/src/main/java/rpg/browser/StoredText.java) the files on the disk.
- The music and sounds are the same recordings as Ogg Vorbis, made with `ffmpeg -i name.wav -map_metadata -1 -c:a libvorbis -q:a 1 name.ogg`.

The rules are the same, but a game with the same seed does not run the same way in both versions. TeaVM draws whole random numbers with another method, and where two paths are equally short its queue may prefer the other one. With the methods of the JDK in both places, 30 games played by the bot ended exactly alike.

## Tests

`./mvnw test` runs them. One test plays the whole story: a [bot](src/test/java/rpg/Bot.java) finds its way, talks, fights and lights the lantern. Others check that every place on every map can be reached, that every condition in the story can come true, and that a saved game continues as it was.

## The first version

I started this project in June 2025, after my first year of computer science, to practise what I had learned. That version had one map, collision, keys and doors. It is kept under the tag [`v0.1`](https://github.com/erikonis/RPG-2D-game-java/tree/v0.1), and its [diary](docs/first-version/DevLogs.txt) is still here. The present version is a new program that replaces it.

## Credits

Graphics, music and sounds come from the [Ninja Adventure Asset Pack](https://pixel-boy.itch.io/ninja-adventure-asset-pack) by Pixel-boy and AAA, released under [CC0](src/main/resources/LICENSE-graphics-and-sound.txt). Some letters of the font were redrawn to be easier to read.

The version for the browser contains parts of TeaVM by Alexey Andreev, released under the [Apache License 2.0](browser/src/main/page/LICENSE-TeaVM.txt).
