# EcoShare Hub — SDG 12 Object-Oriented Programming Final Assessment

- **Selected SDG:** SDG 12: Responsible Consumption and Production (الهدف 12: الاستهلاك والإنتاج المسؤولان)
- **Application Name:** EcoShare Hub — Surplus Food & Resource Redistribution Simulator

---

## 1. Project Folder Structure (GitHub)

```text
EcoShareHub-SDG12/
├── src/
│   ├── Main.java
│   ├── model/
│   │   ├── Schedulable.java
│   │   ├── SurplusItem.java
│   │   ├── PerishableFoodItem.java
│   │   ├── PackagedSupplyItem.java
│   │   └── DistributionCenter.java
│   ├── service/
│   │   ├── RedistributionEngine.java
│   │   └── DataStorageManager.java
│   └── ui/
│       └── EcoShareGUI.java
└── README.md
```

---

## 2. Java Source Code

### `src/model/Schedulable.java`
```java
package model;

public interface Schedulable {
    double calculateUrgencyScore();
    boolean isEligibleForDispatch();
}
```

### `src/model/SurplusItem.java`
```java
package model;

import java.io.Serializable;

public abstract class SurplusItem implements Schedulable, Serializable {
    private static final long serialVersionUID = 1L;

    private String itemId;
    private String name;
    private String sourceVendor;
    private int quantity;
    private double weightKg;
    private int hoursUntilExpiry;
    private String status; // AVAILABLE, DISPATCHED, EXPIRED

    public SurplusItem(String itemId, String name, String sourceVendor,
                       int quantity, double weightKg, int hoursUntilExpiry) {
        setItemId(itemId);
        setName(name);
        setSourceVendor(sourceVendor);
        setQuantity(quantity);
        setWeightKg(weightKg);
        setHoursUntilExpiry(hoursUntilExpiry);
        this.status = "AVAILABLE";
    }

    public String getItemId() { return itemId; }
    public final void setItemId(String itemId) {
        if (itemId == null || itemId.trim().isEmpty()) {
            throw new IllegalArgumentException("Item ID cannot be empty.");
        }
        this.itemId = itemId.trim();
    }

    public String getName() { return name; }
    public final void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Item name cannot be empty.");
        }
        this.name = name.trim();
    }

    public String getSourceVendor() { return sourceVendor; }
    public final void setSourceVendor(String sourceVendor) {
        if (sourceVendor == null || sourceVendor.trim().isEmpty()) {
            throw new IllegalArgumentException("Source vendor cannot be empty.");
        }
        this.sourceVendor = sourceVendor.trim();
    }

    public int getQuantity() { return quantity; }
    public final void setQuantity(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative.");
        }
        this.quantity = quantity;
    }

    public double getWeightKg() { return weightKg; }
    public final void setWeightKg(double weightKg) {
        if (weightKg <= 0) {
            throw new IllegalArgumentException("Weight must be greater than 0 kg.");
        }
        this.weightKg = weightKg;
    }

    public int getHoursUntilExpiry() { return hoursUntilExpiry; }
    public final void setHoursUntilExpiry(int hoursUntilExpiry) {
        if (hoursUntilExpiry < 0) {
            throw new IllegalArgumentException("Hours until expiry cannot be negative.");
        }
        this.hoursUntilExpiry = hoursUntilExpiry;
    }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public double getTotalWeightKg() { return quantity * weightKg; }

    public abstract double getCo2FactorPerKg();
    public abstract String getItemCategory();

    @Override
    public boolean isEligibleForDispatch() {
        return "AVAILABLE".equals(status) && quantity > 0 && hoursUntilExpiry > 0;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s (%s) | Qty: %d | %.2f kg | %dh left | %s",
                itemId, name, getItemCategory(), quantity, getTotalWeightKg(), hoursUntilExpiry, status);
    }
}
```

