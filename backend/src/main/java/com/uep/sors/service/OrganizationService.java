package com.uep.sors.service;

import com.uep.sors.config.CacheConfig;
import com.uep.sors.dto.OrganizationDTO;
import com.uep.sors.dto.OrganizationRequest;
import com.uep.sors.entity.Organization;
import com.uep.sors.exception.NotFoundException;
import com.uep.sors.repository.OrganizationRepository;
import com.uep.sors.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Organization and Content Directory: organizations. Reads are cached (Redis), writes evict the cache. */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrganizationService {

    private final OrganizationRepository organizationRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    @Cacheable(value = CacheConfig.ORGANIZATIONS, unless = "#result.isEmpty()")
    public List<OrganizationDTO> getAllOrganizations() {
        log.info("Cache miss: loading organizations from the database");
        return organizationRepository.findAll().stream().map(OrganizationDTO::from).toList();
    }

    @Transactional(readOnly = true)
    @Cacheable(value = CacheConfig.ORGANIZATION, key = "#id")
    public OrganizationDTO getOrganizationById(Long id) {
        log.info("Cache miss: loading organization {} from the database", id);
        return organizationRepository.findById(id).map(OrganizationDTO::from)
                .orElseThrow(() -> new NotFoundException("Organization not found"));
    }

    @Transactional(readOnly = true)
    public List<OrganizationDTO> getByCategory(String category) {
        return organizationRepository.findByCategoryIgnoreCase(category).stream().map(OrganizationDTO::from).toList();
    }

    @Transactional(readOnly = true)
    public List<OrganizationDTO> searchByName(String name) {
        return organizationRepository.findByNameContainingIgnoreCase(name).stream().map(OrganizationDTO::from).toList();
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(value = CacheConfig.ORGANIZATIONS, allEntries = true),
            @CacheEvict(value = CacheConfig.ORGANIZATION, allEntries = true)})
    public OrganizationDTO create(OrganizationRequest request) {
        Organization o = new Organization();
        apply(o, request);
        o = organizationRepository.saveAndFlush(o);
        setOfficers(o, request);
        return OrganizationDTO.from(organizationRepository.save(o));
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(value = CacheConfig.ORGANIZATIONS, allEntries = true),
            @CacheEvict(value = CacheConfig.ORGANIZATION, allEntries = true),
            @CacheEvict(value = CacheConfig.EVENTS, allEntries = true),
            @CacheEvict(value = CacheConfig.ARTICLES, allEntries = true)})
    public OrganizationDTO update(Long id, OrganizationRequest request) {
        Organization o = organizationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Organization not found"));
        apply(o, request);
        setOfficers(o, request);
        return OrganizationDTO.from(organizationRepository.save(o));
    }

    /** Fails with 400 if applications, events or periods still reference the organization (FK). */
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = CacheConfig.ORGANIZATIONS, allEntries = true),
            @CacheEvict(value = CacheConfig.ORGANIZATION, allEntries = true)})
    public void delete(Long id) {
        Organization o = organizationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Organization not found"));
        organizationRepository.delete(o);
        organizationRepository.flush();
    }

    private static void apply(Organization o, OrganizationRequest r) {
        o.setName(r.name().trim());
        o.setDescription(r.description());
        o.setCategory(r.category());
        o.setLogoUrl(r.logoUrl());
    }

    /**
     * Replaces the officer list when the request includes one. Old rows are flushed out first:
     * Hibernate inserts before it deletes, which would break UNIQUE(user_id, organization_id)
     * when the same person is kept as an officer.
     */
    private void setOfficers(Organization o, OrganizationRequest r) {
        if (r.officers() == null) return;
        long distinct = r.officers().stream().map(OrganizationRequest.Officer::userId).distinct().count();
        if (distinct != r.officers().size()) {
            throw new IllegalArgumentException("A user can hold only one officer position in an organization.");
        }
        o.clearOfficers();
        organizationRepository.saveAndFlush(o);
        for (OrganizationRequest.Officer officer : r.officers()) {
            o.addOfficer(userRepository.findById(officer.userId())
                            .orElseThrow(() -> new NotFoundException("User " + officer.userId() + " not found")),
                    officer.position().trim(), officer.dateElected());
        }
    }
}
