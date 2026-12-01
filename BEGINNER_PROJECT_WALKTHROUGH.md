# Beginner Walkthrough: Campus Help Desk Queue Manager

This guide explains the project from the beginning, assuming you have not studied Java before. It follows the code in this folder and explains what each class and method does, how a ticket moves through the system, what the OOP terms mean in this example, and how to demonstrate the program.

## 1. The project in one minute

The program is a small, in-memory help desk. A student describes a problem, and the system creates a ticket such as `HD-0001`. The ticket waits in order until a staff member serves it. After the work is finished, the staff member completes it.

There are two kinds of ticket:

- `TechnicalTicket`, for technical support.
- `AcademicTicket`, for academic assistance.

Both kinds share the same basic information and lifecycle, so both inherit from the abstract class `Ticket`. The `HelpDeskQueue` stores and manages them. `Main` presents the numbered menu. `HelpDeskQueueTest` checks the important behaviour.

## 2. Java words used in this project

- **Class:** A definition describing what data and actions a kind of object has. `Ticket` is a class.
- **Object:** One actual instance created from a class. A ticket for Amina is an object.
- **Field:** A variable stored inside an object or class. `studentName` is a field in a ticket.
- **Method:** A named action or calculation. `serveNextTicket()` is a method.
- **Constructor:** A special method that runs when an object is created. It sets up the new object.
- **Parameter:** Information given to a method. `studentName` and `description` are parameters when registering a ticket.
- **Return value:** Information a method gives back to its caller. `serveNextTicket()` returns the ticket it served.
- **`private`:** Only code in that class can directly access the member.
- **`public`:** Other classes can use the member.
- **`final` field:** The field cannot be assigned a different value after it has been set. The contents of an object referenced by a final variable might still be changeable; here, `final` on the collection fields prevents replacing the collection, not adding or removing entries.
- **`static` method:** A method called using the class itself, not a particular object. For example, `Main.main` is the program entry point.
- **`null`:** Means “no object” or “no value.” The queue uses it when there is no active ticket or no search result.
- **Exception:** A signal that an operation could not be completed. This project uses exceptions for invalid data and invalid ticket operations, then the menu reports understandable messages.

## 3. Files and how they fit together

| File | Purpose |
|---|---|
| `TicketStatus.java` | Defines the three allowed ticket states. |
| `Ticket.java` | Stores shared ticket information, validates it, and controls state changes. |
| `TechnicalTicket.java` | Supplies the technical-support version of a ticket. |
| `AcademicTicket.java` | Supplies the academic-assistance version of a ticket. |
| `HelpDeskQueue.java` | Registers, queues, serves, searches, completes, and counts tickets. |
| `Main.java` | Reads choices and text from the user and displays results. |
| `HelpDeskQueueTest.java` | Runs automated checks without a separate testing library. |
| `README.md` | Project summary, requirements, UML, and run instructions. |
| `PRESENTATION_GUIDE.md` | Short defence notes, demonstration plan, and examiner questions. |

The normal flow is:

```text
Main reads a menu choice
    -> Main calls a HelpDeskQueue method
        -> HelpDeskQueue creates or changes a Ticket
    -> Main displays the returned ticket or a message
```

The user interface does not itself decide queue order or edit ticket status. That work belongs to `HelpDeskQueue` and `Ticket`.

## 4. `TicketStatus.java`: allowed states

```java
public enum TicketStatus {
    WAITING,
    IN_PROGRESS,
    COMPLETED
}
```

An **enum** is a fixed list of named values. A ticket's status must be one of these three values. This is safer than storing status as arbitrary text such as `"waitng"` with a spelling error.

The intended path is:

```text
WAITING -> IN_PROGRESS -> COMPLETED
```

There is no transition back to waiting, and a completed ticket cannot be started again.

## 5. `Ticket.java`: shared ticket data and rules

`Ticket` is declared `abstract`. That means the program does not create a plain, generic `Ticket`; it creates one of the specific subclasses. The parent class still contains the information and behaviour shared by both.

### Fields

