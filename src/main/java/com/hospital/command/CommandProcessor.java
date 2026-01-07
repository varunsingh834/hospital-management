package com.hospital.command;

import com.hospital.enums.ErrorCode;
import com.hospital.exception.HospitalException;
import com.hospital.model.Appointment;
import com.hospital.model.Patient;
import com.hospital.model.Slot;
import com.hospital.service.AppointmentService;
import com.hospital.service.DoctorService;
import com.hospital.service.PatientService;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Processes commands from input and returns output strings.
 */
public class CommandProcessor {
    
    private static final String OK = "OK";
    private static final String NONE = "NONE";
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    
    private final PatientService patientService;
    private final DoctorService doctorService;
    private final AppointmentService appointmentService;

    public CommandProcessor(PatientService patientService, 
                            DoctorService doctorService,
                            AppointmentService appointmentService) {
        this.patientService = patientService;
        this.doctorService = doctorService;
        this.appointmentService = appointmentService;
    }

    public String processCommand(String commandLine) {
        if (commandLine == null || commandLine.trim().isEmpty()) {
            return ErrorCode.INVALID_COMMAND.name();
        }
        
        String[] parts = commandLine.trim().split("\\s+");
        if (parts.length == 0) {
            return ErrorCode.INVALID_COMMAND.name();
        }
        
        String commandStr = parts[0];
        
        try {
            CommandType commandType = parseCommandType(commandStr);
            return executeCommand(commandType, parts);
        } catch (HospitalException e) {
            return e.getErrorMessage();
        } catch (Exception e) {
            return ErrorCode.INVALID_COMMAND.name();
        }
    }

    private CommandType parseCommandType(String commandStr) {
        try {
            return CommandType.valueOf(commandStr);
        } catch (IllegalArgumentException e) {
            throw new HospitalException(ErrorCode.INVALID_COMMAND);
        }
    }

    private String executeCommand(CommandType commandType, String[] parts) {
        switch (commandType) {
            case ADD_PATIENT:
                return handleAddPatient(parts);
            case GET_PATIENT:
                return handleGetPatient(parts);
            case UPDATE_PATIENT:
                return handleUpdatePatient(parts);
            case ADD_DOCTOR:
                return handleAddDoctor(parts);
            case ASSIGN_DOCTOR:
                return handleAssignDoctor(parts);
            case ADD_SLOT:
                return handleAddSlot(parts);
            case GET_AVAILABLE_SLOTS:
                return handleGetAvailableSlots(parts);
            case SCHEDULE_APPOINTMENT:
                return handleScheduleAppointment(parts);
            case CANCEL_APPOINTMENT:
                return handleCancelAppointment(parts);
            case GET_APPOINTMENTS_BY_DOCTOR:
                return handleGetAppointmentsByDoctor(parts);
            default:
                return ErrorCode.INVALID_COMMAND.name();
        }
    }

    /**
     * ADD_PATIENT <patient_id> <name> <age>
     */
    private String handleAddPatient(String[] parts) {
        if (parts.length != 4) {
            throw new HospitalException(ErrorCode.INVALID_COMMAND);
        }
        
        String patientId = parts[1];
        String name = parts[2];
        int age = parseAge(parts[3]);
        
        patientService.addPatient(patientId, name, age);
        return OK;
    }

    /**
     * GET_PATIENT <patient_id>
     */
    private String handleGetPatient(String[] parts) {
        if (parts.length != 2) {
            throw new HospitalException(ErrorCode.INVALID_COMMAND);
        }
        
        String patientId = parts[1];
        Patient patient = patientService.getPatient(patientId);
        return patient.toOutputString();
    }

    /**
     * UPDATE_PATIENT <patient_id> <name> <age>
     */
    private String handleUpdatePatient(String[] parts) {
        if (parts.length != 4) {
            throw new HospitalException(ErrorCode.INVALID_COMMAND);
        }
        
        String patientId = parts[1];
        String name = parts[2];
        int age = parseAge(parts[3]);
        
        patientService.updatePatient(patientId, name, age);
        return OK;
    }

