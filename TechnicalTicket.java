public class TechnicalTicket extends Ticket {
    public TechnicalTicket(String ticketNumber, String studentName, String description) {
        super(ticketNumber, studentName, description);
    }

    @Override
    public String getServiceDescription() {
        return "Technical support";
    }
}
