package com.example.controller;

import com.example.entity.Student;
import com.example.service.StudentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * StudentController - REST API endpoints for Student CRUD operations
 */
@RestController
@RequestMapping("/students")
@RequiredArgsConstructor
@Slf4j
public class StudentController {

    private final StudentService studentService;

    /**
     * POST /students - Create a new student
     *
     * @param student The student object to create
     * @return ResponseEntity with created student and HTTP 201 status
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> createStudent(@RequestBody Student student) {
        log.info("POST /students - Creating new student");
        try {
            Student createdStudent = studentService.createStudent(student);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Student created successfully");
            response.put("status", "success");
            response.put("data", createdStudent);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            log.error("Validation error: {}", e.getMessage());
            Map<String, Object> response = new HashMap<>();
            response.put("message", e.getMessage());
            response.put("status", "error");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        } catch (Exception e) {
            log.error("Error creating student: {}", e.getMessage());
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Error creating student");
            response.put("status", "error");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * GET /students - Retrieve all students
     *
     * @return ResponseEntity with list of all students and HTTP 200 status
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllStudents() {
        log.info("GET /students - Fetching all students");
        try {
            List<Student> students = studentService.getAllStudents();
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Students retrieved successfully");
            response.put("status", "success");
            response.put("count", students.size());
            response.put("data", students);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error fetching students: {}", e.getMessage());
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Error fetching students");
            response.put("status", "error");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * GET /students/{id} - Retrieve a student by ID
     *
     * @param id The student ID
     * @return ResponseEntity with student object and HTTP 200 status, or 404 if not found
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getStudentById(@PathVariable Integer id) {
        log.info("GET /students/{} - Fetching student by ID", id);
        try {
            Student student = studentService.getStudentById(id);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Student retrieved successfully");
            response.put("status", "success");
            response.put("data", student);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Validation error: {}", e.getMessage());
            Map<String, Object> response = new HashMap<>();
            response.put("message", e.getMessage());
            response.put("status", "error");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        } catch (RuntimeException e) {
            log.error("Student not found: {}", e.getMessage());
            Map<String, Object> response = new HashMap<>();
            response.put("message", e.getMessage());
            response.put("status", "error");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        } catch (Exception e) {
            log.error("Error fetching student: {}", e.getMessage());
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Error fetching student");
            response.put("status", "error");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * PUT /students/{id} - Update an existing student
     *
     * @param id      The student ID
     * @param student The updated student object
     * @return ResponseEntity with updated student and HTTP 200 status, or 404 if not found
     */
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateStudent(@PathVariable Integer id, 
                                                             @RequestBody Student student) {
        log.info("PUT /students/{} - Updating student", id);
        try {
            student.setId(id);
            Student updatedStudent = studentService.updateStudent(student);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Student updated successfully");
            response.put("status", "success");
            response.put("data", updatedStudent);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Validation error: {}", e.getMessage());
            Map<String, Object> response = new HashMap<>();
            response.put("message", e.getMessage());
            response.put("status", "error");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        } catch (RuntimeException e) {
            log.error("Student not found or update failed: {}", e.getMessage());
            Map<String, Object> response = new HashMap<>();
            response.put("message", e.getMessage());
            response.put("status", "error");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        } catch (Exception e) {
            log.error("Error updating student: {}", e.getMessage());
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Error updating student");
            response.put("status", "error");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * DELETE /students/{id} - Delete a student by ID
     *
     * @param id The student ID
     * @return ResponseEntity with success message and HTTP 200 status, or 404 if not found
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteStudent(@PathVariable Integer id) {
        log.info("DELETE /students/{} - Deleting student", id);
        try {
            studentService.deleteStudent(id);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Student deleted successfully");
            response.put("status", "success");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Validation error: {}", e.getMessage());
            Map<String, Object> response = new HashMap<>();
            response.put("message", e.getMessage());
            response.put("status", "error");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        } catch (RuntimeException e) {
            log.error("Student not found or delete failed: {}", e.getMessage());
            Map<String, Object> response = new HashMap<>();
            response.put("message", e.getMessage());
            response.put("status", "error");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        } catch (Exception e) {
            log.error("Error deleting student: {}", e.getMessage());
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Error deleting student");
            response.put("status", "error");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}
