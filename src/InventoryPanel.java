import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JPanel;

public class InventoryPanel extends JPanel {

    private Player player;
    private Pet pet;
    private Runnable onInventoryChanged;
    private Runnable onClose;

    private int rows;
    private int cols;

    private BufferedImage bgSprite;
    private BufferedImage inventorySlotsSprite;
    private BufferedImage useButtonSprite;
    private BufferedImage closeButtonSprite;

    private JButton closeButton;
    private JPanel actionButtonPanel;
    private ItemStack selectedStack;
    private List<MouseHitbox> slotHitboxes = new ArrayList<>();
    private int selectedSlotIndex = -1;
    private int hoveredSlotIndex = -1;
    private Point cursorPoint = new Point(-1, -1);
    private final Map<String, BufferedImage> itemSpriteCache = new HashMap<>();

    private final int startX = 165;
    private final int startY = 120;
    private final int slotW = 67;
    private final int slotH = 63;
    private final int gapX = 3;
    private final int gapY = 3;

    // Top-right corner knob position (tune these if your panel is scaled differently)
    private int closeBtnX = 660;
    private int closeBtnY = 55;
    private int closeBtnW = 48;
    private int closeBtnH = 48;

    public InventoryPanel(Player player, Pet pet, int rows, int cols, Runnable onInventoryChanged) {
        this(player, pet, rows, cols, onInventoryChanged, null);
    }

    public InventoryPanel(
        Player player,
        Pet pet,
        int rows,
        int cols,
        Runnable onInventoryChanged,
        Runnable onClose
    ) {
        this.player = player;
        this.pet = pet;
        this.rows = rows;
        this.cols = cols;
        this.onInventoryChanged = onInventoryChanged;
        this.onClose = onClose;

        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(800, 600));
        setSize(800, 600);

        bgSprite = SpriteLoader.loadImage("../assets/images/inventory_background.png");
        inventorySlotsSprite = SpriteLoader.loadImage("../assets/images/inventory_slots.png");
        useButtonSprite = SpriteLoader.loadImage("../assets/images/use_button.png");
        closeButtonSprite = SpriteLoader.loadImage("../assets/images/close_button.png");

        this.setOpaque(false);

        initSlotHitboxes();

        MouseAdapter slotMouse = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                if (!isVisible()) {
                    return;
                }
                cursorPoint = e.getPoint();
                int foundIndex = -1;
                boolean anyHovered = false;

                for (int i = 0; i < slotHitboxes.size(); i++) {
                    MouseHitbox box = slotHitboxes.get(i);
                    box.updateHover(cursorPoint, null);
                    if (box.isHovering()) {
                        foundIndex = i;
                        anyHovered = true;
                    }
                }

