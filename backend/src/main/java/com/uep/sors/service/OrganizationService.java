package com.uep.sors.service;

import com.uep.sors.config.CacheConfig;
import com.uep.sors.dto.OrganizationDTO;
import com.uep.sors.dto.OrganizationRequest;
import com.uep.sors.entity.Organization;
import com.uep.sors.exception.NotFoundException;
import com.uep.sors.repository.OrganizationRepository;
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
        if (r.officers() != null) o.setOfficerNames(r.officers());
    }
}
