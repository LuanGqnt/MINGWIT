import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.awt.image.BufferedImage;
import java.util.function.IntConsumer;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class SavePanel extends JPanel {

    private SaveFile[] saves;
    private JButton[] slotButtons = new JButton[3];
    private BufferedImage bgSprite;
    private BufferedImage slotButtonSprite;
    private BufferedImage backButtonSprite;

    public SavePanel(SaveFile[] saves, IntConsumer onSlotSelected, Runnable onBack) {
        this.saves = saves;

        bgSprite = SpriteLoader.loadImage("../assets/images/save_panel_background.png");
        slotButtonSprite = SpriteLoader.loadImage("../assets/images/slot_button.png");
        backButtonSprite = SpriteLoader.loadImage("../assets/images/back_button.png");

        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(45, 52, 54));
        setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));

        JLabel titleLabel = new JLabel("Select Save Slot", JLabel.CENTER);
        titleLabel.setFont(FontManager.pixelFont(Font.BOLD, 24f));
        titleLabel.setForeground(Color.WHITE);
        add(titleLabel, BorderLayout.NORTH);

        JPanel slotsGrid = new JPanel(new GridLayout(3, 1, 15, 15));
        slotsGrid.setOpaque(false);

        for (int i = 0; i < 3; i++) {
            final int slotIndex = i;
            JButton button = createStyledButton(slotButtonSprite);
            button.setFont(FontManager.pixelFont(Font.BOLD, 16f));
            button.addActionListener(e -> {
                SoundManager.playSfx("../assets/sfx/button_click.wav", 0f);
                onSlotSelected.accept(slotIndex);
            });
            slotButtons[i] = button;
            slotsGrid.add(button);
        }

        add(slotsGrid, BorderLayout.CENTER);

        JButton backButton = createStyledButton(backButtonSprite);
        backButton.setFocusPainted(false);
        backButton.addActionListener(e -> {
            SoundManager.playSfx("../assets/sfx/button_click.wav", 0f);
            onBack.run();
        });
        add(backButton, BorderLayout.SOUTH);

        refresh();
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
            BufferedImage normalSprite = SpriteLoader.scaleImage(buttonSprite, 1.5f);
            BufferedImage hoverSprite = SpriteLoader.scaleImage(buttonSprite, 1.6f);

            ImageIcon normalIcon = new ImageIcon(normalSprite);
            ImageIcon hoverIcon = new ImageIcon(hoverSprite);

            button.setPreferredSize(new Dimension(hoverIcon.getIconWidth(), hoverIcon.getIconHeight()));
            button.setIcon(normalIcon);
            button.setHorizontalTextPosition(JButton.CENTER);
            button.setVerticalTextPosition(JButton.CENTER);

            button.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseEntered(java.awt.event.MouseEvent e) {
                    button.setIcon(hoverIcon);
                    button.setFont(FontManager.pixelFont(Font.BOLD, 18f));
                    SoundManager.playSfx("../assets/sfx/button_hover.wav", 0f);
                }

                @Override
                public void mouseExited(java.awt.event.MouseEvent e) {
                    button.setFont(FontManager.pixelFont(Font.BOLD, 16f));
                    button.setIcon(normalIcon);
                }
            });
        }

        return button;
    }

    public void refresh() {
        for (int i = 0; i < 3; i++) {
            SaveFile save = saves[i];
            if (save != null && !save.isEmpty()) {
                Player p = save.getPlayer();
                Pet pet = save.getPet();
                slotButtons[i].setText(String.format(
                        "<html><center>Slot %d — %s<br><font color='#F5E6CC'>Coins: %d  |  Hunger: %d/100  |  Hydration: %d/100</font></center></html>",
                        i + 1, pet.getName(), p.getCoins(), pet.getHunger(), pet.getHydration()));
            } else {
                slotButtons[i].setText("Slot " + (i + 1) + " — Empty");
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (bgSprite != null) {
            g.drawImage(bgSprite, 0, 0, getWidth(), getHeight(), this);
        }
    }
}