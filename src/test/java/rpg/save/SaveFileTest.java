package rpg.save;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import rpg.item.Item;
import rpg.world.World;

class SaveFileTest {
    @TempDir
    Path folder;

    @Test
    void aSavedGameContinuesWhereItWas() throws IOException {
        World world = World.start(1);
        world.setFlag("met-elder");
        world.setFlag("chest:forest:57,32");
        world.enterAt("forest", 200, 330);
        world.setSteps(5000);
        world.player().restore(7, 40, 3, 4);
        world.player().inventory.add(Item.STICK, 1);
        world.player().inventory.add(Item.SWORD, 1);
        world.player().inventory.add(Item.POTION, 3);
        world.player().inventory.equip(Item.STICK);
        world.player().inventory.earn(42);
        SaveFile file = new SaveFile(folder.resolve("deep/saved.txt"));
        file.save(world);

        World loaded = file.load(2).orElseThrow();
        assertEquals("forest", loaded.level().id);
        assertEquals(200, loaded.player().x);
        assertEquals(330, loaded.player().y);
        assertEquals(world.flags(), loaded.flags());
        assertEquals(5000, loaded.steps());
        assertEquals(7, loaded.player().health());
        assertEquals(world.player().maxHealth(), loaded.player().maxHealth());
        assertEquals(40, loaded.player().experience());
        assertEquals(world.player().inventory.items(), loaded.player().inventory.items());
        assertEquals(Item.STICK, loaded.player().inventory.weapon());
        assertEquals(42, loaded.player().inventory.gold());
    }

    @Test
    void anEmptyHandStaysEmpty() throws IOException {
        World world = World.start(1);
        world.player().inventory.add(Item.SWORD, 1);
        world.player().inventory.equip(Item.SWORD);
        SaveFile file = new SaveFile(folder.resolve("saved.txt"));
        file.save(world);
        assertEquals(null, file.load(2).orElseThrow().player().inventory.weapon());
    }

    @Test
    void aDamagedFileIsNoGame() throws IOException {
        Path path = folder.resolve("saved.txt");
        SaveFile file = new SaveFile(path);
        assertTrue(file.load(1).isEmpty());
        Files.writeString(path, "version=1\nlevel=nowhere\nflags=\nx=1\ny=1\n");
        assertTrue(file.load(1).isEmpty());
        Files.writeString(path, "\u0000\u0001 nonsense");
        assertTrue(file.load(1).isEmpty());
    }

    @Test
    void aFileOfTheFirstReleaseStillLoads() throws IOException {
        Path path = folder.resolve("saved.txt");
        Files.writeString(path, "#The Lost Lantern\n#Mon Dec 28 00\\:00\\:00 EET 2026\nversion=1\nlevel=village\nx=90.5\ny=400.0\n"
                + "health=12\nextra-health=0\nexperience=0\nrank=1\ngold=8\nsteps=900\nweapon=\nshield=\n"
                + "flags=chest\\:village\\:4,27 met-elder\n");
        World loaded = new SaveFile(path).load(1).orElseThrow();
        assertTrue(loaded.hasFlag("chest:village:4,27"));
        assertTrue(loaded.hasFlag("met-elder"));
        assertEquals(8, loaded.player().inventory.gold());
    }

    @Test
    void settingsAreKeptAndLimited() {
        Path path = folder.resolve("settings.txt");
        Settings settings = new Settings(path);
        for (int i = 0; i < 20; i++) settings.changeMusic(1);
        settings.toggleFullScreen();
        Settings again = new Settings(path);
        assertEquals(Settings.LOUDEST, again.music());
        assertTrue(again.fullScreen());
        assertFalse(again.sounds() == 0);
    }
}
