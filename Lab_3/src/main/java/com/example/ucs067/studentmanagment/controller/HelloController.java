package com.example.ucs067.studentmanagment.controller;

import com.example.ucs067.studentmanagment.Student;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;

import org.springframework.web.bind.annotation.PutMapping;

import org.springframework.web.bind.annotation.DeleteMapping;



import java.util.ArrayList;
import java.util.List;

@RestController
public class HelloController {

    @GetMapping("/hello")
    public String hello() {
        return "Hello, Spring Boot!";
    }

    private List<Student> students = new ArrayList<>(
            List.of(
                    new Student(1, "Rahul", "rahul@example.com"),
                    new Student(2, "Priya", "priya@example.com"),
                    new Student(3, "Amit", "amit@example.com")
            )
    );

    @GetMapping("/students")
    public List<Student> getStudents() {
        return students;
    }
    @PostMapping("/students")
    public Student addStudent(@RequestBody Student student) {

        students.add(student);

        return student;
    }
    @GetMapping("/students/{id}")
    public ResponseEntity<Student> getStudentById(@PathVariable int id) {

        for (Student student : students) {

            if (student.getId() == id) {
                return ResponseEntity.ok(student);
            }
        }

        return ResponseEntity.notFound().build();
    }
    @PutMapping("/students/{id}")
    public ResponseEntity<Student> updateStudent(
            @PathVariable int id,
            @RequestBody Student updatedStudent) {

        for (Student student : students) {

            if (student.getId() == id) {

                student.setName(updatedStudent.getName());
                student.setEmail(updatedStudent.getEmail());

                return ResponseEntity.ok(student);
            }
        }

        return ResponseEntity.notFound().build();
    }
    @DeleteMapping("/students/{id}")
    public ResponseEntity<String> deleteStudent(@PathVariable int id) {

        for (Student student : students) {

            if (student.getId() == id) {
                students.remove(student);

                return ResponseEntity.ok("Student deleted successfully");
            }
        }

        return ResponseEntity.notFound().build();
    }



}