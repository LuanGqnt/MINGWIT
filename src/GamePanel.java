import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.InputMap;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import java.awt.event.MouseEvent;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.image.BufferedImage;

class HudStatSprites {
    final BufferedImage full;
    final BufferedImage half;
    final BufferedImage empty;
    final int spriteW;
    final int spriteH;

    HudStatSprites(String attr, int w, int h) {
        this.spriteW = w;
        this.spriteH = h;
        String base = "../assets/images/hud/" + attr;
        this.full = SpriteLoader.loadImage(base + "_full.png");
        this.half = SpriteLoader.loadImage(base + "_half.png");
        this.empty = SpriteLoader.loadImage(base + "_empty.png");
    }
}

public class GamePanel extends JPanel {
    
    private Pet pet;
    private SpriteAnimation catAnimation;
    private SpriteAnimation sadCatAnimation;

    private InventoryPanel inventoryPanel;
    private ChecklistPanel checklistPanel;
    private BufferedImage bgSprite;

    private HudStatSprites healthHud;
    private HudStatSprites hungerHud;
    private HudStatSprites hydrationHud;
    private HudStatSprites energyHud;
    private BufferedImage hugBackground;

    private BufferedImage homeButtonSprite;;
    private BufferedImage checklistButtonSprite;

    private boolean DEBUG_HITBOX = false;

    private BufferedImage doorSprite;
    private MouseHitbox doorHitbox;

    private BufferedImage inventoryBagOpen;
    private BufferedImage inventoryBagClose;
    private MouseHitbox inventoryBagHitbox;

