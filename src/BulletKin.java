import bagel.Image;
import bagel.util.Point;

public class BulletKin extends Enemy {
    private static final int DEFAULT_ROBOT_EXTRA_COIN = 5;
    private int shootTimer;
    private final int period;
    private final int coinReward;

    public BulletKin(Point pos) {
        super(pos,
                new Image("res/bullet_kin.png"),
                (int) Double.parseDouble(ShadowDungeon.getGameProps().getProperty("bulletKinHealth")));
        this.period = Integer.parseInt(ShadowDungeon.getGameProps().getProperty("bulletKinShootFrequency"));
        this.coinReward = Integer.parseInt(ShadowDungeon.getGameProps().getProperty("bulletKinCoin"));
        this.shootTimer = period;
    }

    @Override
    public void update(Player player, java.util.List<Fireball> fireballs) {
        if (dead) {
            return;
        }
        shootTimer = shootTimer - 1;
        if (shootTimer <= 0) {
            fireballs.add(new Fireball(pos, player.getPosition()));
            shootTimer = period;
        }
    }

    @Override
    protected void onDeath() {
        int extra;
        if (ShadowDungeon.getGameProps().containsKey("robotExtraCoin")) {
            extra = Integer.parseInt(ShadowDungeon.getGameProps().getProperty("robotExtraCoin"));
        } else {
            extra = DEFAULT_ROBOT_EXTRA_COIN;
        }
        if (ShadowDungeonPlayerAccessor.isRobot()) {
            ShadowDungeonPlayerAccessor.earnCoins(coinReward + extra);
        } else {
            ShadowDungeonPlayerAccessor.earnCoins(coinReward);
        }
    }
}
