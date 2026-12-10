package com.advertising.login.controller;

import com.advertising.login.service.LoginService;
import com.advertising.login.vo.LoginVO;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class LoginController {

    private final LoginService loginService;

    public LoginController(LoginService loginService) {
        this.loginService = loginService;
    }

    // 显示登录页面
    @GetMapping("/")
    public String page(HttpSession session, Model model) {
        model.addAttribute("studentId", session.getAttribute("studentId"));
        return "login";
    }

    // 接收登录请求
    @PostMapping("/login")
    public String login(@ModelAttribute LoginVO vo,
                        Model model, HttpSession session) {

        if (loginService.login(vo)) {
            session.setAttribute("studentId", vo.getStudentId());
            return "redirect:/";
        }

        model.addAttribute("error", "学号或密码错误！");
        return "login";
    }

    // 退出登录
    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}