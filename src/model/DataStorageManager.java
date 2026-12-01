package service;

import model.DistributionCenter;
import model.PackagedSupplyItem;
import model.PerishableFoodItem;
import model.SurplusItem;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DataStorageManager {
    private static final String DEFAULT_FILE = "ecoshare_data.csv";

    public void saveItemsToCsv(List<SurplusItem> items, String filePath) throws IOException {
        String target = (filePath == null || filePath.isBlank()) ? DEFAULT_FILE : filePath.trim();
        File file = new File(target);
        if (file.getParentFile() != null && !file.getParentFile().exists()) {
            file.getParentFile().mkdirs();
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write("type,id,name,quantity,unit,status,extra1,extra2,extra3");
            writer.newLine();

            for (SurplusItem item : items) {
                if (item instanceof PerishableFoodItem perishable) {
                    writer.write(String.join(",",
                            "PERISHABLE",
                            escape(perishable.getItemId()),
                            escape(perishable.getName()),
                            String.valueOf(perishable.getQuantity()),
                            escape(perishable.getUnit()),
                            escape(perishable.getStatus()),
                            escape(perishable.getExpiryTime().toString()),
                            String.valueOf(perishable.getStorageTempCelsius()),
                            String.valueOf(perishable.getUnitWeightKg())
                    ));
                    writer.newLine();
                } else if (item instanceof PackagedSupplyItem packaged) {
                    writer.write(String.join(",",
                            "PACKAGED",
                            escape(packaged.getItemId()),
                            escape(packaged.getName()),
                            String.valueOf(packaged.getQuantity()),
                            escape(packaged.getUnit()),
                            escape(packaged.getStatus()),
                            escape(packaged.getBestBeforeDate().toString()),
                            String.valueOf(packaged.getUnitWeightKg()),
                            String.valueOf(packaged.isFragile())
                    ));
                    writer.newLine();
                }
            }
        }
    }

    public List<SurplusItem> loadItemsFromCsv(String filePath) throws IOException {
        String target = (filePath == null || filePath.isBlank()) ? DEFAULT_FILE : filePath.trim();
        File file = new File(target);
        List<SurplusItem> loaded = new ArrayList<>();
        if (!file.exists()) {
            return loaded;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine(); // skip header if present
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                String[] parts = line.split(",", -1);
                if (parts.length < 9) {
                    continue;
                }
                String type = parts[0].trim();
                String id = unescape(parts[1]);
                String name = unescape(parts[2]);
                int qty = Integer.parseInt(parts[3].trim());
                String unit = unescape(parts[4]);
                String status = unescape(parts[5]);

                if ("PERISHABLE".equalsIgnoreCase(type)) {
                    LocalDateTime expiry = LocalDateTime.parse(parts[6].trim());
                    double temp = Double.parseDouble(parts[7].trim());
                    double weight = Double.parseDouble(parts[8].trim());
                    PerishableFoodItem item = new PerishableFoodItem(id, name, qty, unit, expiry, temp, weight);
                    item.setStatus(status);
                    loaded.add(item);
                } else if ("PACKAGED".equalsIgnoreCase(type)) {
                    LocalDate bestBefore = LocalDate.parse(parts[6].trim());
                    double weight = Double.parseDouble(parts[7].trim());
                    boolean fragile = Boolean.parseBoolean(parts[8].trim());
                    PackagedSupplyItem item = new PackagedSupplyItem(id, name, qty, unit, bestBefore, weight, fragile);
                    item.setStatus(status);
                    loaded.add(item);
                }
            }
        }
        return loaded;
    }

    public void seedSampleData(RedistributionEngine engine) {
        if (engine == null) {
            return;
        }
        engine.addCenter(new DistributionCenter("DC-01", "Cyberjaya Community Hub", "Cyberjaya", 250));
        engine.addCenter(new DistributionCenter("DC-02", "Kuala Lumpur Relief Pantry", "Kuala Lumpur", 400));

        engine.addItem(new PerishableFoodItem(
                "ITEM-101", "Fresh Bakery Bread", 40, "loaves",
                LocalDateTime.now().plusHours(4), 6.5, 0.45
        ));
        engine.addItem(new PerishableFoodItem(
                "ITEM-102", "Chilled Dairy Milk", 25, "cartons",
                LocalDateTime.now().plusHours(12), 3.0, 1.0
        ));
        engine.addItem(new PackagedSupplyItem(
                "ITEM-201", "Canned Lentils & Beans", 80, "cans",
                LocalDate.now().plusDays(18), 0.40, false
        ));
        engine.addItem(new PackagedSupplyItem(
                "ITEM-202", "Bottled Mineral Water", 60, "bottles",
                LocalDate.now().plusDays(45), 1.50, true
        ));
    }

    private String escape(String val) {
        return val == null ? "" : val.replace(",", " ");
    }

    private String unescape(String val) {
        return val == null ? "" : val.trim();
    }
}
