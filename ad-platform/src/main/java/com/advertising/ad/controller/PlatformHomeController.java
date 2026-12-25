package com.advertising.ad.controller;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
@Controller
public class PlatformHomeController {
    @GetMapping("/")
    public String home(){return "redirect:/manage.html";}
}
