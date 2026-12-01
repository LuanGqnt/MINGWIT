import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JPanel;

public class ChecklistPanel extends JPanel {

    private final Player player;
    private final Runnable onClose;

    private BufferedImage checkedSprite;
    private BufferedImage uncheckedSprite;
    private BufferedImage closeButtonSprite;
    private BufferedImage bgSprite;

    private final JButton closeButton;

    public ChecklistPanel(Player player) {
        this(player, null);
    }

    public ChecklistPanel(Player player, Runnable onClose) {
        this.player = player;
        this.onClose = onClose;

        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(800, 600));
        setSize(800, 600);
        setOpaque(false);

        checkedSprite = SpriteLoader.loadImage("../assets/images/checked.png");
        uncheckedSprite = SpriteLoader.loadImage("../assets/images/unchecked.png");
        closeButtonSprite = SpriteLoader.loadImage("../assets/images/close_button.png");
        bgSprite = SpriteLoader.loadImage("../assets/images/checklist_background.png");

        closeButton = createCloseButton();
        closeButton.setBounds(800, 118, 44, 44);
        add(closeButton);
    }

    private JButton createCloseButton() {
        JButton button = new JButton();
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setOpaque(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        BufferedImage normalImg = SpriteLoader.scaleImage(closeButtonSprite, 1.0f);
        BufferedImage hoverImg = SpriteLoader.scaleImage(closeButtonSprite, 1.2f);

        ImageIcon normalIcon = new ImageIcon(normalImg);
        ImageIcon hoverIcon = new ImageIcon(hoverImg);

        button.setPreferredSize(new Dimension(hoverIcon.getIconWidth(), hoverIcon.getIconHeight()));
        button.setIcon(normalIcon);

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setIcon(hoverIcon);
                SoundManager.playSfx("../assets/sfx/button_hover.wav", 0f);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setIcon(normalIcon);
            }
        });


        button.addActionListener(e -> closePanel());
        return button;
    }

    private void closePanel() {
        SoundManager.playSfx("../assets/sfx/button_click.wav", 0f);
        if (onClose != null) {
            onClose.run();
        } else {
            setVisible(false);
        }
    }

    public void refresh() {
        if (player != null) {
            player.checkAndResetQuests();
        }
        revalidate();
        repaint();
    }

    public void doLayout() {
        super.doLayout();
        if (closeButton != null) {
            closeButton.setBounds(585, 118, 44, 44);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        int w = getWidth();
        int h = getHeight();

        // Dim background just like InventoryPanel
        g2d.setColor(new Color(0, 0, 0, 140));
        g2d.fillRect(0, 0, w, h);

        int cardW = Math.min(460, w - 80);
        int cardH = Math.min(340, h - 100);
        int cardX = (w - cardW) / 2;
        int cardY = (h - cardH) / 2;

        g2d.drawImage(bgSprite, -50, -50, 900, 700, this);

        Font prevFont = g2d.getFont();
        Font titleFont = FontManager.pixelFont(Font.BOLD, 20f);
        Font resetFont = FontManager.pixelFont(Font.PLAIN, 12f);
        Font questFont = FontManager.pixelFont(Font.BOLD, 15f);

        String title = "DAILY QUESTS";
        g2d.setFont(titleFont);
        FontMetrics titleFm = g2d.getFontMetrics();
        int titleX = cardX + (cardW - titleFm.stringWidth(title)) / 2;
        int titleY = cardY + 38;

        g2d.setColor(new Color(133, 70, 47));
        g2d.drawString(title, titleX, titleY);

        String subtitle = "Resets at 6:00 AM, 12:00 PM, 6:00 PM";
        g2d.setFont(resetFont);
        FontMetrics subFm = g2d.getFontMetrics();
        int subX = cardX + (cardW - subFm.stringWidth(subtitle)) / 2;
        int subY = titleY + 20;

        g2d.setColor(new Color(255, 255, 255));
        g2d.drawString(subtitle, subX, subY);

        if (player == null) {
            g2d.setFont(prevFont);
            return;
        }

        Map<String, Boolean> quests = player.getQuestChecklist();
        int iconSize = 28;
        int rowStartY = subY + 34;
        int rowStep = 54;
        int rowX = cardX + 36;

        g2d.setFont(questFont);
        FontMetrics qFm = g2d.getFontMetrics();

        int index = 0;
        for (Map.Entry<String, Boolean> entry : quests.entrySet()) {
            boolean done = Boolean.TRUE.equals(entry.getValue());
            int y = rowStartY + index * rowStep;

            // Subtle row container
            g2d.setColor(done ? new Color(46, 72, 44, 190) : new Color(40, 24, 15, 190));
            g2d.fillRoundRect(rowX - 10, y - 6, cardW - 52, 42, 8, 8);

            BufferedImage icon = done ? checkedSprite : uncheckedSprite;
            if (icon != null) {
                g2d.drawImage(icon, rowX, y, iconSize, iconSize, this);
            } else {
                g2d.setColor(done ? new Color(130, 235, 165) : new Color(200, 175, 145));
                g2d.drawRect(rowX, y, iconSize, iconSize);
                if (done) {
                    g2d.drawString("✓", rowX + 7, y + 20);
                }
            }

            String label = entry.getKey();
            int textX = rowX + iconSize + 14;
            int textY = y + (iconSize + qFm.getAscent() - qFm.getDescent()) / 2;

            g2d.setColor(done ? new Color(162, 242, 178) : new Color(245, 232, 212));
            g2d.drawString(label, textX, textY);

            String status = done ? "DONE" : "TODO";
            int statusW = qFm.stringWidth(status);
            int statusX = cardX + cardW - 36 - statusW;
            g2d.setColor(done ? new Color(130, 235, 165) : new Color(210, 170, 125));
            g2d.drawString(status, statusX, textY);

            index++;
        }

        g2d.setFont(prevFont);
    }
}