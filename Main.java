import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        HelpDeskQueue helpDesk = new HelpDeskQueue();

        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                displayMenu();
                if (!scanner.hasNextLine()) {
                    System.out.println("Goodbye.");
                    return;
                }

                String choiceText = scanner.nextLine().trim();
                int choice;
                try {
                    choice = Integer.parseInt(choiceText);
                } catch (NumberFormatException exception) {
                    System.out.println("Please enter a number from 1 to 10.");
                    continue;
                }

                switch (choice) {
                    case 1:
                        if (!registerTechnicalTicket(scanner, helpDesk)) {
                            System.out.println("Goodbye.");
                            return;
                        }
                        break;
                    case 2:
                        if (!registerAcademicTicket(scanner, helpDesk)) {
                            System.out.println("Goodbye.");
                            return;
                        }
                        break;
                    case 3:
                        displayWaitingTickets(helpDesk);
                        break;
                    case 4:
                        serveNextTicket(helpDesk);
                        break;
                    case 5:
                        displayActiveTicket(helpDesk);
                        break;
                    case 6:
                        completeActiveTicket(helpDesk);
                        break;
                    case 7:
                        searchTicket(scanner, helpDesk);
                        break;
                    case 8:
                        displayCompletedTickets(helpDesk);
                        break;
                    case 9:
                        displayStatistics(helpDesk);
                        break;
                    case 10:
                        System.out.println("Goodbye.");
                        return;
                    default:
                        System.out.println("Please choose an option from 1 to 10.");
                }
            }
        }
    }

    private static void displayMenu() {
        System.out.println();
        System.out.println("========================================");
        System.out.println("CAMPUS HELP DESK QUEUE MANAGER");
        System.out.println("========================================");
        System.out.println("1. Register technical support ticket");
        System.out.println("2. Register academic assistance ticket");
        System.out.println("3. View waiting queue");
        System.out.println("4. Serve next ticket");
        System.out.println("5. View active ticket");
        System.out.println("6. Complete active ticket");
        System.out.println("7. Search ticket");
        System.out.println("8. View completed tickets");
        System.out.println("9. View system statistics");
        System.out.println("10. Exit");
        System.out.print("Enter your choice: ");
    }

    private static boolean registerTechnicalTicket(Scanner scanner, HelpDeskQueue helpDesk) {
        System.out.print("Student name: ");
        if (!scanner.hasNextLine()) {
            return false;
        }
        String studentName = scanner.nextLine();

        System.out.print("Describe the technical problem: ");
        if (!scanner.hasNextLine()) {
            return false;
        }
        String description = scanner.nextLine();

        try {
            Ticket ticket = helpDesk.registerTechnicalTicket(studentName, description);
            System.out.println("Ticket registered: " + ticket);
        } catch (IllegalArgumentException exception) {
            System.out.println("Could not register ticket: " + exception.getMessage());
        }
        return true;
    }

    private static boolean registerAcademicTicket(Scanner scanner, HelpDeskQueue helpDesk) {
        System.out.print("Student name: ");
        if (!scanner.hasNextLine()) {
            return false;
        }
        String studentName = scanner.nextLine();

        System.out.print("Describe the academic assistance needed: ");
        if (!scanner.hasNextLine()) {
            return false;
        }
        String description = scanner.nextLine();

        try {
            Ticket ticket = helpDesk.registerAcademicTicket(studentName, description);
            System.out.println("Ticket registered: " + ticket);
        } catch (IllegalArgumentException exception) {
            System.out.println("Could not register ticket: " + exception.getMessage());
        }
        return true;
    }

    private static void displayWaitingTickets(HelpDeskQueue helpDesk) {
        System.out.println("\nWaiting tickets:");
        if (helpDesk.getWaitingTickets().isEmpty()) {
            System.out.println("There are no waiting tickets.");
            return;
        }
        for (Ticket ticket : helpDesk.getWaitingTickets()) {
            System.out.println(ticket);
        }
    }

    private static void serveNextTicket(HelpDeskQueue helpDesk) {
        try {
            System.out.println("Now serving: " + helpDesk.serveNextTicket());
        } catch (IllegalStateException exception) {
            System.out.println("Could not serve ticket: " + exception.getMessage());
        }
    }

    private static void displayActiveTicket(HelpDeskQueue helpDesk) {
        Ticket ticket = helpDesk.getActiveTicket();
        if (ticket == null) {
            System.out.println("There is no active ticket.");
        } else {
            System.out.println("Active ticket: " + ticket);
        }
    }

    private static void completeActiveTicket(HelpDeskQueue helpDesk) {
        try {
            System.out.println("Ticket completed: " + helpDesk.completeActiveTicket());
        } catch (IllegalStateException exception) {
            System.out.println("Could not complete ticket: " + exception.getMessage());
        }
    }

    private static boolean searchTicket(Scanner scanner, HelpDeskQueue helpDesk) {
        System.out.print("Enter ticket number: ");
        if (!scanner.hasNextLine()) {
            return false;
        }

        Ticket ticket = helpDesk.findTicket(scanner.nextLine());
        if (ticket == null) {
            System.out.println("Ticket not found.");
        } else {
            System.out.println("Ticket found: " + ticket);
        }
        return true;
    }

    private static void displayCompletedTickets(HelpDeskQueue helpDesk) {
        System.out.println("\nCompleted tickets:");
        if (helpDesk.getCompletedTickets().isEmpty()) {
            System.out.println("There are no completed tickets.");
            return;
        }
        for (Ticket ticket : helpDesk.getCompletedTickets()) {
            System.out.println(ticket);
        }
    }

    private static void displayStatistics(HelpDeskQueue helpDesk) {
        System.out.println("\nSystem statistics:");
        System.out.println("Registered: " + helpDesk.getRegisteredCount());
        System.out.println("Waiting: " + helpDesk.getWaitingCount());
        System.out.println("Active: " + helpDesk.getActiveCount());
        System.out.println("Completed: " + helpDesk.getCompletedCount());
    }
}
