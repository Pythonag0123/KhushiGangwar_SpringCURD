package com.example.service;

import com.example.entity.Student;
import com.example.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * StudentService - Business logic layer for Student operations
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class StudentService {

    private final StudentRepository studentRepository;

    /**
     * Create a new student
     *
     * @param student The student object to create
     * @return The created student
     * @throws IllegalArgumentException if student data is invalid
     */
    public Student createStudent(Student student) {
        validateStudentData(student);
        log.info("Service: Creating student with name: {}", student.getName());
        
        int result = studentRepository.create(student);
        if (result > 0) {
            log.info("Student created successfully");
            return student;
        } else {
            log.error("Failed to create student");
            throw new RuntimeException("Failed to create student");
        }
    }

    /**
     * Get all students
     *
     * @return List of all students
     */
    public List<Student> getAllStudents() {
        log.info("Service: Fetching all students");
        List<Student> students = studentRepository.findAll();
        log.info("Found {} students", students.size());
        return students;
    }

    /**
     * Get a student by ID
     *
     * @param id The student ID
     * @return The student object if found
     * @throws RuntimeException if student not found
     */
    public Student getStudentById(Integer id) {
        log.info("Service: Fetching student with ID: {}", id);
        
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Student ID must be a positive integer");
        }
        
        Optional<Student> student = studentRepository.findById(id);
        if (student.isPresent()) {
            log.info("Student found with ID: {}", id);
            return student.get();
        } else {
            log.error("Student not found with ID: {}", id);
            throw new RuntimeException("Student not found with ID: " + id);
        }
    }

    /**
     * Update an existing student
     *
     * @param student The student object with updated values
     * @return The updated student
     * @throws RuntimeException if student not found or update fails
     */
    public Student updateStudent(Student student) {
        validateStudentData(student);
        
        if (student.getId() == null || student.getId() <= 0) {
            throw new IllegalArgumentException("Student ID must be a positive integer");
        }
        
        log.info("Service: Updating student with ID: {}", student.getId());
        
        // Check if student exists
        if (!studentRepository.existsById(student.getId())) {
            log.error("Student not found with ID: {}", student.getId());
            throw new RuntimeException("Student not found with ID: " + student.getId());
        }
        
        int result = studentRepository.update(student);
        if (result > 0) {
            log.info("Student updated successfully with ID: {}", student.getId());
            return student;
        } else {
            log.error("Failed to update student with ID: {}", student.getId());
            throw new RuntimeException("Failed to update student");
        }
    }

    /**
     * Delete a student by ID
     *
     * @param id The student ID
     * @throws RuntimeException if student not found or delete fails
     */
    public void deleteStudent(Integer id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Student ID must be a positive integer");
        }
        
        log.info("Service: Deleting student with ID: {}", id);
        
        // Check if student exists
        if (!studentRepository.existsById(id)) {
            log.error("Student not found with ID: {}", id);
            throw new RuntimeException("Student not found with ID: " + id);
        }
        
        int result = studentRepository.delete(id);
        if (result > 0) {
            log.info("Student deleted successfully with ID: {}", id);
        } else {
            log.error("Failed to delete student with ID: {}", id);
            throw new RuntimeException("Failed to delete student");
        }
    }

    /**
     * Check if a student exists
     *
     * @param id The student ID
     * @return true if student exists, false otherwise
     */
    public boolean studentExists(Integer id) {
        if (id == null || id <= 0) {
            return false;
        }
        return studentRepository.existsById(id);
    }

    /**
     * Get total count of students
     *
     * @return Total number of students
     */
    public int getStudentCount() {
        log.info("Service: Getting total student count");
        return studentRepository.count();
    }

    /**
     * Validate student data
     *
     * @param student The student object to validate
     * @throws IllegalArgumentException if validation fails
     */
    private void validateStudentData(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student object cannot be null");
        }
        if (student.getName() == null || student.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Student name cannot be empty");
        }
        if (student.getEmail() == null || student.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("Student email cannot be empty");
        }
        if (!isValidEmail(student.getEmail())) {
            throw new IllegalArgumentException("Invalid email format");
        }
        if (student.getCourse() == null || student.getCourse().trim().isEmpty()) {
            throw new IllegalArgumentException("Student course cannot be empty");
        }
    }

    /**
     * Validate email format
     *
     * @param email The email to validate
     * @return true if email is valid, false otherwise
     */
    private boolean isValidEmail(String email) {
        String emailRegex = "^[A-Za-z0-9+_.-]+@(.+)$";
        return email.matches(emailRegex);
    }
}