### `src/model/PerishableFoodItem.java`
```java
package model;

public class PerishableFoodItem extends SurplusItem {
    private static final long serialVersionUID = 1L;
    private boolean requiresColdChain;

    public PerishableFoodItem(String itemId, String name, String sourceVendor,
                              int quantity, double weightKg, int hoursUntilExpiry,
                              boolean requiresColdChain) {
        super(itemId, name, sourceVendor, quantity, weightKg, hoursUntilExpiry);
        this.requiresColdChain = requiresColdChain;
    }

    public boolean isRequiresColdChain() { return requiresColdChain; }
    public void setRequiresColdChain(boolean requiresColdChain) { this.requiresColdChain = requiresColdChain; }

    @Override
    public double getCo2FactorPerKg() { return requiresColdChain ? 3.2 : 2.5; }

    @Override
    public String getItemCategory() {
        return requiresColdChain ? "Perishable (Cold-Chain)" : "Perishable Food";
    }

    @Override
    public double calculateUrgencyScore() {
        if (!isEligibleForDispatch()) return 0.0;
        double timeFactor = 100.0 / Math.max(1, getHoursUntilExpiry());
        double coldBonus = requiresColdChain ? 15.0 : 5.0;
        return timeFactor + coldBonus + (getTotalWeightKg() * 0.5);
    }
}
```

### `src/model/PackagedSupplyItem.java`
```java
package model;

public class PackagedSupplyItem extends SurplusItem {
    private static final long serialVersionUID = 1L;
    private int shelfLifeDays;

    public PackagedSupplyItem(String itemId, String name, String sourceVendor,
                              int quantity, double weightKg, int hoursUntilExpiry,
                              int shelfLifeDays) {
        super(itemId, name, sourceVendor, quantity, weightKg, hoursUntilExpiry);
        setShelfLifeDays(shelfLifeDays);
    }

    public int getShelfLifeDays() { return shelfLifeDays; }
    public final void setShelfLifeDays(int shelfLifeDays) {
        if (shelfLifeDays < 1) {
            throw new IllegalArgumentException("Shelf life must be at least 1 day.");
        }
        this.shelfLifeDays = shelfLifeDays;
    }

    @Override
    public double getCo2FactorPerKg() { return 1.4; }

    @Override
    public String getItemCategory() { return "Packaged / Dry Goods"; }

    @Override
    public double calculateUrgencyScore() {
        if (!isEligibleForDispatch()) return 0.0;
        double timeFactor = 40.0 / Math.max(1, getHoursUntilExpiry());
        return timeFactor + (getTotalWeightKg() * 0.4);
    }
}
```

### `src/model/DistributionCenter.java`
```java
package model;

import java.io.Serializable;

public class DistributionCenter implements Serializable {
    private static final long serialVersionUID = 1L;

    private String centerId;
    private String name;
    private int currentLoadUnits;
    private int maxCapacityUnits;
    private double totalWeightReceivedKg;

    public DistributionCenter(String centerId, String name, int maxCapacityUnits) {
        this.centerId = centerId;
        this.name = name;
        this.maxCapacityUnits = Math.max(1, maxCapacityUnits);
        this.currentLoadUnits = 0;
        this.totalWeightReceivedKg = 0.0;
    }

    public String getCenterId() { return centerId; }
    public String getName() { return name; }
    public int getCurrentLoadUnits() { return currentLoadUnits; }
    public int getMaxCapacityUnits() { return maxCapacityUnits; }
    public int getAvailableCapacityUnits() { return Math.max(0, maxCapacityUnits - currentLoadUnits); }
    public double getTotalWeightReceivedKg() { return totalWeightReceivedKg; }

    public void recordDelivery(int units, double weightKg) {
        this.currentLoadUnits += units;
        this.totalWeightReceivedKg += weightKg;
    }

    @Override
    public String toString() {
        return String.format("%s (%s) — Load: %d/%d units | %.2f kg received",
                name, centerId, currentLoadUnits, maxCapacityUnits, totalWeightReceivedKg);
    }
}
```

