package com.example.alertsystem.controller;

import com.example.alertsystem.repository.PatientRepository;
import com.example.alertsystem.repository.MedecinRepository;
import com.example.alertsystem.repository.AlerteRepository;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    private final PatientRepository patientRepository;
    private final MedecinRepository medecinRepository;
    private final AlerteRepository alerteRepository;

    public DashboardController(
            PatientRepository patientRepository,
            MedecinRepository medecinRepository,
            AlerteRepository alerteRepository) {
        this.patientRepository = patientRepository;
        this.medecinRepository = medecinRepository;
        this.alerteRepository = alerteRepository;
    }

    @GetMapping("/stats")
    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();

        // Count totals from database
        long totalPatients = patientRepository.count();
        long totalDoctors = medecinRepository.count();
        long totalAlerts = alerteRepository.count();

        // For critical alerts, we'll count alerts with type 'CRITIQUE' or 'CRITICAL'
        long criticalAlerts = alerteRepository.countByTypeIgnoreCase("CRITIQUE");

        stats.put("totalPatients", totalPatients);
        stats.put("totalDoctors", totalDoctors);
        stats.put("activeAlerts", totalAlerts);
        stats.put("criticalAlerts", criticalAlerts);
        stats.put("totalAppointments", 0); // Placeholder - no appointment entity yet
        stats.put("monthlyGrowth", 0.0); // Placeholder - would need historical data

        return stats;
    }
}
