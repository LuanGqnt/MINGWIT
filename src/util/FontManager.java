package util;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.GraphicsEnvironment;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;

public class FontManager {
    public static final Font PIXELIFY_SANS;

    static {
        Font loaded = null;
        try {
            // Option A: Load from classpath resources (e.g., /fonts/PixelifySans-Regular.ttf)
            try (InputStream is = FontManager.class.getResourceAsStream("../assets/fonts/PixelifySans-Regular.ttf")) {
                if (is != null) {
                    loaded = Font.createFont(Font.TRUETYPE_FONT, is);
                }
            }

            // Option B: Fallback to local file path if not on classpath
            if (loaded == null) {
                File fontFile = new File("../assets/fonts/PixelifySans-Regular.ttf");
                if (fontFile.exists()) {
                    loaded = Font.createFont(Font.TRUETYPE_FONT, fontFile);
                }
            }

            if (loaded != null) {
                GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(loaded);
            }
        } catch (FontFormatException | IOException e) {
            e.printStackTrace();
        }

        // Fallback if loading fails
        PIXELIFY_SANS = (loaded != null) ? loaded : new Font("Monospaced", Font.BOLD, 12);
    }

    public static Font pixelFont(int style, float size) {
        return PIXELIFY_SANS.deriveFont(style, size);
    }
}