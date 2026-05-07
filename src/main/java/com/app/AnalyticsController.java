package com.app;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Map;

@RestController
@RequestMapping("/api/analytics")
@CrossOrigin(origins = "*")
public class AnalyticsController {

    @Autowired
    private ReportAnalytics reportAnalytics;

    @GetMapping
    public Map<String, Object> getAnalytics(Principal principal) {
        return reportAnalytics.getDashboardStats(principal.getName());
    }
}
