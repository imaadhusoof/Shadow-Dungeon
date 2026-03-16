import bagel.Font;
import bagel.Window;
import bagel.util.Point;

public class UserInterface {

    public static void drawStats(double health, double coins, int weaponLevel, int keys) {
        int fontSize = Integer.parseInt(ShadowDungeon.getGameProps().getProperty("playerStats.fontSize"));

        drawData(String.format("%s %.1f",
                        ShadowDungeon.getMessageProps().getProperty("healthDisplay"),
                        health),
                fontSize, IOUtils.parseCoords(ShadowDungeon.getGameProps().getProperty("healthStat")));

        drawData(String.format("%s %.0f",
                        ShadowDungeon.getMessageProps().getProperty("coinDisplay"),
                        coins),
                fontSize, IOUtils.parseCoords(ShadowDungeon.getGameProps().getProperty("coinStat")));

        drawData(String.format("%s %d",
                        ShadowDungeon.getMessageProps().getProperty("weaponDisplay"),
                        weaponLevel),
                fontSize, IOUtils.parseCoords(ShadowDungeon.getGameProps().getProperty("weaponStat")));

        drawData(String.format("%s %d",
                        ShadowDungeon.getMessageProps().getProperty("keyDisplay"),
                        keys),
                fontSize, IOUtils.parseCoords(ShadowDungeon.getGameProps().getProperty("keyStat")));

    }

    public static void drawStartMessages() {

        drawTextCentered("title",
                Integer.parseInt(ShadowDungeon.getGameProps().getProperty("title.fontSize")),
                Double.parseDouble(ShadowDungeon.getGameProps().getProperty("title.y")));

        drawTextCentered("moveMessage",
                Integer.parseInt(ShadowDungeon.getGameProps().getProperty("prompt.fontSize")),
                Double.parseDouble(ShadowDungeon.getGameProps().getProperty("moveMessage.y")));

        drawTextCentered("selectMessage",
                Integer.parseInt(ShadowDungeon.getGameProps().getProperty("prompt.fontSize")),
                Double.parseDouble(ShadowDungeon.getGameProps().getProperty("selectMessage.y")));


        int fontSize = Integer.parseInt(ShadowDungeon.getGameProps().getProperty("playerStats.fontSize"));
        drawData(ShadowDungeon.getMessageProps().getProperty("marineDescription"),
                fontSize, IOUtils.parseCoords(ShadowDungeon.getGameProps().getProperty("marineMessage")));
        drawData(ShadowDungeon.getMessageProps().getProperty("robotDescription"),
                fontSize, IOUtils.parseCoords(ShadowDungeon.getGameProps().getProperty("robotMessage")));
    }

    public static void drawEndMessage(boolean win) {
        String messageKey;
        if (win) {
            messageKey = "gameEnd.won";
        } else {
            messageKey = "gameEnd.lost";
        }
        drawTextCentered(
                messageKey,
                intProp("title.fontSize"),
                doubleProp("title.y")
        );
    }

    private static int intProp(String k) {
        return Integer.parseInt(ShadowDungeon.getGameProps().getProperty(k));
    }
    private static double doubleProp(String k) {
        return Double.parseDouble(ShadowDungeon.getGameProps().getProperty(k));
    }
    private static Point coord(String k) {
        return IOUtils.parseCoords(ShadowDungeon.getGameProps().getProperty(k));
    }

    public static void drawTextCentered(String textPath, int fontSize, double posY) {
        Font font = new Font("res/wheaton.otf", fontSize);
        String text = ShadowDungeon.getMessageProps().getProperty(textPath);
        double posX = (Window.getWidth() - font.getWidth(text)) / 2;
        font.drawString(text, posX, posY);
    }

    public static void drawData(String data, int fontSize, Point location) {
        Font font = new Font("res/wheaton.otf", fontSize);
        font.drawString(data, location.x, location.y);
    }

    public static void drawCharacterDescriptions() {
        int fontSize = Integer.parseInt(ShadowDungeon.getGameProps().getProperty("playerStats.fontSize"));
        String robotText  = ShadowDungeon.getMessageProps().getProperty("robotDescription");
        String marineText = ShadowDungeon.getMessageProps().getProperty("marineDescription");

        Point robotPos  = IOUtils.parseCoords(ShadowDungeon.getGameProps().getProperty("robotMessage"));
        Point marinePos = IOUtils.parseCoords(ShadowDungeon.getGameProps().getProperty("marineMessage"));

        drawData(robotText,  fontSize, robotPos);
        drawData(marineText, fontSize, marinePos);
    }
}
