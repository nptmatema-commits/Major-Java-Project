package com.app;

import com.app.dto.EventDTO;
import com.app.exception.OverlapException;
import com.app.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EventServiceImpl implements EventService {

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public List<EventDTO> getAllEvents() {
        return eventRepository.findAll().stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    @Override
    public List<EventDTO> getEventsByUser(String username) {
        UserEntity user = userRepository.findByUsername(username).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return eventRepository.findByUserId(user.getId()).stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    @Override
    public EventDTO getEventById(Long id, String username) {
        Event event = eventRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Event not found"));
        if (!event.getUser().getUsername().equals(username)) {
            throw new ResourceNotFoundException("Event not found for user");
        }
        return mapToDTO(event);
    }

    @Override
    public EventDTO createEvent(EventDTO eventDTO, String username) {
        UserEntity user = userRepository.findByUsername(username).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        // Conflict Detection
        List<Event> userEvents = eventRepository.findByUserId(user.getId());
        for (Event existing : userEvents) {
            if (existing.getStartTime().isBefore(eventDTO.getEndTime()) && existing.getEndTime().isAfter(eventDTO.getStartTime())) {
                throw new OverlapException("Event time overlaps with an existing event: " + existing.getTitle());
            }
        }

        Event event = mapToEntity(eventDTO);
        event.setUser(user);
        event.setStatus("PENDING");
        return mapToDTO(eventRepository.save(event));
    }

    @Override
    public EventDTO updateEvent(Long id, EventDTO eventDTO, String username) {
        Event event = eventRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Event not found"));
        if (!event.getUser().getUsername().equals(username)) {
            throw new ResourceNotFoundException("Event not found for user");
        }
        
        // Conflict Detection
        List<Event> userEvents = eventRepository.findByUserId(event.getUser().getId());
        for (Event existing : userEvents) {
            if (!existing.getId().equals(id) && existing.getStartTime().isBefore(eventDTO.getEndTime()) && existing.getEndTime().isAfter(eventDTO.getStartTime())) {
                throw new OverlapException("Event time overlaps with an existing event: " + existing.getTitle());
            }
        }

        event.setTitle(eventDTO.getTitle());
        event.setDescription(eventDTO.getDescription());
        event.setStartTime(eventDTO.getStartTime());
        event.setEndTime(eventDTO.getEndTime());
        event.setCategory(eventDTO.getCategory());
        event.setStatus(eventDTO.getStatus());
        return mapToDTO(eventRepository.save(event));
    }

    @Override
    public void deleteEvent(Long id, String username) {
        Event event = eventRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Event not found"));
        if (!event.getUser().getUsername().equals(username)) {
            throw new ResourceNotFoundException("Event not found for user");
        }
        eventRepository.deleteById(id);
    }

    private EventDTO mapToDTO(Event event) {
        EventDTO dto = new EventDTO();
        dto.setId(event.getId());
        dto.setTitle(event.getTitle());
        dto.setDescription(event.getDescription());
        dto.setStartTime(event.getStartTime());
        dto.setEndTime(event.getEndTime());
        dto.setCategory(event.getCategory());
        dto.setStatus(event.getStatus());
        return dto;
    }

    private Event mapToEntity(EventDTO dto) {
        Event event = new Event();
        event.setTitle(dto.getTitle());
        event.setDescription(dto.getDescription());
        event.setStartTime(dto.getStartTime());
        event.setEndTime(dto.getEndTime());
        event.setCategory(dto.getCategory());
        event.setStatus(dto.getStatus());
        return event;
    }
}
