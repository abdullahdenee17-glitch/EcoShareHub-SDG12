import service.DataStorageManager;
import service.RedistributionEngine;
import ui.EcoShareGUI;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            RedistributionEngine engine = new RedistributionEngine();
            DataStorageManager storageManager = new DataStorageManager();
            EcoShareGUI gui = new EcoShareGUI(engine, storageManager);
            gui.setVisible(true);
        });
    }
}
