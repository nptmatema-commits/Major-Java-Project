package com.app;

import com.app.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReportAnalytics {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private UserRepository userRepository;

    public Map<String, Object> getDashboardStats(String username) {
        UserEntity user = userRepository.findByUsername(username).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        List<Task> userTasks = taskRepository.findByUserId(user.getId());
        List<Event> userEvents = eventRepository.findByUserId(user.getId());

        Map<String, Long> taskStatusCounts = userTasks.stream()
                .collect(Collectors.groupingBy(Task::getStatus, Collectors.counting()));

        Map<String, Object> report = new HashMap<>();
        report.put("totalTasks", (long) userTasks.size());
        report.put("taskStatusCounts", taskStatusCounts);
        report.put("totalEvents", (long) userEvents.size());

        // Event distribution by category
        Map<String, Long> eventDistribution = userEvents.stream()
                .collect(Collectors.groupingBy(Event::getCategory, Collectors.counting()));
        report.put("eventDistribution", eventDistribution);

        return report;
    }
}
