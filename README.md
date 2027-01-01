# To-Do List Application

A command-line To-Do List application developed as a Software Design project.

## Technology Stack

- Java 21
- Apache Maven
- JUnit Jupiter 5.12.2
- PlantUML

## Features

- User registration, login, and logout.
- Create, view, and delete task lists.
- Add, view, edit, complete, and delete tasks.
- Set task priorities: Low, Medium, and High.
- Assign optional due dates.
- View overdue pending tasks.
- Enforce user ownership and data isolation.

## Architecture

The application follows a layered architecture.

### Presentation Layer

Located in com.todolist.ui. Handles CLI menus, input, and output.

### Application Layer

Located in com.todolist.service.

- AuthenticationService
- TaskListService
- TaskService

Services implement application use cases and coordinate domain operations.

### Repository Layer

Located in com.todolist.repository.

Interfaces: UserRepository, TaskListRepository, TaskRepository.

Implementations: InMemoryUserRepository, InMemoryTaskListRepository, InMemoryTaskRepository.

Empty search results are represented by Optional.empty() or empty collections.
Data-access failures are represented by RepositoryException.

### Domain Layer

Located in com.todolist.model.

Entities: User, TaskList, Task.

Value objects: UserId, Username, PasswordHash, ListId, ListName, TaskId, TaskTitle, DueDate.

Enums: Priority, TaskStatus.

## Dependency Injection

Services receive repository dependencies through constructors and depend on repository interfaces.

Main acts as the composition root. It creates the in-memory repositories, injects them into services, and initializes the CLI.

## Project Structure

```text
src/main/java/com/todolist/
|-- Main.java
|-- model/
|   |-- entity/
|   |-- enums/
|   |-- valueobject/
|-- repository/
|   |-- interfaces/
|   |-- inmemory/
|-- service/
|-- ui/

src/test/java/

docs/
|-- reports/
|-- diagrams/
|-- domain-model/
|-- domain-stories/

pom.xml
README.md
.gitignore
```

## Requirements

- JDK 21 or newer
- Apache Maven

## Build and Run

Run these commands from the project root in PowerShell.

Compile and test:

```powershell
mvn clean test
```

Package:

```powershell
mvn clean package
```

Run after compilation:

```powershell
java -cp target/classes com.todolist.Main
```

## Documentation

### Reports

- [Project Design Report](docs/reports/project-design-report.pdf)
- [Repository Refactoring and Behavior Preservation Report](docs/reports/repository-refactoring-and-behavior-preservation.pdf)

### UML Diagrams

Six UML diagrams are provided in editable PlantUML and rendered SVG formats.

See [UML Documentation](docs/diagrams/README.md).

### Domain Model

See [Domain Model Documentation](docs/domain-model/README.md).

### Domain Stories

The textual documentation describes twelve user stories and their alternative scenarios.
Nine SVG diagrams provide visual representations of the main interactions.

## SOLID Principles

- **Single Responsibility:** UI, services, repositories, and domain objects have separate responsibilities.
- **Open/Closed:** Services depend on repository abstractions.
- **Liskov Substitution:** In-memory repositories implement repository contracts.
- **Interface Segregation:** Persistence responsibilities are separated into three repository interfaces.
- **Dependency Inversion:** Services depend on interfaces through constructor injection.

## Persistence

The application currently uses in-memory repositories. Data is not persisted after the process terminates.

## License

Developed for academic purposes as a Software Design project.
