import javax.swing.SwingUtilities;

public class ElectroBuyApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
