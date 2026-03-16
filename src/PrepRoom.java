import bagel.Input;
import bagel.Keys;

import java.util.Map;
import java.util.Properties;
import bagel.Image;
import bagel.util.Point;
/**
 * Room where the game starts
 */
public class PrepRoom {
    private Player player;
    private Door door;
    private RestartArea restartArea;
    private boolean stopCurrentUpdateCall = false;
    private Image robotShowImg  = new Image("res/robot_sprite.png");
    private Image marineShowImg = new Image("res/marine_sprite.png");
    private Point robotShowPos;
    private Point marineShowPos;

    public void initEntities(Properties gameProperties) {
        for (Map.Entry<Object, Object> entry: gameProperties.entrySet()) {
            String roomSuffix = String.format(".%s", ShadowDungeon.PREP_ROOM_NAME);
            if (entry.getKey().toString().contains(roomSuffix)) {  // not sure if this statements will work
                String objectType = entry.getKey().toString().substring(0, entry.getKey().toString().length() - roomSuffix.length());
                String propertyValue = entry.getValue().toString();

                switch (objectType) {
                    case "door":
                        String[] coordinates = propertyValue.split(",");
                        door = new Door(IOUtils.parseCoords(propertyValue), coordinates[2]);
                        break;
                    case "restartarea":
                        restartArea = new RestartArea(IOUtils.parseCoords(propertyValue));
                        break;
                    case "Robot":
                        robotShowPos  = IOUtils.parseCoords(propertyValue);
                        break;
                    case "Marine":
                        marineShowPos = IOUtils.parseCoords(propertyValue);
                        break;

                    default:
                }
            }
        }
        String robotPosStr  = gameProperties.getProperty("Robot");
        String marinePosStr = gameProperties.getProperty("Marine");
        if (robotPosStr != null && !robotPosStr.isBlank()) {
            robotShowPos = IOUtils.parseCoords(robotPosStr);
        }
        if (marinePosStr != null && !marinePosStr.isBlank()) {
            marineShowPos = IOUtils.parseCoords(marinePosStr);
        }
    }

    public void update(Input input) {
        UserInterface.drawStartMessages();

        if (marineShowPos != null) {
            marineShowImg.draw(marineShowPos.x, marineShowPos.y);
        }
        if (robotShowPos != null) {
            robotShowImg.draw(robotShowPos.x, robotShowPos.y);
        }
        UserInterface.drawCharacterDescriptions();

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

        boolean pressedR = input.wasPressed(Keys.R);
        boolean pressedM = input.wasPressed(Keys.M);

        if (pressedR) player.setCharacter(CharacterType.ROBOT);
        if (pressedM) player.setCharacter(CharacterType.MARINE);

        if (!door.isUnlocked() && (pressedR || pressedM)) {
            door.unlock(false);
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
