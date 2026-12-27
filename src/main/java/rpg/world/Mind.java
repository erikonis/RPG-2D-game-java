package rpg.world;

/** Decides what an enemy does. Every enemy has a mind of its own, which remembers what it is doing. */
interface Mind {
    void think(Enemy self, World world);
}
