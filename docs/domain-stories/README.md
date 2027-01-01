# To-Do List Application — Domain Stories

## Notation

- **Actor:** A person interacting with the system.
- **Work Object:** An object created, read, or modified during an interaction.
- **Numbered Interaction:** An action performed by an actor or the system.
- **Alternative Scenario:** A path followed when a business rule is violated or an optional condition occurs.

---

# DS1 — Register

## Goal
A guest creates an account to use the To-Do List application.

## Main Scenario

1. Guest opens the registration form.
2. Guest enters a username and password.
3. Guest submits the registration data.
4. System checks that both fields are provided.
5. System trims leading and trailing whitespace from the username.
6. System checks whether the normalized username is unique.
7. System validates the password length.
8. System hashes the password.
9. System creates and stores a new user account.
10. System confirms successful registration.

## Alternative Scenarios

- **A1 — Missing information:** If username or password is missing, registration is rejected.
- **A2 — Duplicate username:** If the normalized username already exists, registration is rejected.
- **A3 — Invalid password:** If the password contains fewer than 8 characters, registration is rejected.

No account is created in any rejected case.

---

# DS2 — Login

## Goal
A registered user accesses their account.

## Main Scenario

1. Guest opens the login form.
2. Guest enters username and password.
3. Guest submits the credentials.
4. System searches for the account using the username.
5. System verifies the password against the stored password hash.
6. System creates an authenticated session.
7. System displays the user's main menu.

## Alternative Scenarios

- **A1 — Unknown username:** System displays an appropriate authentication error.
- **A2 — Incorrect password:** System displays an appropriate authentication error.
- **A3 — Authentication failure:** Guest remains unauthenticated and cannot access protected operations.

---

# DS3 — Logout

## Goal
An authenticated user terminates their session.

## Main Scenario

1. Authenticated user selects Logout.
2. System terminates the current session.
3. System changes the current application state to Guest.
4. System displays the guest menu.

## Alternative Scenarios

- **A1 — Unauthenticated request:** Logout is unavailable to a guest.
- After logout, all operations from US4 to US12 require authentication again.

---

# DS4 — Create List

## Goal
An authenticated user creates a task list.

## Main Scenario

1. User selects Create List.
2. System requests a list name.
3. User enters the list name.
4. System trims leading and trailing whitespace.
5. System validates that the name contains 1–40 characters.
6. System checks whether the user already has a list with the same normalized name.
7. System creates a new list with a unique ID.
8. System associates the list with the current user.
9. System confirms successful creation.

## Alternative Scenarios

- **A1 — Guest access:** System rejects the operation.
- **A2 — Empty name:** System rejects the name.
- **A3 — Name too long:** System rejects names longer than 40 characters.
- **A4 — Duplicate name:** System rejects a name already used by the same user.

Rejected operations do not modify existing data.

---

# DS5 — View Lists

## Goal
An authenticated user views their own task lists.

## Main Scenario

1. User selects View Lists.
2. System retrieves the lists belonging to the current user.
3. System calculates the number of pending tasks in each list.
4. System displays each list's ID, name, and pending task count.

## Alternative Scenarios

- **A1 — Guest access:** System rejects the operation.
- **A2 — No lists:** System displays an appropriate message indicating that no lists exist.
- **A3 — Empty list:** System displays the list with a pending task count of zero.

---

# DS6 — Delete List

## Goal
An authenticated user deletes an empty task list.

## Main Scenario

1. User selects Delete List.
2. System requests the list ID.
3. User provides the list ID.
4. System searches for the list.
5. System verifies that the list belongs to the current user.
6. System checks whether the list contains any tasks.
7. System deletes the list.
8. System confirms successful deletion.

## Alternative Scenarios

- **A1 — Guest access:** System rejects the operation.
- **A2 — List not found:** System displays "Not found".
- **A3 — List belongs to another user:** System displays "Not found".
- **A4 — List contains tasks:** System rejects deletion and explains that the list must be completely empty.

Even one completed task prevents list deletion. Rejected operations leave the data unchanged.

---

# DS7 — Add Task

## Goal
An authenticated user adds a task to one of their lists.

## Main Scenario

1. User selects Add Task.
2. System displays the user's task lists.
3. User selects a list by its ID.
4. System verifies that the list exists and belongs to the current user.
5. System requests the task title, priority, and optional due date.
6. User enters the task information.
7. System trims leading and trailing whitespace from the title.
8. System validates the title length.
9. System validates the priority.
10. System validates the optional due date.
11. System assigns a unique task ID.
12. System creates the task with Pending status.
13. System adds the task to the selected list.
14. System confirms successful creation.

## Alternative Scenarios

