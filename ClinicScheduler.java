import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;

/**
 * Core logic. Hides the conflict-check and validation (abstraction).
 * Data lives in ArrayLists (in-memory, no database).
 */
public class ClinicScheduler {
    public static final String DOCTOR = "Dr. Sharma (sample doctor)";
    private static final LocalTime OPEN = LocalTime.of(9, 0);
    private static final LocalTime CLOSE = LocalTime.of(17, 0);

    private final ArrayList<Patient> patients = new ArrayList<>();
    private final ArrayList<Appointment> appointments = new ArrayList<>();
    private int nextId = 1;

    public ClinicScheduler() {
        // sample patients
        patients.add(new Patient("P101", "Asha Rao"));
        patients.add(new Patient("P102", "Ravi Kumar"));
    }

    public synchronized Patient findPatient(String id) {
        if (id == null) return null;
        for (Patient p : patients)
            if (p.getPatientId().equalsIgnoreCase(id.trim())) return p;
        return null;
    }

    /** True if an ACTIVE booking exists for that date and time. */
    public synchronized boolean isSlotTaken(String date, String time) {
        for (Appointment a : appointments)
            if (a.isActive() && a.getDate().equals(date) && a.getTime().equals(time)) return true;
        return false;
    }

    /** Validates input, blocks clashes, saves the booking. */
    public synchronized Appointment book(String patientId, String name, String date,
                                         String time, String reason) throws SlotConflictException {
        if (isBlank(patientId) || isBlank(date) || isBlank(time) || isBlank(reason))
            throw new IllegalArgumentException("Patient ID, date, time and reason are required.");

        LocalDate d;
        LocalTime t;
        try { d = LocalDate.parse(date.trim()); }
        catch (DateTimeParseException e) { throw new IllegalArgumentException("Invalid date. Use yyyy-MM-dd."); }
        try { t = LocalTime.parse(time.trim()); }
        catch (DateTimeParseException e) { throw new IllegalArgumentException("Invalid time. Use HH:mm (24-hour)."); }
        if (t.isBefore(OPEN) || t.isAfter(CLOSE.minusMinutes(1)))
            throw new IllegalArgumentException("Clinic hours are 09:00 to 17:00. Choose a time inside them.");

        String cleanDate = d.toString();
        String cleanTime = t.toString();   // normalised HH:mm

        Patient p = findPatient(patientId);
        if (p == null) {                   // new patient: name is mandatory
            p = new Patient(patientId, name);   // throws if name empty
            patients.add(p);
        }

        if (isSlotTaken(cleanDate, cleanTime))
            throw new SlotConflictException("Slot already booked for " + DOCTOR + " on "
                    + cleanDate + " at " + cleanTime + ".");

        Appointment a = new Appointment(nextId++, p, cleanDate, cleanTime, reason.trim());
        appointments.add(a);
        return a;
    }

    /** Cancels a booking so the slot becomes free again. */
    public synchronized void cancel(int id) {
        for (Appointment a : appointments) {
            if (a.getId() == id) {
                if (!a.isActive()) throw new IllegalArgumentException("Appointment #" + id + " is already cancelled.");
                a.cancel();
                return;
            }
        }
        throw new IllegalArgumentException("No appointment with ID " + id + ".");
    }

    /** Active appointments for a date, sorted by time. */
    public synchronized ArrayList<Appointment> listByDate(String date) {
        ArrayList<Appointment> out = new ArrayList<>();
        for (Appointment a : appointments)
            if (a.isActive() && a.getDate().equals(date)) out.add(a);
        out.sort((x, y) -> x.getTime().compareTo(y.getTime()));
        return out;
    }

    private static boolean isBlank(String s) { return s == null || s.trim().isEmpty(); }
}
