package hospital.view;

import hospital.controller.HospitalController;
import hospital.model.Doctor;
import hospital.model.Patient;
import java.util.List;
import java.util.Scanner;

/** Console user interface; it never accesses repositories directly. */
public class ConsoleView {
    private final HospitalController controller;
    private final Scanner input;

    public ConsoleView(HospitalController controller, Scanner input) {
        this.controller = controller;
        this.input = input;
    }

    public void start() {
        boolean running = true;
        System.out.println("========================================");
        System.out.println(" HOSPITAL MANAGEMENT SYSTEM ");
        System.out.println("========================================");
        while (running) {
            System.out.println("\n1. Patient Management\n2. Doctor Management\n0. Exit");
            int choice = readInt("Choose: ");
            try {
                switch (choice) {
                    case 1 -> patientMenu();
                    case 2 -> doctorMenu();
                    case 0 -> {
                        running = false;
                        System.out.println("Thank you. Application closed.");
                    }
                    default -> System.out.println("Please select 0, 1 or 2.");
                }
            } catch (RuntimeException ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }

    private void patientMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- PATIENT MENU ---\n1. Add\n2. View all\n3. Search by ID\n4. Update\n5. Delete\n0. Back");
            int choice = readInt("Choose: ");
            try {
                switch (choice) {
                    case 1 -> addPatient();
                    case 2 -> showPatients(controller.getPatients());
                    case 3 -> System.out.println(controller.getPatient(readInt("Patient ID: ")).summary());
                    case 4 -> updatePatient();
                    case 5 -> {
                        controller.deletePatient(readInt("Patient ID to delete: "));
                        System.out.println("Patient deleted.");
                    }
                    case 0 -> back = true;
                    default -> System.out.println("Invalid menu choice.");
                }
            } catch (RuntimeException ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }

    private void doctorMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- DOCTOR MENU ---\n1. Add\n2. View all\n3. Search by ID\n4. Update\n5. Delete\n0. Back");
            int choice = readInt("Choose: ");
            try {
                switch (choice) {
                    case 1 -> addDoctor();
                    case 2 -> showDoctors(controller.getDoctors());
                    case 3 -> System.out.println(controller.getDoctor(readInt("Doctor ID: ")).summary());
                    case 4 -> updateDoctor();
                    case 5 -> {
                        controller.deleteDoctor(readInt("Doctor ID to delete: "));
                        System.out.println("Doctor deleted.");
                    }
                    case 0 -> back = true;
                    default -> System.out.println("Invalid menu choice.");
                }
            } catch (RuntimeException ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }

    private void addPatient() {
        int id = readInt("ID: ");
        String name = readText("Name: ");
        int age = readInt("Age: ");
        String phone = readText("10-digit phone: ");
        String ailment = readText("Ailment: ");
        String blood = readText("Blood group: ");
        controller.addPatient(new Patient(id, name, age, phone, ailment, blood));
        System.out.println("Patient added successfully.");
    }

    private void updatePatient() {
        int id = readInt("Existing patient ID: ");
        System.out.println("Current: " + controller.getPatient(id).summary());
        String name = readText("New name: ");
        int age = readInt("New age: ");
        String phone = readText("New 10-digit phone: ");
        String ailment = readText("New ailment: ");
        String blood = readText("New blood group: ");
        controller.updatePatient(id, new Patient(id, name, age, phone, ailment, blood));
        System.out.println("Patient updated successfully.");
    }

    private void addDoctor() {
        int id = readInt("ID: ");
        String name = readText("Name: ");
        int age = readInt("Age: ");
        String phone = readText("10-digit phone: ");
        String specialization = readText("Specialization: ");
        String room = readText("Room: ");
        controller.addDoctor(new Doctor(id, name, age, phone, specialization, room));
        System.out.println("Doctor added successfully.");
    }

    private void updateDoctor() {
        int id = readInt("Existing doctor ID: ");
        System.out.println("Current: " + controller.getDoctor(id).summary());
        String name = readText("New name: ");
        int age = readInt("New age: ");
        String phone = readText("New 10-digit phone: ");
        String specialization = readText("New specialization: ");
        String room = readText("New room: ");
        controller.updateDoctor(id, new Doctor(id, name, age, phone, specialization, room));
        System.out.println("Doctor updated successfully.");
    }

    private void showPatients(List<Patient> patients) {
        if (patients.isEmpty()) {
            System.out.println("No patient records.");
            return;
        }
        patients.forEach(patient -> System.out.println(patient.summary()));
    }

    private void showDoctors(List<Doctor> doctors) {
        if (doctors.isEmpty()) {
            System.out.println("No doctor records.");
            return;
        }
        doctors.forEach(doctor -> System.out.println(doctor.summary()));
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = input.nextLine().trim();
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException ex) {
                System.out.println("Enter a valid whole number.");
            }
        }
    }

    private String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = input.nextLine().trim();
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("This field cannot be blank.");
        }
    }
}
