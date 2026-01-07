package com.hospital.enums;

public enum ErrorCode {
    // Patient errors
    PATIENT_ALREADY_EXISTS,
    PATIENT_NOT_FOUND,
    
    // Doctor errors
    DOCTOR_ALREADY_EXISTS,
    DOCTOR_NOT_FOUND,
    
    // Slot errors
    SLOT_ALREADY_EXISTS,
    SLOT_NOT_FOUND,
    SLOT_NOT_AVAILABLE,
    SLOT_ALREADY_BOOKED,
    
    // Appointment errors
    APPOINTMENT_ALREADY_EXISTS,
    APPOINTMENT_NOT_FOUND,
    APPOINTMENT_ALREADY_CANCELLED,
    
    // General errors
    INVALID_COMMAND,
    INVALID_DATETIME_FORMAT,
    INVALID_TIME_RANGE
}
