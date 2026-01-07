package com.hospital.command;

public enum CommandType {
    // Patient commands
    ADD_PATIENT,
    GET_PATIENT,
    UPDATE_PATIENT,
    
    // Doctor commands
    ADD_DOCTOR,
    ASSIGN_DOCTOR,
    ADD_SLOT,
    GET_AVAILABLE_SLOTS,
    
    // Appointment commands
    SCHEDULE_APPOINTMENT,
    CANCEL_APPOINTMENT,
    GET_APPOINTMENTS_BY_DOCTOR
}
