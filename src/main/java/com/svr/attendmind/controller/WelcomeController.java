package com.svr.attendmind.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class WelcomeController {

    /**
     * Welcome page for the AttendMind application
     * 
     * @return Thymeleaf template for the home page
     */
    @GetMapping("/")
    public String welcome() {
        return "index";
    }

    /**
     * Student portal page
     * 
     * @return Thymeleaf template for student portal
     */
    @GetMapping("/student")
    public String studentPortal() {
        return "student/portal";
    }

    /**
     * Admin portal page
     * 
     * @return Thymeleaf template for admin portal
     */
    @GetMapping("/admin")
    public String adminPortal() {
        return "admin/portal";
    }

    /**
     * Health check endpoint
     * 
     * @return Simple health status
     */
    @GetMapping("/health")
    @ResponseBody
    public String health() {
        return "AttendMind API is running! ✅";
    }
}