# Campus Help Desk Queue Manager

A Java console application for registering, queuing, serving, and completing university ICT help desk tickets.

## Problem statement

Students need a clear and fair way to request help with technical or academic problems. A manual queue can lose track of who is waiting, who is being helped, and which requests have been completed. This program keeps those tickets in a first-in, first-out queue and assigns each one a unique ticket number.

## Project objectives

- Register technical support and academic assistance requests.
- Serve students in the order their tickets were registered.
- Track each ticket through waiting, in-progress, and completed states.
- Find tickets and report accurate queue statistics.
- Demonstrate the core object-oriented programming concepts required for CSC2105.

## Scope and assumptions

- This is a single-user, in-memory console application. Ticket data is lost when the program exits.
- Only one ticket can be active at a time; it must be completed before another can be served.
- Ticket numbers are generated sequentially for each run, beginning with `HD-0001`.
- Each ticket has a non-empty student name and problem description.
- A ticket's student name, description, number, and type do not change after registration.

## Requirements

### Functional

The program registers both ticket types, generates ticket numbers, displays the waiting queue, serves and completes tickets, shows the active and completed tickets, searches by number, displays counts, and exits from a numbered menu.

### Non-functional

The application is dependency-free, uses a simple console interface, validates user input, protects its internal collections, and reports invalid operations without crashing.

## Technologies

- Java 17 or later (developed and verified with Java 21)
- `Queue<Ticket>` with `ArrayDeque`
- `List<Ticket>` with `ArrayList`
- `Scanner` for console input
- No external libraries or build tools

## Classes

| Class | Responsibility |
|---|---|
| `Ticket` | Abstract parent holding common, validated ticket data and guarded lifecycle transitions. |
| `TechnicalTicket` | Technical-support ticket; provides its own service description. |
| `AcademicTicket` | Academic-assistance ticket; provides its own service description. |
| `TicketStatus` | Enum containing `WAITING`, `IN_PROGRESS`, and `COMPLETED`. |
| `HelpDeskQueue` | Generates ticket numbers and manages registration, waiting order, the active ticket, search, completion, and counts. |
| `Main` | Displays the menu, reads input, calls queue operations, and reports outcomes. |
| `HelpDeskQueueTest` | Runs dependency-free checks for the required queue, validation, lifecycle, search, count, and polymorphism behaviours. |

## OOP principles

- **Encapsulation:** Ticket data and queue collections are private. Ticket identity and descriptions are immutable, while status changes only through guarded lifecycle methods. Queue collection accessors return immutable snapshots.
- **Abstraction:** `Ticket` defines common ticket data and the service-description contract without specifying a concrete service.
- **Inheritance:** `TechnicalTicket` and `AcademicTicket` reuse the common implementation in `Ticket`.
- **Runtime polymorphism:** The queue stores tickets as `Ticket`; `toString()` calls the overridden service-description method on the actual subclass.
- **Aggregation:** One `HelpDeskQueue` manages zero or more `Ticket` objects. The ticket types exist as objects managed by the queue.
- **Inheritance risk:** Subclasses can become tightly coupled to a base class or override methods in ways that break shared assumptions. Here, common fields and lifecycle rules are private/final or final methods, and subclasses only provide the service description.

## UML class diagram

```mermaid
classDiagram
    class Ticket {
        <<abstract>>
        -String ticketNumber
        -String studentName
        -String description
        -TicketStatus status
        +getTicketNumber() String
        +getStudentName() String
        +getDescription() String
        +getStatus() TicketStatus
        +getServiceDescription()* String
        ~start() void
        ~complete() void
        +toString() String
    }
    class TechnicalTicket {
        +getServiceDescription() String
    }
    class AcademicTicket {
        +getServiceDescription() String
    }
    class TicketStatus {
        <<enumeration>>
        WAITING
        IN_PROGRESS
        COMPLETED
    }
    class HelpDeskQueue {
        -Queue~Ticket~ waitingTickets
        -List~Ticket~ registeredTickets
        -List~Ticket~ completedTickets
        -Ticket activeTicket
        -int nextTicketNumber
        +registerTechnicalTicket(name, description) TechnicalTicket
        +registerAcademicTicket(name, description) AcademicTicket
        +serveNextTicket() Ticket
        +completeActiveTicket() Ticket
        +findTicket(number) Ticket
        +getWaitingTickets() List~Ticket~
        +getCompletedTickets() List~Ticket~
        +getActiveTicket() Ticket
        +getRegisteredCount() int
        +getWaitingCount() int
        +getActiveCount() int
        +getCompletedCount() int
    }
    class Main
    class HelpDeskQueueTest

    Ticket <|-- TechnicalTicket
    Ticket <|-- AcademicTicket
    Ticket --> TicketStatus : has status
    HelpDeskQueue "1" o-- "0..*" Ticket : manages
    Main ..> HelpDeskQueue : uses
    HelpDeskQueueTest ..> HelpDeskQueue : tests
```

`Ticket <|-- TechnicalTicket` and `Ticket <|-- AcademicTicket` show inheritance. The open diamond in `HelpDeskQueue "1" o-- "0..*" Ticket` shows aggregation: one queue manages zero or more tickets. A ticket has exactly one status value.

## Compile and run

From the project directory:

```text
javac -d out *.java
java -cp out Main
```

Choose menu option `10` to exit. If the compiler or runtime does not support Java 17, use a Java 17-or-later JDK.

## Run tests

Compile the sources as above, then run:

```text
java -cp out HelpDeskQueueTest
```

The test runner reports each check as `PASS` or `FAIL` and exits with a non-zero status if a check fails. The project was verified with **15 passing tests and 0 failures**.

## Sample program interaction

```text
========================================
CAMPUS HELP DESK QUEUE MANAGER
========================================
1. Register technical support ticket
2. Register academic assistance ticket
...
10. Exit
Enter your choice: 1
Student name: Amina
Describe the technical problem: Wi-Fi is unavailable
Ticket registered: HD-0001 | Technical support | Student: Amina | Issue: Wi-Fi is unavailable | Status: WAITING
```

## Limitations and future improvements

- Tickets are not saved after exit; file-based persistence could be added later.
- Ticket numbers restart on each run.
- The application has no staff accounts or record of which staff member handled a ticket.
- A future version could add date/time information, more ticket categories, or a database if the project scope permits.
