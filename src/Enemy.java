import bagel.Image;
import bagel.util.Point;
import bagel.util.Rectangle;

public abstract class Enemy implements Damageable {
    protected Point pos;
    protected Image img;
    protected int hp;
    protected boolean dead = false;
    protected double contactDps = Double.parseDouble(ShadowDungeon.getGameProps().getProperty("riverDamagePerFrame")
    );

    protected Enemy(Point pos, Image img, int hp) {
        this.pos = pos;
        this.img = img;
        this.hp = hp;
    }

    public Rectangle bbox() {
        return img.getBoundingBoxAt(pos);
    }

    public void draw() {
        if (!dead) {
            img.draw(pos.x, pos.y);
        }
    }

    public abstract void update(Player player, java.util.List<Fireball> fireballs);
    @Override
    public void onHit(int dmg) {
        if (dead) {
            return;
        }
        hp = hp - dmg;
        if (hp <= 0) {
            dead = true;
            onDeath();
        }
    }

    protected void onDeath() {

    }  // subclasses can reward coins or something (check later)

    @Override
    public boolean isDestroyed() {
        return dead;
    }
    public Point getPos(){
        return pos;
    }
}
