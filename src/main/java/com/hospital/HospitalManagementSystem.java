package com.hospital;

import com.hospital.command.CommandProcessor;
import com.hospital.repository.AppointmentRepository;
import com.hospital.repository.DoctorRepository;
import com.hospital.repository.PatientRepository;
import com.hospital.repository.SlotRepository;
import com.hospital.service.AppointmentService;
import com.hospital.service.DoctorService;
import com.hospital.service.PatientService;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

/**
 * Main application class for Hospital Management System.
 * Reads commands from standard input and prints outputs to standard output.
 */
public class HospitalManagementSystem {
    
    private final CommandProcessor commandProcessor;

    public HospitalManagementSystem() {
        // Initialize repositories
        PatientRepository patientRepository = new PatientRepository();
        DoctorRepository doctorRepository = new DoctorRepository();
        SlotRepository slotRepository = new SlotRepository();
        AppointmentRepository appointmentRepository = new AppointmentRepository();

        // Initialize services with dependency injection
        PatientService patientService = new PatientService(patientRepository);
        DoctorService doctorService = new DoctorService(doctorRepository, slotRepository, patientService);
        AppointmentService appointmentService = new AppointmentService(
            appointmentRepository, patientService, doctorService
        );

        // Initialize command processor
        this.commandProcessor = new CommandProcessor(patientService, doctorService, appointmentService);
    }

    public String processCommand(String command) {
        return commandProcessor.processCommand(command);
    }

    public void run() throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        String line;
        
        while ((line = reader.readLine()) != null) {
            if (line.trim().isEmpty()) {
                continue;
            }
            String output = processCommand(line);
            System.out.println(output);
        }
    }

    public static void main(String[] args) throws IOException {
        HospitalManagementSystem system = new HospitalManagementSystem();
        system.run();
    }
}
