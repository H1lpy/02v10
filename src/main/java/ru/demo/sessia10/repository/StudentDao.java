package ru.demo.sessia10.repository;

import ru.demo.sessia10.model.Student;

public class StudentDao extends BaseDao<Student> {
    public StudentDao() { super(Student.class); }
}