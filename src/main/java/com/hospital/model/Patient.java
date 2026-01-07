package com.hospital.model;

public class Patient {
    private final String id;
    private String name;
    private int age;
    private String assignedDoctorId;

    public Patient(String id, String name, int age) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.assignedDoctorId = null;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public int getAge() { return age; }
    public String getAssignedDoctorId() { return assignedDoctorId; }

    public void setName(String name) { this.name = name; }
    public void setAge(int age) { this.age = age; }
    public void setAssignedDoctorId(String doctorId) { this.assignedDoctorId = doctorId; }

    public boolean hasDoctorAssigned() {
        return assignedDoctorId != null;
    }

    public String toOutputString() {
        return id + " " + name + " " + age;
    }

    @Override
    public String toString() {
        return String.format("Patient{id='%s', name='%s', age=%d}", id, name, age);
    }
}