### `src/service/RedistributionEngine.java`
```java
package service;

import model.DistributionCenter;
import model.PackagedSupplyItem;
import model.PerishableFoodItem;
import model.SurplusItem;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RedistributionEngine {
    private final List<SurplusItem> inventory;
    private final Map<String, DistributionCenter> centersById;
    private final List<String> dispatchLogs;
    private double totalWasteDivertedKg;
    private double totalCo2SavedKg;

    public RedistributionEngine() {
        this.inventory = new ArrayList<>();
        this.centersById = new HashMap<>();
        this.dispatchLogs = new ArrayList<>();
        this.totalWasteDivertedKg = 0.0;
        this.totalCo2SavedKg = 0.0;
        seedDefaultData();
    }

    private void seedDefaultData() {
        addCenter(new DistributionCenter("DC-01", "Student Pantry Hub (Block A)", 120));
        addCenter(new DistributionCenter("DC-02", "Community Kitchen Drop-off", 150));
        addCenter(new DistributionCenter("DC-03", "Evening Study Lounge Snack Point", 80));

        addItem(new PerishableFoodItem("ITM-101", "Artisan Sourdough Loaves", "Campus Bakery", 24, 0.65, 5, false));
        addItem(new PerishableFoodItem("ITM-102", "Chilled Chicken Rice Boxes", "Cafeteria North", 30, 0.45, 3, true));
        addItem(new PackagedSupplyItem("ITM-103", "Sealed Oat Granola Packs", "Co-op Mart", 40, 0.25, 48, 30));
        addItem(new PerishableFoodItem("ITM-104", "Fresh Fruit Cups", "Seminar Catering", 18, 0.30, 2, true));
    }

    public void addCenter(DistributionCenter center) { centersById.put(center.getCenterId(), center); }

    public void addItem(SurplusItem item) {
        inventory.add(item);
        dispatchLogs.add("LOGGED: " + item.toString());
    }

    public List<SurplusItem> getInventory() { return inventory; }
    public Map<String, DistributionCenter> getCentersById() { return centersById; }
    public List<String> getDispatchLogs() { return dispatchLogs; }
    public double getTotalWasteDivertedKg() { return totalWasteDivertedKg; }
    public double getTotalCo2SavedKg() { return totalCo2SavedKg; }

    public String simulateTimeStep(int hours) {
        if (hours <= 0) return "Simulation step must be at least 1 hour.";
        int newlyExpired = 0;

        for (SurplusItem item : inventory) {
            if ("AVAILABLE".equals(item.getStatus())) {
                int remaining = Math.max(0, item.getHoursUntilExpiry() - hours);
                item.setHoursUntilExpiry(remaining);
                if (remaining == 0) {
                    item.setStatus("EXPIRED");
                    newlyExpired++;
                    dispatchLogs.add("EXPIRED: " + item.getName() + " (" + item.getItemId() + ") reached 0h shelf life.");
                }
            }
        }
        String summary = String.format("Advanced %d hour(s). Newly expired items: %d.", hours, newlyExpired);
        dispatchLogs.add("SIMULATION: " + summary);
        return summary;
    }

    public String runSmartDispatch() {
        List<SurplusItem> eligible = new ArrayList<>();
        for (SurplusItem item : inventory) {
            if (item.isEligibleForDispatch()) eligible.add(item);
        }

        eligible.sort(Comparator.comparingDouble(SurplusItem::calculateUrgencyScore).reversed());

        int dispatchedBatches = 0;
        double batchWasteKg = 0.0;
        double batchCo2Kg = 0.0;

        for (SurplusItem item : eligible) {
            DistributionCenter target = findBestCenterForItem(item);
            if (target == null) continue;

            int assignableQty = Math.min(item.getQuantity(), target.getAvailableCapacityUnits());
            if (assignableQty <= 0) continue;

            double deliveredWeight = assignableQty * item.getWeightKg();
            double co2Saved = deliveredWeight * item.getCo2FactorPerKg();

            target.recordDelivery(assignableQty, deliveredWeight);
            totalWasteDivertedKg += deliveredWeight;
            totalCo2SavedKg += co2Saved;
            batchWasteKg += deliveredWeight;
            batchCo2Kg += co2Saved;
            dispatchedBatches++;

            int remainingQty = item.getQuantity() - assignableQty;
            item.setQuantity(remainingQty);
            if (remainingQty == 0) item.setStatus("DISPATCHED");

            dispatchLogs.add(String.format("DISPATCHED %d x %s -> %s (%.2f kg, %.2f kg CO2e saved)",
                    assignableQty, item.getName(), target.getName(), deliveredWeight, co2Saved));
        }

        return String.format("Dispatch complete: %d batch(es) sent | %.2f kg diverted | %.2f kg CO2e saved.",
                dispatchedBatches, batchWasteKg, batchCo2Kg);
    }

    private DistributionCenter findBestCenterForItem(SurplusItem item) {
        DistributionCenter best = null;
        int maxFreeSpace = 0;
        for (DistributionCenter center : centersById.values()) {
            int free = center.getAvailableCapacityUnits();
            if (free > 0 && free >= maxFreeSpace) {
                if (free > maxFreeSpace || "DC-01".equals(center.getCenterId())) {
                    maxFreeSpace = free;
                    best = center;
                }
            }
        }
        return best;
    }

    public void replaceState(List<SurplusItem> loadedItems,
                             Map<String, DistributionCenter> loadedCenters,
                             List<String> loadedLogs,
                             double wasteKg,
                             double co2Kg) {
        inventory.clear();
        inventory.addAll(loadedItems);
        centersById.clear();
        centersById.putAll(loadedCenters);
        dispatchLogs.clear();
        dispatchLogs.addAll(loadedLogs);
        this.totalWasteDivertedKg = wasteKg;
        this.totalCo2SavedKg = co2Kg;
    }
}
```

