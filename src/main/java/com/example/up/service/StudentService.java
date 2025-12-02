package com.example.up.service;


import com.example.up.entity.StudentEntity;
import com.example.up.model.StudentModel;

import java.util.List;

public interface StudentService {
    List<StudentModel> findAllStudent();

    StudentModel findStudentById(int id);

    StudentModel addStudent(StudentModel student);

    StudentModel updateStudent(StudentModel student);

    // физическое удаление одной записи
    void deleteStudent(int id);

    // логическое удаление одной записи
    void logicalDeleteStudent(int id);

    // множественное удаление
    void deleteStudents(List<Integer> ids, boolean logical);

    // поиск/фильтрация по трём критериям (без id)
    List<StudentModel> findByFilters(String name, String lastName, String firstName, Boolean includeDeleted);
}
