import bagel.Image;
import bagel.util.Point;

/**
* Contains everything related to AshenBulletKin enemy
 *
 **/

public class AshenBulletKin extends BulletKin {
    public AshenBulletKin(Point pos) {
        super(pos);
        this.img = new Image("res/ashen_bullet_kin.png");
        this.hp = (int) Double.parseDouble(ShadowDungeon.getGameProps().getProperty("ashenBulletKinHealth"));
    }

    @Override
    public void update(Player player, java.util.List<Fireball> fireballs) {
        if (dead) {
            return;
        }
        int period = Integer.parseInt(ShadowDungeon.getGameProps().getProperty("ashenBulletKinShootFrequency"));
        if (this._timer-- <= 0) {
            fireballs.add(new Fireball(pos, player.getPosition()));
            this._timer = period;
        }
    }

    private int _timer = Integer.parseInt(ShadowDungeon.getGameProps().getProperty("ashenBulletKinShootFrequency"));

    @Override
    protected void onDeath() {
        int base = Integer.parseInt(ShadowDungeon.getGameProps().getProperty("ashenBulletKinCoin"));
        int extra = Integer.parseInt(ShadowDungeon.getGameProps().getProperty("robotExtraCoin"));
        if (ShadowDungeonPlayerAccessor.isRobot()) {
            ShadowDungeonPlayerAccessor.earnCoins(base + extra);
        } else {
            ShadowDungeonPlayerAccessor.earnCoins(base);
        }
    }
}