                hoveredSlotIndex = foundIndex;
                setCursor(Cursor.getPredefinedCursor(
                    anyHovered ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR
                ));
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                for (MouseHitbox box : slotHitboxes) {
                    box.clearHover(InventoryPanel.this);
                }
                hoveredSlotIndex = -1;
                setCursor(Cursor.getDefaultCursor());
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (!isVisible()) {
                    return;
                }
                cursorPoint = e.getPoint();
                for (int i = 0; i < slotHitboxes.size(); i++) {
                    MouseHitbox box = slotHitboxes.get(i);
                    box.updateHover(cursorPoint, null);
                    if (box.handleClick(cursorPoint)) {
                        hoveredSlotIndex = i;
                        repaint();
                        break;
                    }
                }
            }
        };

        addMouseListener(slotMouse);
        addMouseMotionListener(slotMouse);

        // Overlay layer so closeButton can sit at exact coordinates over the corner knob
        JPanel overlayLayer = new JPanel(null);
        overlayLayer.setOpaque(false);

        closeButton = createStyledButton(closeButtonSprite);
        if (closeButtonSprite == null) {
            closeButton.setText("X");
            closeButton.setFont(new Font("SansSerif", Font.BOLD, 18));
        }
        closeButton.addActionListener(e -> closeClicked());
        overlayLayer.add(closeButton);

        add(overlayLayer, BorderLayout.CENTER);
        updateCloseButtonBounds();

        // Bottom USE button bar
        actionButtonPanel = new JPanel();
        actionButtonPanel.setOpaque(false);
        actionButtonPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 63, 0));

        JButton useButton = createStyledButton(useButtonSprite);
        useButton.addActionListener(e -> useClicked());

        actionButtonPanel.add(useButton);

        add(actionButtonPanel, BorderLayout.SOUTH);

        refresh();
        repaint();
    }

    private void updateCloseButtonBounds() {
        if (closeButton != null) {
            closeButton.setBounds(closeBtnX, closeBtnY, closeBtnW, closeBtnH);
        }
    }

    @Override
    public void doLayout() {
        super.doLayout();
        updateCloseButtonBounds();
    }

    private void closeClicked() {
        SoundManager.playSfx("../assets/sfx/button_click.wav", 0f);
        selectedSlotIndex = -1;
        hoveredSlotIndex = -1;
        selectedStack = null;
        setCursor(Cursor.getDefaultCursor());

        if (onClose != null) {
            onClose.run();
        } else {
            setVisible(false);
        }
    }

    private void initSlotHitboxes() {
        slotHitboxes.clear();

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                final int slotIndex = row * cols + col;
                int x = startX + col * (slotW + gapX);
                int y = startY + row * (slotH + gapY);

                MouseHitbox hitbox = new MouseHitbox(x, y, slotW, slotH, () -> {
                    onSlotClicked(slotIndex);
                }).setBlockClicks(() -> !isVisible());

                slotHitboxes.add(hitbox);
            }
        }
    }

    private void onSlotClicked(int slotIndex) {
        selectedSlotIndex = slotIndex;
        ItemStack stack = player.getInventorySlot(slotIndex);

        if (stack != null && stack.getQuantity() > 0) {
            selectedStack = stack;
        } else {
            selectedStack = null;
        }

        repaint();
    }

    private void useClicked() {
        if (selectedStack == null) {
            return;
        }

        boolean success = selectedStack.use(pet);

        if (!success) {
            return;
        }

        if (selectedStack.getItem() instanceof Fish) {
            player.completeQuest(Player.QUEST_FOOD);
        } else if (selectedStack.getItem() instanceof Water) {
            player.completeQuest(Player.QUEST_WATER);
        } else if (selectedStack.getItem() instanceof Medicine) {
            player.completeQuest(Player.QUEST_MEDICINE);
           
        }

        player.removeItemStackQuantity(selectedStack);

        refresh();
        repaint();

        if (onInventoryChanged != null) {
            onInventoryChanged.run();
        }
    }

    public void refresh() {
        int capacity = rows * cols;

        if (selectedSlotIndex >= 0 && selectedSlotIndex < capacity) {
            ItemStack current = player.getInventorySlot(selectedSlotIndex);
            if (current != null && current.getQuantity() > 0) {
                selectedStack = current;
            } else {
                selectedStack = null;
            }
        } else {
            selectedStack = null;
        }

        revalidate();
        repaint();
    }

    private BufferedImage getItemSprite(String spritePath) {
        if (spritePath == null || spritePath.isBlank()) {
            return null;
        }
        if (itemSpriteCache.containsKey(spritePath)) {
            return itemSpriteCache.get(spritePath);
        }
        BufferedImage img = SpriteLoader.loadImage(spritePath);
        itemSpriteCache.put(spritePath, img);
        return img;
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

    private List<String> buildTooltipLines(Item item) {
        List<String> lines = new ArrayList<>();
        if (item == null) {
            return lines;
        }

        String name = item.getName() != null ? item.getName() : "Unknown Item";
        String rarity = item.getRarity() != null ? item.getRarity() : "Common";
        String description = item.getDescription() != null ? item.getDescription() : "";

        lines.add(name + " [" + rarity + "]");
        if (!description.isBlank()) {
            lines.add(description);
        }

        if (item instanceof Fish fish) {
            lines.add("Feed: +" + fish.getFeedAmount());
        } else if (item instanceof Water water) {
            lines.add("Hydration: +" + water.getHydrateAmount());
        } else if (item instanceof Medicine medicine) {
            String cure = medicine.getCureFor();
            lines.add("Cure: " + (cure != null && !cure.isBlank() ? cure : "None"));
        }

        return lines;
    }

    private void drawHoverTooltip(Graphics2D g2d) {
        if (!isVisible() || hoveredSlotIndex < 0 || hoveredSlotIndex >= rows * cols) {
            return;
        }
        if (cursorPoint.x < 0 || cursorPoint.y < 0) {
            return;
        }

        ItemStack stack = player.getInventorySlot(hoveredSlotIndex);
        if (stack == null || stack.getQuantity() <= 0 || stack.getItem() == null) {
            return;
        }

        List<String> lines = buildTooltipLines(stack.getItem());
        if (lines.isEmpty()) {
            return;
        }

        Font prevFont = g2d.getFont();
        Font titleFont = FontManager.pixelFont(Font.BOLD, 12f);
        Font bodyFont = FontManager.pixelFont(Font.PLAIN, 11f);

        g2d.setFont(titleFont);
        FontMetrics titleFm = g2d.getFontMetrics();
        g2d.setFont(bodyFont);
        FontMetrics bodyFm = g2d.getFontMetrics();

        int maxTextW = titleFm.stringWidth(lines.get(0));
        int totalTextH = titleFm.getHeight();

        for (int i = 1; i < lines.size(); i++) {
            maxTextW = Math.max(maxTextW, bodyFm.stringWidth(lines.get(i)));
            totalTextH += bodyFm.getHeight() + 3;
        }

        int padX = 10;
        int padY = 8;
        int boxW = maxTextW + padX * 2;
        int boxH = totalTextH + padY * 2;

        int boxX = cursorPoint.x + 14;
        int boxY = cursorPoint.y + 14;

        if (boxX + boxW > getWidth() - 6) {
            boxX = cursorPoint.x - boxW - 10;
        }
        if (boxY + boxH > getHeight() - 6) {
            boxY = cursorPoint.y - boxH - 10;
        }
        boxX = Math.max(6, boxX);
        boxY = Math.max(6, boxY);

        // Drop shadow + rich brown card + warm trim
        g2d.setColor(new Color(24, 12, 6, 150));
        g2d.fillRoundRect(boxX + 3, boxY + 3, boxW, boxH, 8, 8);

        g2d.setColor(new Color(58, 35, 22, 240));
        g2d.fillRoundRect(boxX, boxY, boxW, boxH, 8, 8);

        g2d.setColor(new Color(168, 122, 82, 210));
        g2d.drawRoundRect(boxX, boxY, boxW, boxH, 8, 8);

        int textX = boxX + padX;
        int currentY = boxY + padY + titleFm.getAscent();

        g2d.setFont(titleFont);
        g2d.setColor(new Color(255, 224, 150));
        g2d.drawString(lines.get(0), textX, currentY);

        g2d.setFont(bodyFont);
        for (int i = 1; i < lines.size(); i++) {
            currentY += bodyFm.getHeight() + 3;
            String line = lines.get(i);
            if (line.startsWith("Feed:") || line.startsWith("Hydration:")) {
                g2d.setColor(new Color(162, 242, 178));
            } else if (line.startsWith("Cures:")) {
                g2d.setColor(new Color(255, 165, 145));
            } else {
                g2d.setColor(new Color(245, 232, 212));
            }
            g2d.drawString(line, textX, currentY);
        }

        g2d.setFont(prevFont);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        int inventoryWidth = getWidth();
        int inventoryHeight = getHeight();

        g2d.setColor(new Color(0, 0, 0, 140));
        g2d.fillRect(0, 0, getWidth(), getHeight());

        if (bgSprite != null) {
            g2d.drawImage(bgSprite, 0, 0, inventoryWidth, inventoryHeight, this);
        }
        if (inventorySlotsSprite != null) {
            g2d.drawImage(inventorySlotsSprite, 0, 0, inventoryWidth, inventoryHeight, this);
        }

        int iconSize = 42;
        g2d.setFont(FontManager.pixelFont(Font.BOLD, 11f));

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                int slotIndex = row * cols + col;
                int x = startX + col * (slotW + gapX);
                int y = startY + row * (slotH + gapY);

                ItemStack stack = player.getInventorySlot(slotIndex);
                if (stack != null && stack.getQuantity() > 0) {
                    String spritePath = null;
                    if (stack.getItem() != null) {
                        spritePath = stack.getItem().getSpritePath();
                    }

                    BufferedImage sprite = getItemSprite(spritePath);
                    if (sprite != null) {
                        int iconX = x + (slotW - iconSize) / 2;
                        int iconY = y + 5;
                        g2d.drawImage(sprite, iconX, iconY, iconSize, iconSize, this);
                    } else {
                        String name = stack.getItem().getName();
                        g2d.setColor(Color.WHITE);
                        int nameWidth = g2d.getFontMetrics().stringWidth(name);
                        g2d.drawString(name, x + (slotW - nameWidth) / 2, y + 26);
                    }

                    String qty = "x" + stack.getQuantity();
                    int qtyWidth = g2d.getFontMetrics().stringWidth(qty);
                    int qtyX = x + slotW - qtyWidth - 6;
                    int qtyY = y + slotH - 5;

                    g2d.setColor(new Color(0, 0, 0, 190));
                    g2d.drawString(qty, qtyX + 1, qtyY + 1);

                    g2d.setColor(Color.WHITE);
                    g2d.drawString(qty, qtyX, qtyY);
                }

                if (slotIndex == selectedSlotIndex) {
                    g2d.setColor(new Color(255, 255, 255, 200));
                    g2d.drawRect(x + 1, y + 1, slotW - 3, slotH - 3);
                }
            }
        }

        drawHoverTooltip(g2d);
    }
}