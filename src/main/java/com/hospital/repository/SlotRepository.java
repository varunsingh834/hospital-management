package com.hospital.repository;

import com.hospital.model.Slot;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class SlotRepository {
    
    private final Map<String, Slot> slots = new ConcurrentHashMap<>();

    public Slot save(Slot slot) {
        slots.put(slot.getId(), slot);
        return slot;
    }

    public Optional<Slot> findById(String id) {
        return Optional.ofNullable(slots.get(id));
    }

    public List<Slot> findAll() {
        return new ArrayList<>(slots.values());
    }

    public List<Slot> findByDoctorId(String doctorId) {
        return slots.values().stream()
                .filter(s -> s.getDoctorId().equals(doctorId))
                .collect(Collectors.toList());
    }

    public boolean exists(String id) {
        return slots.containsKey(id);
    }

    public void delete(String id) {
        slots.remove(id);
    }
}
