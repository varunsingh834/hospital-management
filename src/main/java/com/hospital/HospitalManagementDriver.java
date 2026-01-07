package com.hospital;

import com.hospital.command.CommandProcessor;
import com.hospital.repository.AppointmentRepository;
import com.hospital.repository.DoctorRepository;
import com.hospital.repository.PatientRepository;
import com.hospital.repository.SlotRepository;
import com.hospital.service.AppointmentService;
import com.hospital.service.DoctorService;
import com.hospital.service.PatientService;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Driver class demonstrating Hospital Management System with:
 * - Fixed slots assigned to doctors
 * - Thread-safe concurrent booking
 * - All edge cases
 */
public class HospitalManagementDriver {

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=".repeat(70));
        System.out.println("HOSPITAL MANAGEMENT SYSTEM v2 - WITH SLOTS & CONCURRENCY");
        System.out.println("=".repeat(70));

        // ============ BASIC FUNCTIONALITY TESTS ============
        System.out.println("\n--- BASIC FUNCTIONALITY TESTS ---\n");
        
        HospitalManagementSystem system = new HospitalManagementSystem();

        // Patient Management
        System.out.println("=== Patient Management ===");
        runTest(system, "ADD_PATIENT P1 Alice 30", "OK");
        runTest(system, "ADD_PATIENT P2 Bob 25", "OK");
        runTest(system, "GET_PATIENT P1", "P1 Alice 30");
        runTest(system, "UPDATE_PATIENT P1 Alice 31", "OK");
        runTest(system, "GET_PATIENT P1", "P1 Alice 31");
        runTest(system, "ADD_PATIENT P1 Duplicate 40", "PATIENT_ALREADY_EXISTS");
        runTest(system, "GET_PATIENT P99", "PATIENT_NOT_FOUND");

        // Doctor Management
        System.out.println("\n=== Doctor Management ===");
        runTest(system, "ADD_DOCTOR D1 Dr.Smith Cardiology", "OK");
        runTest(system, "ADD_DOCTOR D2 Dr.Jones Neurology", "OK");
        runTest(system, "ADD_DOCTOR D1 Dr.Duplicate Oncology", "DOCTOR_ALREADY_EXISTS");
        runTest(system, "ASSIGN_DOCTOR P1 D1", "OK");
        runTest(system, "ASSIGN_DOCTOR P99 D1", "PATIENT_NOT_FOUND");
        runTest(system, "ASSIGN_DOCTOR P1 D99", "DOCTOR_NOT_FOUND");

        // Slot Management
        System.out.println("\n=== Slot Management ===");
        runTest(system, "ADD_SLOT S1 D1 2025-08-15T09:00 2025-08-15T09:30", "OK");
        runTest(system, "ADD_SLOT S2 D1 2025-08-15T09:30 2025-08-15T10:00", "OK");
        runTest(system, "ADD_SLOT S3 D1 2025-08-15T10:00 2025-08-15T10:30", "OK");
        runTest(system, "ADD_SLOT S4 D2 2025-08-15T09:00 2025-08-15T09:30", "OK");
        runTest(system, "ADD_SLOT S1 D1 2025-08-15T11:00 2025-08-15T11:30", "SLOT_ALREADY_EXISTS");
        runTest(system, "ADD_SLOT S5 D99 2025-08-15T11:00 2025-08-15T11:30", "DOCTOR_NOT_FOUND");
        runTest(system, "GET_AVAILABLE_SLOTS D1", "S1 S2 S3");
        runTest(system, "GET_AVAILABLE_SLOTS D2", "S4");
        runTest(system, "GET_AVAILABLE_SLOTS D99", "DOCTOR_NOT_FOUND");

        // Appointment Management with Slots
        System.out.println("\n=== Appointment Management (Slot-based) ===");
        runTest(system, "SCHEDULE_APPOINTMENT A1 P1 D1 S1", "OK");
        runTest(system, "GET_AVAILABLE_SLOTS D1", "S2 S3");  // S1 now booked
        runTest(system, "GET_APPOINTMENTS_BY_DOCTOR D1", "A1");
        runTest(system, "SCHEDULE_APPOINTMENT A2 P2 D1 S1", "SLOT_NOT_AVAILABLE");  // S1 already booked
        runTest(system, "SCHEDULE_APPOINTMENT A2 P2 D1 S2", "OK");
        runTest(system, "GET_APPOINTMENTS_BY_DOCTOR D1", "A1 A2");
        runTest(system, "GET_AVAILABLE_SLOTS D1", "S3");  // S1, S2 booked