### `src/service/DataStorageManager.java`
```java
package service;

import model.DistributionCenter;
import model.SurplusItem;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DataStorageManager {
    private static final String SAVE_FILE = "ecoshare_state.ser";
    private static final String REPORT_FILE = "ecoshare_summary_report.txt";

    private static class EngineSnapshot implements Serializable {
        private static final long serialVersionUID = 1L;
        final List<SurplusItem> items;
        final Map<String, DistributionCenter> centers;
        final List<String> logs;
        final double totalWasteDivertedKg;
        final double totalCo2SavedKg;

        EngineSnapshot(RedistributionEngine engine) {
            this.items = new ArrayList<>(engine.getInventory());
            this.centers = new HashMap<>(engine.getCentersById());
            this.logs = new ArrayList<>(engine.getDispatchLogs());
            this.totalWasteDivertedKg = engine.getTotalWasteDivertedKg();
            this.totalCo2SavedKg = engine.getTotalCo2SavedKg();
        }
    }

    public void saveState(RedistributionEngine engine) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(SAVE_FILE))) {
            oos.writeObject(new EngineSnapshot(engine));
        }
    }

    public boolean loadState(RedistributionEngine engine) throws IOException, ClassNotFoundException {
        File file = new File(SAVE_FILE);
        if (!file.exists()) return false;
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            EngineSnapshot snap = (EngineSnapshot) ois.readObject();
            engine.replaceState(snap.items, snap.centers, snap.logs,
                    snap.totalWasteDivertedKg, snap.totalCo2SavedKg);
            return true;
        }
    }

    public void exportTextReport(RedistributionEngine engine) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(REPORT_FILE))) {
            writer.write("=== EcoShare Hub (SDG 12) — Redistribution Summary Report ===\n");
            writer.write(String.format("Total Surplus Diverted: %.2f kg%n", engine.getTotalWasteDivertedKg()));
            writer.write(String.format("Total CO2e Avoided: %.2f kg%n%n", engine.getTotalCo2SavedKg()));

            writer.write("--- Distribution Centers ---\n");
            for (DistributionCenter dc : engine.getCentersById().values()) {
                writer.write(dc.toString() + "\n");
            }

            writer.write("\n--- Current Inventory ---\n");
            for (SurplusItem item : engine.getInventory()) {
                writer.write(item.toString() + "\n");
            }

            writer.write("\n--- Activity Log ---\n");
            for (String log : engine.getDispatchLogs()) {
                writer.write(log + "\n");
            }
        }
    }
}
```

