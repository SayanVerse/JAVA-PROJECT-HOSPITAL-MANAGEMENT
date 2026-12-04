package hospital.repository;

import hospital.model.Patient;

public class PatientRepository extends InMemoryRepository<Patient, Integer> {
    public PatientRepository() {
        super(Patient::getId);
    }
}
