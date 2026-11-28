package com.example.ucs067.studentmanagment.repository;

import com.example.ucs067.studentmanagment.Student;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository extends JpaRepository<Student, Integer> {
}

