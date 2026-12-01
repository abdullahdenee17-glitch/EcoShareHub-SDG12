# EcoShare Hub — Surplus Food & Resource Redistribution Simulator (SDG 12)

An Object-Oriented Programming (OOP) Java Swing desktop application designed to simulate surplus food and resource redistribution while supporting **UN Sustainable Development Goal 12: Responsible Consumption and Production**.

## Project Overview

EcoShare Hub enables organizations and community centers to log surplus items, prioritize dispatch based on urgency and shelf-life eligibility, assign items to distribution centers with capacity checks, track estimated waste saved (in kilograms), and persist item records to CSV (`ecoshare_data.csv`).

### Alignment with SDG 12
* **Waste Reduction:** Prioritizes perishable food and time-sensitive supplies before expiration.
* **Resource Efficiency:** Tracks distribution center capacity and total estimated food/resource waste prevented (`kg`).
* **Operational Traceability:** Persists item states (`AVAILABLE`, `DISPATCHED`) and attributes using CSV storage.

## Project Structure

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
