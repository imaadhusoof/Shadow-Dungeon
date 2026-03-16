import bagel.Image;
import bagel.util.Point;

import java.util.List;

/** Key Bullet Kin: moves along a path, damages on contact, drops a key on death. */
public class KeyBulletKin extends Enemy {
    private final List<Point> path;
    private int index = 0;
    private final double speed;

    public KeyBulletKin(List<Point> path) {
        super(
                path.isEmpty() ? new Point(0, 0) : path.get(0),
                new Image("res/key_bullet_kin.png"),
                (int) Double.parseDouble(ShadowDungeon.getGameProps().getProperty("keyBulletKinHealth"))
        );
        this.path = path;
        this.speed = Double.parseDouble(ShadowDungeon.getGameProps().getProperty("keyBulletKinSpeed"));
    }

    @Override
    public void update(Player player, java.util.List<Fireball> fireballs) {
        if (dead || path.isEmpty()) return;

        Point target = path.get(index);
        double vx = target.x - pos.x;
        double vy = target.y - pos.y;
        double dist = Math.hypot(vx, vy);

        if (dist < speed) {
            pos = new Point(target.x, target.y);
            index = (index + 1) % path.size();
        } else {
            double nx = vx / dist, ny = vy / dist;
            pos = new Point(pos.x + nx * speed, pos.y + ny * speed);
        }

    }

    @Override
    protected void onDeath() {
        // Fix later
    }

    public boolean isDead() {
        return isDestroyed();
    }
}
