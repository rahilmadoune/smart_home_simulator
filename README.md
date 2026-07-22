# Smart Home Simulator

A JavaFX desktop application for designing house blueprints and simulating smart-home automation — draw rooms, walls, doors, windows, sensors and smart devices on a canvas, wire up automation rules, and watch a lightweight AI engine learn from simulated sensor data.


## Overview

Smart Home Simulator lets you draw a house layout, add smart devices (lights, AC, heaters) and sensors (motion, temperature, smoke, light, security, humidity) to rooms, then define automation rules that react to conditions in real time — all inside a JavaFX GUI, with no physical hardware required.

## Features

### Main Menu
- 4 predefined blueprint cards: **F2, F3, F4, Villa**
- "Create Your Own Blueprint" option with a custom dimension dialog

### Blueprint Editor
| Feature | Description |
|---|---|
| **Edit Mode** | Toggle to enable component placement/manipulation |
| **Draw Wall** | Click & drag on canvas to draw walls |
| **Add Room** | Click & drag to draw rectangular rooms |
| **Add Door / Window** | Click to place |
| **Add Sensor** | Place any of 6 sensor types |
| **Add Device** | Place a smart light, AC, or heater |
| **Drag & Drop** | Reposition any component in edit mode |
| **Delete** | ✕ button appears on each component in edit mode |
| **Snap to Grid** | All components snap to a 12.5px grid |
| **Undo/Redo** | Full undo/redo command stack |
| **Room Highlight** | Click a room to select/highlight it |
| **Sensor Simulation** | Double-click a sensor to simulate a reading |
| **Automation Rules** | Right-click a sensor or device to configure a rule (temperature, motion, time-based, or combined conditions) |
| **Rule Manager** | Toggle or delete active automation rules from a dedicated dialog |
| **Save / Load** | Persist a blueprint to a `.blueprint` file and reload it later |

### Sensor Types
| Sensor | Simulation Output |
|---|---|
| Motion | Detects motion (random) |
| Temperature | 18–30°C reading |
| Smoke | Clear / Alert states |
| Light | 0–1000 lux |
| Security | Armed / Disarmed |
| Humidity | 30–80% reading |

### Smart Devices
Smart Light · Air Conditioner · Heater — placeable per room, toggled manually or by automation rules.

### Automation & AI
- **Rule engine** — combine conditions (temperature threshold, motion detected, time window, AND-combinations) with device actions (turn on/off), scoped to a specific room if desired
- **AI decision engine** — analyzes `simulated_sensor_data.csv` on startup to learn temperature and time-of-day thresholds
- **Data export** — sensor activity is logged and exported to CSV, guaranteed on app close

## Architecture

### OOP Hierarchy
```
HouseComponent (abstract)
├── Room          — rectangular area with type & label
├── Wall          — line segment with thickness
├── Door          — placed element with swing arc
├── Window        — placed element with pane divider
├── Sensor        — smart sensor with simulation (6 types)
└── SmartDevice   — smart light / AC / heater, controllable by rules
```

### Package Responsibilities
| Package | Responsibility |
|---|---|
| `com.smarthome` | App entry point (`MainApp`) — window/scene management |
| `com.smarthome.models` | Core domain: `Blueprint`, `Room`, `Wall`, `Door`, `Window`, `Sensor`, `SmartDevice`, `HouseComponent` |
| `com.smarthome.views` | JavaFX UI screens: main menu, blueprint editor, custom blueprint dialog, automation config, rule manager |
| `com.smarthome.controllers` | Canvas interaction logic (`BlueprintCanvasController`) |
| `com.smarthome.automation` | Rule engine: `AutomationRule`, `Condition` (`Temperature`, `Time`, `Motion`, `And`), `Action`, `DeviceAction` |
| `com.smarthome.ai` | `SmartDecisionEngine` (learns thresholds from historical sensor data) and `SensorData` |
| `com.smarthome.utils` | `SimulationManager` (runs the simulation loop, evaluates rules, exports data), `BlueprintFactory` (F2/F3/F4/Villa presets), `UndoRedoManager` |

