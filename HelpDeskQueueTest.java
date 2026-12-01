import java.util.List;

public class HelpDeskQueueTest {
    private static int passed;
    private static int failed;

    public static void main(String[] args) {
        runTest("successful ticket registration", () -> {
            HelpDeskQueue queue = new HelpDeskQueue();
            Ticket ticket = queue.registerTechnicalTicket("Amina", "Wi-Fi is unavailable");
            check(ticket.getStatus() == TicketStatus.WAITING, "New ticket should be waiting.");
            check(queue.getRegisteredCount() == 1, "Ticket should be registered.");
        });

        runTest("automatic ticket number generation", () -> {
            HelpDeskQueue queue = new HelpDeskQueue();
            Ticket ticket = queue.registerTechnicalTicket("Amina", "Wi-Fi is unavailable");
            check("HD-0001".equals(ticket.getTicketNumber()), "Unexpected first ticket number.");
        });

        runTest("unique ticket numbers", () -> {
            HelpDeskQueue queue = new HelpDeskQueue();
            Ticket first = queue.registerTechnicalTicket("Amina", "Wi-Fi issue");
            Ticket second = queue.registerAcademicTicket("Brian", "Programming question");
            check(!first.getTicketNumber().equals(second.getTicketNumber()),
                    "Ticket numbers must be unique.");
        });

        runTest("empty student name is rejected", () -> {
            HelpDeskQueue queue = new HelpDeskQueue();
            expectThrows(IllegalArgumentException.class,
                    () -> queue.registerTechnicalTicket("  ", "Wi-Fi issue"));
            check(queue.getRegisteredCount() == 0, "Invalid ticket must not be registered.");
        });

        runTest("empty description is rejected", () -> {
            HelpDeskQueue queue = new HelpDeskQueue();
            expectThrows(IllegalArgumentException.class,
                    () -> queue.registerAcademicTicket("Amina", "  "));
            check(queue.getRegisteredCount() == 0, "Invalid ticket must not be registered.");
        });

        runTest("tickets remain in queue order", () -> {
            HelpDeskQueue queue = new HelpDeskQueue();
            Ticket first = queue.registerTechnicalTicket("Amina", "Wi-Fi issue");
            Ticket second = queue.registerAcademicTicket("Brian", "Programming question");
            List<Ticket> waiting = queue.getWaitingTickets();
            check(waiting.get(0) == first && waiting.get(1) == second,
                    "Waiting tickets should preserve registration order.");
        });

        runTest("serving moves the first ticket to active", () -> {
            HelpDeskQueue queue = new HelpDeskQueue();
            Ticket first = queue.registerTechnicalTicket("Amina", "Wi-Fi issue");
            queue.registerAcademicTicket("Brian", "Programming question");
            Ticket served = queue.serveNextTicket();
            check(served == first, "The earliest ticket should be served first.");
            check(served.getStatus() == TicketStatus.IN_PROGRESS,
                    "Served ticket should be in progress.");
            check(queue.getWaitingCount() == 1, "Served ticket should leave the waiting queue.");
        });

        runTest("serving an empty queue is rejected", () -> {
            HelpDeskQueue queue = new HelpDeskQueue();
            expectThrows(IllegalStateException.class, queue::serveNextTicket);
        });

        runTest("active ticket can be completed", () -> {
            HelpDeskQueue queue = new HelpDeskQueue();
            Ticket ticket = queue.registerTechnicalTicket("Amina", "Wi-Fi issue");
            queue.serveNextTicket();
            Ticket completed = queue.completeActiveTicket();
            check(completed == ticket, "The active ticket should be returned.");
            check(ticket.getStatus() == TicketStatus.COMPLETED,
                    "Ticket should have completed status.");
            check(queue.getCompletedCount() == 1, "Completed ticket should be recorded.");
            check(queue.getActiveTicket() == null, "There should no longer be an active ticket.");
        });

        runTest("completing without an active ticket is rejected", () -> {
            HelpDeskQueue queue = new HelpDeskQueue();
            expectThrows(IllegalStateException.class, queue::completeActiveTicket);
        });

        runTest("existing ticket can be searched", () -> {
            HelpDeskQueue queue = new HelpDeskQueue();
            Ticket ticket = queue.registerAcademicTicket("Brian", "Programming question");
            check(queue.findTicket(ticket.getTicketNumber()) == ticket,
                    "Search should return the registered ticket.");
        });

        runTest("nonexistent ticket search returns no result", () -> {
            HelpDeskQueue queue = new HelpDeskQueue();
            check(queue.findTicket("HD-9999") == null, "Unknown ticket should not be found.");
        });

        runTest("subclasses provide polymorphic service descriptions", () -> {
            List<Ticket> tickets = List.of(
                    new TechnicalTicket("HD-0001", "Amina", "Wi-Fi issue"),
                    new AcademicTicket("HD-0002", "Brian", "Programming question"));
            check("Technical support".equals(tickets.get(0).getServiceDescription()),
                    "Technical ticket should describe technical support.");
            check("Academic assistance".equals(tickets.get(1).getServiceDescription()),
                    "Academic ticket should describe academic assistance.");
        });

        runTest("ticket counts stay consistent", () -> {
            HelpDeskQueue queue = new HelpDeskQueue();
            queue.registerTechnicalTicket("Amina", "Wi-Fi issue");
            queue.registerAcademicTicket("Brian", "Programming question");
            queue.registerTechnicalTicket("Chris", "Software installation");
            queue.serveNextTicket();
            queue.completeActiveTicket();
            check(queue.getRegisteredCount() == 3, "All three tickets should be registered.");
            check(queue.getWaitingCount() == 2, "Two tickets should still be waiting.");
            check(queue.getActiveCount() == 0, "No ticket should remain active.");
            check(queue.getCompletedCount() == 1, "One ticket should be completed.");
        });

        runTest("illegal ticket status transitions are rejected", () -> {
            HelpDeskQueue queue = new HelpDeskQueue();
            Ticket ticket = queue.registerTechnicalTicket("Amina", "Wi-Fi issue");
            queue.serveNextTicket();
            expectThrows(IllegalStateException.class, ticket::start);
            queue.completeActiveTicket();
            expectThrows(IllegalStateException.class, ticket::start);
            expectThrows(IllegalStateException.class, ticket::complete);
            expectThrows(IllegalStateException.class, queue::serveNextTicket);
        });

        System.out.println();
        System.out.println("Test results: " + passed + " passed, " + failed + " failed.");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void runTest(String name, Runnable test) {
        try {
            test.run();
            passed++;
            System.out.println("PASS: " + name);
        } catch (AssertionError | RuntimeException exception) {
            failed++;
            System.out.println("FAIL: " + name + " - " + exception.getMessage());
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void expectThrows(
            Class<? extends RuntimeException> expectedType, Runnable action) {
        try {
            action.run();
        } catch (RuntimeException exception) {
            if (expectedType.isInstance(exception)) {
                return;
            }
            throw new AssertionError(
                    "Expected " + expectedType.getSimpleName()
                            + " but got " + exception.getClass().getSimpleName());
        }
        throw new AssertionError("Expected " + expectedType.getSimpleName() + " to be thrown.");
    }
}
