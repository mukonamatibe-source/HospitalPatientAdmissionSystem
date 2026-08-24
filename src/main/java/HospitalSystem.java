import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Scanner;

public class HospitalSystem {
    private static ArrayList<Patient> patients = new ArrayList<>();
    private static String[] beds = new String[20];
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        initializeBeds();
        int choice;
        do {
            showMenu();
            choice = getValidIntInput("Enter choice: ");
            switch (choice) {
                case 1: registerPatient(); break;
                case 2: searchPatient(); break;
                case 3: updatePatient(); break;
                case 4: deletePatient(); break;
                case 5: displayAllPatients(); break;
                case 6: manageBedsMenu(); break;
                case 7: generateReports(); break;
                case 8: sortPatients(); break;
                case 9: System.out.println("Exiting system."); break;
                default: System.out.println("Invalid option.");
            }
        } while (choice != 9);
    }

    private static void initializeBeds() {
        for (int i = 0; i < beds.length; i++) {
            beds[i] = "Available";
        }
    }

    private static void showMenu() {
        System.out.println("\n--- MediCare Hospital System ---");
        System.out.println("1. Register Patient");
        System.out.println("2. Search Patient by ID");
        System.out.println("3. Update Patient Details");
        System.out.println("4. Delete Patient");
        System.out.println("5. Display All Patients");
        System.out.println("6. Bed Management");
        System.out.println("7. Generate Reports");
        System.out.println("8. Sort Patients by Surname");
        System.out.println("9. Exit");
    }

    public static boolean registerPatientData(String id, String fname, String lname, int age, String gender, String condition, PatientCategory category) {
        if (findPatientById(id) != null) {
            return false; // Prevent duplicate IDs
        }
        if (category == PatientCategory.INPATIENT) {
            patients.add(new Inpatient(id, fname, lname, age, gender, condition, category, "Ward 1", null));
        } else {
            patients.add(new Patient(id, fname, lname, age, gender, condition, category));
        }
        return true;
    }

    private static void registerPatient() {
        System.out.print("Enter Patient ID: ");
        String id = scanner.nextLine();
        System.out.print("Enter First Name: ");
        String fname = scanner.nextLine();
        System.out.print("Enter Last Name: ");
        String lname = scanner.nextLine();
        int age = getValidIntInput("Enter Age: ");
        System.out.print("Enter Gender: ");
        String gender = scanner.nextLine();
        System.out.print("Enter Condition: ");
        String condition = scanner.nextLine();

        System.out.println("1. Inpatient, 2. Outpatient, 3. Emergency");
        int catChoice = getValidIntInput("Select Category: ");
        PatientCategory cat = (catChoice == 1) ? PatientCategory.INPATIENT : (catChoice == 3) ? PatientCategory.EMERGENCY : PatientCategory.OUTPATIENT;

        if (registerPatientData(id, fname, lname, age, gender, condition, cat)) {
            System.out.println("Patient registered successfully.");
        } else {
            System.out.println("Error: Patient ID already exists.");
        }
    }

    private static void searchPatient() {
        System.out.print("Enter Patient ID: ");
        String id = scanner.nextLine();
        Patient p = findPatientById(id);
        if (p != null) p.displayDetails();
        else System.out.println("Patient not found.");
    }

    private static void updatePatient() {
        System.out.print("Enter ID of patient to update: ");
        String id = scanner.nextLine();
        Patient p = findPatientById(id);
        if (p == null) {
            System.out.println("Patient not found.");
            return;
        }
        System.out.print("New First Name: ");
        p.setFirstName(scanner.nextLine());
        System.out.print("New Last Name: ");
        p.setLastName(scanner.nextLine());
        p.setAge(getValidIntInput("New Age: "));
        scanner.nextLine();
        System.out.print("New Condition: ");
        p.setMedicalCondition(scanner.nextLine());
        System.out.println("Updated successfully.");
    }

    private static void deletePatient() {
        System.out.print("Enter ID to delete: ");
        String id = scanner.nextLine();
        Patient p = findPatientById(id);
        if (p != null) {
            if (p instanceof Inpatient && ((Inpatient) p).getBedNumber() != null) {
                releaseBedByName(((Inpatient) p).getBedNumber());
            }
            patients.remove(p);
            System.out.println("Patient deleted.");
        } else {
            System.out.println("Patient not found.");
        }
    }

    private static void displayAllPatients() {
        for (Patient p : patients) {
            p.displayDetails();
        }
    }

    private static void manageBedsMenu() {
        System.out.println("1. Allocate Bed\n2. Release Bed\n3. View Beds");
        int choice = getValidIntInput("Choice: ");
        if (choice == 1) allocateBed();
        else if (choice == 2) releaseBedUI();
        else displayBedStatus();
    }

    public static boolean allocateBedToPatient(String patientId, String bedId) {
        Patient p = findPatientById(patientId);
        if (p == null || p.getCategory() != PatientCategory.INPATIENT) return false;
        
        int index = getBedIndex(bedId);
        if (index == -1 || !beds[index].equals("Available")) return false;

        Inpatient ip = (Inpatient) p;
        if (ip.getBedNumber() != null) return false; // Already has a bed

        beds[index] = patientId;
        ip.setBedNumber(bedId);
        return true;
    }

    private static void allocateBed() {
        System.out.print("Enter Inpatient ID: ");
        String id = scanner.nextLine();
        System.out.print("Enter Bed ID (e.g., B01): ");
        String bedId = scanner.nextLine().toUpperCase();

        if (allocateBedToPatient(id, bedId)) {
            System.out.println("Bed allocated successfully.");
        } else {
            System.out.println("Allocation failed. Check if patient is an inpatient, ID is valid, or bed is free.");
        }
    }

    public static boolean releaseBedForPatient(String patientId) {
        Patient p = findPatientById(patientId);
        if (p instanceof Inpatient) {
            Inpatient ip = (Inpatient) p;
            if (ip.getBedNumber() != null) {
                releaseBedByName(ip.getBedNumber());
                ip.setBedNumber(null);
                return true;
            }
        }
        return false;
    }

    private static void releaseBedUI() {
        System.out.print("Enter Inpatient ID to release bed: ");
        if (releaseBedForPatient(scanner.nextLine())) {
            System.out.println("Bed released.");
        } else {
            System.out.println("Failed to release bed.");
        }
    }

    private static void releaseBedByName(String bedName) {
        int index = getBedIndex(bedName);
        if (index != -1) beds[index] = "Available";
    }

    private static void displayBedStatus() {
        for (int i = 0; i < beds.length; i++) {
            System.out.print(String.format("B%02d[%s] ", (i + 1), beds[i].equals("Available") ? "A" : "O"));
        }
        System.out.println();
    }

    private static void generateReports() {
        int occupied = 0;
        for (String b : beds) if (!b.equals("Available")) occupied++;
        System.out.println("Total Patients: " + patients.size());
        System.out.println("Occupied Beds: " + occupied + "/20");
        System.out.printf("Occupancy: %.2f%%\n", ((double) occupied / 20) * 100);
    }

    private static void sortPatients() {
        patients.sort(Comparator.comparing(Patient::getLastName));
        System.out.println("Patients sorted by surname.");
        displayAllPatients();
    }

    public static Patient findPatientById(String id) {
        for (Patient p : patients) {
            if (p.getPatientId().equalsIgnoreCase(id)) return p;
        }
        return null;
    }

    private static int getBedIndex(String bedName) {
        try {
            int num = Integer.parseInt(bedName.substring(1)) - 1;
            return (num >= 0 && num < 20) ? num : -1;
        } catch (Exception e) {
            return -1;
        }
    }

    private static int getValidIntInput(String prompt) {
        System.out.print(prompt);
        while (!scanner.hasNextInt()) {
            scanner.next();
            System.out.print(prompt);
        }
        int val = scanner.nextInt();
        scanner.nextLine();
        return val;
    }
}