```java
private final String ticketNumber;
private final String studentName;
private final String description;
private TicketStatus status;
```

- `ticketNumber` identifies the ticket. `final` means this ticket's number cannot later be replaced.
- `studentName` is the student's name. It cannot later be replaced.
- `description` is what the student needs help with. It cannot later be replaced.
- `status` changes as the ticket is served and completed, so it is not `final`.
- `private` prevents other classes from directly changing these fields.

### Constructor: `Ticket(...)`

```java
protected Ticket(String ticketNumber, String studentName, String description)
```

The constructor receives the common data when a subclass is made. It sends each text value through `requireText`, then starts the ticket as `WAITING`.

`protected` allows the subclasses to call this constructor using `super(...)`, while discouraging unrelated code from creating a bare parent ticket.

### Helper: `requireText(...)`

```java
private static String requireText(String value, String fieldName)
```

This helper:

1. Checks whether the input is `null`.
2. Checks whether it is empty or contains only spaces after trimming.
3. Throws `IllegalArgumentException` with a field-specific message if it is invalid.
4. Returns the trimmed text if it is valid.

For example, `"  Amina  "` is stored as `"Amina"`. `"   "` is rejected. `private` means only `Ticket` uses this helper; `static` means it does not need a particular ticket object.

### Getters

`getTicketNumber()`, `getStudentName()`, `getDescription()`, and `getStatus()` return the corresponding field. These are **getters**: they let other classes read private values without being allowed to assign them directly.

The getters are `final`, so subclasses cannot replace these shared access methods with different behaviour.

### Abstract method: `getServiceDescription()`

```java
public abstract String getServiceDescription();
```

This method describes which help desk service the ticket represents. The parent declares that the method must exist, but leaves its exact text to each subclass. This is the common interface used for polymorphism.

### State-changing method: `start()`

This method checks that the current status is `WAITING`. If it is not, it throws `IllegalStateException`. If it is waiting, it changes the status to `IN_PROGRESS`.

The method has no `public` modifier, so it is package-private: the queue can call it because these classes are in the same package, but it is not part of the public interface for arbitrary callers. It is also `final`, so a subclass cannot weaken the lifecycle rule.

### State-changing method: `complete()`

This checks that the current status is `IN_PROGRESS`. If so, it changes the status to `COMPLETED`. Otherwise it throws `IllegalStateException`. Like `start()`, it is package-private and final so lifecycle changes are controlled.

### `toString()`

Java calls `toString()` when an object is printed or combined with a string. This implementation formats all useful ticket details in one line.

It calls `getServiceDescription()`. At runtime, Java uses the implementation belonging to the ticket's actual subclass. Therefore the same `toString()` code prints “Technical support” for one subclass and “Academic assistance” for the other.

`@Override` tells the compiler this method replaces the standard `Object.toString()` method. `final` prevents a subclass from changing the shared ticket display format.

## 6. The ticket subclasses

### `TechnicalTicket.java`

`TechnicalTicket extends Ticket` means that `TechnicalTicket` is a kind of `Ticket` and inherits the parent's common fields and methods.

Its constructor takes a number, a student name, and a description. `super(ticketNumber, studentName, description)` calls the parent constructor, so validation and initial `WAITING` status are not duplicated here.

Its `getServiceDescription()` override returns `"Technical support"`.

### `AcademicTicket.java`

This follows the same structure as `TechnicalTicket`, but its override returns `"Academic assistance"`.

### Why the subclasses are useful

Both types reuse validation, getters, status rules, and display formatting from `Ticket`. The only behaviour that differs in this small project is the service description. If another category were needed later, a developer could make another subclass and implement that description while the queue could still handle it as a `Ticket`.

## 7. `HelpDeskQueue.java`: the business rules

This class is responsible for ticket management. It does not print the menu or ask the student questions.

### Imported Java collections

At the top, the `import` lines make standard Java collection classes available:

- `Queue<Ticket>` is the queue interface: the code asks for queue behaviour.
- `ArrayDeque<Ticket>` is the concrete queue implementation used here.
- `List<Ticket>` is an ordered list interface.
- `ArrayList<Ticket>` is the concrete list implementation.

