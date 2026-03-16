import bagel.Image;
import bagel.util.Point;

public class Table extends Obstacle implements Damageable {
    public Table(Point position) {
        super(position, new Image("res/table.png"));
    }

    @Override
    public void update(Player player) {
        if (!active) {
            return;
        }
        if (bbox().intersects(player.getCurrImage().getBoundingBoxAt(player.getPosition()))) {
            player.move(player.getPrevPosition().x, player.getPrevPosition().y);
        }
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
