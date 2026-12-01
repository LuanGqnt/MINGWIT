package util;
import java.awt.Component;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.Comparator;
import javax.imageio.ImageIO;

public class SpriteLoader {
    public static BufferedImage loadImage(String fileName) {
        File file = resolvePath(fileName);

        try {
            if (file != null && file.exists() && file.isFile()) {
                return ImageIO.read(file);
            } else {
                System.out.println("Warning: Sprite not found -> " + (file != null ? file.getAbsolutePath() : fileName));
                return null;
            }
        } catch (IOException e) {
            System.out.println("Error loading image: " + fileName);
            return null;
        }
    }

    public static SpriteAnimation loadAnimationFromFolder(
        String folderPath,
        int frameCount,
        int frameDurationMs,
        boolean loop,
        int targetWidth,
        int targetHeight,
        Component targetComponent
    ) {
        File dir = resolvePath(folderPath);
        if (dir == null || !dir.exists() || !dir.isDirectory()) {
            System.out.println("Warning: Animation folder not found -> " + (dir != null ? dir.getAbsolutePath() : folderPath));
            return null;
        }

        File[] imageFiles = dir.listFiles((d, name) -> {
            String lower = name.toLowerCase();
            return lower.endsWith(".png") || lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".gif");
        });

        if (imageFiles == null || imageFiles.length == 0) {
            System.out.println("Warning: No frame images found in folder -> " + dir.getAbsolutePath());
            return null;
        }

        Arrays.sort(imageFiles, Comparator.comparing(File::getName, SpriteLoader::compareNatural));

        int totalToLoad = (frameCount > 0) ? Math.min(frameCount, imageFiles.length) : imageFiles.length;
        BufferedImage[] frames = new BufferedImage[totalToLoad];

        try {
            for (int i = 0; i < totalToLoad; i++) {
                BufferedImage rawFrame = ImageIO.read(imageFiles[i]);
                if (rawFrame == null) {
                    System.out.println("Warning: Unreadable frame image -> " + imageFiles[i].getAbsolutePath());
                    return null;
                }

                int finalW = (targetWidth > 0) ? targetWidth : rawFrame.getWidth();
                int finalH = (targetHeight > 0) ? targetHeight : rawFrame.getHeight();

                frames[i] = (finalW == rawFrame.getWidth() && finalH == rawFrame.getHeight())
                    ? rawFrame
                    : resizeFrame(rawFrame, finalW, finalH);
            }

            return new SpriteAnimation(frames, frameDurationMs, loop, targetComponent);
        } catch (IOException e) {
            System.out.println("Failed to load animation frames from '" + folderPath + "': " + e.getMessage());
            return null;
        }
    }

    private static File resolvePath(String rawPath) {
        if (rawPath == null || rawPath.isBlank()) {
            return null;
        }
        File file = new File(rawPath);
        if (file.exists()) {
            return file;
        }
        if (rawPath.startsWith("assets/") || rawPath.startsWith("assets\\")) {
            return file;
        }
        File underAssets = new File("assets" + File.separator + rawPath);
        return underAssets.exists() ? underAssets : file;
    }

    private static int compareNatural(String a, String b) {
        int i = 0, j = 0;
        while (i < a.length() && j < b.length()) {
            char ca = a.charAt(i);
            char cb = b.charAt(j);
            if (Character.isDigit(ca) && Character.isDigit(cb)) {
                int startA = i;
                while (i < a.length() && Character.isDigit(a.charAt(i))) i++;
                int startB = j;
                while (j < b.length() && Character.isDigit(b.charAt(j))) j++;

                String numA = a.substring(startA, i).replaceFirst("^0+", "");
                String numB = b.substring(startB, j).replaceFirst("^0+", "");
                if (numA.isEmpty()) numA = "0";
                if (numB.isEmpty()) numB = "0";

                if (numA.length() != numB.length()) {
                    return Integer.compare(numA.length(), numB.length());
                }
                int cmp = numA.compareTo(numB);
                if (cmp != 0) return cmp;
            } else {
                int cmp = Character.compare(Character.toLowerCase(ca), Character.toLowerCase(cb));
                if (cmp != 0) return cmp;
                i++;
                j++;
            }
        }
        return Integer.compare(a.length(), b.length());
    }

    public static BufferedImage scaleImage(BufferedImage original, float scaleFactor) {
        int targetWidth = Math.max(1, (int) (original.getWidth() * scaleFactor));
        int targetHeight = Math.max(1, (int) (original.getHeight() * scaleFactor));

        Image tmp = original.getScaledInstance(targetWidth, targetHeight, Image.SCALE_SMOOTH);
        BufferedImage resized = new BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = resized.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2d.drawImage(tmp, 0, 0, null);
        g2d.dispose();
        return resized;
    }

    // Single-sheet animations
    public static SpriteAnimation loadAnimation(
        String path,
        int frameWidth,
        int frameHeight,
        int frameCount,
        int frameDurationMs,
        boolean loop,
        int targetWidth,
        int targetHeight,
        Component targetComponent
    ) {
        try {
            File sheetFile = resolvePath(path);
            BufferedImage sheet = (sheetFile != null) ? ImageIO.read(sheetFile) : null;
            if (sheet == null || frameCount <= 0) {
                return null;
            }

            int sheetWidth = sheet.getWidth();
            int sheetHeight = sheet.getHeight();
            double cellWidth = (frameWidth > 0) ? frameWidth : ((double) sheetWidth / frameCount);
            double cellHeight = (frameHeight > 0) ? frameHeight : sheetHeight;

            int cols = Math.max(1, (int) Math.floor(sheetWidth / cellWidth));
            int finalW = (targetWidth > 0) ? targetWidth : (int) Math.round(cellWidth);
            int finalH = (targetHeight > 0) ? targetHeight : (int) Math.round(cellHeight);

            BufferedImage[] frames = new BufferedImage[frameCount];
            for (int i = 0; i < frameCount; i++) {
                int col = i % cols;
                int row = i / cols;

                int sx = (int) Math.round(col * cellWidth);
                int nextSx = (int) Math.round((col + 1) * cellWidth);
                int sy = (int) Math.round(row * cellHeight);
                int nextSy = (int) Math.round((row + 1) * cellHeight);

                int w = Math.max(1, Math.min(nextSx - sx, sheetWidth - sx));
                int h = Math.max(1, Math.min(nextSy - sy, sheetHeight - sy));

                if (sx >= sheetWidth || sy >= sheetHeight) {
                    System.out.println("Frame " + i + " exceeds sheet bounds for '" + path + "'");
                    return null;
                }

                BufferedImage rawFrame = sheet.getSubimage(sx, sy, w, h);
                frames[i] = resizeFrame(rawFrame, finalW, finalH);
            }

            return new SpriteAnimation(frames, frameDurationMs, loop, targetComponent);
        } catch (IOException e) {
            System.out.println("Failed to load animation '" + path + "': " + e.getMessage());
            return null;
        }
    }

    private static BufferedImage resizeFrame(BufferedImage source, int width, int height) {
        BufferedImage resized = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = resized.createGraphics();
        g2d.setRenderingHint(
            RenderingHints.KEY_INTERPOLATION,
            RenderingHints.VALUE_INTERPOLATION_BILINEAR
        );
        g2d.drawImage(source, 0, 0, width, height, null);
        g2d.dispose();
        return resized;
    }
}