The type inside angle brackets, `<Ticket>`, says that the collection holds `Ticket` objects. It can hold either subclass because both are tickets.

### Fields

```java
private final Queue<Ticket> waitingTickets = new ArrayDeque<>();
private final List<Ticket> registeredTickets = new ArrayList<>();
private final List<Ticket> completedTickets = new ArrayList<>();
private Ticket activeTicket;
private int nextTicketNumber = 1;
```

- `waitingTickets` stores tickets not yet served. A queue is first-in, first-out (FIFO): the earliest added ticket is removed first.
- `registeredTickets` keeps every successfully registered ticket. This lets search and total registered count include waiting, active, and completed tickets.
- `completedTickets` keeps the tickets that have completed.
- `activeTicket` is the one currently being handled. A single field naturally allows at most one active ticket. `null` means there is no active ticket.
- `nextTicketNumber` begins at 1 and advances after successful registration.

The collections are private, so callers cannot directly add, remove, or reorder tickets.

### `registerTechnicalTicket(...)`

This method:

1. Formats the current number.
2. Constructs a `TechnicalTicket`. The parent constructor validates its values.
3. Calls `addTicket` to save it in the registered list and waiting queue.
4. Returns the created ticket so `Main` can display it.

### `registerAcademicTicket(...)`

This does the same work but constructs an `AcademicTicket`. Both methods use the same number counter, so ticket numbers are unique across both categories.

If construction fails because a name or description is blank, `addTicket` is never called and the number counter is not advanced.

### `formatTicketNumber(...)`

```java
String.format("HD-%04d", number)
```

This produces the `HD-` prefix followed by at least four digits. For example, `1` becomes `HD-0001`; `27` becomes `HD-0027`. For larger numbers, the number can grow beyond four digits.

It is `private static` because it is an internal formatting helper and does not need the fields of a particular queue object.

### `addTicket(...)`

This private helper adds the new ticket to:

1. `registeredTickets`, so it is included in searches and total registrations.
2. `waitingTickets`, so it will be served in order.
3. It then increments `nextTicketNumber`.

Keeping these updates together means both registration methods record tickets consistently.

### `serveNextTicket()`

This method serves a waiting ticket:

1. If `activeTicket` is not `null`, it refuses to serve another ticket. The current one must be completed first.
2. If the waiting queue is empty, it refuses the request.
3. It removes the ticket at the front of the queue.
4. It calls that ticket's `start()` method to move it to `IN_PROGRESS`.
5. It stores the ticket in `activeTicket` and returns it.

The method throws `IllegalStateException` for invalid operations. `Main` catches that exception and displays a friendly message.

### `completeActiveTicket()`

This method:

1. Checks that an active ticket exists.
2. Calls `complete()` to make its status `COMPLETED`.
3. Adds it to `completedTickets`.
4. Clears `activeTicket` by setting it to `null`.
5. Returns the completed ticket for display.

If there is no active ticket, it throws `IllegalStateException` instead of silently pretending completion succeeded.

### `findTicket(...)`

This searches the `registeredTickets` list:

1. A `null` search value immediately returns `null`.
2. Otherwise the search text is trimmed.
3. The method checks each registered ticket's number using `equalsIgnoreCase`.
4. It returns the matching ticket, or `null` if no ticket matches.

`null` here means “not found”; no exception is needed for an ordinary unsuccessful search.

### `getWaitingTickets()` and `getCompletedTickets()`

Each method returns `List.copyOf(...)`, an unmodifiable snapshot of the corresponding collection. This lets `Main` display the items without exposing the queue's or list's ability to add, remove, or reorder items.

The snapshot contains references to the same ticket objects. That is why the current status of a ticket is visible when it is printed.

### `getActiveTicket()`

Returns the active ticket, or `null` if there is none. `Main` checks for `null` before trying to display it.

### Count methods

