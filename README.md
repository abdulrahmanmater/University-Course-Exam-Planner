# University Course & Exam Planner

A desktop application for exploring university courses, prerequisite relationships, study information, exam scheduling, campus routes, and algorithm and data-structure performance.

Developed for ELE331 – Algorithms and Data Structures (Team Project 2) using Java 17, JavaFX 17, and Maven.

## Overview

The project combines custom implementations of fundamental data structures and algorithms with a JavaFX application that demonstrates their use in university-planning scenarios.

The application loads its initial dataset from JSON files in the data/ directory. It provides dedicated screens for course browsing, prerequisite analysis, study planning, exam information, exam scheduling, campus navigation, and performance benchmarking.

## Features

### Dashboard

- Displays a summary of the loaded university dataset.
- Provides navigation to the application's main sections.
- Displays course, exam, student and enrollment counts, prerequisite-coverage and exam-duration summaries, and previews of courses and exams.

### Courses

- Browse the available course catalogue and inspect course information.
- Select a student profile to evaluate course availability against completed courses.
- Separate courses into available and unavailable groups based on prerequisite requirements.
- View the prerequisites required by each course.
- Identify missing prerequisites for unavailable courses.
- Add and remove temporary course selections for the selected student.
- Show available, unavailable and selected course counts for the selected student.

> Course selections are maintained in memory during the current application session. They are not saved back to the JSON dataset.

### Prerequisite Analyzer

- Review the direct prerequisites of a selected course in the graph and their count in the summary panels.
- Identify indirect prerequisites through prerequisite relationships.
- Identify courses that depend on the selected course.
- Visualize the complete course dependency graph.
- Detect cycles in the prerequisite graph.
- Generate a valid topological study order when the graph is acyclic.

The prerequisite graph draws the complete course dependency graph and highlights the selected course, its direct and indirect prerequisites, and its dependents. Click any node to analyze that course, and use the zoom and pan controls to explore the graph.

### Study Planner

- Select a student profile to review their academic context.
- Display completed-course information.
- Review recorded student enrollments.
- Browse course prerequisite and availability context.
- Review exam information associated with courses.
- Generate a study order from the prerequisite graph, alongside each course's availability and missing prerequisites for the selected student.

### Exams

- Browse the available exam records.
- Inspect exam details and associated courses.
- Review exam duration information.
- Identify relevant exam information for course preparation.
- Summarize the catalogue with total exams, courses with exams, and combined exam duration.

### Exam Scheduling

- Assign an exam to an available exam slot and room.
- View scheduled exam assignments in a dedicated table.
- Prevent assigning the same exam more than once.
- Detect room scheduling conflicts.
- Detect student exam conflicts.
- Display the reason when an assignment is rejected.
- Reject an exam whose duration is longer than the selected slot.
- Check the selected exam, slot and room for conflicts before the assignment is submitted.
- Display scheduled exams ordered by slot start time.

Exam scheduling assignments are maintained by the scheduling service during the application session; they do not modify the original JSON dataset.

### Campus Navigation

- Represent campus buildings and roads as a weighted, undirected graph.
- Explore routes between selected buildings.
- Visualize the campus road network.
- Compare different graph algorithms through a dedicated algorithm selector.
- Show the total distance, the number of road segments, and the ordered list of buildings for the computed route.
- List buildings grouped by connected component, and the selected MST roads with their total weight.

Supported algorithms:

- Dijkstra's Algorithm: Finds a route with the minimum total distance.
- Breadth-First Search (BFS): Finds a route with the fewest road segments.
- Depth-First Search (DFS): Explores a route using depth-first traversal.
- Connected Components: Identifies separate connected groups of buildings.
- Kruskal's Algorithm: Calculates a minimum spanning tree for the campus road network.

### Performance Analysis

The application provides runtime benchmarks for sorting algorithms and data structures.

Sorting Algorithms

- Insertion Sort
- Merge Sort
- Heap Sort

The sorting benchmark measures execution time using input sizes of 1,000, 2,000, 4,000, and 8,000 elements. It displays measured execution times and doubling ratios.

Data Structures

- Binary Search Tree (BST)
- Left-Leaning Red-Black Tree (LLRB)
- Hash Table

The data-structure benchmark compares insertion and search execution times using selectable input sizes of 250, 500, or 1,000 elements.

Benchmark results are runtime measurements from the current execution environment. They are useful for practical comparison, but are not a substitute for formal complexity analysis or statistically controlled benchmarking.

## Data Structures

The project includes 12 primary data structures, implemented in the structures package, plus the Bag collection used by graph adjacency lists.

| Data Structure | Main Use |
|---|---|
| Dynamic Array | Resizable indexed storage |
| Stack | Last-in, first-out operations |
| Queue | First-in, first-out operations |
| Hash Table | Key-value lookup |
| Binary Search Tree (BST) | Ordered key-value storage |
| Left-Leaning Red-Black Tree (LLRB) | Balanced ordered key-value storage |
| Min Heap | Priority-based minimum retrieval |
| Index Min Priority Queue | Indexed priority queue |
| Union-Find | Disjoint-set connectivity operations |
| Directed Weighted Graph | Course-dependency relationships |
| Undirected Weighted Graph | Campus road network |
| Edge | Weighted graph edge representation |

