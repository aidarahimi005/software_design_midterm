# Domain Model — To-Do List Application

## 1. Entities

### 1.1 User

Represents a registered user.

**Attributes**

| Attribute | Type | Description |
|---|---|---|
| userId | UserId | Unique identifier |
| username | Username | Unique username |
| passwordHash | PasswordHash | Hashed password |
| taskLists | List\<TaskList> | Lists owned by this user |

**Operations**

```java
UserId getUserId();
Username getUsername();
List<TaskList> getTaskLists();
```

**Responsibilities**
- Owns zero or more task lists.
- Has a unique username across the system.
- Stores only the hashed password.

### 1.2 TaskList

Represents a task list belonging to one user.

**Attributes**

| Attribute | Type | Description |
|---|---|---|
| listId | ListId | Unique identifier |
| name | ListName | List name |
| tasks | List\<Task> | Tasks belonging to this list |

**Operations**

```java
void addTask(Task task);
boolean removeTask(TaskId taskId);
boolean isEmpty();
int countPendingTasks();
```

**Responsibilities**
- Contains zero or more tasks.
- Allows adding and removing tasks.
- Calculates the number of pending tasks.
- Can only be deleted when it contains no tasks.

### 1.3 Task

Represents an individual task.

**Attributes**

| Attribute | Type | Description |
|---|---|---|
| taskId | TaskId | Unique identifier |
| title | TaskTitle | Task title |
| priority | Priority | Task priority |
| dueDate | Optional\<DueDate> | Optional deadline |
| status | TaskStatus | Current status |

**Operations**

```java
void update(TaskTitle title, Priority priority,
            Optional<DueDate> dueDate);

void changeStatus(TaskStatus newStatus);
boolean isPending();
boolean isOverdue(LocalDate today);
```

**Responsibilities**
- Can change its status.
- Can be edited only while pending.
- Can be deleted regardless of its status.
- Can determine whether it is overdue.

## 2. Value Objects

Value objects represent values with validation rules and do not have independent identities.

| Value Object | Attributes / Constraints |
|---|---|
| UserId | Unique user identifier |
| ListId | Unique list identifier |
| TaskId | Unique task identifier |
| Username | Non-empty, trimmed username |
| PasswordHash | Stores the hashed password |
| ListName | Trimmed string, 1–40 characters |
| TaskTitle | Trimmed string, 1–80 characters |
| DueDate | Valid Gregorian calendar date |

**Additional constraint:** A due date assigned during task creation or editing must not be earlier than the current date.

## 3. Enumerations

### 3.1 Priority

```java
LOW
MEDIUM
HIGH
```

### 3.2 TaskStatus

```java
PENDING
COMPLETED
```

## 4. Relationships and Multiplicities

| Relationship | Multiplicity | Description |
|---|---|---|
| User — TaskList | User 1 : TaskList 0..* | Each user can own multiple lists; each list belongs to exactly one user. |
| TaskList — Task | TaskList 1 : Task 0..* | Each list can contain multiple tasks; each task belongs to exactly one list. |

### Relationship Constraints

- Every TaskList has exactly one owner.
- Every Task belongs to exactly one TaskList.
- A TaskList and its Tasks have a composition relationship.
- A TaskList cannot be deleted while it contains any Tasks, including completed tasks.
- Username must be unique across all users.
- List name must be unique within the same user's lists.

## 5. Domain Invariants

1. Usernames are unique across the system.
2. Passwords are stored as hashes, never as plain text.
3. List names contain 1–40 characters after trimming.
4. Task titles contain 1–80 characters after trimming.
5. Every new Task has PENDING status.
6. A due date, when provided, must be a valid date not earlier than today.
7. Only pending tasks can be edited.
8. Tasks can be deleted regardless of their status.
9. A list can only be deleted when it is empty.
10. Changing a task to its current status is rejected.
11. A task is overdue only when it is pending and its due date is earlier than today.
