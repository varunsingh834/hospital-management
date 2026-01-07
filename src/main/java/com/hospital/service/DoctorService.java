package com.hospital.service;

import com.hospital.enums.ErrorCode;
import com.hospital.exception.HospitalException;
import com.hospital.model.Doctor;
import com.hospital.model.Slot;
import com.hospital.repository.DoctorRepository;
import com.hospital.repository.SlotRepository;

import java.time.LocalDateTime;
import java.util.List;

public class DoctorService {
    
    private final DoctorRepository doctorRepository;
    private final SlotRepository slotRepository;
    private final PatientService patientService;

    public DoctorService(DoctorRepository doctorRepository, 
                         SlotRepository slotRepository,
                         PatientService patientService) {
        this.doctorRepository = doctorRepository;
        this.slotRepository = slotRepository;
        this.patientService = patientService;
    }

    public Doctor addDoctor(String id, String name, String speciality) {
        if (doctorRepository.exists(id)) {
            throw new HospitalException(ErrorCode.DOCTOR_ALREADY_EXISTS);
        }
        
        Doctor doctor = new Doctor(id, name, speciality);
        return doctorRepository.save(doctor);
    }

    public Doctor getDoctor(String id) {
        return doctorRepository.findById(id)
                .orElseThrow(() -> new HospitalException(ErrorCode.DOCTOR_NOT_FOUND));
    }

    /**
     * Adds a time slot to a doctor's schedule.
     */
    public Slot addSlot(String slotId, String doctorId, LocalDateTime startTime, LocalDateTime endTime) {
        // Validate slot ID doesn't exist
        if (slotRepository.exists(slotId)) {
            throw new HospitalException(ErrorCode.SLOT_ALREADY_EXISTS);
        }
        
        // Validate doctor exists
        Doctor doctor = getDoctor(doctorId);
        
        // Validate time range
        if (!startTime.isBefore(endTime)) {
            throw new HospitalException(ErrorCode.INVALID_TIME_RANGE);
        }
        
        // Create and save slot
        Slot slot = new Slot(slotId, doctorId, startTime, endTime);
        slotRepository.save(slot);
        
        // Add slot to doctor
        doctor.addSlot(slot);
        doctorRepository.save(doctor);
        
        return slot;
    }

    /**
     * Gets a specific slot by ID.
     */
    public Slot getSlot(String slotId) {
        return slotRepository.findById(slotId)
                .orElseThrow(() -> new HospitalException(ErrorCode.SLOT_NOT_FOUND));
    }

    /**
     * Gets all available slots for a doctor.
     */
    public List<Slot> getAvailableSlots(String doctorId) {
        Doctor doctor = getDoctor(doctorId);
        return doctor.getAvailableSlots();
    }

    /**
     * Assigns a doctor to a patient.
     */
    public void assignDoctorToPatient(String patientId, String doctorId) {
        if (!patientService.patientExists(patientId)) {
            throw new HospitalException(ErrorCode.PATIENT_NOT_FOUND);
        }
        
        if (!doctorRepository.exists(doctorId)) {
            throw new HospitalException(ErrorCode.DOCTOR_NOT_FOUND);
        }
        
        patientService.assignDoctor(patientId, doctorId);
    }

    public boolean doctorExists(String id) {
        return doctorRepository.exists(id);
    }

    public boolean slotExists(String slotId) {
        return slotRepository.exists(slotId);
    }

    public List<Doctor> getAllDoctors() {
        return doctorRepository.findAll();
    }
}
