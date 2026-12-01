public class AcademicTicket extends Ticket {
    public AcademicTicket(String ticketNumber, String studentName, String description) {
        super(ticketNumber, studentName, description);
    }

    @Override
    public String getServiceDescription() {
        return "Academic assistance";
    }
}
