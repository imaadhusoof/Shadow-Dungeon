import bagel.Image;
import bagel.util.Point;
import bagel.util.Rectangle;

public abstract class Obstacle {
    protected final Point position;
    protected final Image image;
    protected boolean active = true;

    protected Obstacle(Point position, Image image) {
        this.position = position;
        this.image = image;
    }

    public void update(Player player) {

    }

    public void draw() {
        if (active) {
            image.draw(position.x, position.y);
        }
    }

    public Rectangle bbox() {
        return image.getBoundingBoxAt(position);
    }

    public boolean isActive() {
        return active;
    }

    public void deactivate() {
        active = false;
    }
}
