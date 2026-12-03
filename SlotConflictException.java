/** Checked exception thrown when the doctor already has a booking at that date and time. */
public class SlotConflictException extends Exception {
    public SlotConflictException(String message) { super(message); }
}
