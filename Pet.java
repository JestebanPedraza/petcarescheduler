import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;

public class Pet implements Serializable {

    private String id;
    private String name;
    private String specie;
    private int age;
    private String ownerName;
    private String ownerContact;
    private LocalDate registerDate = LocalDate.now();
    private ArrayList<Appointment> appointments = new ArrayList<>();



    public Pet(String id, String name, String specie, int age, String ownerName, String ownerContact) {
        this.id = id;
        this.name = name;
        this.specie = specie;
        this.age = age;
        this.ownerName = ownerName;
        this.ownerContact = ownerContact;
    }

    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public String getSpecie() {
        return specie;
    }
    public void setSpecie(String specie) {
        this.specie = specie;
    }
    public int getAge() {
        return age;
    }
    public void setAge(int age) {
        this.age = age;
    }
    public String getOwnerName() {
        return ownerName;
    }
    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }
    public String getOwnerContact() {
        return ownerContact;
    }
    public void setOwnerContact(String ownerContact) {
        this.ownerContact = ownerContact;
    }
    public LocalDate getRegisterDate() {
        return registerDate;
    }
    public void setRegisterDate(LocalDate registerDate) {
        this.registerDate = registerDate;
    }
    public ArrayList<Appointment> getAppointments() {
        
        return appointments;
    }

    public void displayAppointments(){
        System.out.println("Pet: "+ name+"\n");
        for (Appointment a : appointments) {
            System.out.println(a);
        }
    }
    public void addPetAppointment(Appointment a) {
        appointments.add(a);
    }

    @Override
    public String toString() {
        return "ID: "+id+"\nName: "+name+"\nSpecie: "+ specie+"\nAge: "+age+"\nOwner data:\n"+"Name: "+ownerName+"\tContact: "+ ownerContact+"\n------------------------------\n";
    }
}

