import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.image.BufferedImage;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.JToggleButton;

public class PetCreationPanel extends JPanel {

    private BufferedImage bgSprite;
    private BufferedImage panelSprite;

    public interface OnPetCreated {
        void accept(int slotIndex, String petName, String catSpritePath, String sadCatSpritePath);
    }
    private int slotIndex = 0;
    private JLabel titleLabel;
    private JTextField nameField;

    private String selectedPetType = "BEIGE_CAT"; // "BEIGE_CAT", "BLUE_CAT", "CALICO_CAT"

    public PetCreationPanel(OnPetCreated onPetCreated, Runnable onCancel) {
        setLayout(new GridBagLayout());
        setBackground(new Color(45, 52, 54));
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        bgSprite = SpriteLoader.loadImage("../assets/images/save_panel_background.png");
        panelSprite = SpriteLoader.loadImage("../assets/images/inventory_background.png");

        BufferedImage beigeSprite = SpriteLoader.loadImage("../assets/images/pet_creation/beigecat_button.png");
        BufferedImage blueSprite = SpriteLoader.loadImage("../assets/images/pet_creation/bluecat_button.png");
        BufferedImage calicoSprite = SpriteLoader.loadImage("../assets/images/pet_creation/calicocat_button.png");
        BufferedImage cancelSprite = SpriteLoader.loadImage("../assets/images/pet_creation/cancel_button.png");
        BufferedImage createSprite = SpriteLoader.loadImage("../assets/images/pet_creation/create_button.png");

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;

        titleLabel = new JLabel("Create Pet — Slot 1", JLabel.CENTER);
        titleLabel.setFont(FontManager.pixelFont(Font.BOLD, 22f));
        titleLabel.setForeground(Color.WHITE);
        add(titleLabel, gbc);

        JPanel choicesPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        choicesPanel.setOpaque(false);

        ButtonGroup petGroup = new ButtonGroup();
        JToggleButton beigeBtn = createImageToggleButton(beigeSprite, () -> { SoundManager.playSfx("../assets/sfx/button_click.wav", 0f); selectedPetType = "BEIGE_CAT"; });
        JToggleButton blueBtn = createImageToggleButton(blueSprite, () -> { SoundManager.playSfx("../assets/sfx/button_click.wav", 0f); selectedPetType = "BLUE_CAT"; });
        JToggleButton calicoBtn = createImageToggleButton(calicoSprite, () -> { SoundManager.playSfx("../assets/sfx/button_click.wav", 0f); selectedPetType = "CALICO_CAT"; });

        beigeBtn.setSelected(true);
        petGroup.add(beigeBtn);
        petGroup.add(blueBtn);
        petGroup.add(calicoBtn);

        choicesPanel.add(beigeBtn);
        choicesPanel.add(blueBtn);
        choicesPanel.add(calicoBtn);

        gbc.gridy++;
        add(choicesPanel, gbc);

        gbc.gridy++;
        gbc.gridwidth = 1;
        JLabel nameLabel = new JLabel("Pet Name:");
        nameLabel.setFont(FontManager.pixelFont(Font.BOLD, 14f));
        nameLabel.setForeground(Color.WHITE);
        add(nameLabel, gbc);

        gbc.gridx = 1;
        nameField = new JTextField(16);
        nameField.setFont(new Font("SansSerif", Font.BOLD, 14));;
        add(nameField, gbc);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        actionPanel.setOpaque(false);

        JButton cancelButton = createStyledButton(cancelSprite);
        cancelButton.addActionListener(e -> { 
            SoundManager.playSfx("../assets/sfx/button_click.wav", 0f);
            onCancel.run();
        });

        JButton createButton = createStyledButton(createSprite);
        createButton.addActionListener(e -> { 
            SoundManager.playSfx("../assets/sfx/button_click.wav", 0f);
            createPet(onPetCreated);
        });

        actionPanel.add(cancelButton);
        actionPanel.add(createButton);

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        add(actionPanel, gbc);
    }

    private void createPet(OnPetCreated onPetCreated) {
        String petName = nameField.getText().trim();
        String[] spritePaths = getSpritePaths(selectedPetType);

        if (petName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a name for your pet.");
            return;
        }

        onPetCreated.accept(slotIndex, petName, spritePaths[0], spritePaths[1]);
    }

    private JToggleButton createImageToggleButton(BufferedImage sprite, Runnable onSelect) {
        JToggleButton btn = new JToggleButton();
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        if (sprite != null) {
            btn.setIcon(new ImageIcon(sprite));
            btn.setPreferredSize(new Dimension(sprite.getWidth(), sprite.getHeight()));
        }

        btn.addActionListener(e -> onSelect.run());
        btn.addChangeListener(e -> {
            if (btn.isSelected()) {
                btn.setBorder(BorderFactory.createLineBorder(new Color(255, 215, 80), 3));
            } else {
                btn.setBorder(BorderFactory.createEmptyBorder());
            }
        });
        return btn;
    }

    private String[] getSpritePaths(String selectedPetType_) {
        switch (selectedPetType_) {
            case "BEIGE_CAT":
                return new String[] {"../assets/images/cats/beigecat.png", "../assets/images/cats/beigecat_sad.png"};
            case "BLUE_CAT":
                return new String[] {"../assets/images/cats/bluecat.png", "../assets/images/cats/bluecat_sad.png"};
            case "CALICO_CAT":
                return new String[] {"../assets/images/cats/calicocat.png", "../assets/images/cats/calicocat_sad.png"};
            default:
                return new String[0];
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

    public void setSlotIndex(int slotIndex) {
        this.slotIndex = slotIndex;
        this.titleLabel.setText("Create Pet - Slot " + (slotIndex + 1));
        this.nameField.setText("");
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        if (bgSprite != null) {
            g2d.drawImage(bgSprite, 0, 0, getWidth(), getHeight(), this);
            g2d.drawImage(panelSprite, 0, 0, getWidth(), getHeight(), this);
        }

        g2d.setFont(FontManager.pixelFont(Font.BOLD, 30f));
        g2d.setColor(Color.WHITE);
        g2d.drawString("Create Pet", 315, 80);
    }
}