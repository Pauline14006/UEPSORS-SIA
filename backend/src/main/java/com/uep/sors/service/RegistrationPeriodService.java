package com.uep.sors.service;

import com.uep.sors.dto.RegistrationPeriodRequest;
import com.uep.sors.entity.RegistrationPeriod;
import com.uep.sors.exception.NotFoundException;
import com.uep.sors.repository.OrganizationRepository;
import com.uep.sors.repository.RegistrationPeriodRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RegistrationPeriodService {

    private final RegistrationPeriodRepository periodRepository;
    private final OrganizationRepository organizationRepository;

    @Transactional(readOnly = true)
    public List<RegistrationPeriod> getAll() {
        return periodRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<RegistrationPeriod> getByOrganization(Long organizationId) {
        return periodRepository.findByOrganization_IdOrderByStartDateDesc(organizationId);
    }

    @Transactional
    public RegistrationPeriod create(RegistrationPeriodRequest r) {
        RegistrationPeriod p = new RegistrationPeriod();
        apply(p, r);
        return periodRepository.save(p);
    }

    @Transactional
    public RegistrationPeriod update(Long id, RegistrationPeriodRequest r) {
        RegistrationPeriod p = periodRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Registration period not found"));
        apply(p, r);
        return periodRepository.save(p);
    }

    private void apply(RegistrationPeriod p, RegistrationPeriodRequest r) {
        if (!r.endDate().isAfter(r.startDate())) {
            throw new IllegalArgumentException("End date must be after start date.");
        }
        p.setOrganization(organizationRepository.findById(r.organizationId())
                .orElseThrow(() -> new NotFoundException("Organization not found")));
        p.setStartDate(r.startDate());
        p.setEndDate(r.endDate());
        p.setIsActive(r.isActive() == null || r.isActive());
        p.setDescription(r.description());
    }
}
