import bagel.util.Point;

import java.io.*;
import java.util.ArrayList;
import java.util.Properties;

/**
 * A utility class that provides methods to read and write files.
 */
public class IOUtils {
    /***
     * Read a properties file and return a Properties object
     * @param configFile: the path to the properties file
     * @return: Properties object
     */
    public static Properties readPropertiesFile(String configFile) {
        Properties appProps = new Properties();
        try {
            appProps.load(new FileInputStream(configFile));
        } catch(IOException ex) {
            ex.printStackTrace();
            System.exit(-1);
        }

        return appProps;
    }

    public static Point parseCoords(String coords) {
        String[] coordinates = coords.split(",");
        return new Point(
                Double.parseDouble(coordinates[0].trim()),
                Double.parseDouble(coordinates[1].trim())
        );
    }

    public static java.util.List<Point> parsePointList(String s) {
        java.util.ArrayList<Point> pts = new java.util.ArrayList<>();
        if (s == null || s.isBlank()) return pts;
        for (String token : s.split(";")) {
            String t = token.trim();
            if (!t.isEmpty()) {
                pts.add(parseCoords(t));
            }
        }
        return pts;
    }
}
