import bagel.Image;
import bagel.util.Point;

public class Basket extends Obstacle implements Damageable {
    public Basket(Point position) {
        super(position, new Image("res/basket.png"));
    }

    @Override
    public void update(Player player) {
        // need to fix this later
    }

    @Override
    public void onHit(int dmg) {
        if (!active) {
            return;
        }
        deactivate();
    }

    @Override
    public boolean isDestroyed() {
        return !active;
    }
}
