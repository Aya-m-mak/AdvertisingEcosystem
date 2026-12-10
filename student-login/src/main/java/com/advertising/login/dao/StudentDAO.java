package com.advertising.login.dao;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class StudentDAO {

    private final JdbcTemplate jdbcTemplate;

    public StudentDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // 根据学号查询密码
    public String findPassword(String studentId) {
        String sql = "SELECT password_hash FROM students WHERE student_id = ?";

        return jdbcTemplate.queryForList(
                sql, String.class, studentId
        ).stream().findFirst().orElse(null);
    }

    // 添加学生
    public void addStudent(String studentId, String passwordHash) {
        jdbcTemplate.update(
                "INSERT INTO students(student_id, password_hash) VALUES (?, ?)",
                studentId, passwordHash
        );
    }
}