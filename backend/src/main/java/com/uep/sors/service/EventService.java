package com.uep.sors.service;

import com.uep.sors.config.CacheConfig;
import com.uep.sors.dto.EventDTO;
import com.uep.sors.dto.EventRequest;
import com.uep.sors.entity.Event;
import com.uep.sors.entity.Role;
import com.uep.sors.entity.User;
import com.uep.sors.exception.NotFoundException;
import com.uep.sors.repository.EventRepository;
import com.uep.sors.repository.OrganizationRepository;
import com.uep.sors.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class EventService {

    private final EventRepository eventRepository;
    private final OrganizationRepository organizationRepository;
    private final CurrentUser currentUser;

    @Transactional(readOnly = true)
    @Cacheable(value = CacheConfig.EVENTS, unless = "#result.isEmpty()")
    public List<EventDTO> getAllEvents() {
        log.info("Cache miss: loading events from the database");
        return eventRepository.findAllByOrderByEventDateAsc().stream().map(EventDTO::from).toList();
    }

    @Transactional(readOnly = true)
    public EventDTO getEventById(Long id) {
        return eventRepository.findById(id).map(EventDTO::from)
                .orElseThrow(() -> new NotFoundException("Event not found"));
    }

    @Transactional
    @CacheEvict(value = CacheConfig.EVENTS, allEntries = true)
    public EventDTO createEvent(EventRequest request) {
        Event e = new Event();
        apply(e, request, currentUser.get());
        return EventDTO.from(eventRepository.save(e));
    }

    @Transactional
    @CacheEvict(value = CacheConfig.EVENTS, allEntries = true)
    public EventDTO updateEvent(Long id, EventRequest request) {
        Event e = eventRepository.findById(id).orElseThrow(() -> new NotFoundException("Event not found"));
        User user = currentUser.get();
        checkOwnership(e, user);
        apply(e, request, user);
        return EventDTO.from(eventRepository.save(e));
    }

    @Transactional
    @CacheEvict(value = CacheConfig.EVENTS, allEntries = true)
    public void deleteEvent(Long id) {
        Event e = eventRepository.findById(id).orElseThrow(() -> new NotFoundException("Event not found"));
        checkOwnership(e, currentUser.get());
        eventRepository.delete(e);
    }

    /** A PIO may only manage events of their own organization. */
    private static void checkOwnership(Event e, User user) {
        if (user.getRole() == Role.PIO && (e.getOrganization() == null
                || !e.getOrganization().getId().equals(user.getOrganizationId()))) {
            throw new AccessDeniedException("PIOs can only manage their own organization's events.");
        }
    }

    private void apply(Event e, EventRequest r, User user) {
        e.setTitle(r.title());
        e.setDescription(r.description());
        e.setLocation(r.location());
        e.setEventDate(r.eventDate());
        Long orgId = user.getRole() == Role.PIO ? user.getOrganizationId() : r.organizationId();
        e.setOrganization(orgId == null ? null : organizationRepository.findById(orgId)
                .orElseThrow(() -> new NotFoundException("Organization not found")));
    }
}
