import bagel.Image;
import bagel.util.Point;

public class Bullet extends Projectile {
    private final int damage;

    private static int dmgForLevel(int level) {
        switch (level) {
            case Player.ELITE: return (int) Double.parseDouble(ShadowDungeon.getGameProps().getProperty("weaponEliteDamage"));
            case Player.ADVANCED: return (int) Double.parseDouble(ShadowDungeon.getGameProps().getProperty("weaponAdvanceDamage"));
            default: return (int) Double.parseDouble(ShadowDungeon.getGameProps().getProperty("weaponStandardDamage"));
        }
    }

    public Bullet(Point origin, Point target, int weaponLevel) {
        super(origin, target,
                Double.parseDouble(ShadowDungeon.getGameProps().getProperty("bulletSpeed")),
                new Image("res/bullet.png"));
        this.damage = dmgForLevel(weaponLevel);
    }

    public int getDamage() {
        return damage;
    }
}