    public GamePanel(Player player, Pet pet, SavePanel savePanel) {
        this.pet = pet;

        setLayout(new BorderLayout());
        setBackground(new Color(45, 52, 54));

        bgSprite = SpriteLoader.loadImage("../assets/images/game_panel_bg.png");
        doorSprite = SpriteLoader.loadImage("../assets/images/game_panel_door.png");
        inventoryBagOpen = SpriteLoader.loadImage("../assets/images/inventory_bag_open.png");
        inventoryBagClose = SpriteLoader.loadImage("../assets/images/inventory_bag_close.png");
        
        hugBackground = SpriteLoader.loadImage("../assets/images/hud_background.png");
        healthHud = new HudStatSprites("health", 43, 39);
        hungerHud = new HudStatSprites("hunger", 40, 39);
        hydrationHud = new HudStatSprites("hydration", 36, 39);
        energyHud = new HudStatSprites("energy", 36, 39);

        homeButtonSprite = SpriteLoader.loadImage("../assets/images/home_button.png");
        checklistButtonSprite = SpriteLoader.loadImage("../assets/images/checked.png");

        catAnimation = SpriteLoader.loadAnimation(
            pet.getSpritePath(),
            96,
            96,
            10,
            220,
            true,
            96,
            96,
            this
        );
        sadCatAnimation = SpriteLoader.loadAnimation(
            pet.getSadSpritePath(),
            96,
            96,
            10,
            520,
            true,
            96,
            96,
            this
        );

        catAnimation.play();
        sadCatAnimation.play();

        doorHitbox = new MouseHitbox(510, 60, 200, 260, () -> {
            SoundManager.playMusic("../assets/music/fishing_theme.wav", -10.0f);
            SoundManager.playSfx("../assets/sfx/lake_water_sound.wav", -10.0f);
            SceneManager.goTo("FISHING");
        }).setHoverSounds(
                "../assets/sfx/door_open.wav",
                "../assets/sfx/door_close.wav").setBlockClicks(() -> inventoryPanel.isVisible() || checklistPanel.isVisible());

        inventoryBagHitbox = new MouseHitbox(20, 450, 90, 100, () -> {
            toggleInventory();
        }).setHoverSounds(
                "../assets/sfx/bag_open.wav",
                "../assets/sfx/bag_close.wav").setBlockClicks(() -> inventoryPanel.isVisible() || checklistPanel.isVisible());
        MouseAdapter hitboxMouse = doorHitbox.createMouseAdapter(
                this,
                inventoryBagHitbox);
        addMouseListener(hitboxMouse);
        addMouseMotionListener(hitboxMouse);

        JLayeredPane layeredPane = new JLayeredPane();
        layeredPane.setOpaque(false);

        JPanel hudLayer = new JPanel(new BorderLayout());
        hudLayer.setOpaque(false);

        JButton homeButton = createStyledButton(homeButtonSprite);
        JButton checklistButton = createStyledButton(checklistButtonSprite);

        homeButton.addActionListener(e -> {
            pet.stopDecay();
            savePanel.refresh();
            SoundManager.playMusic("../assets/music/main_menu_theme.wav", -10.0f); 
            SceneManager.goTo("SAVES");
        });
        checklistButton.addActionListener(e -> toggleChecklist());

        JPanel rightButtonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightButtonsPanel.setOpaque(false);
        rightButtonsPanel.add(checklistButton);
        rightButtonsPanel.add(homeButton);

        JPanel topHudBar = new JPanel(new BorderLayout());
        topHudBar.setOpaque(false);
        topHudBar.setBorder(BorderFactory.createEmptyBorder(20, 20, 0, 0));
        topHudBar.add(rightButtonsPanel, BorderLayout.EAST);

        hudLayer.add(topHudBar, BorderLayout.NORTH);

        inventoryPanel = new InventoryPanel(player, pet, 5, 7, () -> {
            repaint();
        });
        inventoryPanel.setVisible(false);

        checklistPanel = new ChecklistPanel(player, () -> {
            checklistPanel.setVisible(false);
            repaint();
        });
        checklistPanel.setVisible(false);

        layeredPane.add(hudLayer, JLayeredPane.DEFAULT_LAYER);
        layeredPane.add(inventoryPanel, JLayeredPane.MODAL_LAYER);
        layeredPane.add(checklistPanel, JLayeredPane.MODAL_LAYER);

        layeredPane.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                int w = layeredPane.getWidth();
                int h = layeredPane.getHeight();
                hudLayer.setBounds(0, 0, w, h);
                inventoryPanel.setBounds(0, 0, w, h);
                hudLayer.revalidate();
                inventoryPanel.revalidate();
            }
        });

        add(layeredPane, BorderLayout.CENTER);            
        if (pet != null) {
            pet.startDecay(10000, 1, this::repaint);
        }

        setupKeyBindings();
    }

    private void setupKeyBindings() {
        InputMap inputMap = getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = getActionMap();

        inputMap.put(KeyStroke.getKeyStroke("E"), "toggleInventory");
        actionMap.put("toggleInventory", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                toggleInventory();
            }
        });

        inputMap.put(KeyStroke.getKeyStroke("Q"), "toggleChecklist");
        actionMap.put("toggleChecklist", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                toggleChecklist();
            }
        });
    }

    private void toggleInventory() {
        boolean nextState = !inventoryPanel.isVisible();

        if(checklistPanel.isVisible()) return;

        inventoryPanel.refresh();
        inventoryPanel.setVisible(nextState);
        inventoryPanel.revalidate();
        inventoryPanel.repaint();
    }

    private void toggleChecklist() {
        boolean nextState = !checklistPanel.isVisible();
        
        if(inventoryPanel.isVisible()) return;

        checklistPanel.refresh();
        checklistPanel.setVisible(nextState);
        checklistPanel.revalidate();
        checklistPanel.repaint();
    }

    private void drawHudRow(Graphics2D g2d, HudStatSprites hud, double value0To100, int startX, int y, int targetHeight, int columnStep) {
        if (hud == null) {
            return;
        }

        double clamped = Math.max(0.0, Math.min(100.0, value0To100));
        double aspect = (hud.spriteH > 0) ? (double) hud.spriteW / hud.spriteH : 1.0;
        int drawH = targetHeight;
        int drawW = Math.max(1, (int) Math.round(drawH * aspect));

        for (int i = 0; i < 5; i++) {
            double iconMinHalf = i * 20.0 + 10.0;
            double iconMinFull = i * 20.0 + 20.0;

            BufferedImage icon;
            if (clamped >= iconMinFull) {
                icon = hud.full;
            } else if (clamped >= iconMinHalf) {
                icon = hud.half;
            } else {
                icon = hud.empty;
            }

            // Center each sprite inside its fixed column slot
            int slotLeft = startX + i * columnStep;
            int x = slotLeft + (columnStep - drawW) / 2;
            if (icon != null) {
                g2d.drawImage(icon, x, y, drawW, drawH, this);
            }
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
                    if(inventoryPanel.isVisible() || checklistPanel.isVisible()) return;
                    button.setIcon(hoverIcon);
                    SoundManager.playSfx("../assets/sfx/button_hover.wav", 0f);
                }
                
                @Override
                public void mouseExited(MouseEvent e) {
                    button.setIcon(normalIcon);
                }
            });
        }

        return button;
    }

    private void drawSicknessTag(Graphics2D g2d, String sickness) {
        if (sickness == null || sickness.isEmpty()) {
            return;
        }

        // Smooth pulse (0.35 to 1.0 opacity) so it catches attention without harsh flicker
        double wave = 0.35 + 0.65 * (0.5 + 0.5 * Math.sin(System.currentTimeMillis() * 2.0 * Math.PI / 800.0));
        int alphaScale = (int) Math.round(wave * 255);

        String label = "Sick: " + sickness;
        Font prevFont = g2d.getFont();
        Font tagFont = FontManager.pixelFont(Font.BOLD, 15f);
        g2d.setFont(tagFont);

        FontMetrics fm = g2d.getFontMetrics();
        int textW = fm.stringWidth(label);
        int textH = fm.getHeight();

        int padX = 12;
        int padY = 6;
        int boxW = textW + padX * 2;
        int boxH = textH + padY * 2;

        int boxX = (getWidth() - boxW) / 2;
        int boxY = getHeight() - boxH - 18;

        // Drop shadow
        g2d.setColor(new Color(0, 0, 0, (int) (130 * wave)));
        g2d.fillRoundRect(boxX + 2, boxY + 3, boxW, boxH, 8, 8);

        // Dark warning card
        g2d.setColor(new Color(75, 18, 24, (int) (215 * wave)));
        g2d.fillRoundRect(boxX, boxY, boxW, boxH, 8, 8);

        // Border & text scaled with pulse
        g2d.setColor(new Color(255, 110, 110, Math.min(255, alphaScale)));
        g2d.drawRoundRect(boxX, boxY, boxW, boxH, 8, 8);

        g2d.setColor(new Color(255, 235, 235, Math.min(255, alphaScale)));
        g2d.drawString(label, boxX + padX, boxY + padY + fm.getAscent());

        g2d.setFont(prevFont);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        int centerX = getWidth() / 2;
        int centerY = getHeight() / 2 + 100;

        int petSize = 96;
        int drawX = centerX - (petSize / 2);
        int drawY = centerY - (petSize / 2);

        g2d.drawImage(bgSprite, 0, 0, getWidth(), getHeight(), this);

        int hudX = 30;
        int hudY = 33;
        int iconHeight = 24;
        int rowSpacing = iconHeight + 6;

        g2d.drawImage(hugBackground, -15, 0, getWidth(), 450, this);
        drawHudRow(g2d, healthHud, pet.getHealth(), hudX, hudY, iconHeight, 31);
        drawHudRow(g2d, hungerHud, pet.getHunger(), hudX, hudY + rowSpacing, iconHeight, 31);
        drawHudRow(g2d, hydrationHud, pet.getHydration(), hudX, hudY + rowSpacing * 2, iconHeight, 31);
        drawHudRow(g2d, energyHud, pet.getEnergy(), hudX, hudY + rowSpacing * 3, iconHeight, 31);

        if (pet != null && pet.isSick()) {
            drawSicknessTag(g2d, pet.getSickness());
        }

        if (!doorHitbox.isHovering())
            g2d.drawImage(doorSprite, 0, 0, getWidth(), getHeight(), this);

        if (inventoryBagHitbox.isHovering())
            g2d.drawImage(inventoryBagOpen, 0, 0, getWidth(), getHeight(), this);
        else
            g2d.drawImage(inventoryBagClose, 0, 0, getWidth(), getHeight(), this);

        g2d.setColor(new Color(0, 0, 0, 40));
        g2d.fillOval(centerX - 70, centerY + (petSize / 2) - 15, 140, 30);

        SpriteAnimation activeAnimation = (pet != null && pet.isSad()) ? sadCatAnimation : catAnimation;
        if (activeAnimation != null) {
            activeAnimation.draw(g2d, drawX + 15, drawY);
        }

        String name = pet.getName();
        g2d.setFont(FontManager.pixelFont(Font.BOLD, 20f));
        FontMetrics fm = g2d.getFontMetrics();

        int w = fm.stringWidth(name);
        int h = fm.getHeight();
        int x = centerX - w / 2;
        int y = drawY - 15;

        g2d.setColor(new Color(0, 0, 0, 110));
        g2d.fillRect(x - 6, y - fm.getAscent() - 3, w + 12, h + 6);

        g2d.setColor(Color.WHITE);
        g2d.drawString(name, x, y);

        if (DEBUG_HITBOX) {
            doorHitbox.drawDebug(g2d);
            inventoryBagHitbox.drawDebug(g2d);
        }
    }
}