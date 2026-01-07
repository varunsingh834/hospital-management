package com.hospital.repository;

import com.hospital.model.Doctor;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class DoctorRepository {
    
    private final Map<String, Doctor> doctors = new ConcurrentHashMap<>();

    public Doctor save(Doctor doctor) {
        doctors.put(doctor.getId(), doctor);
        return doctor;
    }

    public Optional<Doctor> findById(String id) {
        return Optional.ofNullable(doctors.get(id));
    }

    public List<Doctor> findAll() {
        return new ArrayList<>(doctors.values());
    }

    public boolean exists(String id) {
        return doctors.containsKey(id);
    }

    public void delete(String id) {
        doctors.remove(id);
    }
}