        // Cancel and rebook
        System.out.println("\n=== Cancel and Rebook ===");
        runTest(system, "CANCEL_APPOINTMENT A1", "OK");
        runTest(system, "GET_AVAILABLE_SLOTS D1", "S1 S3");  // S1 released
        runTest(system, "GET_APPOINTMENTS_BY_DOCTOR D1", "A2");  // A1 cancelled
        runTest(system, "SCHEDULE_APPOINTMENT A3 P1 D1 S1", "OK");  // Can book S1 again
        runTest(system, "GET_APPOINTMENTS_BY_DOCTOR D1", "A2 A3");

        // Error cases
        System.out.println("\n=== Error Cases ===");
        runTest(system, "SCHEDULE_APPOINTMENT A1 P1 D1 S3", "APPOINTMENT_ALREADY_EXISTS");
        runTest(system, "SCHEDULE_APPOINTMENT A4 P99 D1 S3", "PATIENT_NOT_FOUND");
        runTest(system, "SCHEDULE_APPOINTMENT A4 P1 D99 S3", "DOCTOR_NOT_FOUND");
        runTest(system, "SCHEDULE_APPOINTMENT A4 P1 D1 S99", "SLOT_NOT_FOUND");
        runTest(system, "CANCEL_APPOINTMENT A99", "APPOINTMENT_NOT_FOUND");
        runTest(system, "CANCEL_APPOINTMENT A1", "APPOINTMENT_ALREADY_CANCELLED");

        // Doctor with no appointments
        System.out.println("\n=== Doctor with No Appointments ===");
        runTest(system, "ADD_DOCTOR D3 Dr.Brown Dermatology", "OK");
        runTest(system, "GET_APPOINTMENTS_BY_DOCTOR D3", "NONE");

        // ============ CONCURRENCY TEST ============
        System.out.println("\n" + "=".repeat(70));
        System.out.println("CONCURRENCY TEST - Multiple patients booking same slot");
        System.out.println("=".repeat(70));

        testConcurrentBooking();

        // ============ SAMPLE INPUT/OUTPUT FROM ORIGINAL PROBLEM ============
        System.out.println("\n" + "=".repeat(70));
        System.out.println("SAMPLE INPUT/OUTPUT (Adapted for Slot-based System)");
        System.out.println("=".repeat(70));

        HospitalManagementSystem system2 = new HospitalManagementSystem();
        
        String[] sampleCommands = {
            "ADD_PATIENT P1 Alice 30",
            "GET_PATIENT P1",
            "ADD_PATIENT P1 Bob 25",
            "ADD_DOCTOR D1 Dr.Smith Cardiology",
            "ASSIGN_DOCTOR P1 D1",
            "ADD_SLOT S1 D1 2025-07-17T10:30 2025-07-17T11:00",
            "SCHEDULE_APPOINTMENT A1 P1 D1 S1",
            "CANCEL_APPOINTMENT A1",
            "GET_APPOINTMENTS_BY_DOCTOR D1"
        };

        String[] expectedOutputs = {
            "OK",
            "P1 Alice 30",
            "PATIENT_ALREADY_EXISTS",
            "OK",
            "OK",
            "OK",
            "OK",
            "OK",
            "NONE"
        };

        System.out.println("\nCommand                                              | Expected                | Actual");
        System.out.println("-".repeat(100));

        for (int i = 0; i < sampleCommands.length; i++) {
            String output = system2.processCommand(sampleCommands[i]);
            String status = output.equals(expectedOutputs[i]) ? "✓" : "✗";
            System.out.printf("%-52s | %-23s | %s %s%n", 
                sampleCommands[i], expectedOutputs[i], output, status);
        }

