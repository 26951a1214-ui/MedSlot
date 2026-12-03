import java.util.ArrayList;
import java.util.Scanner;

/** Console version: java Main */
public class Main {
    public static void main(String[] args) {
        ClinicScheduler scheduler = new ClinicScheduler();
        Scanner in = new Scanner(System.in);
        System.out.println("=== MedSlot - Personal Health Appointment Scheduler ===");
        System.out.println("Doctor: " + ClinicScheduler.DOCTOR);

        while (true) {
            System.out.println("\n1. Book  2. Cancel  3. List by date  4. Exit");
            System.out.print("Choose: ");
            String choice = in.nextLine().trim();
            try {
                switch (choice) {
                    case "1":
                        System.out.print("Patient ID: ");  String id = in.nextLine();
                        System.out.print("Name (new patients): "); String name = in.nextLine();
                        System.out.print("Date (yyyy-MM-dd): "); String date = in.nextLine();
                        System.out.print("Time (HH:mm): "); String time = in.nextLine();
                        System.out.print("Reason: "); String reason = in.nextLine();
                        Appointment a = scheduler.book(id, name, date, time, reason);
                        System.out.println("CONFIRMED: " + a);
                        break;
                    case "2":
                        System.out.print("Appointment ID to cancel: ");
                        scheduler.cancel(Integer.parseInt(in.nextLine().trim()));
                        System.out.println("Cancelled. Slot is free again.");
                        break;
                    case "3":
                        System.out.print("Date (yyyy-MM-dd): ");
                        ArrayList<Appointment> list = scheduler.listByDate(in.nextLine().trim());
                        if (list.isEmpty()) System.out.println("No appointments for this date.");
                        for (Appointment x : list) System.out.println(x);
                        break;
                    case "4":
                        System.out.println("Bye!");
                        return;
                    default:
                        System.out.println("Invalid choice.");
                }
            } catch (SlotConflictException e) {
                System.out.println("CONFLICT: " + e.getMessage());
            } catch (NumberFormatException e) {
                System.out.println("ERROR: Appointment ID must be a number.");
            } catch (IllegalArgumentException e) {
                System.out.println("ERROR: " + e.getMessage());
            }
        }
    }
}
