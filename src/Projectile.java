import bagel.Image;
import bagel.Window;
import bagel.util.Point;
import bagel.util.Rectangle;

public abstract class Projectile {
    protected Point pos;
    protected double dx, dy;
    protected double speed;
    protected Image img;
    protected boolean alive = true;

    protected Projectile(Point origin, Point target, double speed, Image img) {
        this.pos = origin;
        this.speed = speed;
        this.img = img;

        double vx = target.x - origin.x;
        double vy = target.y - origin.y;
        double len = Math.hypot(vx, vy);
        if (len == 0) {
            len = 1;
        }
        this.dx = (vx / len) * speed;
        this.dy = (vy / len) * speed;
    }

    public void update() {
        pos = new Point(pos.x + dx, pos.y + dy);
        if (offscreen()) {
            alive = false;
        }
    }

    public void draw() {
        if (alive) {
            img.draw(pos.x, pos.y);
        }
    }

    public Rectangle bbox() {
        return img.getBoundingBoxAt(pos);
    }

    public boolean isAlive() {
        return alive;
    }
    public void kill() {
        alive = false;
    }

    private boolean offscreen() {
        if (pos.x < 0) {
            return true;
        }
        if (pos.x > Window.getWidth()) {
            return true;
        }
        if (pos.y < 0) {
            return true;
        }
        if (pos.y > Window.getHeight()) {
            return true;
        }
        return false;
    }
}