    /**
     * ADD_DOCTOR <doctor_id> <name> <speciality>
     */
    private String handleAddDoctor(String[] parts) {
        if (parts.length != 4) {
            throw new HospitalException(ErrorCode.INVALID_COMMAND);
        }
        
        String doctorId = parts[1];
        String name = parts[2];
        String speciality = parts[3];
        
        doctorService.addDoctor(doctorId, name, speciality);
        return OK;
    }

    /**
     * ASSIGN_DOCTOR <patient_id> <doctor_id>
     */
    private String handleAssignDoctor(String[] parts) {
        if (parts.length != 3) {
            throw new HospitalException(ErrorCode.INVALID_COMMAND);
        }
        
        String patientId = parts[1];
        String doctorId = parts[2];
        
        doctorService.assignDoctorToPatient(patientId, doctorId);
        return OK;
    }

    /**
     * ADD_SLOT <slot_id> <doctor_id> <start_time> <end_time>
     */
    private String handleAddSlot(String[] parts) {
        if (parts.length != 5) {
            throw new HospitalException(ErrorCode.INVALID_COMMAND);
        }
        
        String slotId = parts[1];
        String doctorId = parts[2];
        LocalDateTime startTime = parseDateTime(parts[3]);
        LocalDateTime endTime = parseDateTime(parts[4]);
        
        doctorService.addSlot(slotId, doctorId, startTime, endTime);
        return OK;
    }

    /**
     * GET_AVAILABLE_SLOTS <doctor_id>
     * Output: space-separated slot IDs or NONE
     */
    private String handleGetAvailableSlots(String[] parts) {
        if (parts.length != 2) {
            throw new HospitalException(ErrorCode.INVALID_COMMAND);
        }
        
        String doctorId = parts[1];
        List<Slot> slots = doctorService.getAvailableSlots(doctorId);
        
        if (slots.isEmpty()) {
            return NONE;
        }
        
        return slots.stream()
                .map(Slot::getId)
                .collect(Collectors.joining(" "));
    }

    /**
     * SCHEDULE_APPOINTMENT <appointment_id> <patient_id> <doctor_id> <slot_id>
     */
    private String handleScheduleAppointment(String[] parts) {
        if (parts.length != 5) {
            throw new HospitalException(ErrorCode.INVALID_COMMAND);
        }
        
        String appointmentId = parts[1];
        String patientId = parts[2];
        String doctorId = parts[3];
        String slotId = parts[4];
        
        appointmentService.scheduleAppointment(appointmentId, patientId, doctorId, slotId);
        return OK;
    }

    /**
     * CANCEL_APPOINTMENT <appointment_id>
     */
    private String handleCancelAppointment(String[] parts) {
        if (parts.length != 2) {
            throw new HospitalException(ErrorCode.INVALID_COMMAND);
        }
        
        String appointmentId = parts[1];
        appointmentService.cancelAppointment(appointmentId);
        return OK;
    }

    /**
     * GET_APPOINTMENTS_BY_DOCTOR <doctor_id>
     * Output: space-separated appointment IDs or NONE
     */
    private String handleGetAppointmentsByDoctor(String[] parts) {
        if (parts.length != 2) {
            throw new HospitalException(ErrorCode.INVALID_COMMAND);
        }
        
        String doctorId = parts[1];
        List<String> appointmentIds = appointmentService.getAppointmentsByDoctor(doctorId);
        
        if (appointmentIds.isEmpty()) {
            return NONE;
        }
        
        return String.join(" ", appointmentIds);
    }

    private int parseAge(String ageStr) {
        try {
            return Integer.parseInt(ageStr);
        } catch (NumberFormatException e) {
            throw new HospitalException(ErrorCode.INVALID_COMMAND);
        }
    }

    private LocalDateTime parseDateTime(String dateTimeStr) {
        try {
            return LocalDateTime.parse(dateTimeStr, DATE_TIME_FORMATTER);
        } catch (DateTimeParseException e) {
            throw new HospitalException(ErrorCode.INVALID_DATETIME_FORMAT);
        }
    }
}
