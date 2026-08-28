# MicLeh – Recursive Backtracking Visualization

A JavaFX application that visualizes the **Backtracking** algorithm for pathfinding on a 2D grid. The algorithm attempts to find a path from the top-left corner (0,0) to the bottom-right corner of the board, navigating around obstacles.

![Logo](../assets/logo.png)

## Features

- **Real-time Visualization**: Watch the algorithm explore paths, backtrack when it hits a dead end, and eventually find a solution.
- **Dynamic Board Generation**: Generate random boards with a configurable percentage of obstacles.
- **Interactive Controls**:
  - **Play**: Start the pathfinding simulation.
  - **Stop**: Halt the current simulation.
  - **New**: Generate a new board with random obstacles.
  - **Clear**: Reset the board to an empty state.
  - **Save/Load**: Persist board layouts to `.txt` files.
- **Configurable Settings**:
  - **Percent**: Adjust the density of obstacles when generating a new board.
  - **Speed**: Control the animation speed of the algorithm (1-100).
  - **Debug Mode**: Toggle console logging of the algorithm's decision flow.

## States and Colors

The grid cells represent different states:

- **Beige/Empty**: Free cell.
- **Black**: Blocked cell (obstacle).
- **Green**: Current path being explored (`POSSIBLE`).
- **Red**: Dead-end path that was discarded (`IMPOSSIBLE`).

## How it Works

The core logic is implemented in the `MainView.findWay` method. It uses a recursive approach:

1. Marks the current cell as `POSSIBLE`.
2. Checks if the target is reached.
3. If not, it tries moving in four directions (Right, Down, Left, Up) if the next step is `FREE`.
4. If a direction leads to the target, it returns `true`.
5. If all directions fail, it marks the current cell as `IMPOSSIBLE` and returns `false` (backtracking).

## Getting Started

### Prerequisites

- Java 21 or higher (Uses Virtual Threads for simulation execution).
- JavaFX library.

### Running the Application

To run the application, execute the `de.micleh.backtracking.BacktrackingStart` class.

## File Format

The application can save and load board states from text files. The format includes:

- Height
- Width
- A grid of integers representing the states (0: Free, 3: Blocked).

---

Created by MicLeh
