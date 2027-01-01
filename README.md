# To Do List CLI

Individual practical midterm of the **Software Design Principles** course,
Faculty of Mathematics and Computer Science, Amirkabir University of Technology.

* Student: Iliya Asadi (40213405)
* Language: Java 17+, command line interface, in-memory storage (no external libraries)
* Report (Persian): [`docs/report/report.pdf`](docs/report/report.pdf)

## Features (user stories)
| # | Story | # | Story |
|---|---|---|---|
| 1 | Register (unique trimmed username, password >= 8 chars, stored hashed) | 7 | Add task (title 1..80, priority low/medium/high, optional deadline >= today) |
| 2 | Login | 8 | View tasks of a list |
| 3 | Logout | 9 | Edit task (only not-done tasks, all or nothing, deadline can be removed) |
| 4 | Create list (name 1..40, unique per user) | 10 | Change task status (current status is rejected) |
| 5 | View lists with remaining (not-done) count | 11 | Delete task (with confirmation) |
| 6 | Delete list (only empty lists) | 12 | Overdue tasks of all lists (oldest deadline first, then id) |

Every user sees only their own lists and tasks; a missing or foreign id prints `Item not found.`,
and a rejected operation never changes data.

## Requirements
* JDK 17 or newer (`java -version`)
* Bash (macOS / Linux terminal, or Git Bash on Windows)

## Build and run
```bash
./build.sh          # compiles into out/classes
./run.sh            # starts the menu
./run.sh -Dtodo.today=2027-01-15   # optional: pretend that today is another day
```
Without the scripts:
```bash
javac -encoding UTF-8 -d out/classes $(find src/main/java -name '*.java')
java -cp out/classes ir.aut.todo.bootstrap.Main
```
The menu numbers match the story numbers (1 = register, ..., 12 = overdue tasks, 0 = exit).
Dates use the `yyyy-MM-dd` format.

## Tests
```bash
./test.sh
```
* unit tests: `src/test/java/ir/aut/todo/unit/UnitTests.java` (no test library needed)
* behaviour comparison: `scripts/compare-behavior.sh` runs the 13 scripted sessions in `tests/scenarios`
  against the initial version (last commit of stage 2) and the current code and diffs the transcripts
  (results in [`docs/behavior`](docs/behavior/README.md)).

## Project structure
```
.
├── build.sh, run.sh, test.sh        build / run / test scripts
├── scripts/
│   ├── compare-behavior.sh          before/after behaviour comparison
│   └── publish-to-github.sh         creates the GitHub repo, branches and pull requests
├── src/main/java/ir/aut/todo/
│   ├── bootstrap/                   Main: composition root (wires all layers)
│   ├── cli/                         presentation layer: menu loop, ConsoleIO, Command
│   │   └── command/                 one class per menu entry (stories 1-12)
│   ├── service/                     application layer: Auth, TodoList, Task, OverdueTask services
│   │   └── dto/                     data passed to and from the CLI
│   ├── repository/                  repository interfaces with documented contracts
│   │   └── inmemory/                in-memory implementations
│   ├── domain/
│   │   ├── model/                   entities and value objects
│   │   └── exception/               domain rule violations
│   └── infrastructure/              PBKDF2 password hasher
├── src/test/java/ir/aut/todo/
│   ├── scenario/ScenarioRunner.java scripted CLI sessions
│   └── unit/UnitTests.java
├── tests/scenarios, tests/expected  scenario inputs and baseline transcripts (initial version)
└── docs/
    ├── domain/                      domain stories and domain model (PlantUML)
    ├── architecture/                layers, responsibilities per story, SOLID
    ├── behavior/                    behaviour comparison result
    ├── uml/                         class, object, activity, component, deployment, sequence
    └── report/                      report.pdf (and its HTML source)
```

## Architecture
`cli -> service -> repository interfaces <- repository.inmemory`, all using `domain`.
The CLI reaches data only through services; services get repository interfaces through their
constructors; only `bootstrap.Main` knows concrete classes. Details:
[`docs/architecture`](docs/architecture/README.md).

## Git workflow
`main` <- `develop` <- one branch per stage, each merged into `develop` with a pull request:

| Stage | Branch |
|---|---|
| 1 Domain design | `feature/domain-design` |
| 2 Initial implementation | `feature/initial-implementation` |
| 3 Layered + SOLID refactoring | `feature/refactor-architecture` |
| 4 UML diagrams | `feature/uml-diagrams` |
| 6 Delivery (README, report) | `feature/delivery` |

Commit messages: `<type>: <short summary>` with type in
`init | feat | fix | style | refactor | docs | test | chore`, English imperative, summary <= 72 characters.
