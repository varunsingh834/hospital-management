package com.hospital.repository;

import com.hospital.enums.AppointmentStatus;
import com.hospital.model.Appointment;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class AppointmentRepository {
    
    private final Map<String, Appointment> appointments = new ConcurrentHashMap<>();

    public Appointment save(Appointment appointment) {
        appointments.put(appointment.getId(), appointment);
        return appointment;
    }

    public Optional<Appointment> findById(String id) {
        return Optional.ofNullable(appointments.get(id));
    }

    public List<Appointment> findAll() {
        return new ArrayList<>(appointments.values());
    }

    public boolean exists(String id) {
        return appointments.containsKey(id);
    }

    public void delete(String id) {
        appointments.remove(id);
    }

    public List<Appointment> findByDoctorId(String doctorId) {
        return appointments.values().stream()
                .filter(a -> a.getDoctorId().equals(doctorId))
                .collect(Collectors.toList());
    }

    public List<Appointment> findByDoctorIdAndStatus(String doctorId, AppointmentStatus status) {
        return appointments.values().stream()
                .filter(a -> a.getDoctorId().equals(doctorId) && a.getStatus() == status)
                .collect(Collectors.toList());
    }

    public List<Appointment> findByPatientId(String patientId) {
        return appointments.values().stream()
                .filter(a -> a.getPatientId().equals(patientId))
                .collect(Collectors.toList());
    }

    public Optional<Appointment> findBySlotId(String slotId) {
        return appointments.values().stream()
                .filter(a -> a.getSlotId().equals(slotId) && a.isScheduled())
                .findFirst();
    }
}
