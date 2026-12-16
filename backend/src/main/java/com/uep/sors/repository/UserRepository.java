package com.uep.sors.repository;

import com.uep.sors.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import com.uep.sors.entity.Role;
import java.util.Collection;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);
    Optional<User> findByStudentId(String studentId);
    Boolean existsByEmail(String email);
    Boolean existsByStudentId(String studentId);

    /** The officer account (PIO or Editor-in-Chief) of an organization, if it has one. */
    Optional<User> findFirstByOrganization_IdAndRoleIn(Long organizationId, Collection<Role> roles);
}