### `src/ui/EcoShareGUI.java`
```java
package ui;

import model.DistributionCenter;
import model.PackagedSupplyItem;
import model.PerishableFoodItem;
import model.SurplusItem;
import service.DataStorageManager;
import service.RedistributionEngine;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.IOException;

public class EcoShareGUI extends JFrame {
    private final RedistributionEngine engine;
    private final DataStorageManager storageManager;

    private final JTextField idField = new JTextField("ITM-105");
    private final JTextField nameField = new JTextField("Wholegrain Bagels");
    private final JTextField vendorField = new JTextField("Campus Bakery");
    private final JTextField qtyField = new JTextField("20");
    private final JTextField weightField = new JTextField("0.20");
    private final JTextField expiryField = new JTextField("4");
    private final JTextField extraField = new JTextField("7");
    private final JComboBox<String> typeCombo = new JComboBox<>(
            new String[]{"Perishable Food", "Packaged Supply"});
    private final JCheckBox coldChainBox = new JCheckBox("Cold-Chain Required", false);

    private final JTextArea inventoryArea = new JTextArea(12, 48);
    private final JTextArea logArea = new JTextArea(12, 48);
    private final JLabel metricsLabel = new JLabel();

    public EcoShareGUI(RedistributionEngine engine, DataStorageManager storageManager) {
        super("EcoShare Hub — SDG 12 Responsible Consumption & Production Simulator");
        this.engine = engine;
        this.storageManager = storageManager;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        add(buildInputPanel(), BorderLayout.NORTH);
        add(buildCenterPanel(), BorderLayout.CENTER);
        add(buildBottomPanel(), BorderLayout.SOUTH);

        refreshViews();
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel buildInputPanel() {
        JPanel panel = new JPanel(new GridLayout(3, 6, 8, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Add Surplus Batch"));

        panel.add(new JLabel("Item ID:"));
        panel.add(idField);
        panel.add(new JLabel("Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Vendor:"));
        panel.add(vendorField);

        panel.add(new JLabel("Quantity:"));
        panel.add(qtyField);
        panel.add(new JLabel("Unit Weight (kg):"));
        panel.add(weightField);
        panel.add(new JLabel("Expiry (hrs):"));
        panel.add(expiryField);

        panel.add(new JLabel("Category:"));
        panel.add(typeCombo);
        panel.add(coldChainBox);
        panel.add(new JLabel("Shelf Life (days):"));
        panel.add(extraField);

        JButton addBtn = new JButton("Add Surplus Item");
        addBtn.addActionListener(e -> handleAddItem());
        panel.add(addBtn);

        return panel;
    }

    private JPanel buildCenterPanel() {
        JPanel center = new JPanel(new GridLayout(1, 2, 10, 10));
        center.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

        inventoryArea.setEditable(false);
        inventoryArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JPanel invPanel = new JPanel(new BorderLayout());
        invPanel.setBorder(BorderFactory.createTitledBorder("Inventory & Distribution Hubs"));
        invPanel.add(new JScrollPane(inventoryArea), BorderLayout.CENTER);

        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JPanel logPanel = new JPanel(new BorderLayout());
        logPanel.setBorder(BorderFactory.createTitledBorder("Simulation & Dispatch Log"));
        logPanel.add(new JScrollPane(logArea), BorderLayout.CENTER);

        center.add(invPanel);
        center.add(logPanel);
        return center;
    }

    private JPanel buildBottomPanel() {
        JPanel bottom = new JPanel(new BorderLayout(8, 8));
        bottom.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton dispatchBtn = new JButton("Run Smart Dispatch");
        JButton stepBtn = new JButton("Advance +2 Hours");
        JButton saveBtn = new JButton("Save State (.ser)");
        JButton loadBtn = new JButton("Load State (.ser)");
        JButton exportBtn = new JButton("Export Report (.txt)");

        dispatchBtn.addActionListener(e -> {
            String msg = engine.runSmartDispatch();
            refreshViews();
            JOptionPane.showMessageDialog(this, msg, "Dispatch Result", JOptionPane.INFORMATION_MESSAGE);
        });

        stepBtn.addActionListener(e -> {
            String msg = engine.simulateTimeStep(2);
            refreshViews();
            JOptionPane.showMessageDialog(this, msg, "Time Simulation", JOptionPane.INFORMATION_MESSAGE);
        });

        saveBtn.addActionListener(e -> {
            try {
                storageManager.saveState(engine);
                JOptionPane.showMessageDialog(this, "Application state saved to ecoshare_state.ser");
            } catch (IOException ex) {
                showError("Save failed: " + ex.getMessage());
            }
        });

        loadBtn.addActionListener(e -> {
            try {
                boolean loaded = storageManager.loadState(engine);
                refreshViews();
                JOptionPane.showMessageDialog(this,
                        loaded ? "State loaded successfully." : "No saved state file found yet.");
            } catch (IOException | ClassNotFoundException ex) {
                showError("Load failed: " + ex.getMessage());
            }
        });

        exportBtn.addActionListener(e -> {
            try {
                storageManager.exportTextReport(engine);
                JOptionPane.showMessageDialog(this, "Report exported to ecoshare_summary_report.txt");
            } catch (IOException ex) {
                showError("Export failed: " + ex.getMessage());
            }
        });

        actions.add(dispatchBtn);
        actions.add(stepBtn);
        actions.add(saveBtn);
        actions.add(loadBtn);
        actions.add(exportBtn);

        metricsLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        bottom.add(actions, BorderLayout.NORTH);
        bottom.add(metricsLabel, BorderLayout.SOUTH);
        return bottom;
    }

    private void handleAddItem() {
        try {
            String id = idField.getText();
            String name = nameField.getText();
            String vendor = vendorField.getText();
            int qty = Integer.parseInt(qtyField.getText().trim());
            double weight = Double.parseDouble(weightField.getText().trim());
            int expiry = Integer.parseInt(expiryField.getText().trim());

            SurplusItem item;
            if ("Perishable Food".equals(typeCombo.getSelectedItem())) {
                item = new PerishableFoodItem(id, name, vendor, qty, weight, expiry, coldChainBox.isSelected());
            } else {
                int shelfLife = Integer.parseInt(extraField.getText().trim());
                item = new PackagedSupplyItem(id, name, vendor, qty, weight, expiry, shelfLife);
            }

            engine.addItem(item);
            refreshViews();
        } catch (NumberFormatException ex) {
            showError("Please enter valid numeric values for quantity, weight, expiry, and shelf life.");
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void refreshViews() {
        StringBuilder invBuilder = new StringBuilder("=== SURPLUS ITEMS ===\n");
        for (SurplusItem item : engine.getInventory()) {
            invBuilder.append(item.toString())
                      .append(String.format(" | Urgency: %.1f%n", item.calculateUrgencyScore()));
        }

        invBuilder.append("\n=== DISTRIBUTION CENTERS ===\n");
        for (DistributionCenter dc : engine.getCentersById().values()) {
            invBuilder.append(dc.toString()).append("\n");
        }
        inventoryArea.setText(invBuilder.toString());

        StringBuilder logBuilder = new StringBuilder();
        for (String log : engine.getDispatchLogs()) {
            logBuilder.append(log).append("\n");
        }
        logArea.setText(logBuilder.toString());

        metricsLabel.setText(String.format(
                "SDG 12 Impact — Total Surplus Diverted: %.2f kg | Estimated CO2e Prevented: %.2f kg",
                engine.getTotalWasteDivertedKg(), engine.getTotalCo2SavedKg()));
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Input / System Error", JOptionPane.ERROR_MESSAGE);
    }
}
```

