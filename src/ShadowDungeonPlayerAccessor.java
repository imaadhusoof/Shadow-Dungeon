public final class ShadowDungeonPlayerAccessor {
    private static Player current;

    static void setCurrent(Player p) {
        current = p;
    }

    public static void earnCoins(int v) {
        if (current != null) {
            current.earnCoins(v);
        }
    }

    public static boolean isRobot() {
        if (current == null) {
            return false;
        }
        if (current.getCharacterType() == CharacterType.ROBOT) {
            return true;
        }
        return false;
    }
}
