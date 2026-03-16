import bagel.Input;
import bagel.util.Point;

import java.util.ArrayList;
import java.util.Map;
import java.util.Properties;

/**
 * Room with doors that are locked until the plaer defeats all enemies
 */
public class BattleRoom {
    private Player player;
    private Door primaryDoor;
    private Door secondaryDoor;
    private KeyBulletKin keyBulletKin;
    private ArrayList<TreasureBox> treasureBoxes;
    private ArrayList<Wall> walls;
    private ArrayList<River> rivers;
    private boolean stopCurrentUpdateCall = false;
    private boolean isComplete = false;
    private final String nextRoomName;
    private final String roomName;
    private ArrayList<Bullet> bullets = new ArrayList<>();
    private ArrayList<Enemy> enemies = new ArrayList<>();
    private ArrayList<Fireball> fireballs = new ArrayList<>();
    private boolean activated = false;
    private ArrayList<Table> tables = new ArrayList<>();
    private ArrayList<Basket> baskets = new ArrayList<>();
    private ArrayList<KeyPickup> keyPickups = new ArrayList<>();

    public BattleRoom(String roomName, String nextRoomName) {
        walls = new ArrayList<>();
        rivers = new ArrayList<>();
        treasureBoxes = new ArrayList<>();
        this.roomName = roomName;
        this.nextRoomName = nextRoomName;
    }

    public void initEntities(Properties gameProperties) {
        final String roomSuffix = "." + roomName;

        for (Map.Entry<Object, Object> entry : gameProperties.entrySet()) {
            String key = entry.getKey().toString();

            if (!key.endsWith(roomSuffix)) {
                continue;
            }

            String objectType   = key.substring(0, key.length() - roomSuffix.length());
            String propertyValue = String.valueOf(entry.getValue()).trim();

            if (propertyValue.isEmpty() || "0".equals(propertyValue)) {
                continue;
            }

            switch (objectType) {
                case "primarydoor": {
                    String[] arr = propertyValue.split(",");
                    primaryDoor = new Door(IOUtils.parseCoords(propertyValue), arr[2], this);
                    break;
                }
                case "secondarydoor": {
                    String[] arr = propertyValue.split(",");
                    secondaryDoor = new Door(IOUtils.parseCoords(propertyValue), arr[2], this);
                    break;
                }
                case "keyBulletKin": {
                    java.util.List<Point> route = IOUtils.parsePointList(propertyValue);
                    keyBulletKin = new KeyBulletKin(route);
                    enemies.add(keyBulletKin);
                    break;
                }

                case "bulletKin": {
                    for (String c : propertyValue.split(";")) {
                        enemies.add(new BulletKin(IOUtils.parseCoords(c)));
                    }
                    break;
                }
                case "ashenBulletKin": {
                    for (String c : propertyValue.split(";")) {
                        enemies.add(new AshenBulletKin(IOUtils.parseCoords(c)));
                    }
                    break;
                }

                case "wall": {
                    for (String c : propertyValue.split(";")) {
                        walls.add(new Wall(IOUtils.parseCoords(c)));
                    }
                    break;
                }
                case "treasurebox": {
                    for (String c : propertyValue.split(";")) {
                        String[] arr = c.split(",");
                        treasureBoxes.add(new TreasureBox(IOUtils.parseCoords(c),
                                Double.parseDouble(arr[2])));
                    }
                    break;
                }
                case "river": {
                    for (String c : propertyValue.split(";")) {
                        rivers.add(new River(IOUtils.parseCoords(c)));
                    }
                    break;
                }

                case "table": {
                    for (String c : propertyValue.split(";")) {
                        tables.add(new Table(IOUtils.parseCoords(c)));
                    }
                    break;
                }
                case "basket": {
                    for (String c : propertyValue.split(";")) {
                        baskets.add(new Basket(IOUtils.parseCoords(c)));
                    }
                    break;
                }
                default:
            }
        }
    }