- `getRegisteredCount()` returns the size of `registeredTickets`, including every successfully registered ticket regardless of its current state.
- `getWaitingCount()` returns the number still in the queue.
- `getActiveCount()` returns `1` when `activeTicket` exists and `0` otherwise.
- `getCompletedCount()` returns the size of `completedTickets`.

For normal program operations, registered count equals waiting count plus active count plus completed count.

## 8. `Main.java`: the console menu

`Main` is the user-interface class. Its role is to receive input, call the business methods, and display messages.

### `main(...)`

This is the method Java starts when you run `Main`.

1. It creates one `HelpDeskQueue` to hold the application's tickets.
2. It creates a `Scanner` that reads text typed into the console.
3. `try (...)` is a **try-with-resources** statement: Java closes the scanner automatically when the program exits the block.
4. `while (true)` repeats the menu until the program returns from `main` or reaches the end of the input.
5. It calls `displayMenu()`.
6. It checks `hasNextLine()` so an end-of-input does not cause a crash.
7. It reads a line and uses `Integer.parseInt` to turn the menu choice into an integer.
8. A `try`/`catch` catches `NumberFormatException` if the user types text instead of a number.
9. A `switch` selects the operation for choices 1 through 10.
10. `return` ends the program for option 10. `break` ends the selected switch case and lets the loop show the menu again.

The methods called from the switch are `static`, so `main` can call them without constructing a `Main` object.

### `displayMenu()`

Prints the application title and numbered options. It does not process a choice; it only displays the menu and prompt.

### `registerTechnicalTicket(...)`

Prompts for the student's name and technical problem. It checks `hasNextLine()` before each read. If input ends, it returns `false` so `main` can exit safely.

Otherwise it asks `HelpDeskQueue` to register the ticket and prints the returned object. Printing it automatically uses `Ticket.toString()`, including the subclass-specific service description.

It catches `IllegalArgumentException` from validation and prints the reason. The invalid ticket is not added to the queue.

### `registerAcademicTicket(...)`

This has the same control flow as the technical registration method, but asks for academic help and calls `registerAcademicTicket(...)`.

### `displayWaitingTickets(...)`

Prints a heading, gets a safe snapshot of the waiting tickets, and prints each ticket in order. If the snapshot is empty, it prints a message rather than displaying nothing.

### `serveNextTicket(...)`

Calls `helpDesk.serveNextTicket()` and prints the returned active ticket. If the queue is empty or another ticket is active, it catches the `IllegalStateException` and shows its message.

### `displayActiveTicket(...)`

Gets the current active ticket. It checks whether the result is `null`; if so, it explains there is no active ticket. Otherwise it prints the ticket.

### `completeActiveTicket(...)`

Calls the queue's completion method and prints the completed ticket. If no ticket is active, it catches the exception and reports the problem.

### `searchTicket(...)`

Reads a ticket number, asks the queue to find it, and prints either the ticket or “Ticket not found.” It returns `false` if the input ends before a number is entered. In `main`, the method's return value is not checked; the next loop iteration sees that there is no more input and exits safely.

### `displayCompletedTickets(...)`

Displays a snapshot of completed tickets, or a message if the list is empty.

### `displayStatistics(...)`

Prints the four counts from `HelpDeskQueue`. It does not calculate the counts itself; the queue owns that information.

## 9. `HelpDeskQueueTest.java`: how the tests work

This is a simple test runner, not part of the normal menu. It creates fresh queues for its checks so one test's data does not affect another.

### `main(...)`

Calls `runTest(...)` for each case. Each test prints `PASS` if it finishes without an assertion failure or unexpected runtime exception. At the end it prints totals. If any test failed, `System.exit(1)` gives the operating system a non-zero failure result.

### What each check covers

The 15 tests check:

