# 2D RPG in plain Java

A top-down role-playing game written from scratch with Java and Swing. No game engine and no libraries. I started it in June 2025 to practise what I had learned in my first year of computer science.

![A building with locked wooden doors, surrounded by trees](docs/building.png)

## What works

- A 100 by 100 tile world loaded from three CSV layers: ground, props and objects
- A camera that follows the player
- Walking in eight directions, with separate idle and running animations
- Collision with tiles, props and objects
- Keys you can pick up, and doors that open only with the matching key

![The crossroads near the centre of the map](docs/map.png)

There are no characters to talk to, no combat and no saving yet.

## Run it

You need JDK 21 or newer.

macOS and Linux:

```sh
git clone https://github.com/erikonis/RPG-2D-game-java.git
cd RPG-2D-game-java
javac -d bin $(find src -name "*.java")
java -cp bin:src main.Main
```

On Windows, open the folder in IntelliJ IDEA or Eclipse and run `main.Main`.

Move with <kbd>W</kbd> <kbd>A</kbd> <kbd>S</kbd> <kbd>D</kbd>. Walk over a key to take it. Walk into a door to open it.

## How the code is organised

| Folder in `src` | Contents |
| --- | --- |
| `main` | Entry point |
| `gui` | Window, game loop at 60 frames per second, keyboard input |
| `game/map` | Loading and drawing the map layers |
| `game/entities` | Movement, animation, inventory |
| `game/objects` | Keys, doors and other items |
| `game/logic` | Collision checks |
| `resources` | Maps and graphics |

I kept a diary while building it: [src/DevLogs](src/DevLogs).

## Graphics

The graphics are not mine. The repository includes the free version of "Modern tiles", whose [licence](src/resources/textures/spreadsheets%20from%20net/Modern%20tiles_Free/LICENSE.txt) allows non-commercial use only. The sources of the other tiles, props and items are not recorded here. If one of them is yours, open an issue and I will credit or remove it.
