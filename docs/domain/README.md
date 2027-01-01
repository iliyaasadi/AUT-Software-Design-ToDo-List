# Domain design

## Domain stories
Sources are in `stories/*.puml` (PlantUML); rendered images are next to them.
Each story uses three actors (`Guest`, `User`, `To Do App`), work objects (yellow boxes) and numbered activities.
Happy paths and alternative paths are drawn in separate files (`*-alt.puml`).

| Story | Happy path | Alternative paths |
|---|---|---|
| 1 Register | DS01-register | DS01-register-alt |
| 2 Login | DS02-login | DS02-login-alt |
| 3 Logout | DS03-logout | (none) |
| 4 Create list | DS04-create-list | DS04-create-list-alt |
| 5 View lists | DS05-view-lists | DS05-view-lists-alt |
| 6 Delete list | DS06-delete-list | DS06-delete-list-alt |
| 7 Add task | DS07-add-task | DS07-add-task-alt |
| 8 View tasks | DS08-view-tasks | DS08-view-tasks-alt |
| 9 Edit task | DS09-edit-task | DS09-edit-task-alt |
| 10 Change status | DS10-change-status | DS10-change-status-alt |
| 11 Delete task | DS11-delete-task | DS11-delete-task-alt |
| 12 Overdue tasks | DS12-overdue | DS12-overdue-alt |
| Shared constraint (4-12) | | DS00-shared-not-found |

## Domain model
`domain-model.puml`: entities (`User`, `TodoList`, `Task`), value objects
(`UserId`, `ListId`, `TaskId`, `Username`, `PasswordHash`, `ListName`, `TaskTitle`,
`Deadline`, `Priority`, `TaskStatus`), relations with multiplicities, fields and method signatures.
