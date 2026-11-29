import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class InventoryPanel extends JPanel {

    private Player player;
    private Pet pet;
    private Runnable onInventoryChanged;

    private int rows;
    private int cols;
    private JPanel gridPanel;
    private JLabel statusLabel;
    
    private BufferedImage bgSprite;
    private BufferedImage inventorySlotsSprite;
    private BufferedImage sellButtonSprite;
    private BufferedImage useButtonSprite;
    
    private JPanel actionButtonPanel;
    private ItemStack selectedStack;
    private List<MouseHitbox> slotHitboxes = new ArrayList<>(); 
    private int selectedSlotIndex = -1;

    private final int startX = 165;
    private final int startY = 120;
    private final int slotW = 67;
    private final int slotH = 63;
    private final int gapX = 3;
    private final int gapY = 3;

    public InventoryPanel(Player player, Pet pet, int rows, int cols, Runnable onInventoryChanged) {
        this.player = player;
        this.pet = pet;
        this.rows = rows;
        this.cols = cols;
        this.onInventoryChanged = onInventoryChanged;

        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(800, 600));

        bgSprite = SpriteLoader.loadImage("../assets/images/inventory_background.png");
        inventorySlotsSprite = SpriteLoader.loadImage("../assets/images/inventory_slots.png");
        useButtonSprite = SpriteLoader.loadImage("../assets/images/use_button.png");
        sellButtonSprite = SpriteLoader.loadImage("../assets/images/sell_button.png");

        this.setOpaque(false);

        initSlotHitboxes();

        MouseAdapter slotMouse = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                if (!isVisible()) {
                    return;
                }
                boolean anyHovered = false;
                for (MouseHitbox box : slotHitboxes) {
                    box.updateHover(e.getPoint(), null);
                    if (box.isHovering()) {
                        anyHovered = true;
                    }
                }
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
                setCursor(Cursor.getDefaultCursor());
                repaint();  
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (!isVisible()) {
                    return;
                }
                for (MouseHitbox box : slotHitboxes) {
                    if (box.handleClick(e.getPoint())) {
                        repaint();
                        break;
                    }
                }
            }
        };

        addMouseListener(slotMouse);
        addMouseMotionListener(slotMouse);

        actionButtonPanel = new JPanel();
        actionButtonPanel.setOpaque(false);
        actionButtonPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 63, 0));

        JButton sellButton = createStyledButton(sellButtonSprite);
        JButton useButton = createStyledButton(useButtonSprite);

        sellButton.addActionListener(e -> sellClicked());
        useButton.addActionListener(e -> useClicked());
        
        actionButtonPanel.add(sellButton);
        actionButtonPanel.add(useButton);

        add(actionButtonPanel, BorderLayout.SOUTH);

        refresh();
        repaint();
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

    private void sellClicked() {
        if (selectedStack != null) {
            player.addCoins(selectedStack.getItem().getValue());
            SoundManager.playSfx("../assets/sfx/kaching.wav", 0.0f);
            player.removeItemStackQuantity(selectedStack);

            refresh();
            repaint();
            if (onInventoryChanged != null) {
                onInventoryChanged.run();
            }
        }
    }

    private void useClicked() {
        if (selectedStack == null)
            return;

        boolean success = selectedStack.use(pet);
        
        if (!success)
            return;

        player.removeItemStackQuantity(selectedStack);

        refresh();
        repaint();

        if (onInventoryChanged != null) {
            onInventoryChanged.run();
        }

    }

    public void setStatusMessage(String msg) {
        statusLabel.setText(msg);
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

            button.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseEntered(java.awt.event.MouseEvent e) {
                    button.setIcon(hoverIcon);
                    SoundManager.playSfx("../assets/sfx/button_hover.wav", 0f);
                }

                @Override
                public void mouseExited(java.awt.event.MouseEvent e) {
                    button.setIcon(normalIcon);
                }
            });
        }

        return button;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        int inventoryWidth = getWidth();
        int inventoryHeight = getHeight();

        if (bgSprite != null) {
            g2d.drawImage(bgSprite, 0, 0, inventoryWidth, inventoryHeight, this);
            g2d.drawImage(inventorySlotsSprite, 0, 0, inventoryWidth, inventoryHeight, this);
        }

        // for (MouseHitbox box : slotHitboxes) {
        //     box.drawDebug(g2d);
        // }

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                int slotIndex = row * cols + col;
                int x = startX + col * (slotW + gapX);
                int y = startY + row * (slotH + gapY);

                if (slotIndex == selectedSlotIndex) {
                    g2d.setColor(new Color(255, 255, 255, 200));
                    g2d.drawRect(x + 1, y + 1, slotW - 3, slotH - 3);
                }

                ItemStack stack = player.getInventorySlot(slotIndex);
                if (stack != null && stack.getQuantity() > 0) {
                    String name = stack.getItem().getName();
                    String qty = "x" + stack.getQuantity();

                    g2d.setColor(Color.WHITE);
                    int nameWidth = g2d.getFontMetrics().stringWidth(name);
                    g2d.drawString(name, x + (slotW - nameWidth) / 2, y + 24);

                    g2d.setColor(new Color(200, 205, 210));
                    int qtyWidth = g2d.getFontMetrics().stringWidth(qty);
                    g2d.drawString(qty, x + (slotW - qtyWidth) / 2, y + 44);
                }
            }
        }

    }
}
