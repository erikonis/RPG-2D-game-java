package rpg.world;

/**
 * The Ember Spirit. It drifts towards the player and alternates between three attacks. With half of its health
 * lost it becomes faster and calls small flames.
 */
final class Boss implements Mind {
    private enum Attack { DRIFT, RING, FAN, DASH }

    private Attack attack = Attack.DRIFT;
    private int timer = 100;
    private int turn;
    private boolean angry;
    private double directionX;
    private double directionY;

    @Override
    public void think(Enemy self, World world) {
        Player player = world.player();
        if (!player.isAlive()) return;
        timer--;
        if (!angry && self.health() <= self.maxHealth() / 2) {
            angry = true;
            call(self, world);
            world.message("The Ember Spirit flares up!");
        }
        double speed = self.type.speed * (angry ? 1.35 : 1);
        switch (attack) {
            case DRIFT -> {
                self.go(world, player.x, player.y - 4, speed);
                if (timer <= 0) prepare(self, player);
            }
            case RING -> {
                if (timer == 0) ring(self, world, angry ? 14 : 10);
                if (timer <= -20) rest();
            }
            case FAN -> {
                if (timer == 0 || timer == -16 || (angry && timer == -32)) fan(self, world, player);
                if (timer <= -45) rest();
            }
            case DASH -> {
                if (timer <= 0) self.walk(world.level(), directionX, directionY, 3);
                if (timer <= -34) rest();
            }
        }
    }

    private void prepare(Enemy self, Player player) {
        attack = switch (turn++ % 3) {
            case 0 -> Attack.FAN;
            case 1 -> Attack.DASH;
            default -> Attack.RING;
        };
        timer = 34;
        self.warn(34);
        directionX = player.x - self.x;
        directionY = player.y - self.y;
    }

    private void rest() {
        attack = Attack.DRIFT;
        timer = angry ? 70 : 105;
    }

    private static void ring(Enemy self, World world, int shots) {
        for (int i = 0; i < shots; i++) shoot(self, world, Math.PI * 2 * i / shots, 1.35);
        world.sound("fireball");
    }

    private static void fan(Enemy self, World world, Player player) {
        double angle = Math.atan2(player.y - self.y, player.x - self.x);
        for (int i = -1; i <= 1; i++) shoot(self, world, angle + i * 0.32, 1.9);
        world.sound("fireball");
    }

    private static void shoot(Enemy self, World world, double angle, double speed) {
        world.level().add(new Shot("fireball", self.x, self.y - 6, Math.cos(angle) * speed, Math.sin(angle) * speed, 2));
    }

    private static void call(Enemy self, World world) {
        for (int side = -1; side <= 1; side += 2) {
            world.level().add(new Enemy(EnemyType.FLAME, self.x + side * 34, self.y + 10, null));
            world.effect("smoke", self.x + side * 34, self.y + 10);
        }
    }
}
