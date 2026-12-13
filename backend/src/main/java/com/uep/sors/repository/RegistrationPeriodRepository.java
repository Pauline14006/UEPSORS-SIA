package com.uep.sors.repository;

import com.uep.sors.entity.RegistrationPeriod;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RegistrationPeriodRepository extends JpaRepository<RegistrationPeriod, Long> {

    /** The most recent period for an organization (the one that decides if registration is open). */
    Optional<RegistrationPeriod> findFirstByOrganization_IdOrderByEndDateDesc(Long organizationId);

    List<RegistrationPeriod> findByOrganization_IdOrderByStartDateDesc(Long organizationId);
}
