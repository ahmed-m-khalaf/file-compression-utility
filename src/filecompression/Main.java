package filecompression;

import javax.swing.SwingUtilities;

/** Opens the application on Swing's event thread. */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
