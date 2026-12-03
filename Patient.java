/** A clinic patient. Fields are private (encapsulation); access via getters. */
public class Patient {
    private final String patientId;
    private final String name;

    public Patient(String patientId, String name) {
        if (patientId == null || patientId.trim().isEmpty())
            throw new IllegalArgumentException("Patient ID cannot be empty.");
        if (name == null || name.trim().isEmpty())
            throw new IllegalArgumentException("Patient name cannot be empty.");
        this.patientId = patientId.trim().toUpperCase();
        this.name = name.trim();
    }

    public String getPatientId() { return patientId; }
    public String getName() { return name; }

    @Override
    public String toString() { return patientId + " - " + name; }
}
