import bagel.Image;
import bagel.Input;
import bagel.Keys;
import bagel.util.Point;

public class StoreOverlay {
    private final Image img = new Image("res/store.png");
    private final Point pos;

    private final int costWeapon;
    private final int costHealth;
    private final int healthBonus;
    private boolean open = false;

    public StoreOverlay() {
        this.pos = IOUtils.parseCoords(ShadowDungeon.getGameProps().getProperty("store"));
        this.costWeapon = (int) Double.parseDouble(ShadowDungeon.getGameProps().getProperty("weaponPurchase"));
        this.costHealth = (int) Double.parseDouble(ShadowDungeon.getGameProps().getProperty("healthPurchase"));
        this.healthBonus = (int) Double.parseDouble(ShadowDungeon.getGameProps().getProperty("healthBonus"));
    }

    public boolean isOpen() {
        return open;
    }

    public void toggle() {
        open = !open;
    }

    public void draw() {
        img.draw(pos.x, pos.y);
    }

    public boolean handleInput(Input input, Player player) {
        boolean acted = false;
        if (input.wasPressed(Keys.L)) {
            if (player.getWeaponLevel() < 2 && player.trySpend(costWeapon)) {
                player.upgradeWeapon();
                acted = true;
            }
        }

        if (input.wasPressed(Keys.E)) {
            if (player.trySpend(costHealth)) {
                player.addHealth(healthBonus);
                acted = true;
            }
        }
        if (input.wasPressed(Keys.P)) {
            ShadowDungeon.resetGameState(ShadowDungeon.getGameProps());
            acted = true;
        }
        return acted;
    }
}
