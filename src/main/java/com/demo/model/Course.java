package com.demo.model;

public class Course {
    private int id;
    private String code;
    private String name;
    private double tuition;
    private int slots;
    private String level;

    public Course() {
    }

    public Course(int id, String code, String name, double tuition, int slots, String level) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.tuition = tuition;
        this.slots = slots;
        this.level = level;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getTuition() {
        return tuition;
    }

    public void setTuition(double tuition) {
        this.tuition = tuition;
    }

    public int getSlots() {
        return slots;
    }

    public void setSlots(int slots) {
        this.slots = slots;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }
}