1. A ticket is registered and begins waiting.
2. The first generated number is `HD-0001`.
3. Different registrations receive different numbers.
4. A blank student name is rejected and not registered.
5. A blank description is rejected and not registered.
6. The waiting list stays in registration order.
7. Serving removes the first waiting ticket and makes it active.
8. Serving an empty queue is rejected.
9. An active ticket can be completed and recorded.
10. Completing without an active ticket is rejected.
11. A registered ticket can be found.
12. A missing ticket returns no result.
13. The two subclasses return different service descriptions through `Ticket` references.
14. Registered, waiting, active, and completed counts are correct after operations.
15. Repeated or out-of-order status changes are rejected.

### `runTest(...)`

Receives a test name and a `Runnable`, which is a small piece of code to run. If it finishes, the method increments `passed`. If it throws an `AssertionError` or `RuntimeException`, the method increments `failed` and prints the failure.

### `check(...)`

Receives a condition. If the condition is false, it throws `AssertionError` with the supplied explanation. Unlike Java's built-in `assert` keyword, this helper does not require the `-ea` switch.

### `expectThrows(...)`

Runs an operation that should fail. It passes only if the operation throws the expected kind of runtime exception. If it throws a different exception or no exception, the test fails.

## 10. OOP ideas in simple terms

### Encapsulation

Encapsulation means keeping an object's details protected and offering controlled ways to use them. Ticket fields and queue collections are `private`. Other classes read ticket values through getters and perform queue work through queue methods. They cannot directly set a status field or remove an arbitrary internal ticket.

### Abstraction

Abstraction means showing the useful actions while hiding the implementation details. `Main` asks the queue to serve the next ticket without knowing how `ArrayDeque` removes it. `Ticket` promises every ticket can describe its service, without specifying the exact service text.

### Inheritance

Inheritance lets a specialized class reuse a more general class. `TechnicalTicket` and `AcademicTicket` reuse the common data and lifecycle from `Ticket`.

### Polymorphism

Polymorphism means one common type can refer to different concrete kinds of object, and the right overridden method is chosen at runtime. A `List<Ticket>` can contain both ticket subclasses. When `Ticket.toString()` calls `getServiceDescription()`, Java calls the technical version or academic version depending on the actual object.

### Aggregation

Aggregation is a “has/manage” relationship. One `HelpDeskQueue` manages zero or more ticket objects. The UML expresses this as `HelpDeskQueue "1" o-- "0..*" Ticket`.

## 11. Build, run, and test

Open PowerShell in this project folder.

Compile all Java source files:

```powershell
javac -d out *.java
```

`javac` is the Java compiler. `-d out` tells it to put compiled `.class` files in the `out` directory. `*.java` means all Java source files in this folder.

Start the application:

```powershell
java -cp out Main
```

`java` runs compiled classes. `-cp out` tells it where to find them, and `Main` is the class containing the `main` method.

Run the test program:

```powershell
java -cp out HelpDeskQueueTest
```

The verified result is `15 passed, 0 failed`. Tests are separate from the console menu; choose the test command when you want to run the checks.

## 12. Suggested five-minute presentation

You can say:

> “My project is the Campus Help Desk Queue Manager. It helps organize technical and academic support requests. A ticket gets a unique number and waits in first-in, first-out order. A ticket moves through waiting, in progress, and completed. I used an abstract `Ticket` class for shared information, two subclasses for the service types, and a `HelpDeskQueue` to manage the ticket lifecycle.”

Then demonstrate:

1. Start `Main`.
2. Register a technical ticket and an academic ticket.
3. View the waiting queue and point out the numbers, order, and different service descriptions.
4. Serve the next ticket and view the active ticket.
5. Try to serve another ticket before completion; explain why the queue rejects it.
6. Complete the active ticket, search its number, and show completed tickets and statistics.
7. Run `HelpDeskQueueTest` to show the checks and test summary.

When explaining a piece of code, connect it to the requirement: for example, `Queue.remove()` in `serveNextTicket()` enforces service order, and the status check in `Ticket.start()` prevents serving the same ticket twice.

## 13. Honest limitations

- Data is held in memory, so tickets disappear when the program exits.
- The ticket counter starts from `HD-0001` each time the application starts.
- This is a single-user console program; it does not save which staff member handled a request.
- It is intentionally small for the course project. Saving to a file or database could be future work.

