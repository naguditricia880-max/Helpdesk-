public abstract class Ticket {
    private final String ticketNumber;
    private final String studentName;
    private final String description;
    private TicketStatus status;

    protected Ticket(String ticketNumber, String studentName, String description) {
        this.ticketNumber = requireText(ticketNumber, "Ticket number");
        this.studentName = requireText(studentName, "Student name");
        this.description = requireText(description, "Ticket description");
        this.status = TicketStatus.WAITING;
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }
        return value.trim();
    }

    public final String getTicketNumber() {
        return ticketNumber;
    }

    public final String getStudentName() {
        return studentName;
    }

    public final String getDescription() {
        return description;
    }

    public final TicketStatus getStatus() {
        return status;
    }

    public abstract String getServiceDescription();

    final void start() {
        if (status != TicketStatus.WAITING) {
            throw new IllegalStateException("Only a waiting ticket can be served.");
        }
        status = TicketStatus.IN_PROGRESS;
    }

    final void complete() {
        if (status != TicketStatus.IN_PROGRESS) {
            throw new IllegalStateException("Only an active ticket can be completed.");
        }
        status = TicketStatus.COMPLETED;
    }

    @Override
    public final String toString() {
        return ticketNumber
                + " | " + getServiceDescription()
                + " | Student: " + studentName
                + " | Issue: " + description
                + " | Status: " + status;
    }
}
