package panel;
import javax.swing.*;

import model.Fish;
import model.Item;
import model.Medicine;
import model.Player;
import model.Water;
import util.FontManager;
import util.SceneManager;
import util.SoundManager;
import util.SpriteAnimation;
import util.SpriteLoader;

import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.Random;

class CatchOverlayPanel extends JPanel {
    private final String fishName;
    private final String rarity;
    private final BufferedImage fishImage;
    private final JButton okButton;

    public CatchOverlayPanel(String fishName, String rarity, BufferedImage fishImage, ActionListener onClose) {
        this.fishName = (fishName != null && !fishName.isBlank()) ? fishName : "Unknown Catch";
        this.rarity = (rarity != null && !rarity.isBlank()) ? rarity : "Common";
        this.fishImage = fishImage;

        setOpaque(false);
        setLayout(null);

        // Swallow mouse events so underlying fishing canvas isn't clicked
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                e.consume();
            }
        });

        okButton = new JButton("Keep");
        okButton.setFont(FontManager.pixelFont(Font.BOLD, 16f));
        okButton.setFocusPainted(false);
        okButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        okButton.addActionListener(onClose);
        add(okButton);
    }

    private Color getRarityColor() {
        switch (rarity.trim().toLowerCase()) {
            case "uncommon":
                return new Color(76, 217, 100);
            case "rare":
                return new Color(77, 166, 255);
            case "epic":
                return new Color(185, 103, 255);
            case "legendary":
                return new Color(255, 195, 45);
            default:
                return new Color(205, 214, 224); // Common
        }
    }

    @Override
    public void doLayout() {
        int cardW = 360;
        int cardH = 320;
        int cardX = (getWidth() - cardW) / 2;
        int cardY = (getHeight() - cardH) / 2;

        int btnW = 120;
        int btnH = 38;
        okButton.setBounds(cardX + (cardW - btnW) / 2, cardY + cardH - btnH - 20, btnW, btnH);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        int w = getWidth();
        int h = getHeight();

        // Semi-transparent dark backdrop
        g2d.setColor(new Color(0, 0, 0, 140));
        g2d.fillRect(0, 0, w, h);

        // Centered popup card
        int cardW = 360;
        int cardH = 320;
        int cardX = (w - cardW) / 2;
        int cardY = (h - cardH) / 2;

        Color rarityColor = getRarityColor();

        g2d.setColor(new Color(20, 32, 52, 245));
        g2d.fillRoundRect(cardX, cardY, cardW, cardH, 20, 20);

        g2d.setColor(rarityColor);
        g2d.setStroke(new BasicStroke(2.5f));
        g2d.drawRoundRect(cardX, cardY, cardW, cardH, 20, 20);

        // Header, fish name, and rarity label
        g2d.setFont(FontManager.pixelFont(Font.BOLD, 22f));
        g2d.setColor(new Color(255, 215, 80));
        String title = "CAUGHT!";
        int titleW = g2d.getFontMetrics().stringWidth(title);
        g2d.drawString(title, cardX + (cardW - titleW) / 2, cardY + 36);

        g2d.setFont(FontManager.pixelFont(Font.BOLD, 18f));
        g2d.setColor(Color.WHITE);
        int nameW = g2d.getFontMetrics().stringWidth(fishName);
        g2d.drawString(fishName, cardX + (cardW - nameW) / 2, cardY + 64);

        g2d.setFont(FontManager.pixelFont(Font.BOLD, 14f));
        g2d.setColor(rarityColor);
        String rarityText = rarity.toUpperCase();
        int rarityW = g2d.getFontMetrics().stringWidth(rarityText);
        g2d.drawString(rarityText, cardX + (cardW - rarityW) / 2, cardY + 86);

        // Fish sprite scaled to fit inside card
        if (fishImage != null) {
            int maxImg = 115;
            double scale = Math.min(
                (double) maxImg / fishImage.getWidth(),
                (double) maxImg / fishImage.getHeight()
            );
            int drawW = Math.max(1, (int) Math.round(fishImage.getWidth() * scale));
            int drawH = Math.max(1, (int) Math.round(fishImage.getHeight() * scale));
            int imgX = cardX + (cardW - drawW) / 2;
            int imgY = cardY + 96 + (maxImg - drawH) / 2;
            g2d.drawImage(fishImage, imgX, imgY, drawW, drawH, this);
        }
    }
}

public class FishingPanel extends JPanel {

    private Player player;
    private Random random;

    private BufferedImage rodSprite;
    private BufferedImage baitSprite;
    private BufferedImage backButtonSprite;
    private SpriteAnimation oceanAnimation;

