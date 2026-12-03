/** One booking for the (single) sample doctor. */
public class Appointment {
    public static final String BOOKED = "BOOKED";
    public static final String CANCELLED = "CANCELLED";

    private final int id;
    private final Patient patient;
    private final String date;   // yyyy-MM-dd
    private final String time;   // HH:mm
    private final String reason;
    private String status;

    public Appointment(int id, Patient patient, String date, String time, String reason) {
        this.id = id;
        this.patient = patient;
        this.date = date;
        this.time = time;
        this.reason = reason;
        this.status = BOOKED;
    }

    public int getId() { return id; }
    public Patient getPatient() { return patient; }
    public String getDate() { return date; }
    public String getTime() { return time; }
    public String getReason() { return reason; }
    public String getStatus() { return status; }
    public boolean isActive() { return BOOKED.equals(status); }

    public void cancel() { this.status = CANCELLED; }

    @Override
    public String toString() {
        return "#" + id + " | " + date + " " + time + " | " + patient + " | " + reason + " | " + status;
    }
}