### Design Patterns Used
| Pattern | Where |
|---|---|
| **MVC** | Models ↔ Controller ↔ Views separation |
| **Factory** | `BlueprintFactory` creates F2/F3/F4/Villa presets |
| **Command** | `UndoRedoManager` stores do/undo lambdas |
| **Observer** | JavaFX properties (`DoubleProperty`, `BooleanProperty`, `StringProperty`) drive live UI updates |
| **Template Method** | `HouseComponent.draw()` abstract method, implemented per component type |

## Predefined Blueprints

| Blueprint | Canvas | Rooms | Doors | Windows | Sensors |
|---|---|---|---|---|---|
| **F2** — 2 Bedroom Apartment | 800 × 600 | 2 Bedrooms, Living Room, Kitchen, Bathroom | 3 | 6 | 5 |
| **F3** — 3 Bedroom Apartment | 900 × 650 | 3 Bedrooms, Living Room, Kitchen, Bathroom | 4 | 5 | 6 |
| **F4** — 4 Bedroom House | 1000 × 700 | 4 Bedrooms, Living, Dining, Kitchen, Garage | 6 | 5 | 8 |
| **Villa** — Luxury Home | 1100 × 750 | Master Bedroom, 2 Bedrooms, Office, Living, Kitchen, Dining | 5 | 6 | 8 |

## Tech Stack

- **Java 17**
- **JavaFX 21** (Controls, FXML, Graphics)
- **Maven** (JavaFX Maven plugin + Shade plugin for a fat JAR)

## Getting Started

**Requirements:**
- JDK 17+
- Maven 3.8+

**Run with Maven:**
```bash
cd SmartHomeSimulator
mvn clean javafx:run
```

**Build a runnable fat JAR:**
```bash
mvn clean package
java -jar target/SmartHomeSimulator-1.0.0.jar
```

**IntelliJ IDEA:**
1. Open the project folder (it's a Maven project)
2. Let IntelliJ import dependencies
3. Run `MainApp.java`

## Project Structure

```
SmartHomeSimulator/
├── pom.xml                          ← Maven build config (JavaFX 21 + Java 17)
├── simulated_sensor_data.csv        ← Historical sensor readings used by the AI engine
└── src/main/
    ├── java/
    │   ├── module-info.java
    │   └── com/smarthome/
    │       ├── MainApp.java
    │       ├── models/
    │       │   ├── HouseComponent.java
    │       │   ├── Blueprint.java
    │       │   ├── Room.java
    │       │   ├── Wall.java
    │       │   ├── Door.java
    │       │   ├── Window.java
    │       │   ├── Sensor.java
    │       │   └── SmartDevice.java
    │       ├── controllers/
    │       │   └── BlueprintCanvasController.java
    │       ├── views/
    │       │   ├── MainMenuView.java
    │       │   ├── BlueprintEditorView.java
    │       │   ├── CustomBlueprintDialog.java
    │       │   ├── AutomationConfigDialog.java
    │       │   └── RuleManagerDialog.java
    │       ├── automation/
    │       │   ├── AutomationRule.java
    │       │   ├── Condition.java / TimeCondition.java / TemperatureCondition.java / MotionCondition.java / AndCondition.java
    │       │   └── Action.java / DeviceAction.java
    │       ├── ai/
    │       │   ├── SmartDecisionEngine.java
    │       │   └── SensorData.java
    │       └── utils/
    │           ├── SimulationManager.java
    │           ├── BlueprintFactory.java
    │           └── UndoRedoManager.java
    └── resources/
        └── styles/main.css
```


## Academic Context

This project was developed as part of our coursework.

- **Authors:** Rahil Aya Soulaf MADOUNE & Aya Maroua KOUIDER

## 📄 License

This project is licensed under the [MIT License](LICENSE).
