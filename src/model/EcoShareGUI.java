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
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class EcoShareGUI extends JFrame {
    private static final String CSV_PATH = "ecoshare_data.csv";

    private final RedistributionEngine engine;
    private final DataStorageManager storageManager;

    private final DefaultTableModel tableModel;
    private final JTable itemsTable;

    private final JTextField idField = new JTextField(10);
    private final JTextField nameField = new JTextField(14);
    private final JTextField qtyField = new JTextField(7);
    private final JTextField unitField = new JTextField(8);
    private final JComboBox<String> typeCombo = new JComboBox<>(new String[]{"PERISHABLE", "PACKAGED"});
    private final JTextField extraField = new JTextField(10); // hours left (perishable) or days left (packaged)
    private final JTextField weightField = new JTextField(7);
    private final JCheckBox fragileCheck = new JCheckBox("Fragile");

    private final JComboBox<String> centerCombo = new JComboBox<>();
    private final JTextField dispatchQtyField = new JTextField(7);
    private final JLabel statsLabel = new JLabel();

    public EcoShareGUI(RedistributionEngine engine, DataStorageManager storageManager) {
        this.engine = engine;
        this.storageManager = storageManager;

        setTitle("EcoShare Hub - Surplus Food & Resource Redistribution (SDG 12)");
        setSize(1020, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        storageManager.seedSampleData(engine);
        try {
            List<SurplusItem> loaded = storageManager.loadItemsFromCsv(CSV_PATH);
            for (SurplusItem item : loaded) {
                if (engine.findItemById(item.getItemId()) == null) {
                    engine.addItem(item);
                }
            }
        } catch (IOException ignored) {
            // Keep seeded sample items if CSV cannot be read yet
        }

        String[] columns = {"ID", "Name", "Category", "Qty", "Unit", "Urgency", "Eligible", "Waste Saved (kg)", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        itemsTable = new JTable(tableModel);

        add(buildTopFormPanel(), BorderLayout.NORTH);
        add(new JScrollPane(itemsTable), BorderLayout.CENTER);
        add(buildBottomActionPanel(), BorderLayout.SOUTH);

        refreshCenterCombo();
        refreshTableAndStats();
    }

    private JPanel buildTopFormPanel() {
        JPanel container = new JPanel(new BorderLayout(5, 5));
        container.setBorder(BorderFactory.createTitledBorder("Add Surplus Item"));

        JPanel fieldsPanel = new JPanel(new GridLayout(2, 6, 8, 6));
        fieldsPanel.add(new JLabel("Item ID:"));
        fieldsPanel.add(idField);
        fieldsPanel.add(new JLabel("Name:"));
        fieldsPanel.add(nameField);
        fieldsPanel.add(new JLabel("Type:"));
        fieldsPanel.add(typeCombo);

        fieldsPanel.add(new JLabel("Quantity:"));
        fieldsPanel.add(qtyField);
        fieldsPanel.add(new JLabel("Unit:"));
        fieldsPanel.add(unitField);
        fieldsPanel.add(new JLabel("Hours / Days Left:"));
        fieldsPanel.add(extraField);

        JPanel subRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        subRow.add(new JLabel("Unit Weight (kg):"));
        weightField.setText("0.5");
        subRow.add(weightField);
        subRow.add(fragileCheck);

        JButton addBtn = new JButton("Add Item");
        addBtn.addActionListener(e -> handleAddItem());
        subRow.add(addBtn);

        container.add(fieldsPanel, BorderLayout.CENTER);
        container.add(subRow, BorderLayout.SOUTH);
        return container;
    }

    private JPanel buildBottomActionPanel() {
        JPanel bottom = new JPanel(new BorderLayout(5, 5));
        bottom.setBorder(BorderFactory.createEmptyBorder(4, 8, 8, 8));

        JPanel dispatchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        dispatchPanel.setBorder(BorderFactory.createTitledBorder("Dispatch & Persistence"));
        dispatchPanel.add(new JLabel("Center:"));
        dispatchPanel.add(centerCombo);
        dispatchPanel.add(new JLabel("Dispatch Qty:"));
        dispatchPanel.add(dispatchQtyField);

        JButton dispatchBtn = new JButton("Dispatch Selected");
        dispatchBtn.addActionListener(e -> handleDispatchSelected());
        dispatchPanel.add(dispatchBtn);

        JButton sortBtn = new JButton("Sort by Urgency");
        sortBtn.addActionListener(e -> refreshTableAndStats());
        dispatchPanel.add(sortBtn);

        JButton saveBtn = new JButton("Save CSV");
        saveBtn.addActionListener(e -> handleSaveCsv());
        dispatchPanel.add(saveBtn);

        statsLabel.setBorder(BorderFactory.createEmptyBorder(4, 6, 0, 6));
        bottom.add(dispatchPanel, BorderLayout.CENTER);
        bottom.add(statsLabel, BorderLayout.SOUTH);
        return bottom;
    }

    private void handleAddItem() {
        try {
            String id = idField.getText().trim();
            String name = nameField.getText().trim();
            int qty = Integer.parseInt(qtyField.getText().trim());
            String unit = unitField.getText().trim().isEmpty() ? "units" : unitField.getText().trim();
            String type = (String) typeCombo.getSelectedItem();
            double extraVal = Double.parseDouble(extraField.getText().trim());
            double weight = Double.parseDouble(weightField.getText().trim());

            SurplusItem item;
            if ("PERISHABLE".equals(type)) {
                long hours = Math.max(1L, Math.round(extraVal));
                item = new PerishableFoodItem(id, name, qty, unit, LocalDateTime.now().plusHours(hours), 4.0, weight);
            } else {
                long days = Math.max(0L, Math.round(extraVal));
                item = new PackagedSupplyItem(id, name, qty, unit, LocalDate.now().plusDays(days), weight, fragileCheck.isSelected());
            }

            engine.addItem(item);
            clearInputFields();
            refreshTableAndStats();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers for Quantity, Hours/Days, and Weight.",
                    "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleDispatchSelected() {
        int selectedRow = itemsTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a row from the table first.",
                    "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String itemId = String.valueOf(tableModel.getValueAt(selectedRow, 0));
        String centerSelection = (String) centerCombo.getSelectedItem();
        if (centerSelection == null || !centerSelection.contains(" - ")) {
            return;
        }
        String centerId = centerSelection.split(" - ")[0].trim();

        try {
            int qty = Integer.parseInt(dispatchQtyField.getText().trim());
            boolean success = engine.dispatchItem(itemId, centerId, qty);
            if (success) {
                dispatchQtyField.setText("");
                refreshTableAndStats();
                JOptionPane.showMessageDialog(this, "Item dispatched successfully.");
            } else {
                JOptionPane.showMessageDialog(this, "Dispatch failed. Check eligibility, quantity, and center capacity.",
                        "Dispatch Failed", JOptionPane.WARNING_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid numeric dispatch quantity.",
                    "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleSaveCsv() {
        try {
            storageManager.saveItemsToCsv(engine.getItems(), CSV_PATH);
            JOptionPane.showMessageDialog(this, "Saved items to " + CSV_PATH);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Failed to save CSV: " + ex.getMessage(),
                    "I/O Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshCenterCombo() {
        centerCombo.removeAllItems();
        for (DistributionCenter center : engine.getCenters()) {
            centerCombo.addItem(center.getCenterId() + " - " + center.getName() + " (" + center.getAvailableCapacity() + " free)");
        }
    }

    private void refreshTableAndStats() {
        tableModel.setRowCount(0);
        for (SurplusItem item : engine.getPrioritizedItems()) {
            tableModel.addRow(new Object[]{
                    item.getItemId(),
                    item.getName(),
                    item.getCategory(),
                    item.getQuantity(),
                    item.getUnit(),
                    String.format("%.1f", item.calculateUrgencyScore()),
                    item.isEligibleForDispatch() ? "Yes" : "No",
                    String.format("%.2f", item.getEstimatedWasteSavedKg()),
                    item.getStatus()
            });
        }
        refreshCenterCombo();
        statsLabel.setText(String.format("Total Waste Saved: %.2f kg | Dispatches Completed: %d | Total Items: %d",
                engine.getTotalWasteSavedKg(), engine.getTotalDispatchesCompleted(), engine.getItems().size()));
    }

    private void clearInputFields() {
        idField.setText("");
        nameField.setText("");
        qtyField.setText("");
        unitField.setText("");
        extraField.setText("");
        fragileCheck.setSelected(false);
    }
}
