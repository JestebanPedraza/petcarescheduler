import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.TemporalAdjusters;
import java.util.HashMap;
import java.util.Scanner;


public class PetCareScheduler {
    private static Scanner scanner = new Scanner(System.in);
    private static HashMap<String, Pet> pets = new HashMap<>();
    public static void main (String[] args) {
        loadPetsFromFile();
        System.out.println("Welcome to Pet Care Scheduler!");
        boolean running = true;
        while (running) { 
            System.out.println("Select an option: "+
                                "\n1. Register a new Pet."+
                                "\n2. Add new Appointment for a Pet" +
                                "\n3. Save data and to exit" +
                                "\n4. View details" +
                                "\n5. View general report"
            );
            String option = scanner.nextLine();
            switch (option) {
                case "1":
                    registerPet();
                    break;
                case "2":
                    addPetAppointment();
                    break;
                case "3":
                    saveData();
                    System.out.println("Data saved. Goodbye!");
                    running = false;
                    break;
                case "4":
                    details();
                    break;
                case "5":
                    generateReport();
                    break;
                default:
                    break;
            }

        }
        scanner.close();
    }

    private static void registerPet() {
        try {
            System.out.println("Enter Pet ID:");
            String id = scanner.nextLine();
            
            if (pets.containsKey(id)) {
                System.out.println("Pet already registered");
                return;
            }

            System.out.println("Enter Pet name: ");
            String name = scanner.nextLine();
            
            System.out.println("Enter Pet specie: ");
            String specie = scanner.nextLine();
            
            System.out.println("Enter Pet age: ");
            // El parseInt ya lanzará NumberFormatException si el usuario escribe letras
            int age = Integer.parseInt(scanner.nextLine());
            
            if (age <= 0) {
                System.out.println("Error: Age must be a positive number.");
                return; // Salimos de la función para no seguir pidiendo datos
            }

            System.out.println("Enter Pet owner name: ");
            String owner = scanner.nextLine();
            
            System.out.println("Enter Pet owner contact: ");
            String contact = scanner.nextLine();
            String cleanContact = contact.replaceAll("[\\s\\-\\(\\)]", "");

            if (isValidContact(cleanContact)) {
                Pet newPet = new Pet(id, name, specie, age, owner, cleanContact);
                
                pets.put(id, newPet); 
                
                System.out.println("Pet registered successfully!");
            } else {
                System.out.println("Error: Invalid contact number format.");
            }

        } catch (NumberFormatException e) {
            System.out.println("Error: Age must be a valid number.");
        }
    }

    public static boolean isValidContact(String contact) {
        // Explicación del Regex:
        // ^          -> Inicio de la cadena
        // (\\+)?     -> Opcionalmente un signo '+'
        // [0-9]{7,15} -> Entre 7 y 15 dígitos numéricos
        // $          -> Fin de la cadena
        
        String regex = "^(\\+)?[0-9]{7,15}$";
        
        if (contact == null) {
            return false;
        }
        
        return contact.matches(regex);
    }

    private static void addPetAppointment() {
        try {
            System.out.println("Enter Pet ID: ");
            String id = scanner.nextLine();

            if (!pets.containsKey(id)) {
                System.out.println("Pet is not registered");
                return;
            }

            System.out.println("Appointments available: " );
            displayAppointmentsAvailable();

            System.out.println("Enter Appointment Type: ");
            String appointmentType = scanner.nextLine();

            String matchedType = Appointment.VALID_TYPES.stream()
                .filter(t -> t.equalsIgnoreCase(appointmentType))
                .findFirst()
                .orElse(null);

            if (matchedType == null) {
                System.out.println("Invalid appointment type.");
                return;
            }
            
            System.out.println("Enter the appointment date in format (dd/MM/yyyy HH:mm): ");
            String dateStr = scanner.nextLine();

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            LocalDateTime date = LocalDateTime.parse(dateStr, formatter);

            if (date.isBefore(LocalDateTime.now()) || date.isEqual(LocalDateTime.now())) {
                System.out.println("Error: Only future dates");
                return;
            }

            Appointment appointment = new Appointment(matchedType, date);
            Pet pet = pets.get(id);
            pet.addPetAppointment(appointment);
            System.out.println("The appointment was successfully scheduled");

        } catch (DateTimeParseException e) {
            System.out.println("Error: Invalid date");
        }catch (Exception e) {
            System.out.println("An error has occurred, please validate your answers and try again");
        } 
    }

    private static void displayAppointmentsAvailable(){
        Appointment.VALID_TYPES.stream()
                        .forEach(System.out::println);
    }