Additional helper: Bag, a linked collection used for graph adjacency-list storage.

## Algorithms

| Category | Implementations |
|---|---|
| Sorting | Insertion Sort, Merge Sort, Heap Sort |
| Graph Traversal | BFS, DFS, Directed DFS |
| Graph Analysis | Connected Components, Cycle Detection, Topological Sort |
| Shortest Path | Dijkstra's Algorithm |
| Minimum Spanning Tree | Kruskal's Algorithm |
| Benchmark Support | Doubling Ratio calculation and Sorting Benchmark driver |

The MST interface defines common result operations for the MST implementation.

For implementation-specific time and space complexity, see [docs/complexity-tables.md](docs/complexity-tables.md).

## Project Architecture

| Package | Responsibility |
|---|---|
| app | JavaFX application startup and screen navigation |
| ui | JavaFX screens and user interaction |
| services | Application operations and domain logic coordination |
| algorithms | Sorting, graph, and performance-related algorithms |
| structures | Custom data structure implementations |
| model | Domain objects such as Course, Student, Exam, Building, and Road |
| data | JSON loading and dataset validation |
| utils | Shared date/time and application utilities |

The application starts through Main, which launches PlannerApplication. At startup, the application loads the JSON datasets through DataLoader, builds the main JavaFX shell, and uses ScreenRouter to navigate between screens.

Services coordinate application operations and use custom data structures and algorithms where appropriate. Some UI screens also access loaded model data directly, so the project is package-organized rather than a strictly enforced one-way layered architecture.

## Technology Stack

- Language: Java 17
- UI: JavaFX 17.0.10
- Build Tool: Apache Maven
- JSON: org.json (20240303)

## Dataset

The application loads eight JSON files from the data/ directory.

| File | Records |
|---|---:|
| buildings.json | 16 |
| courses.json | 45 |
| students.json | 48 |
| enrollments.json | 146 |
| exams.json | 31 |
| exam_slots.json | 20 |
| rooms.json | 20 |
| roads.json | 30 |
| Total | 356 |

The dataset is loaded at application startup. Keep the data/ directory in the project root when running the application.

## Getting Started

### Prerequisites

- JDK 17
- Apache Maven
- A desktop environment capable of running JavaFX

### Clone the Repository

```bash
git clone https://github.com/abdulrahmanmater/University-Course-Exam-Planner.git
cd University-Course-Exam-Planner
```

### Build

```bash
mvn clean compile
```

### Run

```bash
mvn javafx:run
```

The JavaFX Maven plugin launches:

```text
eg.edu.benha.ele331.app.Main
```

Run Maven commands from the repository root so the application can resolve the data/ directory.

## Project Structure

```text
University-Course-Exam-Planner/
├── data/
│   ├── buildings.json
│   ├── courses.json
│   ├── enrollments.json
│   ├── exam_slots.json
│   ├── exams.json
│   ├── roads.json
│   ├── rooms.json
│   └── students.json
├── docs/
│   ├── Proposal.pdf
│   ├── complexity-tables.md
│   ├── doubling-ratio.md
│   └── slides/
├── src/
│   └── main/
│       ├── java/eg/edu/benha/ele331/
│       │   ├── algorithms/
│       │   ├── app/
│       │   ├── data/
│       │   ├── model/
│       │   ├── services/
│       │   ├── structures/
│       │   ├── ui/
│       │   └── utils/
│       └── resources/eg/edu/benha/ele331/app/
│           └── app.css
├── pom.xml
└── README.md
```

## Documentation

- [Project Proposal](docs/Proposal.pdf)
- [Data Structures and Algorithms Complexity Tables](docs/complexity-tables.md)
- [Sorting Doubling-Ratio Results](docs/doubling-ratio.md)
- [Team Presentation](docs/slides/University-Course-Exam-Planner-Team3-b76cbd49.pptx)

## Team

| Member | Name | Main Responsibility |
|---|---|---|
| Member 1 | Mohamed Sayed Mostafa Abdel Hafiz | Exams & Performance |
| Member 2 | Sayed Ayman Sayed Ghazal | Courses & Prerequisites |
| Member 3 | Abdelrahman Hassan Hussein Matar | Campus Navigation & Application Shell |

### Primary Data Structure Ownership

| Member | Assigned Structures |
|---|---|
| Member 1 | DynamicArray, Stack, HashTable, BST |
| Member 2 | Queue, MinHeap, DirectedWeightedGraph, Edge |
| Member 3 | UndirectedWeightedGraph, UnionFind, IndexMinPQ, LLRB |

The Bag helper supports graph adjacency-list storage.
