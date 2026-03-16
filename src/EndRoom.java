import bagel.Input;
import bagel.Keys;

import java.util.Map;
import java.util.Properties;

/**
 * Room where the game ends when the player either completes all rooms or dies
 */

public class EndRoom {
    private Player player;
    private Door door;
    private RestartArea restartArea;
    private boolean isGameOver = false;
    private boolean stopCurrentUpdateCall = false;

    public void initEntities(Properties gameProperties) {
        final String roomSuffix = "." + ShadowDungeon.END_ROOM_NAME;

        for (Map.Entry<Object, Object> entry : gameProperties.entrySet()) {
            final String key = String.valueOf(entry.getKey());
            if (!key.endsWith(roomSuffix)) {
                continue;
            }

            final String objectType = key.substring(0, key.length() - roomSuffix.length());
            final String propertyValue = String.valueOf(entry.getValue());

            // we ignore 0
            if ("0".equals(propertyValue)) {
                continue;
            }

            for (String coords : propertyValue.split(";")) {
                switch (objectType) {
                    case "door":
                        String[] parts = coords.split(",");
                        door = new Door(IOUtils.parseCoords(coords), parts[2]);
                        break;
                    case "restartarea":
                        restartArea = new RestartArea(IOUtils.parseCoords(coords));
                        break;
                    default:
                        break;
                }
            }
        }
    }

    public void update(Input input) {
        UserInterface.drawEndMessage(!isGameOver);
        if (isGameOver) {
            findDoor().lock();
        }

        door.update(player);
        door.draw();
        if (stopUpdatingEarlyIfNeeded()) {
            return;
        }

        restartArea.update(input, player);
        restartArea.draw();

        if (player != null) {
            player.update(input);
            player.draw();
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

    public void setPlayer(Player player) {
        this.player = player;
    }

    public void stopCurrentUpdateCall() {
        stopCurrentUpdateCall = true;
    }

    public Door findDoor() {
        return door;
    }

    public Door findDoorByDestination() {
        return door;
    }

    public void isGameOver() {
        isGameOver = true;
    }

    public void drawFrozen() {
        if (door != null) {
            door.draw();
        }
        if (restartArea != null) {
            restartArea.draw();
        }
        if (player != null) {
            player.draw();
        }
    }

}