    public void update(Input input) {
        if (stopCurrentUpdateCall) {
            clearTransients();
            player = null;
            stopCurrentUpdateCall = false;
            return;
        }

        primaryDoor.update(player);
        primaryDoor.draw();
        if (stopUpdatingEarlyIfNeeded()) {
            return;
        }

        secondaryDoor.update(player);
        secondaryDoor.draw();
        if (stopUpdatingEarlyIfNeeded()) {
            return;
        }

        for (Wall wall : walls) {
            wall.update(player);
            wall.draw();
        }
        for (River river : rivers) {
            river.update(player);
            river.draw();
        }
        for (TreasureBox treasureBox : treasureBoxes) {
            if (treasureBox.isActive()) {
                treasureBox.update(input, player);
                treasureBox.draw();
            }
        }

        ArrayList<Table> aliveTables = new ArrayList<>();
        for (Table t : tables) {
            if (t.isActive()) {
                t.update(player);
                t.draw();
                aliveTables.add(t);
            }
        }
        tables = aliveTables;

        ArrayList<Basket> aliveBaskets = new ArrayList<>();
        for (Basket bsk : baskets) {
            if (bsk.isActive()) {
                bsk.update(player);
                bsk.draw();
                aliveBaskets.add(bsk);
            }
        }
        baskets = aliveBaskets;

        ShadowDungeonPlayerAccessor.setCurrent(player);

        if (activated) {
            ArrayList<Enemy> aliveEnemies = new ArrayList<>();
            for (Enemy e : enemies) {
                e.update(player, fireballs);
                if (!e.isDestroyed()) {
                    e.draw();
                    if (e.bbox().intersects(player.getCurrImage().getBoundingBoxAt(player.getPosition()))) {
                        player.receiveDamage(0.2);
                    }
                    aliveEnemies.add(e);
                }
            }
            enemies = aliveEnemies;

            if (keyBulletKin != null && keyBulletKin.isDead()) {
                Point dropAt = keyBulletKin.getPos();
                keyPickups.add(new KeyPickup(new Point(dropAt.x, dropAt.y)));
                keyBulletKin = null;
            }

            ArrayList<Fireball> aliveFireballs = new ArrayList<>();
            for (Fireball f : new ArrayList<>(fireballs)) {
                f.update();
                if (!f.isAlive()) {
                    continue;
                }

                boolean destroyed = false;

                for (Wall w : walls) {
                    if (f.bbox().intersects(w.bbox())) {
                        f.kill(); destroyed = true;
                        break;
                    }
                }
                if (destroyed) {
                    continue;
                }

                for (Table t : tables) {
                    if (t.isActive() && f.bbox().intersects(t.bbox())) {
                        f.kill(); destroyed = true;
                        break;
                    }
                }
                if (destroyed) {
                    continue;
                }
                for (Basket bsk : baskets) {
                    if (bsk.isActive() && f.bbox().intersects(bsk.bbox())) {
                        f.kill(); destroyed = true;
                        break;
                    }
                }
                if (destroyed) {
                    continue;
                }

                if (!primaryDoor.isUnlocked() && f.bbox().intersects(primaryDoor.bbox())) {
                    f.kill(); destroyed = true;
                }
                if (!destroyed && !secondaryDoor.isUnlocked() && f.bbox().intersects(secondaryDoor.bbox())) {
                    f.kill(); destroyed = true;
                }
                if (destroyed) {
                    continue;
                }

                if (f.bbox().intersects(player.getCurrImage().getBoundingBoxAt(player.getPosition()))) {
                    player.receiveDamage(f.getDamage());
                    f.kill();
                    continue;
                }

                f.draw();
                aliveFireballs.add(f);
            }
            fireballs = aliveFireballs;
        }

        ArrayList<KeyPickup> alivePickups = new ArrayList<>();
        for (KeyPickup kp : keyPickups) {
            kp.update(player);
            if (kp.isActive()) {
                kp.draw();
                alivePickups.add(kp);
            }
        }
        keyPickups = alivePickups;

        if (player != null) {
            player.tick(input, bullets);
            player.draw();
        }

        ArrayList<Bullet> aliveBullets = new ArrayList<>();
        for (Bullet b : bullets) {
            b.update();
            if (!b.isAlive()) {
                continue;
            }

            boolean consumed = false;

            if (activated) {
                for (Enemy e : enemies) {
                    if (!e.isDestroyed() && b.bbox().intersects(e.bbox())) {
                        e.onHit(b.getDamage());
                        b.kill();
                        consumed = true;
                        break;
                    }
                }
            }
            if (consumed) {
                continue;
            }

            for (Table t : tables) {
                if (t.isActive() && b.bbox().intersects(t.bbox())) {
                    t.onHit(b.getDamage());
                    b.kill();
                    consumed = true;
                    break;
                }
            }
            if (consumed) {
                continue;
            }

            for (Basket bs : baskets) {
                if (bs.isActive() && b.bbox().intersects(bs.bbox())) {
                    bs.onHit(b.getDamage());
                    b.kill();
                    int basketCoin = (int) Double.parseDouble(ShadowDungeon.getGameProps().getProperty("basketCoin"));
                    player.earnCoins(basketCoin);
                    consumed = true;
                    break;
                }
            }
            if (consumed) {
                continue;
            }

            for (Wall w : walls) {
                if (b.bbox().intersects(w.bbox())) {
                    b.kill();
                    consumed = true;
                    break;
                }
            }
            if (consumed) {
                continue;
            }

            if (!primaryDoor.isUnlocked() && b.bbox().intersects(primaryDoor.bbox())) {
                b.kill(); consumed = true;
            }
            if (!consumed && !secondaryDoor.isUnlocked() && b.bbox().intersects(secondaryDoor.bbox())) {
                b.kill(); consumed = true;
            }
            if (consumed) {
                continue;
            }

            b.draw();
            aliveBullets.add(b);
        }
        bullets = aliveBullets;

        if (noMoreEnemies() && !isComplete()) {
            setComplete(true);
            unlockAllDoors();
        }
    }


