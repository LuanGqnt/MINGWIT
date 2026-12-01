import javax.swing.SwingUtilities;

import panel.Window;

public class Mingwit {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Window window = new Window();
            window.setVisible(true);
        });
    }
}