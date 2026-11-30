import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.image.BufferedImage;

public class GamePanel extends JPanel {

    private Player player;
    private Pet pet;
    private SpriteAnimation catAnimation;
    private SpriteAnimation sadCatAnimation;

    private InventoryPanel inventoryPanel;
    private BufferedImage bgSprite;

    private boolean DEBUG_HITBOX = false;

    private BufferedImage doorSprite;
    private MouseHitbox doorHitbox;

    private BufferedImage inventoryBagOpen;
    private BufferedImage inventoryBagClose;
    private MouseHitbox inventoryBagHitbox;

    public GamePanel(Player player, Pet pet) {
        this.player = player;
        this.pet = pet;

        setLayout(new BorderLayout());
        setBackground(new Color(45, 52, 54));

        bgSprite = SpriteLoader.loadImage("../assets/images/game_panel_bg.png");
        doorSprite = SpriteLoader.loadImage("../assets/images/game_panel_door.png");
        inventoryBagOpen = SpriteLoader.loadImage("../assets/images/inventory_bag_open.png");
        inventoryBagClose = SpriteLoader.loadImage("../assets/images/inventory_bag_close.png");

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
            220,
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
                "../assets/sfx/door_close.wav").setBlockClicks(() -> inventoryPanel.isVisible());

        inventoryBagHitbox = new MouseHitbox(20, 450, 90, 100, () -> {
            toggleInventory();
        }).setHoverSounds(
                "../assets/sfx/bag_open.wav",
                "../assets/sfx/bag_close.wav").setBlockClicks(() -> inventoryPanel.isVisible());
        MouseAdapter hitboxMouse = doorHitbox.createMouseAdapter(
                this,
                inventoryBagHitbox);
        addMouseListener(hitboxMouse);
        addMouseMotionListener(hitboxMouse);

        // Center
        inventoryPanel = new InventoryPanel(player, pet, 5, 7, () -> {
            repaint();
        });
        inventoryPanel.setBounds(0, 0, 800, 600);
        inventoryPanel.setVisible(false);

        JPanel centerPanel = new JPanel(new BorderLayout()); // or GridBagLayout with GridBagConstraints.BOTH
        centerPanel.setOpaque(false);
        centerPanel.add(inventoryPanel, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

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
    }

    private void toggleInventory() {
        boolean nextState = !inventoryPanel.isVisible();

        inventoryPanel.refresh();
        inventoryPanel.setVisible(nextState);
        inventoryPanel.revalidate();
        inventoryPanel.repaint();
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

        if (!doorHitbox.isHovering())
            g2d.drawImage(doorSprite, 0, 0, getWidth(), getHeight(), this);

        if (inventoryBagHitbox.isHovering())
            g2d.drawImage(inventoryBagOpen, 0, 0, getWidth(), getHeight(), this);
        else
            g2d.drawImage(inventoryBagClose, 0, 0, getWidth(), getHeight(), this);

        g2d.setColor(new Color(0, 0, 0, 40));
        g2d.fillOval(centerX - 70, centerY + (petSize / 2) - 15, 140, 30);

        // g2d.drawImage(petSprite, drawX, drawY, petSize, petSize, this);
        catAnimation.draw(g2d, drawX + 15, drawY);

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