package com.hospital.repository;

import com.hospital.model.Patient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class PatientRepository {
    
    private final Map<String, Patient> patients = new ConcurrentHashMap<>();

    public Patient save(Patient patient) {
        patients.put(patient.getId(), patient);
        return patient;
    }

    public Optional<Patient> findById(String id) {
        return Optional.ofNullable(patients.get(id));
    }

    public List<Patient> findAll() {
        return new ArrayList<>(patients.values());
    }

    public boolean exists(String id) {
        return patients.containsKey(id);
    }

    public void delete(String id) {
        patients.remove(id);
    }
}