### `src/Main.java`
```java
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
```

---

## 3. UML Class Diagram

```mermaid
classDiagram
    class Schedulable {
        <<interface>>
        +calculateUrgencyScore() double
        +isEligibleForDispatch() boolean
    }

    class SurplusItem {
        <<abstract>>
        -String itemId
        -String name
        -String sourceVendor
        -int quantity
        -double weightKg
        -int hoursUntilExpiry
        -String status
        +getTotalWeightKg() double
        +getCo2FactorPerKg()* double
        +getItemCategory()* String
        +calculateUrgencyScore()* double
        +isEligibleForDispatch() boolean
    }

    class PerishableFoodItem {
        -boolean requiresColdChain
        +getCo2FactorPerKg() double
        +getItemCategory() String
        +calculateUrgencyScore() double
    }

    class PackagedSupplyItem {
        -int shelfLifeDays
        +getCo2FactorPerKg() double
        +getItemCategory() String
        +calculateUrgencyScore() double
    }

    class DistributionCenter {
        -String centerId
        -String name
        -int currentLoadUnits
        -int maxCapacityUnits
        -double totalWeightReceivedKg
        +getAvailableCapacityUnits() int
        +recordDelivery(int units, double weightKg) void
    }

    class RedistributionEngine {
        -List~SurplusItem~ inventory
        -Map~String, DistributionCenter~ centersById
        -List~String~ dispatchLogs
        -double totalWasteDivertedKg
        -double totalCo2SavedKg
        +addItem(SurplusItem item) void
        +simulateTimeStep(int hours) String
        +runSmartDispatch() String
    }

    class DataStorageManager {
        +saveState(RedistributionEngine engine) void
        +loadState(RedistributionEngine engine) boolean
        +exportTextReport(RedistributionEngine engine) void
    }

    class EcoShareGUI {
        -RedistributionEngine engine
        -DataStorageManager storageManager
        +refreshViews() void
    }

    Schedulable <|.. SurplusItem
    SurplusItem <|-- PerishableFoodItem
    SurplusItem <|-- PackagedSupplyItem
    RedistributionEngine "1" o-- "*" SurplusItem
    RedistributionEngine "1" o-- "*" DistributionCenter
    EcoShareGUI --> RedistributionEngine
    EcoShareGUI --> DataStorageManager
```

