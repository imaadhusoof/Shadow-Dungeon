import bagel.Image;
import bagel.util.Point;

public class Fireball extends Projectile {
    private final int damage;

    public Fireball(Point origin, Point target) {
        super(origin, target,
                Double.parseDouble(ShadowDungeon.getGameProps().getProperty("fireballSpeed")),
                new Image("res/fireball.png"));
        this.damage = (int) Double.parseDouble(
                ShadowDungeon.getGameProps().getProperty("fireballDamage"));
    }

    public int getDamage() {
        return damage;
    }
}