- **A1 — Guest access:** System rejects the operation.
- **A2 — List not found:** System displays "Not found".
- **A3 — List belongs to another user:** System displays "Not found".
- **A4 — Invalid title:** Title must contain 1–80 characters after trimming.
- **A5 — Invalid priority:** Priority must be Low, Medium, or High.
- **A6 — Invalid due date:** If provided, the date must be a valid Gregorian date and cannot be earlier than today.

Duplicate task titles are allowed. A rejected operation does not create a task.

---

# DS8 — View List Tasks

## Goal
An authenticated user views the tasks in one of their lists.

## Main Scenario

1. User selects View Tasks.
2. System displays the user's lists.
3. User selects a list by its ID.
4. System searches for the list.
5. System verifies that the list belongs to the current user.
6. System retrieves the tasks in the selected list.
7. System displays each task's ID, title, priority, due date, and status.

## Alternative Scenarios

- **A1 — Guest access:** System rejects the operation.
- **A2 — List not found:** System displays "Not found".
- **A3 — List belongs to another user:** System displays "Not found".
- **A4 — Empty list:** System displays an appropriate message.
- **A5 — Missing due date:** System displays "No due date".

---

# DS9 — Edit Task

## Goal
An authenticated user edits a pending task in one of their lists.

## Main Scenario

1. User selects Edit Task.
2. System requests the task ID.
3. User provides the task ID.
4. System searches for the task.
5. System verifies that the task belongs to the current user.
6. System checks that the task is Pending.
7. System displays the current task information.
8. System requests the new title, priority, and optional due date.
9. User provides the new values.
10. System validates all new values.
11. System updates the task only if all values are valid.
12. System confirms successful modification.

## Alternative Scenarios

- **A1 — Guest access:** System rejects the operation.
- **A2 — Task not found:** System displays "Not found".
- **A3 — Task belongs to another user:** System displays "Not found".
- **A4 — Completed task:** System rejects editing because only pending tasks can be edited.
- **A5 — Invalid new value:** System rejects the entire update.

The user can remove an existing due date. If any new value is invalid, none of the task's existing values are changed.

---

# DS10 — Change Task Status

## Goal
An authenticated user changes a task's status.

## Main Scenario

1. User selects Change Task Status.
2. System requests the task ID.
3. User provides the task ID.
4. System searches for the task.
5. System verifies that the task belongs to the current user.
6. System displays the current status.
7. System requests the new status.
8. User selects Pending or Completed.
9. System checks whether the requested status differs from the current status.
10. System updates the task status.
11. System confirms successful modification.

## Alternative Scenarios

- **A1 — Guest access:** System rejects the operation.
- **A2 — Task not found:** System displays "Not found".
- **A3 — Task belongs to another user:** System displays "Not found".
- **A4 — Same status:** System rejects the request and explains that the task already has that status.

After a successful status change, the pending task count displayed in View Lists must reflect the new status.

---

# DS11 — Delete Task

## Goal
An authenticated user deletes a task from one of their lists.

## Main Scenario

1. User selects Delete Task.
2. System requests the task ID.
3. User provides the task ID.
4. System searches for the task.
5. System verifies that the task belongs to the current user.
6. System asks the user to confirm deletion.
7. User confirms the deletion.
8. System deletes the task.
9. System confirms successful deletion.

## Alternative Scenarios

- **A1 — Guest access:** System rejects the operation.
- **A2 — Task not found:** System displays "Not found".
- **A3 — Task belongs to another user:** System displays "Not found".
- **A4 — Deletion cancelled:** System keeps the task unchanged.

Both Pending and Completed tasks can be deleted.

---

# DS12 — View Overdue Tasks

## Goal
An authenticated user views all their overdue pending tasks.

## Main Scenario

1. User selects View Overdue Tasks.
2. System retrieves the lists belonging to the current user.
3. System retrieves the tasks in those lists.
4. System filters tasks whose status is Pending and whose due date is earlier than today.
5. System sorts the resulting tasks by due date in ascending order.
6. System sorts tasks with equal due dates by task ID in ascending order.
7. System displays each overdue task along with its list name.

## Alternative Scenarios

- **A1 — Guest access:** System rejects the operation.
- **A2 — No overdue tasks:** System displays an appropriate message.
- **A3 — No due date:** Tasks without due dates are excluded.
- **A4 — Completed task:** Completed tasks are excluded.
- **A5 — Due date is today:** Tasks due today are not considered overdue.

---

# Cross-Cutting Business Rules

These rules apply to all relevant user stories:

1. Only authenticated users can perform operations US4–US12.
2. Every user can access only their own lists and tasks.
3. If a requested list or task does not exist or belongs to another user, the system displays "Not found".
4. Rejected operations must not modify application data.
5. Every list has exactly one owner.
6. Every task belongs to exactly one list.
7. Task IDs are unique.
8. List IDs are unique.
9. User IDs are unique.
10. Passwords are stored as hashes, never as plaintext.