---

## 4. Project Report (Sections 2.1 – 2.8)

### 2.1 Introduction & SDG Background
- **EN:** SDG 12 (Responsible Consumption and Production) focuses on reducing waste generation across production, retail, and consumption stages. **EcoShare Hub** simulates surplus redistribution from vendors to distribution hubs while tracking diverted weight and avoided $\text{CO}_2\text{e}$ emissions.
- **AR:** يركز الهدف 12 (الاستهلاك والإنتاج المسؤولان) على تقليل النفايات عبر مراحل الإنتاج والتوزيع والاستهلاك. يحاكي تطبيق **EcoShare Hub** إعادة توزيع الفائض من المزودين إلى مراكز التوزيع مع تتبع الوزن الموفر وانبعاثات $\text{CO}_2\text{e}$ المتجنبة.

### 2.2 Problem Statement
- **EN:** Surplus food and packaged items are frequently wasted due to uncoordinated handoffs, lack of shelf-life urgency prioritization, and poor visibility into recipient hub capacity.
- **AR:** غالباً ما يُهدر فائض الطعام والمواد المعبأة بسبب غياب التنسيق، وعدم ترتيب العناصر حسب أولوية انتهاء الصلاحية، وعدم وضوح سعة مراكز التوزيع.

### 2.3 System Objectives
- **EN:** Model surplus items and distribution centers using OOP principles; simulate shelf-life decay and urgency-based dispatch; compute environmental impact metrics; and provide an interactive Swing GUI with file persistence.
- **AR:** نمذجة عناصر الفائض ومراكز التوزيع وفق مبادئ OOP؛ ومحاكاة تناقص الصلاحية والتوزيع حسب الأولوية؛ وحساب مؤشرات الأثر البيئي؛ وتوفير واجهة Swing تفاعلية مع حفظ البيانات في الملفات.

