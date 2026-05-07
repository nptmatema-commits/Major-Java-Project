package com.app;

import com.app.dto.EventDTO;
import com.app.exception.OverlapException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class EventServiceImplTest {

    @Mock
    private EventRepository eventRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private EventServiceImpl eventService;

    private UserEntity mockUser;
    private Event mockEvent;
    private EventDTO mockEventDTO;

    @BeforeEach
    void setUp() {
        mockUser = new UserEntity();
        mockUser.setId(1L);
        mockUser.setUsername("testuser");

        LocalDateTime start = LocalDateTime.now().plusDays(1);
        LocalDateTime end = start.plusHours(1);

        mockEvent = new Event();
        mockEvent.setId(1L);
        mockEvent.setTitle("Test Event");
        mockEvent.setStartTime(start);
        mockEvent.setEndTime(end);
        mockEvent.setUser(mockUser);

        mockEventDTO = new EventDTO();
        mockEventDTO.setTitle("Test Event");
        mockEventDTO.setStartTime(start);
        mockEventDTO.setEndTime(end);
    }

    @Test
    void createEvent_Success() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(mockUser));
        when(eventRepository.findByUserId(1L)).thenReturn(Collections.emptyList());
        when(eventRepository.save(any(Event.class))).thenReturn(mockEvent);

        EventDTO result = eventService.createEvent(mockEventDTO, "testuser");

        assertNotNull(result);
        assertEquals("Test Event", result.getTitle());
    }

    @Test
    void createEvent_OverlapConflict() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(mockUser));
        when(eventRepository.findByUserId(1L)).thenReturn(Collections.singletonList(mockEvent));

        // Overlapping DTO
        EventDTO overlappingDTO = new EventDTO();
        overlappingDTO.setTitle("Overlap");
        overlappingDTO.setStartTime(mockEvent.getStartTime().plusMinutes(30));
        overlappingDTO.setEndTime(mockEvent.getEndTime().plusMinutes(30));

        assertThrows(OverlapException.class, () -> {
            eventService.createEvent(overlappingDTO, "testuser");
        });
    }
}
