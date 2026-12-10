package com.advertising.login.service;

import com.advertising.login.dao.StudentDAO;
import com.advertising.login.vo.LoginVO;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class LoginService implements CommandLineRunner {

    private final StudentDAO studentDAO;

    private final BCryptPasswordEncoder encoder =
            new BCryptPasswordEncoder();

    public LoginService(StudentDAO studentDAO) {
        this.studentDAO = studentDAO;
    }

    // 登录业务逻辑
    public boolean login(LoginVO vo) {
        if (vo.getStudentId() == null || vo.getPassword() == null) {
            return false;
        }

        String hash = studentDAO.findPassword(vo.getStudentId());

        return hash != null && encoder.matches(vo.getPassword(), hash);
    }

    // 初始化测试学生
    @Override
    public void run(String... args) {

        String studentId = System.getenv("TEST_STUDENT_ID");
        String password = System.getenv("TEST_STUDENT_PASSWORD");

        if (studentId == null || studentId.isBlank()
                || password == null || password.isBlank()) {
            return;
        }

        if (studentDAO.findPassword(studentId) == null) {
            studentDAO.addStudent(
                    studentId,
                    encoder.encode(password)
            );
        }
    }
}