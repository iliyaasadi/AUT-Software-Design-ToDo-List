# Layered architecture

```
cli (presentation)  ->  service (application)  ->  repository (interfaces)  <-  repository.inmemory
        \                     |                            |
         \------------------> domain (entities, value objects, rules) <---/
bootstrap: composition root, creates everything and injects dependencies through constructors
infrastructure: Pbkdf2PasswordHasher (implements service.PasswordHasher)
```

Rules that the code follows:
* `cli` never touches a repository; it only calls services and reads DTOs (`service.dto`).
* Services depend only on the repository **interfaces** and receive them in their constructors.
* Only `bootstrap.Main` knows the concrete classes (`InMemory*Repository`, `Pbkdf2PasswordHasher`).

## Responsibilities per user story

| Story | cli | service | repository |
|---|---|---|---|
| 1 Register | `RegisterCommand`: reads username and password, prints result | `AuthService.register`: trims/validates username, requires password, checks uniqueness, length >= 8, hashes | `UserRepository.existsByUsername`, `nextId`, `save` |
| 2 Login | `LoginCommand`: reads credentials, prints welcome or error | `AuthService.login`: finds user, verifies hash, opens `Session` | `UserRepository.findByUsername` |
| 3 Logout | `LogoutCommand`; `CommandLineApp` blocks USER commands for guests | `AuthService.logout` closes the session; every list/task service calls `requireUserId()` | (none) |
| 4 Create list | `CreateListCommand`: reads name, prints new id | `TodoListService.createList`: `ListName` rules, per-owner uniqueness | `TodoListRepository.existsByOwnerAndName`, `nextId`, `save` |
| 5 View lists | `ViewListsCommand`: table or "You have no lists." | `TodoListService.listSummaries`: remaining = not-done count | `TodoListRepository.findByOwner`, `TaskRepository.countByListAndStatus` |
| 6 Delete list | `DeleteListCommand`: reads id | `TodoListService.deleteList`: ownership, rejects non-empty list with reason | `TodoListRepository.findById`, `deleteById`, `TaskRepository.countByList` |
| 7 Add task | `AddTaskCommand`: reads list id, title, priority, deadline | `TaskService.addTask`: `TaskTitle`, `Priority`, `Deadline` rules, status UNDONE | `TodoListRepository.findById`, `TaskRepository.nextId`, `save` |
| 8 View tasks | `ViewTasksCommand`: table, "No deadline", empty message | `TaskService.tasksOfList`: ownership, maps to `TaskDetails` | `TaskRepository.findByList` |
| 9 Edit task | `EditTaskCommand`: shows current values, reads new ones | `TaskService.editTask`: only UNDONE, validates all values first, then `Task.edit` | `TaskRepository.findById`, `save` |
| 10 Change status | `ChangeStatusCommand`: reads done/undone | `TaskService.changeStatus`: `Task.changeStatus` rejects current status | `TaskRepository.findById`, `save` |
| 11 Delete task | `DeleteTaskCommand`: asks y/n confirmation, cancels otherwise | `TaskService.deleteTask`: ownership, any status | `TaskRepository.findById`, `deleteById` |
| 12 Overdue | `ViewOverdueCommand`: table with list name | `OverdueTaskService.overdueTasks`: `Task.isOverdue(today)`, sort by deadline then id | `TodoListRepository.findByOwner`, `TaskRepository.findByList` |
| Shared 4-12 | prints "Error: Item not found." | `OwnershipGuard` turns missing or foreign ids into `NotFoundException` | `findById` returns `Optional.empty()` for missing ids |

## SOLID
* **S**: one service per area (`AuthService`, `TodoListService`, `TaskService`, `OverdueTaskService`); one command class per menu entry; validation lives in value objects; hashing in `Pbkdf2PasswordHasher`; ownership checks in `OwnershipGuard`.
* **O**: new menu features are new `Command` classes registered in `bootstrap`; `CommandLineApp` does not change. A new storage is a new repository implementation.
* **L**: every `InMemory*Repository` honours the documented interface contract, so any implementation with the same contract can replace it (the unit tests replace one with a failing implementation).
* **I**: small interfaces: three repository interfaces, `PasswordHasher`, and `CurrentUserProvider` (read-only) which list/task services use instead of the full `Session`.
* **D**: services depend on abstractions (`*Repository`, `PasswordHasher`, `CurrentUserProvider`, `java.time.Clock`) injected through constructors.

## Repository contracts
Documented in the Javadoc of `UserRepository`, `TodoListRepository` and `TaskRepository`:
* searches return `Optional.empty()` or an empty `List` when nothing matches; this is **not** an error;
* `DataAccessException` is thrown only when the storage itself cannot be used, and nothing is changed;
* `TaskRepository` returns copies, so a change is stored only through `save`.
