import bagel.*;
import bagel.util.Point;
import bagel.util.Rectangle;


public class Player {
    public static final int STANDARD = 0;
    public static final int ADVANCED = 1;
    public static final int ELITE    = 2;
    public static final int MAX_WEAPON_LEVEL = ELITE;

    private Point prevPosition;
    private Point position;
    private Image currImage;
    private double health;
    private double speed;
    private double coins = 0;
    private boolean faceLeft = false;
    private int keys = 0;
    private int weaponLevel = STANDARD;
    private CharacterType character = CharacterType.ROBOT;
    private int fireCooldown = 0;

    private static final Image PLAYER_RIGHT = new Image("res/player_right.png");
    private static final Image PLAYER_LEFT  = new Image("res/player_left.png");
    private static final Image ROBOT_RIGHT  = new Image("res/robot_right.png");
    private static final Image ROBOT_LEFT   = new Image("res/robot_left.png");
    private static final Image MARINE_RIGHT = new Image("res/marine_right.png");
    private static final Image MARINE_LEFT  = new Image("res/marine_left.png");

    private Image rightImage = PLAYER_RIGHT;
    private Image leftImage  = PLAYER_LEFT;


    public Player(Point position) {
        this.position = position;
        this.currImage = PLAYER_RIGHT;
        this.speed  = Double.parseDouble(ShadowDungeon.getGameProps().getProperty("movingSpeed"));
        this.health = Double.parseDouble(ShadowDungeon.getGameProps().getProperty("initialHealth"));
        this.coins  = Double.parseDouble(ShadowDungeon.getGameProps().getProperty("initialCoins"));
    }

    public void update(Input input) {
        double currX = position.x;
        double currY = position.y;

        if (input.isDown(Keys.A)) {
            currX -= speed;
        }
        if (input.isDown(Keys.D)) {
            currX += speed;
        }
        if (input.isDown(Keys.W)) {
            currY -= speed;
        }
        if (input.isDown(Keys.S)) {
            currY += speed;
        }

        if (input.getMouseX() < currX) {
            faceLeft = true;
        } else {
            faceLeft = false;
        }

        Rectangle rect = currImage.getBoundingBoxAt(new Point(currX, currY));
        Point topLeft = rect.topLeft();
        Point bottomRight = rect.bottomRight();
        if (topLeft.x >= 0 && bottomRight.x <= Window.getWidth()
                && topLeft.y >= 0 && bottomRight.y <= Window.getHeight()) {
            move(currX, currY);
        }
    }

    public void move(double x, double y) {
        prevPosition = position;
        position = new Point(x, y);
    }

    public void draw() {
        if (faceLeft) {
            currImage = leftImage;
        } else {
            currImage = rightImage;
        }

        currImage.draw(position.x, position.y);
        UserInterface.drawStats(health, coins, weaponLevel, keys);
    }

    public void setCharacter(CharacterType type) {
        this.character = type;
        switch (type) {
            case ROBOT:
                rightImage = ROBOT_RIGHT; leftImage = ROBOT_LEFT;
                break;
            case MARINE:
                rightImage = MARINE_RIGHT; leftImage = MARINE_LEFT;
                break;
        }
    }

    public void earnCoins(double coins) {
        this.coins += coins;
    }

    public void receiveDamage(double damage) {
        health -= damage;
        if (health <= 0) {
            ShadowDungeon.changeToGameOverRoom();
        }
    }

    public void addKey() {
        keys++;
    }

    public boolean consumeKey() {
        if (keys > 0) {
            keys--;
            return true;
        }
        return false;
    }

    public int getWeaponLevel() {
        return weaponLevel;
    }

    public void upgradeWeapon() {
        if (weaponLevel < MAX_WEAPON_LEVEL) {
            weaponLevel++;
        }
    }

    public boolean isRiverImmune() {
        return character == CharacterType.MARINE;
    }

    public Point getPosition() {
        return position;
    }

    public Image getCurrImage() {
        return currImage;
    }

    public Point getPrevPosition() {
        return prevPosition;
    }

    public CharacterType getCharacterType() {
        return character;
    }

    public int getKeyCount() {
        return keys;
    }

    public void tick(Input input, java.util.List<Bullet> bullets) {
        update(input);
        if (fireCooldown > 0) {
            fireCooldown--;
        }
        if (input.isDown(MouseButtons.LEFT) && fireCooldown == 0) {
            bullets.add(new Bullet(
                    position,
                    new Point(input.getMouseX(), input.getMouseY()),
                    weaponLevel
            ));
            fireCooldown = Integer.parseInt(ShadowDungeon.getGameProps().getProperty("bulletFreq"));
        }
    }

    public boolean trySpend(int amount) {
        if (coins >= amount) {
            coins = coins - amount;
            return true;
        }
        return false;
    }

    public double getCoins() {
        return coins;
    }

    public void addHealth(int amount) {
        this.health = this.health + amount;
    }
    public double getHealth(){
        return health;
    }

    public int getCurrentWeaponDamage() {
        switch (weaponLevel) {
            case ELITE:
                return Integer.parseInt(ShadowDungeon.getGameProps().getProperty("weaponEliteDamage"));
            case ADVANCED:
                return Integer.parseInt(ShadowDungeon.getGameProps().getProperty("weaponAdvanceDamage"));
            default:
                return Integer.parseInt(ShadowDungeon.getGameProps().getProperty("weaponStandardDamage"));
        }
    }
}