    private CatchOverlayPanel catchOverlay;

    private enum FishingState {
        WAITING_FOR_CAST,
        WAITING_FOR_BITE,
        REELING
    }

    private FishingState currentState = FishingState.WAITING_FOR_CAST;

    private String statusMessage = "Click anywhere on the water to cast your line!";

    private Timer biteTimer;

    private int mouseX, mouseY;

    public FishingPanel(Player player) {
        this.player = player;
        this.random = new Random();

        baitSprite = SpriteLoader.loadImage("../assets/images/fishing_panel/bait.png");
        rodSprite = SpriteLoader.loadImage("../assets/images/fishing_panel/rod.png");
        backButtonSprite = SpriteLoader.loadImage("../assets/images/miscellaneous/back_button.png");
        oceanAnimation = SpriteLoader.loadAnimationFromFolder(
            "../assets/images/fishing_panel/ocean",
            0,
            350,
            true,
            800,
            600,
            this
        );
        if (oceanAnimation != null) {
            oceanAnimation.play();
        }

        setLayout(null); // Allows full-bounds overlay + positioned topPanel cleanly
        setBackground(new Color(13, 71, 161));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        topPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));

        JButton backButton = createStyledButton(backButtonSprite);
        backButton.setFocusPainted(false);
        backButton.addActionListener(e -> {
            hideCatchOverlay();
            resetFishingState();
            SoundManager.stopAllSfx();
            SoundManager.playMusic("../assets/music/mingwit_main_theme.wav", -10.0f);
            SceneManager.goTo("GAME");
        });

        topPanel.add(backButton, BorderLayout.WEST);
        add(topPanel);

        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                topPanel.setBounds(0, 0, getWidth(), 90);
                if (catchOverlay != null) {
                    catchOverlay.setBounds(0, 0, getWidth(), getHeight());
                }
            }
        });

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (catchOverlay != null) {
                    return; // Ignore water clicks while catch card is open
                }
                handleCanvasClick(e.getX(), e.getY());
            }
        });
    }

    private void handleCanvasClick(int mouseX_, int mouseY_) {
        if (currentState == FishingState.WAITING_FOR_CAST) {
            SoundManager.playSfx("../assets/sfx/fish/fishing_rod_woosh.wav", 0.0f);
            currentState = FishingState.WAITING_FOR_BITE;
            statusMessage = "Line cast! Waiting for a bite...";
            mouseX = mouseX_;
            mouseY = mouseY_;

            repaint();

            int waitTime = 1000 + random.nextInt(3000);

            if (biteTimer != null && biteTimer.isRunning()) {
                biteTimer.stop();
            }

            biteTimer = new Timer(waitTime, event -> triggerBite());
            biteTimer.setRepeats(false);
            biteTimer.start();
        } else if (currentState == FishingState.WAITING_FOR_BITE) {
            if (biteTimer != null) {
                biteTimer.stop();
            }
            statusMessage = "You reeled in too early and scared the fish away! Click water to cast again.";
            currentState = FishingState.WAITING_FOR_CAST;
            repaint();
        } else if (currentState == FishingState.REELING) {
            catchItem();
        }
    }

    private JButton createStyledButton(BufferedImage buttonSprite) {
        JButton button = new JButton();
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);

        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setOpaque(false);

        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        if (buttonSprite != null) {
            BufferedImage normalSprite = SpriteLoader.scaleImage(buttonSprite, 1.0f);
            BufferedImage hoverSprite = SpriteLoader.scaleImage(buttonSprite, 1.2f);

            ImageIcon normalIcon = new ImageIcon(normalSprite);
            ImageIcon hoverIcon = new ImageIcon(hoverSprite);

            button.setPreferredSize(new Dimension(hoverIcon.getIconWidth(), hoverIcon.getIconHeight()));
            button.setIcon(normalIcon);
            button.setHorizontalTextPosition(JButton.CENTER);
            button.setVerticalTextPosition(JButton.CENTER);

            button.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    button.setIcon(hoverIcon);
                    button.setFont(FontManager.pixelFont(Font.BOLD, 18f));
                    SoundManager.playSfx("../assets/sfx/button/button_hover.wav", 0f);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    button.setFont(FontManager.pixelFont(Font.BOLD, 16f));
                    button.setIcon(normalIcon);
                }
            });
        }

        return button;
    }

    private void triggerBite() {
        currentState = FishingState.REELING;
        statusMessage = "BITE! Click the water quickly to reel it in!";
        SoundManager.playSfx("../assets/sfx/fish/fish_bite.wav", -10.0f);
        repaint();
    }

    private void catchItem() {
        if (biteTimer != null) {
            biteTimer.stop();
        }

        Item catchedItem;

        int roll = random.nextInt(100); // 0 to 99

        if (roll < 60) {
            catchedItem = Fish.rollRandomFish();
        } else if (roll < 80) {
            catchedItem = Water.rollRandomWater();
        } else {
            catchedItem = Medicine.rollRandomMedicine();
        }

        player.addItem(catchedItem);
        player.completeQuest(Player.QUEST_FISHING);
        SoundManager.playSfx("../assets/sfx/fish/fishing_catch.wav", -15.0f);

        currentState = FishingState.WAITING_FOR_CAST;
        statusMessage = "You caught a " + catchedItem.getName() + "! Click water to cast again.";

        showCatchOverlay(catchedItem);
    }

    private void showCatchOverlay(Item caughtItem) {
        hideCatchOverlay();

        BufferedImage itemImage = (caughtItem.getSpritePath() != null)
            ? SpriteLoader.loadImage(caughtItem.getSpritePath())
            : null;

        String rarityLabel = (caughtItem.getRarity() != null)
            ? caughtItem.getRarity().toString()
            : "Common";

        catchOverlay = new CatchOverlayPanel(caughtItem.getName(), rarityLabel, itemImage, e -> {
            hideCatchOverlay();
            repaint();
        });
        catchOverlay.setBounds(0, 0, Math.max(getWidth(), 800), Math.max(getHeight(), 600));
        add(catchOverlay, 0);
        revalidate();
        repaint();
    }

    private void hideCatchOverlay() {
        if (catchOverlay != null) {
            remove(catchOverlay);
            catchOverlay = null;
            revalidate();
            repaint();
        }
    }

    private void resetFishingState() {
        if (biteTimer != null) {
            biteTimer.stop();
        }
        currentState = FishingState.WAITING_FOR_CAST;
        statusMessage = "Click anywhere on the water to cast your line!";
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();

        int baitX = mouseX - 20;
        int baitY = mouseY - 22;
        int baseSize = 40;
        double minScale = 0.55;
        double maxScale = 1.35;

        double t = (height > 0) ? Math.max(0.0, Math.min(1.0, (double) baitY / height)) : 0.5;
        double scale = minScale + t * (maxScale - minScale);
        int baitSize = (int) Math.round(baseSize * scale);
        int halfBait = baitSize / 2;

        double timeSec = System.nanoTime() / 1_000_000_000.0;
        double frequency = 50.0;
        double amplitude = 4.0 * scale;

        if (oceanAnimation != null) {
            oceanAnimation.draw(g2d, 0, 0);
        }

        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 18));
        FontMetrics fm = g2d.getFontMetrics();
        int textWidth = fm.stringWidth(statusMessage);

        if (currentState == FishingState.WAITING_FOR_BITE || currentState == FishingState.REELING) {
            g2d.setColor(new Color(255, 255, 255, 70));
            g2d.drawOval(mouseX - 30, mouseY - 15, 60, 30);
            g2d.drawOval(mouseX - 50, mouseY - 25, 100, 50);

            if (currentState == FishingState.REELING) {
                int shakeX = (int) Math.round(Math.sin(timeSec * frequency * Math.PI * 2.0) * amplitude);
                int shakeY = (int) Math.round(Math.cos(timeSec * frequency * 1.35 * Math.PI * 2.0) * (amplitude * 0.75));

                int drawX = baitX + shakeX;
                int drawY = baitY + shakeY;

                g2d.setColor(new Color(0, 0, 0));
                g2d.setStroke(new BasicStroke(1.5f));
                g2d.drawLine(drawX + halfBait, drawY + halfBait, 235, height - 217 + 30);

                g2d.drawImage(baitSprite, drawX, drawY, baitSize, baitSize, this);
            } else {
                g2d.setColor(new Color(0, 0, 0));
                g2d.setStroke(new BasicStroke(1.5f));
                g2d.drawLine(baitX + halfBait, baitY + halfBait, 235, height - 217 + 30);

                g2d.drawImage(baitSprite, baitX, baitY, baitSize, baitSize, this);
            }
        }

        g2d.drawImage(rodSprite, 0, height - 217 + 20, 256, 217, this);

        g2d.setColor(new Color(0, 0, 0, 100));
        g2d.fillRoundRect((width - textWidth - 40) / 2, height - 100, textWidth + 40, 45, 20, 20);
        g2d.setColor(Color.WHITE);
        g2d.drawString(statusMessage, (width - textWidth) / 2, height - 72);
    }
}