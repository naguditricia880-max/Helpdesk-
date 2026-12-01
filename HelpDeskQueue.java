import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

public class HelpDeskQueue {
    private final Queue<Ticket> waitingTickets = new ArrayDeque<>();
    private final List<Ticket> registeredTickets = new ArrayList<>();
    private final List<Ticket> completedTickets = new ArrayList<>();
    private Ticket activeTicket;
    private int nextTicketNumber = 1;

    public TechnicalTicket registerTechnicalTicket(String studentName, String description) {
        TechnicalTicket ticket = new TechnicalTicket(
                formatTicketNumber(nextTicketNumber), studentName, description);
        addTicket(ticket);
        return ticket;
    }

    public AcademicTicket registerAcademicTicket(String studentName, String description) {
        AcademicTicket ticket = new AcademicTicket(
                formatTicketNumber(nextTicketNumber), studentName, description);
        addTicket(ticket);
        return ticket;
    }

    private static String formatTicketNumber(int number) {
        return String.format("HD-%04d", number);
    }

    private void addTicket(Ticket ticket) {
        registeredTickets.add(ticket);
        waitingTickets.add(ticket);
        nextTicketNumber++;
    }

    public Ticket serveNextTicket() {
        if (activeTicket != null) {
            throw new IllegalStateException(
                    "Complete the active ticket before serving another ticket.");
        }
        if (waitingTickets.isEmpty()) {
            throw new IllegalStateException("There are no waiting tickets to serve.");
        }

        Ticket nextTicket = waitingTickets.remove();
        nextTicket.start();
        activeTicket = nextTicket;
        return activeTicket;
    }

    public Ticket completeActiveTicket() {
        if (activeTicket == null) {
            throw new IllegalStateException("There is no active ticket to complete.");
        }

        activeTicket.complete();
        Ticket completedTicket = activeTicket;
        completedTickets.add(completedTicket);
        activeTicket = null;
        return completedTicket;
    }

    public Ticket findTicket(String ticketNumber) {
        if (ticketNumber == null) {
            return null;
        }
        String searchNumber = ticketNumber.trim();
        for (Ticket ticket : registeredTickets) {
            if (ticket.getTicketNumber().equalsIgnoreCase(searchNumber)) {
                return ticket;
            }
        }
        return null;
    }

    public List<Ticket> getWaitingTickets() {
        return List.copyOf(waitingTickets);
    }

    public List<Ticket> getCompletedTickets() {
        return List.copyOf(completedTickets);
    }

    public Ticket getActiveTicket() {
        return activeTicket;
    }

    public int getRegisteredCount() {
        return registeredTickets.size();
    }

    public int getWaitingCount() {
        return waitingTickets.size();
    }

    public int getActiveCount() {
        return activeTicket == null ? 0 : 1;
    }

    public int getCompletedCount() {
        return completedTickets.size();
    }
}
