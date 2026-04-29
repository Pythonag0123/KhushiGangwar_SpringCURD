package com.example.repository;

import com.example.entity.Student;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;

/**
 * StudentRepository - Handles all JDBC operations for Student entity
 */
@Repository
@RequiredArgsConstructor
@Slf4j
public class StudentRepository {

    private final JdbcTemplate jdbcTemplate;

    // Row Mapper to convert ResultSet to Student object
    private final RowMapper<Student> studentRowMapper = (rs, rowNum) -> {
        Student student = new Student();
        student.setId(rs.getInt("id"));
        student.setName(rs.getString("name"));
        student.setEmail(rs.getString("email"));
        student.setCourse(rs.getString("course"));
        return student;
    };

    /**
     * Create a new student record
     *
     * @param student The student object to create
     * @return The number of rows affected (1 if successful)
     */
    public int create(Student student) {
        String sql = "INSERT INTO students (name, email, course) VALUES (?, ?, ?)";
        log.info("Creating new student: {}", student.getName());

        KeyHolder keyHolder = new GeneratedKeyHolder();
        int rows = jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"id"});
            ps.setString(1, student.getName());
            ps.setString(2, student.getEmail());
            ps.setString(3, student.getCourse());
            return ps;
        }, keyHolder);

        Number key = keyHolder.getKey();
        if (key != null) {
            student.setId(key.intValue());
        }
        return rows;
    }

    /**
     * Fetch all students from the database
     *
     * @return List of all students
     */
    public List<Student> findAll() {
        String sql = "SELECT * FROM students";
        log.info("Fetching all students");
        return jdbcTemplate.query(sql, studentRowMapper);
    }

    /**
     * Fetch a student by ID
     *
     * @param id The student ID
     * @return Optional containing the student if found, empty otherwise
     */
    public Optional<Student> findById(Integer id) {
        String sql = "SELECT * FROM students WHERE id = ?";
        log.info("Fetching student with ID: {}", id);
        try {
            Student student = jdbcTemplate.queryForObject(sql, studentRowMapper, id);
            return Optional.of(student);
        } catch (Exception e) {
            log.warn("Student with ID {} not found", id);
            return Optional.empty();
        }
    }

    /**
     * Update an existing student record
     *
     * @param student The student object with updated values
     * @return The number of rows affected (1 if successful, 0 if student not found)
     */
    public int update(Student student) {
        String sql = "UPDATE students SET name = ?, email = ?, course = ? WHERE id = ?";
        log.info("Updating student with ID: {}", student.getId());
        return jdbcTemplate.update(sql, student.getName(), student.getEmail(), 
                                   student.getCourse(), student.getId());
    }

    /**
     * Delete a student record by ID
     *
     * @param id The student ID
     * @return The number of rows affected (1 if successful, 0 if student not found)
     */
    public int delete(Integer id) {
        String sql = "DELETE FROM students WHERE id = ?";
        log.info("Deleting student with ID: {}", id);
        return jdbcTemplate.update(sql, id);
    }

    /**
     * Check if a student exists by ID
     *
     * @param id The student ID
     * @return true if student exists, false otherwise
     */
    public boolean existsById(Integer id) {
        String sql = "SELECT COUNT(*) FROM students WHERE id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, id);
        return count != null && count > 0;
    }

    /**
     * Get total count of students
     *
     * @return Total number of students
     */
    public int count() {
        String sql = "SELECT COUNT(*) FROM students";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class);
        return count != null ? count : 0;
    }
}
