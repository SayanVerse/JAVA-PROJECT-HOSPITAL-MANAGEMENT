package hospital.controller;

import hospital.exceptions.RecordNotFoundException;
import hospital.model.Doctor;
import hospital.model.Patient;
import hospital.repository.DoctorRepository;
import hospital.repository.PatientRepository;
import java.util.List;


public class HospitalController {
    private final PatientRepository patients;
    private final DoctorRepository doctors;

    public HospitalController(PatientRepository patients, DoctorRepository doctors) {
        this.patients = patients;
        this.doctors = doctors;
    }

    public void addPatient(Patient patient) {
        patients.save(patient);
    }

    public List<Patient> getPatients() {
        return patients.findAll();
    }

    public Patient getPatient(int id) {
        return patients.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("Patient ID " + id + " was not found."));
    }

    public void updatePatient(int id, Patient patient) {
        patients.update(id, patient);
    }

    public void deletePatient(int id) {
        patients.delete(id);
    }

    public void addDoctor(Doctor doctor) {
        doctors.save(doctor);
    }

    public List<Doctor> getDoctors() {
        return doctors.findAll();
    }

    public Doctor getDoctor(int id) {
        return doctors.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("Doctor ID " + id + " was not found."));
    }

    public void updateDoctor(int id, Doctor doctor) {
        doctors.update(id, doctor);
    }

    public void deleteDoctor(int id) {
        doctors.delete(id);
    }
}