    private static void saveData(){
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream("pets.ser"))) {
            out.writeObject(pets);
        } catch (IOException e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked") // Suppresses unchecked cast warning when reading the object
    private static void loadPetsFromFile() {
        // Use a try-with-resources block to automatically close the input stream
        try (
            // Open an ObjectInputStream to read from the file "pets.ser"
            ObjectInputStream in = new ObjectInputStream(new FileInputStream("pets.ser"))
        ) {
            // Read the object from the file and cast it back to the correct type
            pets = (HashMap<String, Pet>) in.readObject();
            // Confirmation message to let the user know data was loaded
            System.out.println("Pets data loaded.");
        } catch (FileNotFoundException e) {
            // Task 8
            // If the file doesn't exist yet, that's okay — start with empty data
            System.out.println("No saved data found. Starting fresh.");
        } catch (IOException | ClassNotFoundException e) {
            // Handle other errors, like if the file is corrupted or unreadable
            System.out.println("Error loading data: " + e.getMessage());
        }
    }

    private static void details() {
        System.out.println("Choose one option: " +
                            "\n1. See all pets."+
                            "\n2. See appointments of a pet."+
                            "\n3. See upcoming appointments for a pet."+
                            "\n4. Past appointment history for a pet. "
        );
        String choice = scanner.nextLine();

        switch (choice) {
            case "1":
                allPets();
                break;
            case "2":
                petAppointments();
                break;
            case "3":
                upcommingPetAppointments();
                break;
            case "4":
                pastAppointments();
            default:
                break;
        }
    }

    private static void allPets() {
        pets.values().stream()
                    .forEach(System.out::println);
    }

    private static void petAppointments() {
        allPets();
        System.out.println("Enter Pet ID: ");
        String id = scanner.nextLine();
        if (!pets.containsKey(id)) {
            System.out.println("That ID does not exist");
            return;
        }
        Pet pet = pets.get(id);
        pet.displayAppointments();
    }

    private static void upcommingPetAppointments() {
        pets.values().forEach(pet -> {
            System.out.println("Pet: "+pet.getName());
            pet.getAppointments().stream()
                .filter(a -> a.getDateTime().isAfter(LocalDateTime.now()))
                .forEach(a -> System.out.println(a));
            System.out.println("---------------------\n");
        });

    }

    private static void pastAppointments(){
        allPets();
        System.out.println("Enter Pet ID: ");
        String id = scanner.nextLine();
        if (!pets.containsKey(id)) {
            System.out.println("That ID does not exist");
            return;
        }
        Pet pet = pets.get(id);
        pet.getAppointments().stream()
                .filter(a -> a.getDateTime().isBefore(LocalDateTime.now()))
                .forEach(a -> System.out.println(a));
    }

    private static void generateReport(){
        System.out.println("Pets with upcoming appointments in the next week");

        // 1. Obtenemos el inicio del lunes de la próxima semana (a las 00:00:00)
        LocalDateTime startOfNextWeek = LocalDateTime.now()
            .with(TemporalAdjusters.next(DayOfWeek.MONDAY))
            .withHour(0).withMinute(0).withSecond(0);

        // 2. Obtenemos el final del domingo de la próxima semana (a las 23:59:59)
        LocalDateTime endOfNextWeek = startOfNextWeek
            .plusWeeks(1)
            .minusSeconds(1);
        

        pets.values().stream()
            // Filtramos: Solo pasan las mascotas que tienen al menos una cita en el rango
            .filter(pet -> pet.getAppointments().stream()
                .anyMatch(a -> a.getDateTime().isAfter(LocalDateTime.now()) && 
                            a.getDateTime().isBefore(endOfNextWeek)))
            .forEach(pet -> {
                System.out.println("Pet: " + pet.getName());
                // Volvemos a filtrar la lista interna para mostrar solo las citas que nos interesan
                pet.getAppointments().stream()
                    .filter(a -> a.getDateTime().isAfter(LocalDateTime.now()) && 
                                a.getDateTime().isBefore(endOfNextWeek))
                    .forEach(a -> System.out.println("  - " + a));
                    
                System.out.println("---------------------\n");
            });

        System.out.println("Pets without a visit to the vet in the last 6 months");

        LocalDateTime sixMonthsAgo = LocalDateTime.now().minusMonths(6);

        pets.values().stream()
            .filter(pet -> {
                // Caso A: La mascota nunca ha tenido citas
                if (pet.getAppointments().isEmpty()) return true;

                // Caso B: Buscamos si existe alguna cita en los últimos 6 meses
                boolean tieneCitaReciente = pet.getAppointments().stream()
                        .anyMatch(a -> a.getDateTime().isAfter(sixMonthsAgo));

                // Si NO tiene ninguna cita reciente, está en retraso (El filter solo deja pasar los true por ende se invierte el boolean)
                return !tieneCitaReciente;
            })
            .forEach(pet -> {
                System.out.println("Pet: " + pet.getName());
                System.out.println("Owner: " + pet.getOwnerName());
                
                // Opcional: Mostrar la fecha de su última visita si existe
                pet.getAppointments().stream()
                    .map(a -> a.getDateTime())
                    .max(LocalDateTime::compareTo) // Buscamos la fecha más reciente
                    .ifPresentOrElse(
                        last -> System.out.println("Last visit: " + last),
                        () -> System.out.println("Last visit: NEVER")
                    );
                    System.out.println("---------------------");
            });
    }
}