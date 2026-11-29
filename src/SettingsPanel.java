import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

public class SettingsPanel extends JPanel {

    private BufferedImage toggleOnSprite;
    private BufferedImage toggleOffSprite;
    private BufferedImage resetToDefaultSprite;
    private BufferedImage backButtonSprite;
    private BufferedImage bgSprite;
    private BufferedImage panelSprite;

    private final JToggleButton masterButton;
    private final JToggleButton musicButton;
    private final JToggleButton sfxButton;

    private String returnScene = "MENU";

    public SettingsPanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(38, 50, 56));

        toggleOnSprite = SpriteLoader.loadImage("../assets/images/toggle_on.png");
        toggleOffSprite = SpriteLoader.loadImage("../assets/images/toggle_off.png");
        resetToDefaultSprite = SpriteLoader.loadImage("../assets/images/reset_to_default.png");
        backButtonSprite = SpriteLoader.loadImage("../assets/images/back_button.png");
        bgSprite = SpriteLoader.loadImage("../assets/images/save_panel_background.png");
        panelSprite = SpriteLoader.loadImage("../assets/images/inventory_background.png");

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        topPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));

        JButton backButton = createStyledButton(backButtonSprite);
        backButton.addActionListener(e -> {
            SoundManager.playSfx("../assets/sfx/button_click.wav", 0f);
            SceneManager.goTo(returnScene);
        });
        topPanel.add(backButton, BorderLayout.WEST);
        add(topPanel, BorderLayout.NORTH);

        // on and off buttons
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);

        masterButton = createToggleButton();
        musicButton = createToggleButton();
        sfxButton = createToggleButton();

        addToggleRow(form, 0, "Master Volume", masterButton);
        addToggleRow(form, 1, "Music", musicButton);
        addToggleRow(form, 2, "Sound Effects", sfxButton);

        JButton resetButton = createStyledButton(resetToDefaultSprite);
        GridBagConstraints resetConstraints = new GridBagConstraints();
        resetConstraints.gridx = 0;
        resetConstraints.gridy = 4;
        resetConstraints.gridwidth = GridBagConstraints.REMAINDER;
        resetConstraints.anchor = GridBagConstraints.CENTER;
        resetConstraints.fill = GridBagConstraints.NONE;
        resetConstraints.insets = new Insets(20, 10, 10, 10);
        form.add(resetButton, resetConstraints);

        add(form, BorderLayout.CENTER);

        masterButton.addActionListener(e -> {
            SoundManager.playSfx("../assets/sfx/button_click.wav", 0f);
            SoundManager.setMasterVolume(masterButton.isSelected() ? 100 : 0);
            updateToggleAppearance(masterButton);
            SoundManager.playSfx("../assets/sfx/button_click.wav", 0f);
        });

        musicButton.addActionListener(e -> {
            SoundManager.playSfx("../assets/sfx/button_click.wav", 0f);
            SoundManager.setMusicVolume(musicButton.isSelected() ? 100 : 0);
            updateToggleAppearance(musicButton);
        });

        sfxButton.addActionListener(e -> {
            SoundManager.setSfxVolume(sfxButton.isSelected() ? 100 : 0);
            updateToggleAppearance(sfxButton);
            if (sfxButton.isSelected()) {
                SoundManager.playSfx("../assets/sfx/button_click.wav", 0f);
            }
        });

        resetButton.addActionListener(e -> {
            SoundManager.playSfx("../assets/sfx/button_click.wav", 0f);
            SoundManager.resetToDefaults();
            loadFromSoundManager();
        });

        loadFromSoundManager();
    }

    // back to mennu button
    public void setReturnScene(String sceneName) {
        SoundManager.playSfx("../assets/sfx/button_click.wav", 0f);
        this.returnScene = sceneName;
    }

    // sound master shi
    private void loadFromSoundManager() {
        masterButton.setSelected(SoundManager.getMasterVolume() > 0);
        musicButton.setSelected(SoundManager.getMusicVolume() > 0);
        sfxButton.setSelected(SoundManager.getSfxVolume() > 0);

        updateToggleAppearance(masterButton);
        updateToggleAppearance(musicButton);
        updateToggleAppearance(sfxButton);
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


    private JToggleButton createToggleButton() {
        JToggleButton button = new JToggleButton("OFF");
        button.setFont(new Font("SansSerif", Font.BOLD, 14));
        button.setPreferredSize(new Dimension(51, 55));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // on off sprite
        ImageIcon onIcon = new ImageIcon(toggleOnSprite);
        ImageIcon offIcon = new ImageIcon(toggleOffSprite);

        if (offIcon != null && onIcon != null) {
            button.setIcon(offIcon);
            button.setSelectedIcon(onIcon);
            button.setText("");
        }

        return button;
    }

    private void updateToggleAppearance(JToggleButton button) {
        boolean on = button.isSelected();

        if (button.getIcon() == null) {
            button.setText(on ? "ON" : "OFF");
            button.setBackground(on
                    ? new Color(46, 125, 50)
                    : new Color(97, 97, 97));
        }
    }

    private void addToggleRow(JPanel form, int row, String labelText,
            JToggleButton toggleButton) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row;
        c.insets = new Insets(12, 10, 12, 10);

        JLabel label = new JLabel(labelText);
        label.setForeground(Color.WHITE);
        label.setFont(FontManager.pixelFont(Font.BOLD, 24f));

        c.gridx = 0;
        c.anchor = GridBagConstraints.EAST;
        form.add(label, c);

        c.gridx = 1;
        c.anchor = GridBagConstraints.WEST;
        form.add(toggleButton, c);
    }

    private JButton createButton(String text, Color background) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 14));
        button.setBackground(background);
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        return button;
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
        g2d.drawString("Sound Settings", 280, 80);
    }

}
