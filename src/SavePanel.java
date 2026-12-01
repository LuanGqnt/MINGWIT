import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.function.IntConsumer;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;

public class SavePanel extends JPanel {

    private SaveFile[] saves;
    private JButton[] slotButtons = new JButton[3];
    private JButton[] deleteButtons = new JButton[3];
    private IntConsumer onDeleteSlot;

    private BufferedImage bgSprite;
    private BufferedImage slotButtonSprite;
    private BufferedImage backButtonSprite;
    private BufferedImage deleteButtonSprite;

    public SavePanel(SaveFile[] saves, IntConsumer onSlotSelected, Runnable onBack) {
        this(saves, onSlotSelected, onBack, null);
    }

    public SavePanel(
        SaveFile[] saves,
        IntConsumer onSlotSelected,
        Runnable onBack,
        IntConsumer onDeleteSlot
    ) {
        this.saves = saves;
        this.onDeleteSlot = onDeleteSlot;

        bgSprite = SpriteLoader.loadImage("../assets/images/save_panel_background.png");
        slotButtonSprite = SpriteLoader.loadImage("../assets/images/slot_button.png");
        backButtonSprite = SpriteLoader.loadImage("../assets/images/back_button.png");
        deleteButtonSprite = SpriteLoader.loadImage("../assets/images/delete_button.png");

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

            JButton deleteBtn = createDeleteButton(slotIndex);
            deleteButtons[i] = deleteBtn;

            JLayeredPane slotHolder = createSlotHolder(button, deleteBtn);
            slotsGrid.add(slotHolder);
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

    private JLayeredPane createSlotHolder(JButton slotBtn, JButton deleteBtn) {
        Dimension slotPref = slotBtn.getPreferredSize();
        Dimension delPref = deleteBtn.getPreferredSize();

        int slotW = slotPref.width > 0 ? slotPref.width : 300;
        int slotH = slotPref.height > 0 ? slotPref.height : 70;
        int delW = delPref.width > 0 ? delPref.width : 40;
        int delH = delPref.height > 0 ? delPref.height : 40;

        int padTop = Math.max(0, delH / 3);
        int padRight = Math.max(0, delW / 3);

        JLayeredPane holder = new JLayeredPane() {
            @Override
            public void doLayout() {
                layoutSlotComponents(this, slotBtn, deleteBtn, slotW, slotH, delW, delH, padTop, padRight);
            }
        };
        holder.setOpaque(false);
        holder.setPreferredSize(new Dimension(slotW + padRight, slotH + padTop));

        slotBtn.setBounds(0, padTop, slotW, slotH);
        deleteBtn.setBounds(slotW + padRight - delW, 0, delW, delH);

        holder.add(slotBtn, JLayeredPane.DEFAULT_LAYER);
        holder.add(deleteBtn, JLayeredPane.PALETTE_LAYER);

        holder.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                layoutSlotComponents(holder, slotBtn, deleteBtn, slotW, slotH, delW, delH, padTop, padRight);
            }
        });

        return holder;
    }

    private void layoutSlotComponents(
        JLayeredPane holder,
        Component slotBtn,
        Component deleteBtn,
        int slotW,
        int slotH,
        int delW,
        int delH,
        int padTop,
        int padRight
    ) {
        int totalW = slotW + padRight;
        int offsetX = Math.max(0, (holder.getWidth() - totalW) / 2);
        int offsetY = Math.max(0, (holder.getHeight() - (slotH + padTop)) / 2);

        slotBtn.setBounds(offsetX, offsetY + padTop, slotW, slotH);
        // Top-right corner of the slot button
        deleteBtn.setBounds(offsetX + slotW + padRight - delW, offsetY, delW, delH);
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

            button.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    button.setIcon(hoverIcon);
                    button.setFont(FontManager.pixelFont(Font.BOLD, 18f));
                    SoundManager.playSfx("../assets/sfx/button_hover.wav", 0f);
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

    private JButton createDeleteButton(int slotIndex) {
        JButton button = new JButton();
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setOpaque(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        if (deleteButtonSprite != null) {
            BufferedImage normalSprite = SpriteLoader.scaleImage(deleteButtonSprite, 1.2f);
            BufferedImage hoverSprite = SpriteLoader.scaleImage(deleteButtonSprite, 1.35f);

            ImageIcon normalIcon = new ImageIcon(normalSprite);
            ImageIcon hoverIcon = new ImageIcon(hoverSprite);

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
        } else {
            button.setText("Del");
            button.setFont(FontManager.pixelFont(Font.BOLD, 12f));
            button.setPreferredSize(new Dimension(60, 36));
        }

        button.addActionListener(e -> {
            SoundManager.playSfx("../assets/sfx/button_click.wav", 0f);
            if (onDeleteSlot != null) {
                onDeleteSlot.accept(slotIndex);
            } else if (saves != null && slotIndex >= 0 && slotIndex < saves.length) {
                saves[slotIndex] = null;
            }
            refresh();
        });

        return button;
    }

    public void refresh() {
        for (int i = 0; i < 3; i++) {
            SaveFile save = (saves != null && i < saves.length) ? saves[i] : null;
            boolean hasData = save != null && !save.isEmpty();

            if (hasData) {
                Pet pet = save.getPet();
                slotButtons[i].setText(String.format(
                        "<html><center>Slot %d — %s<br><font color='#F5E6CC'>Hunger: %d/100  |  Hydration: %d/100</font></center></html>",
                        i + 1, pet.getName(), pet.getHunger(), pet.getHydration()));
            } else {
                slotButtons[i].setText("Slot " + (i + 1) + " — Empty");
            }

            if (deleteButtons[i] != null) {
                deleteButtons[i].setVisible(hasData);
            }
        }

        revalidate();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (bgSprite != null) {
            g.drawImage(bgSprite, 0, 0, getWidth(), getHeight(), this);
        }
    }
}