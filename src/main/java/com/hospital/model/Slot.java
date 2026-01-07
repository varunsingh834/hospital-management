package com.hospital.model;

import com.hospital.enums.SlotStatus;

import java.time.LocalDateTime;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Represents a time slot for a doctor.
 * Thread-safe booking operations to prevent double-booking.
 * 
 * Key Concurrency Consideration:
 * - Multiple patients might try to book the same slot simultaneously
 * - We use ReentrantLock for fine-grained locking (better than synchronized on entire object)
 * - Check-then-act is atomic within the lock
 */
public class Slot {
    private final String id;
    private final String doctorId;
    private final LocalDateTime startTime;
    private final LocalDateTime endTime;
    
    private volatile SlotStatus status;
    private volatile String bookedPatientId;
    private volatile String appointmentId;
    
    // Fine-grained lock for this slot only
    private final ReentrantLock bookingLock = new ReentrantLock();

    public Slot(String id, String doctorId, LocalDateTime startTime, LocalDateTime endTime) {
        this.id = id;
        this.doctorId = doctorId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = SlotStatus.AVAILABLE;
        this.bookedPatientId = null;
        this.appointmentId = null;
    }

    // Getters
    public String getId() { return id; }
    public String getDoctorId() { return doctorId; }
    public LocalDateTime getStartTime() { return startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public SlotStatus getStatus() { return status; }
    public String getBookedPatientId() { return bookedPatientId; }
    public String getAppointmentId() { return appointmentId; }

    /**
     * Attempts to book this slot for a patient.
     * Thread-safe: uses lock to ensure atomic check-and-book.
     * 
     * @param patientId Patient attempting to book
     * @param appointmentId Appointment ID for this booking
     * @return true if booking successful, false if slot not available
     */
    public boolean tryBook(String patientId, String appointmentId) {
        bookingLock.lock();
        try {
            if (status != SlotStatus.AVAILABLE) {
                return false;
            }
            
            // Atomic booking
            this.status = SlotStatus.BOOKED;
            this.bookedPatientId = patientId;
            this.appointmentId = appointmentId;
            return true;
        } finally {
            bookingLock.unlock();
        }
    }

    /**
     * Releases a booked slot (when appointment is cancelled).
     * Thread-safe operation.
     * 
     * @param patientId Patient who had booked (for validation)
     * @return true if released successfully
     */
    public boolean release(String patientId) {
        bookingLock.lock();
        try {
            if (status != SlotStatus.BOOKED) {
                return false;
            }
            if (bookedPatientId == null || !bookedPatientId.equals(patientId)) {
                return false;
            }
            
            this.status = SlotStatus.AVAILABLE;
            this.bookedPatientId = null;
            this.appointmentId = null;
            return true;
        } finally {
            bookingLock.unlock();
        }
    }

    /**
     * Releases slot by appointment ID (alternative release method).
     */
    public boolean releaseByAppointment(String appointmentId) {
        bookingLock.lock();
        try {
            if (status != SlotStatus.BOOKED) {
                return false;
            }
            if (this.appointmentId == null || !this.appointmentId.equals(appointmentId)) {
                return false;
            }
            
            this.status = SlotStatus.AVAILABLE;
            this.bookedPatientId = null;
            this.appointmentId = null;
            return true;
        } finally {
            bookingLock.unlock();
        }
    }

    /**
     * Blocks a slot (e.g., doctor unavailable).
     */
    public boolean block() {
        bookingLock.lock();
        try {
            if (status != SlotStatus.AVAILABLE) {
                return false;
            }
            this.status = SlotStatus.BLOCKED;
            return true;
        } finally {
            bookingLock.unlock();
        }
    }

    /**
     * Unblocks a previously blocked slot.
     */
    public boolean unblock() {
        bookingLock.lock();
        try {
            if (status != SlotStatus.BLOCKED) {
                return false;
            }
            this.status = SlotStatus.AVAILABLE;
            return true;
        } finally {
            bookingLock.unlock();
        }
    }

    public boolean isAvailable() {
        return status == SlotStatus.AVAILABLE;
    }

    public boolean isBooked() {
        return status == SlotStatus.BOOKED;
    }

    /**
     * Output format: <slot_id> <start_time> <end_time> <status>
     */
    public String toOutputString() {
        return id + " " + startTime + " " + endTime + " " + status;
    }

    @Override
    public String toString() {
        return String.format("Slot{id='%s', doctor='%s', time=%s-%s, status=%s, patient='%s'}",
                id, doctorId, startTime, endTime, status, bookedPatientId);
    }
}
