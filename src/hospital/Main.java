package hospital;

import hospital.controller.HospitalController;
import hospital.repository.*;
import hospital.view.ConsoleView;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        PatientRepository patientRepository = new PatientRepository();
        DoctorRepository doctorRepository = new DoctorRepository();
        HospitalController controller = new HospitalController(patientRepository, doctorRepository);
        try (Scanner scanner = new Scanner(System.in)) {
            new ConsoleView(controller, scanner).start();
        }
    }
}