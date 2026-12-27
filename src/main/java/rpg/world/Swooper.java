package rpg.world;

/** Circles above its home. When it sees the player it dives through them, flies on, and turns for the next dive. */
final class Swooper implements Mind {
    private double angle;
    private int diving;
    private int pause = 40;
    private double directionX;
    private double directionY;

    @Override
    public void think(Enemy self, World world) {
        Player player = world.player();
        if (diving > 0) {
            diving--;
            self.walk(world.level(), directionX, directionY, self.type.speed * 1.5);
            if (diving == 0) pause = 50 + world.random().nextInt(40);
            return;
        }
        if (pause > 0) pause--;
        angle += 0.045;
        boolean seen = self.sees(player, world, self.type.sight);
        double centreX = seen ? player.x : self.homeX;
        double centreY = seen ? player.y - 10 : self.homeY;
        double radius = seen ? 46 : 26;
        self.go(world, centreX + Math.cos(angle) * radius, centreY + Math.sin(angle) * radius * 0.7, self.type.speed);
        if (seen && pause == 0) {
            directionX = player.x - self.x;
            directionY = player.y - self.y;
            diving = 44;
            self.warn(10);
        }
    }
}
