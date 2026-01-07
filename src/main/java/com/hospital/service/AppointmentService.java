package com.hospital.service;

import com.hospital.enums.AppointmentStatus;
import com.hospital.enums.ErrorCode;
import com.hospital.exception.HospitalException;
import com.hospital.model.Appointment;
import com.hospital.model.Slot;
import com.hospital.repository.AppointmentRepository;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for managing appointments.
 * 
 * Concurrency Handling:
 * - Slot booking is thread-safe via Slot.tryBook() which uses ReentrantLock
 * - This prevents double-booking when multiple patients try to book same slot
 */
public class AppointmentService {
    
    private final AppointmentRepository appointmentRepository;
    private final PatientService patientService;
    private final DoctorService doctorService;

    public AppointmentService(AppointmentRepository appointmentRepository,
                              PatientService patientService,
                              DoctorService doctorService) {
        this.appointmentRepository = appointmentRepository;
        this.patientService = patientService;
        this.doctorService = doctorService;
    }

    /**
     * Schedules an appointment for a patient with a doctor at a specific slot.
     * 
     * Thread-safe: Uses Slot's tryBook() which is protected by ReentrantLock.
     * If two patients try to book the same slot simultaneously, only one succeeds.
     * 
     * @param appointmentId Unique appointment ID
     * @param patientId Patient booking the appointment
     * @param doctorId Doctor for the appointment
     * @param slotId Time slot to book
     * @return Created appointment
     * @throws HospitalException if validation fails or slot unavailable
     */
    public Appointment scheduleAppointment(String appointmentId, String patientId, 
                                           String doctorId, String slotId) {
        // Validate appointment ID doesn't exist
        if (appointmentRepository.exists(appointmentId)) {
            throw new HospitalException(ErrorCode.APPOINTMENT_ALREADY_EXISTS);
        }
        
        // Validate patient exists
        if (!patientService.patientExists(patientId)) {
            throw new HospitalException(ErrorCode.PATIENT_NOT_FOUND);
        }
        
        // Validate doctor exists
        if (!doctorService.doctorExists(doctorId)) {
            throw new HospitalException(ErrorCode.DOCTOR_NOT_FOUND);
        }
        
        // Get the slot
        Slot slot = doctorService.getSlot(slotId);
        
        // Validate slot belongs to the doctor
        if (!slot.getDoctorId().equals(doctorId)) {
            throw new HospitalException(ErrorCode.SLOT_NOT_FOUND);
        }
        
        // Try to book the slot - THIS IS THE CRITICAL THREAD-SAFE OPERATION
        boolean booked = slot.tryBook(patientId, appointmentId);
        
        if (!booked) {
            throw new HospitalException(ErrorCode.SLOT_NOT_AVAILABLE);
        }
        
        // Create and save appointment
        Appointment appointment = new Appointment(appointmentId, patientId, doctorId, slotId);
        return appointmentRepository.save(appointment);
    }

    /**
     * Cancels an appointment and releases the slot.
     * 
     * @param appointmentId Appointment to cancel
     * @return Cancelled appointment
     */
    public Appointment cancelAppointment(String appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new HospitalException(ErrorCode.APPOINTMENT_NOT_FOUND));
        
        if (appointment.isCancelled()) {
            throw new HospitalException(ErrorCode.APPOINTMENT_ALREADY_CANCELLED);
        }
        
        // Release the slot
        Slot slot = doctorService.getSlot(appointment.getSlotId());
        slot.releaseByAppointment(appointmentId);
        
        // Update appointment status
        appointment.cancel();
        return appointmentRepository.save(appointment);
    }

    /**
     * Gets all scheduled (non-cancelled) appointment IDs for a doctor.
     */
    public List<String> getAppointmentsByDoctor(String doctorId) {
        if (!doctorService.doctorExists(doctorId)) {
            throw new HospitalException(ErrorCode.DOCTOR_NOT_FOUND);
        }
        
        return appointmentRepository.findByDoctorIdAndStatus(doctorId, AppointmentStatus.SCHEDULED)
                .stream()
                .map(Appointment::getId)
                .collect(Collectors.toList());
    }

    /**
     * Gets all scheduled appointments for a doctor (full objects).
     */
    public List<Appointment> getScheduledAppointmentsByDoctor(String doctorId) {
        if (!doctorService.doctorExists(doctorId)) {
            throw new HospitalException(ErrorCode.DOCTOR_NOT_FOUND);
        }
        
        return appointmentRepository.findByDoctorIdAndStatus(doctorId, AppointmentStatus.SCHEDULED);
    }

    /**
     * Gets appointments for a patient.
     */
    public List<Appointment> getAppointmentsByPatient(String patientId) {
        if (!patientService.patientExists(patientId)) {
            throw new HospitalException(ErrorCode.PATIENT_NOT_FOUND);
        }
        
        return appointmentRepository.findByPatientId(patientId);
    }

    public Appointment getAppointment(String appointmentId) {
        return appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new HospitalException(ErrorCode.APPOINTMENT_NOT_FOUND));
    }

    public boolean appointmentExists(String appointmentId) {
        return appointmentRepository.exists(appointmentId);
    }
}
