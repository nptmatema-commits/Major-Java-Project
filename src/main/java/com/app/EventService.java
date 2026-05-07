package com.app;

import com.app.dto.EventDTO;
import java.util.List;

public interface EventService {
    List<EventDTO> getAllEvents();
    List<EventDTO> getEventsByUser(String username);
    EventDTO getEventById(Long id, String username);
    EventDTO createEvent(EventDTO eventDTO, String username);
    EventDTO updateEvent(Long id, EventDTO eventDTO, String username);
    void deleteEvent(Long id, String username);
}
