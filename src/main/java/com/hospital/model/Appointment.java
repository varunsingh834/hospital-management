package com.hospital.model;

import com.hospital.enums.AppointmentStatus;

import java.time.LocalDateTime;

/**
 * Represents an appointment linking patient, doctor, and slot.
 */
public class Appointment {
    private final String id;
    private final String patientId;
    private final String doctorId;
    private final String slotId;
    private final LocalDateTime createdAt;
    private AppointmentStatus status;

    public Appointment(String id, String patientId, String doctorId, String slotId) {
        this.id = id;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.slotId = slotId;
        this.createdAt = LocalDateTime.now();
        this.status = AppointmentStatus.SCHEDULED;
    }

    public String getId() { return id; }
    public String getPatientId() { return patientId; }
    public String getDoctorId() { return doctorId; }
    public String getSlotId() { return slotId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public AppointmentStatus getStatus() { return status; }

    public void setStatus(AppointmentStatus status) {
        this.status = status;
    }

    public boolean isScheduled() {
        return status == AppointmentStatus.SCHEDULED;
    }

    public boolean isCancelled() {
        return status == AppointmentStatus.CANCELLED;
    }

    public void cancel() {
        this.status = AppointmentStatus.CANCELLED;
    }

    public String toOutputString() {
        return id + " " + patientId + " " + doctorId + " " + slotId + " " + status;
    }

    @Override
    public String toString() {
        return String.format("Appointment{id='%s', patient='%s', doctor='%s', slot='%s', status=%s}",
                id, patientId, doctorId, slotId, status);
    }
}
