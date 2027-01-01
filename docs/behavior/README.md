# Behaviour before and after the refactoring

Command: `scripts/compare-behavior.sh` (baseline = tag `v0.1.0`, the initial implementation).
Each scenario in `tests/scenarios` is run against both versions with the same inputs and the same clock;
the transcripts of `v0.1.0` are kept in `tests/expected`.

```
Baseline: v0.1.0   Current: working tree
s01-register.out         SAME
s02-login.out            SAME
s03-logout.out           SAME
s04-create-list.out      SAME
s05-view-lists.out       SAME
s06-delete-list.out      SAME
s07-add-task.out         SAME
s08-view-tasks.out       SAME
s09-edit-task.out        SAME
s10-change-status.out    SAME
s11-delete-task.out      SAME
s12-overdue.out          SAME
s13-access-control.out   SAME
```

Result: all 13 transcripts are byte-for-byte identical, so the observable behaviour of every user story is preserved.