    private boolean stopUpdatingEarlyIfNeeded() {
        if (stopCurrentUpdateCall) {
            player = null;
            stopCurrentUpdateCall = false;
            return true;
        }
        return false;
    }

    public void stopCurrentUpdateCall() {
        stopCurrentUpdateCall = true;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }

    public Door findDoorByDestination(String roomName) {
        if (primaryDoor.getToRoomName().equals(roomName)) {
            return primaryDoor;
        } else {
            return secondaryDoor;
        }
    }

    private void unlockAllDoors() {
        primaryDoor.unlock(false);
        secondaryDoor.unlock(false);
    }

    public boolean isComplete() {
        return isComplete;
    }

    public void setComplete(boolean complete) {
        isComplete = complete;
    }

    public void activateEnemies() {
        activated = true;
    }

    public boolean noMoreEnemies() {
        return enemies.stream().allMatch(Enemy::isDestroyed);
    }

    private void clearTransients() {
        if (bullets != null) {
            bullets.clear();
        }
        if (fireballs != null) {
            fireballs.clear();
        }
        if (keyPickups != null) {
            keyPickups.clear();
        }
    }

    public void drawFrozen() {
        if (primaryDoor != null) {
            primaryDoor.draw();
        }

        if (secondaryDoor != null) {
            secondaryDoor.draw();
        }

        for (Wall w : walls) {
            w.draw();
        }

        for (River r : rivers) {
            r.draw();
        }

        for (TreasureBox t : treasureBoxes) {
            if (t.isActive()) {
                t.draw();
            }
        }

        if (keyBulletKin != null && !keyBulletKin.isDead()) {
            keyBulletKin.draw();
        }

        for (Enemy e : enemies) {
            if (!e.isDestroyed()) {
                e.draw();
            }
        }

        if (bullets != null) {
            for (Bullet b : bullets) {
                if (b.isAlive()) {
                    b.draw();
                }
            }
        }

        if (fireballs != null) {
            for (Fireball f : fireballs) {
                if (f.isAlive()) {
                    f.draw();
                }
            }
        }

        if (player != null) {
            player.draw();
        }
    }
}
