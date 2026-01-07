package com.hospital.model;

import com.hospital.enums.SlotStatus;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Represents a doctor with assigned time slots.
 */
public class Doctor {
    private final String id;
    private String name;
    private String speciality;
    private final Map<String, Slot> slots;  // slotId -> Slot

    public Doctor(String id, String name, String speciality) {
        this.id = id;
        this.name = name;
        this.speciality = speciality;
        this.slots = new ConcurrentHashMap<>();
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getSpeciality() { return speciality; }

    public void setName(String name) { this.name = name; }
    public void setSpeciality(String speciality) { this.speciality = speciality; }

    public void addSlot(Slot slot) {
        slots.put(slot.getId(), slot);
    }

    public Slot getSlot(String slotId) {
        return slots.get(slotId);
    }

    public boolean hasSlot(String slotId) {
        return slots.containsKey(slotId);
    }

    public List<Slot> getAllSlots() {
        return new ArrayList<>(slots.values());
    }

    public List<Slot> getAvailableSlots() {
        return slots.values().stream()
                .filter(Slot::isAvailable)
                .collect(Collectors.toList());
    }

    public List<Slot> getBookedSlots() {
        return slots.values().stream()
                .filter(Slot::isBooked)
                .collect(Collectors.toList());
    }

    public List<String> getAvailableSlotIds() {
        return slots.values().stream()
                .filter(Slot::isAvailable)
                .map(Slot::getId)
                .collect(Collectors.toList());
    }

    public List<String> getBookedSlotIds() {
        return slots.values().stream()
                .filter(Slot::isBooked)
                .map(Slot::getId)
                .collect(Collectors.toList());
    }

    public String toOutputString() {
        return id + " " + name + " " + speciality;
    }

    @Override
    public String toString() {
        return String.format("Doctor{id='%s', name='%s', speciality='%s', slots=%d}",
                id, name, speciality, slots.size());
    }
}
