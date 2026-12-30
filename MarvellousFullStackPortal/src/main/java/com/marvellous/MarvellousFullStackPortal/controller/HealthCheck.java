package com.marvellous.MarvellousFullStackPortal.controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
@RestController public class HealthCheck { @GetMapping("/api/health") public String check(){return "EduTrack API is running";} }
