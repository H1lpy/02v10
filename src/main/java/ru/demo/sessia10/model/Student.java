package ru.demo.sessia10.model;

import jakarta.persistence.*;

import java.io.Serializable;

@Entity
@Table(name = "students")
public class Student implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int numberpp;

    @Column(name = "full_name", length = 60)
    private String fullName;

    @Column(name = "group_code", length = 6)
    private String groupCode;

    @Column(name = "scholarship_amount")
    private int scholarshipAmount;

    public Student() {}

    public Student(String fullName, String groupCode, int scholarshipAmount) {
        this.fullName = fullName;
        this.groupCode = groupCode;
        this.scholarshipAmount = scholarshipAmount;
    }

    public String getId() { return String.valueOf(numberpp); }
    public void setId(int id) { this.numberpp = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getGroupCode() { return groupCode; }
    public void setGroupCode(String groupCode) { this.groupCode = groupCode; }

    public int getScholarshipAmount() { return scholarshipAmount; }
    public void setScholarshipAmount(int scholarshipAmount) { this.scholarshipAmount = scholarshipAmount; }
}