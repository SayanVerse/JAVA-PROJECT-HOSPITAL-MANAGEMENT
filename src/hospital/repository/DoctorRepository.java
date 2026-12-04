package hospital.repository;

import hospital.model.Doctor;

public class DoctorRepository extends InMemoryRepository<Doctor, Integer> {
    public DoctorRepository() {
        super(Doctor::getId);
    }
}
