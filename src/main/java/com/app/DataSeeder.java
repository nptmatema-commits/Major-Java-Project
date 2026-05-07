package com.app;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Seeds the database with demo data on every startup (H2 is in-memory so it resets).
 */
@Component
public class DataSeeder implements CommandLineRunner {

    @Autowired private UserRepository userRepository;
    @Autowired private EventRepository eventRepository;
    @Autowired private TaskRepository taskRepository;
    @Autowired private ResourceRepository resourceRepository;
    @Autowired private org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // Default users
        if (userRepository.findByUsername("admin").isEmpty()) {
            userRepository.save(new UserEntity(
                "admin",
                passwordEncoder.encode("admin123"),
                "ADMIN",
                "admin@scheduleapp.com"
            ));
            userRepository.save(new UserEntity(
                "user",
                passwordEncoder.encode("user123"),
                "USER",
                "user@scheduleapp.com"
            ));
        }

        UserEntity admin = userRepository.findByUsername("admin").get();
        UserEntity standardUser = userRepository.findByUsername("user").get();

        // Sample events
        if (eventRepository.count() == 0) {
            Event e1 = new Event("Team Standup", "Daily sync meeting",
                LocalDateTime.now().plusHours(1), LocalDateTime.now().plusHours(2), "MEETING");
            e1.setUser(admin);
            eventRepository.save(e1);

            Event e2 = new Event("Product Review", "Q2 product review session",
                LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(1).plusHours(2), "REVIEW");
            e2.setUser(admin);
            eventRepository.save(e2);

            Event e3 = new Event("Training Workshop", "Spring Boot workshop",
                LocalDateTime.now().plusDays(3), LocalDateTime.now().plusDays(3).plusHours(4), "TRAINING");
            e3.setUser(standardUser);
            eventRepository.save(e3);
        }

        // Sample tasks
        if (taskRepository.count() == 0) {
            Task t1 = new Task("Fix login bug", "Resolve BCrypt comparison issue",
                LocalDateTime.now().plusHours(5), "HIGH");
            t1.setUser(admin);
            taskRepository.save(t1);

            Task t2 = new Task("Write unit tests", "Cover all service methods",
                LocalDateTime.now().plusDays(2), "MEDIUM");
            t2.setUser(admin);
            taskRepository.save(t2);

            Task t3 = new Task("Update documentation", "Update API docs",
                LocalDateTime.now().plusDays(7), "LOW");
            t3.setUser(standardUser);
            taskRepository.save(t3);
        }

        // Sample resources
        if (resourceRepository.count() == 0) {
            resourceRepository.save(new Resource("Conference Room A", "ROOM", "Main conference room, capacity 20"));
            resourceRepository.save(new Resource("Projector #1", "EQUIPMENT", "HD projector"));
            resourceRepository.save(new Resource("John Smith", "PERSON", "Senior Developer"));
        }

        System.out.println("\n✅ Schedule App Web Server Started!");
        System.out.println("   Access it at: http://localhost:8080/login.html");
        System.out.println("   Default users: admin (admin123), user (user123)");
    }
}