### 2.4 OOP Design
- **Classes & Objects:** 8 core classes/interfaces (`Schedulable`, `SurplusItem`, `PerishableFoodItem`, `PackagedSupplyItem`, `DistributionCenter`, `RedistributionEngine`, `DataStorageManager`, `EcoShareGUI`) plus `Main`.
- **Encapsulation:** `private` fields with validated getters/setters throwing `IllegalArgumentException`.
- **Inheritance:** `PerishableFoodItem` and `PackagedSupplyItem` extend abstract `SurplusItem`.
- **Polymorphism:** Runtime polymorphism via `SurplusItem` references calling overridden `calculateUrgencyScore()`, `getCo2FactorPerKg()`, and `getItemCategory()`.
- **Abstraction:** `Schedulable` interface and abstract `SurplusItem` class.
- **Collections & File I/O:** `ArrayList`, `HashMap`, `ObjectOutputStream`/`ObjectInputStream` (`.ser`), and `BufferedWriter` (`.txt`).

### 2.5 Implementation Details
- `simulateTimeStep(int hours)` decrements remaining shelf life and transitions items at `0` hours to `EXPIRED`.
- `runSmartDispatch()` filters eligible items, sorts descending by `calculateUrgencyScore()`, allocates available hub capacity, and accumulates diverted weight and $\text{CO}_2\text{e}$ savings.

### 2.6 Testing & Sample Outputs
- Invalid inputs trigger `IllegalArgumentException` / `NumberFormatException` caught safely by GUI dialogs.
- `Run Smart Dispatch` prioritizes urgent perishable items first and updates hub capacities.
- `Advance +2 Hours` expires low-shelf-life items and blocks ineligible dispatch.
- `Save State`, `Load State`, and `Export Report` persist `.ser` snapshots and generate `ecoshare_summary_report.txt`.

### 2.7 Discussion & Limitations
- Urgency weights and $\text{CO}_2\text{e}$ conversion factors use simplified deterministic values, and hubs use a single unit capacity metric rather than separate refrigerated and dry storage capacities.

### 2.8 Conclusion
- **EN:** EcoShare Hub demonstrates how Java OOP principles solve a real-world SDG 12 sustainability challenge with simulation logic, GUI interaction, and file persistence.
- **AR:** يوضح تطبيق EcoShare Hub كيف تحل مبادئ برمجة الكائنات في جافا تحدي استدامة واقعي ضمن الهدف 12 عبر منطق المحاكاة والواجهة الرسومية وحفظ الملفات.

---

## 5. Slide Deck & 15-Minute Presentation Checklist

- **8 Slides:** Title & GitHub URL | SDG 12 & Problem Statement | System Objectives | UML & OOP Pillars | Simulation & Dispatch Logic | Collections & File I/O | GUI Demo & Test Cases | Limitations & Conclusion.
- **15-Minute Demo (~2–3 mins per member):** All group members participate with clear face visible on video, covering OOP architecture and running a live demo (Add Item -> Run Smart Dispatch -> Advance +2 Hours -> Save/Load/Export).