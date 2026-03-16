import bagel.Image;
import bagel.util.Point;
import bagel.util.Rectangle;

public class KeyPickup {
    private Point pos;
    private Image img = new Image("res/key.png");
    private boolean active = true;

    public KeyPickup(Point pos) {
        this.pos = pos;
    }

    public void update(Player player) {
        if (!active) {
            return;
        }
        Rectangle r = img.getBoundingBoxAt(pos);
        if (r.intersects(player.getCurrImage().getBoundingBoxAt(player.getPosition()))) {
            player.addKey();
            active = false;
        }
    }

    public void draw() {
        if (active) {
            img.draw(pos.x, pos.y);
        }
    }
    public boolean isActive() {
        return active;
    }
}
