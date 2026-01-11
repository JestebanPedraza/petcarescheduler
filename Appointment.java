
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

public class Appointment implements Serializable {
    private String appointmentType;
    private LocalDateTime dateTime;
    private String notes;

    public static final List<String> VALID_TYPES = Arrays.asList("Vet visit", "Control", "Surgery", "Vaccination", "Grooming");

    public Appointment(String appointmentType, LocalDateTime dateTime) {
        this.appointmentType = appointmentType;
        this.dateTime = dateTime;
    }
    public Appointment(String appointmentType, LocalDateTime dateTime, String notes) {
        this.appointmentType = appointmentType;
        this.dateTime = dateTime;
        this.notes = notes;
    }
    public String getAppointmentType() {
        return appointmentType;
    }
    public void setAppointmentType(String appointmentType) {
        this.appointmentType = appointmentType;
    }
    public LocalDateTime getDateTime() {
        return dateTime;
    }
    public void setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }
    public String getNotes() {
        return notes;
    }
    public void setNotes(String notes) {
        this.notes = notes;
    }

    
    @Override
    public String toString() {
        return "Appointment: " + appointmentType + ", DateTime: " + dateTime + 
               (notes != null ? ", Notes: " + notes : "");
    }
}