        // ============ SUMMARY ============
        System.out.println("\n" + "=".repeat(70));
        System.out.println("DEMO COMPLETE - Features Demonstrated:");
        System.out.println("=".repeat(70));
        System.out.println("✓ Patient Management (ADD, GET, UPDATE)");
        System.out.println("✓ Doctor Management (ADD, ASSIGN)");
        System.out.println("✓ Slot Management (ADD_SLOT, GET_AVAILABLE_SLOTS)");
        System.out.println("✓ Slot-based Appointments (SCHEDULE, CANCEL, GET_BY_DOCTOR)");
        System.out.println("✓ Thread-safe concurrent booking (ReentrantLock in Slot)");
        System.out.println("✓ Slot release on cancellation");
        System.out.println("✓ All error codes handled");
        System.out.println("=".repeat(70));
    }

    /**
     * Tests concurrent booking of the same slot by multiple patients.
     * Only ONE should succeed due to thread-safe Slot.tryBook().
     */
    private static void testConcurrentBooking() throws InterruptedException {
        System.out.println("\nSetting up: 1 doctor, 1 slot, 20 patients trying to book simultaneously...\n");

        // Create fresh system
        PatientRepository patientRepository = new PatientRepository();
        DoctorRepository doctorRepository = new DoctorRepository();
        SlotRepository slotRepository = new SlotRepository();
        AppointmentRepository appointmentRepository = new AppointmentRepository();

        PatientService patientService = new PatientService(patientRepository);
        DoctorService doctorService = new DoctorService(doctorRepository, slotRepository, patientService);
        AppointmentService appointmentService = new AppointmentService(
            appointmentRepository, patientService, doctorService
        );

        CommandProcessor processor = new CommandProcessor(patientService, doctorService, appointmentService);

        // Setup: 1 doctor with 1 slot, 20 patients
        processor.processCommand("ADD_DOCTOR D1 Dr.Concurrent Cardiology");
        processor.processCommand("ADD_SLOT SLOT1 D1 2025-09-01T09:00 2025-09-01T09:30");
        
        for (int i = 1; i <= 20; i++) {
            processor.processCommand("ADD_PATIENT P" + i + " Patient" + i + " " + (20 + i));
        }

        System.out.println("Created: 1 doctor, 1 slot, 20 patients");
        System.out.println("All 20 patients will try to book SLOT1 simultaneously...\n");

        // Concurrent booking test
        ExecutorService executor = Executors.newFixedThreadPool(20);
        CountDownLatch startLatch = new CountDownLatch(1);  // Ensures all threads start together
        CountDownLatch endLatch = new CountDownLatch(20);
        
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failCount = new AtomicInteger(0);

        for (int i = 1; i <= 20; i++) {
            final int patientNum = i;
            executor.submit(() -> {
                try {
                    startLatch.await();  // Wait for signal to start
                    
                    String result = processor.processCommand(
                        "SCHEDULE_APPOINTMENT A" + patientNum + " P" + patientNum + " D1 SLOT1"
                    );
                    
                    if (result.equals("OK")) {
                        successCount.incrementAndGet();
                        System.out.println("  Patient P" + patientNum + " → BOOKED SUCCESSFULLY");
                    } else {
                        failCount.incrementAndGet();
                    }
                } catch (Exception e) {
                    failCount.incrementAndGet();
                } finally {
                    endLatch.countDown();
                }
            });
        }

        // Start all threads simultaneously
        startLatch.countDown();
        
        // Wait for all to complete
        endLatch.await();
        executor.shutdown();

        System.out.println("\n--- CONCURRENCY TEST RESULTS ---");
        System.out.printf("Successful bookings: %d (expected: 1)%n", successCount.get());
        System.out.printf("Failed bookings: %d (expected: 19)%n", failCount.get());
        
        // Verify slot status
        String availableSlots = processor.processCommand("GET_AVAILABLE_SLOTS D1");
        System.out.printf("Available slots after test: %s (expected: NONE)%n", availableSlots);
        
        String appointments = processor.processCommand("GET_APPOINTMENTS_BY_DOCTOR D1");
        System.out.printf("Appointments for D1: %s (expected: exactly 1 appointment)%n", appointments);

        // Validation
        if (successCount.get() == 1 && failCount.get() == 19 && availableSlots.equals("NONE")) {
            System.out.println("\n✓ CONCURRENCY TEST PASSED - No double booking!");
        } else {
            System.out.println("\n✗ CONCURRENCY TEST FAILED - Check for race conditions!");
        }
    }

    private static void runTest(HospitalManagementSystem system, String command, String expected) {
        String actual = system.processCommand(command);
        String status = actual.equals(expected) ? "✓" : "✗";
        System.out.printf("%-55s → %-25s %s%n", command, actual, status);
        
        if (!actual.equals(expected)) {
            System.out.printf("   EXPECTED: %s%n", expected);
        }
    }
}
