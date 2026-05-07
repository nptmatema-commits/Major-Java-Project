package com.app;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReminderService {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private EventRepository eventRepository;

    @Scheduled(fixedRate = 60000) // every 60 seconds
    public void checkReminders() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime soon = now.plusMinutes(30);

        List<Task> tasks = taskRepository.findAll();
        for (Task task : tasks) {
            // Check for upcoming tasks
            if (task.getDeadline() != null
                    && task.getDeadline().isAfter(now)
                    && task.getDeadline().isBefore(soon)
                    && !"COMPLETED".equals(task.getStatus())) {
                System.out.println("[REMINDER] Task due soon: " + task.getName()
                        + " at " + task.getDeadline());
            }

            // Auto-mark tasks as OVERDUE if deadline passes
            if (task.getDeadline() != null && task.getDeadline().isBefore(now)
                    && (!"COMPLETED".equals(task.getStatus()) && !"OVERDUE".equals(task.getStatus()))) {
                task.setStatus("OVERDUE");
                taskRepository.save(task);
                System.out.println("[SYSTEM] Marked task as OVERDUE: " + task.getName());
            }
        }

        List<Event> events = eventRepository.findAll();
        for (Event event : events) {
            if (event.getStartTime() != null
                    && event.getStartTime().isAfter(now)
                    && event.getStartTime().isBefore(soon)
                    && !"CANCELLED".equals(event.getStatus())) {
                System.out.println("[REMINDER] Event starting soon: " + event.getTitle()
                        + " at " + event.getStartTime());
            }
        }
    }
}
