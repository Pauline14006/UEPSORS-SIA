package com.uep.sors.repository;

import com.uep.sors.entity.Application;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {

    List<Application> findByOrganization_IdOrderBySubmittedAtDesc(Long organizationId);

    List<Application> findByUser_IdOrderBySubmittedAtDesc(Long userId);

    List<Application> findByUser_StudentIdOrderBySubmittedAtDesc(String studentId);

    /** At most one row per (user, organization): enforced by uk_application_user_org. */
    Optional<Application> findByUser_IdAndOrganization_Id(Long userId, Long organizationId);
}
