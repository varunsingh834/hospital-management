package com.hospital.service;

import com.hospital.enums.ErrorCode;
import com.hospital.exception.HospitalException;
import com.hospital.model.Patient;
import com.hospital.repository.PatientRepository;

import java.util.List;

public class PatientService {
    
    private final PatientRepository patientRepository;

    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    public Patient addPatient(String id, String name, int age) {
        if (patientRepository.exists(id)) {
            throw new HospitalException(ErrorCode.PATIENT_ALREADY_EXISTS);
        }
        
        Patient patient = new Patient(id, name, age);
        return patientRepository.save(patient);
    }

    public Patient getPatient(String id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new HospitalException(ErrorCode.PATIENT_NOT_FOUND));
    }

    public Patient updatePatient(String id, String name, int age) {
        Patient patient = getPatient(id);
        patient.setName(name);
        patient.setAge(age);
        return patientRepository.save(patient);
    }

    public void assignDoctor(String patientId, String doctorId) {
        Patient patient = getPatient(patientId);
        patient.setAssignedDoctorId(doctorId);
        patientRepository.save(patient);
    }

    public boolean patientExists(String id) {
        return patientRepository.exists(id);
    }

    public List<Patient> getAllPatients() {
        return patientRepository.findAll();
    }
}
