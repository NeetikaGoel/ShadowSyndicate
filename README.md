
# Shadow Syndicate: Ledger of Gold

**Assignment: Simple 2D Game State Management**

## Project Narrative

Shadow Syndicate is a top-down strategy game where players take on the role of an elite infiltrator navigating a dangerous maze. The objective is to scavenge for gold bars while remaining undetected by patrolling guards and rival thieves. Every step taken and every gold bar collected is tracked by a sophisticated back-end system that ensures the rules of the world are never broken. It is a game of patience and calculation, where success is defined by reaching the exit with a full inventory of spoils.


## Concept & Objective

**Shadow Syndicate** is developed as a deterministic stealth simulation to explore the rigorous separation between **Game State** (the data model) and **Game Logic** (the transition engine). By treating every character movement and interaction as a verified state transaction, a high degree of reliability is achieved, ensuring the game world remains consistent even as complexity scales.

## Gameplay Overview & Mechanics

The simulation places the user in control of a specialized operative tasked with infiltrating a high-security environment to recover lost gold.

### Core Objectives

* **Gold Acquisition:** The primary goal is the collection of gold bars scattered throughout the grid. A minimum threshold (typically 80% of available gold) must be met before extraction is permitted.
* **Stealth and Infiltration:** The environment is patrolled by **Guards** with distinct vision cones and **Thieves** who attempt to hoard wealth. Detection results in combat, which depletes health and weapon durability.
* **Extraction:** Once the gold requirement is satisfied, the operative must navigate to the **Exit Point** to successfully complete the mission.

### How to Play

* **Movement:** The operative is navigated using standard directional inputs. Each movement is validated against the environment to ensure no illegal transitions (such as walking through walls) occur.
* **Combat:** Engagement with hostiles occurs automatically upon entering an adjacent tile or vision cone. Success is determined by the operative's current weapon strength and health.
* **Progress Tracking:** All progress, including health, gold collected, and level status, is rendered in real-time on a dedicated Heads-Up Display (HUD).

---

## System Architecture & Rationale

### 1. Game State Representation

The entirety of the game world is encapsulated within a centralized `GameState` object. This design serves as the **Single Source of Truth** for the application.

* **Grid & Spatial Lookups:** A 2D array of `Cell` objects is utilized. This allows for  coordinate-based lookups, ensuring that collision detection and environment checks are performed with maximum efficiency.
* **Data Structure Choice:** A coordinate-based grid was selected over a graph-based node system to simplify spatial validation and to better align with the 2D "stealth" mechanics of the simulation.

### 2. State Transitions

All modifications to the world data are strictly controlled through the `GameStateManager`.

* **Movement Logic:** During a `movePlayer` call, target coordinates are validated against boundaries and cell types. If a `WALL` is detected, the transition is aborted to prevent state corruption.
* **Combat Resolution:** Weapon durability and player health are mutated based on calculated interactions, with all changes being finalized within a single transaction.
* **State Reset:** A dedicated function is provided to reinitialize the `GameState` to its original configuration, ensuring a clean slate is available for level restarts.

### 3. State Persistence

* **Serialization:** JSON was selected as the storage format due to its human-readable nature, which significantly aids in debugging and manual state auditing.
* **Implementation:** Through the use of `JsonUtils`, the complex, nested hierarchy of the game world is flattened into a structured string, allowing for seamless saving and loading of the simulation.

---

## Handling Edge Cases & Data Validation

* **Boundary Protection:** All coordinate updates are passed through a validation layer to ensure indices remain within the grid bounds, successfully preventing `ArrayIndexOutOfBounds` exceptions.
* **Integer Clamping:** Critical values such as player health and item counts are passed through clamping functions (e.g., `Math.max(0, value)`) to ensure the state remains logically consistent.
* **Concurrency (Conceptual):** If the system were expanded to include asynchronous AI systems, conflict resolution would be handled via a **Command Queue** or **Synchronized Thread Access** to ensure that two systems never attempt to mutate the same cell simultaneously.

---

## Reflection and Rationale

### Design Decisions

A **Centralized Model** was intentionally chosen over a Distributed Model. While distributing logic among individual entities is a common OOP approach, a centralized state makes features like **Save/Load systems** and **Deterministic Replays** far more reliable, as the entire world snapshot can be captured without tracking individual object life-cycles.

### Trade-offs

A trade-off was made between absolute performance and architectural clarity. While direct variable manipulation might be slightly faster, the use of standardized **ActionResult** objects was prioritized to provide the UI with clear feedback without exposing the underlying data model.

### AI Assistance Disclosure

AI tools (ChatGPT & Gemini) were utilized as a technical partner for the following:

* Refining the **Line-of-Sight (LoS)** algorithms to handle wall obstructions within the 2D grid.
* Troubleshooting Windows-specific environmental issues, specifically regarding **UTF-8 character encoding** and classpath management for external JARs.
* Generating boilerplate for the Swing-based rendering loop.
* *Verification:* Every AI-suggested snippet was manually refactored and verified to ensure it met the specific architectural constraints of this assignment.

---

## Setup & Execution

### Prerequisites

* **Java SDK 11 or higher** is required.
* **Dependencies:** The `gson-2.10.1.jar` must be present in the `/lib` folder.

### Option A: Automated Build (Windows)

1. The `build.bat` file in the root directory should be executed (double-click).
2. The script will clean previous builds, compile the source using UTF-8 encoding, and launch the game.

### Option B: Manual Compilation

If manual execution is preferred, the following commands should be used from the project root:

1. **Compile:**

```cmd
javac -encoding UTF-8 -cp ".;lib/*" -d out src\main\java\entities\*.java src\main\java\enums\*.java src\main\java\game\*.java src\main\java\util\*.java src\main\java\world\*.java src\main\java\main\*.java src\main\java\gui\*.java

```

2. **Launch:**

```cmd
java -cp "out;lib/*" main.Main

```

---
