package com.uep.sors;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * TC-16 (DB rules): the database itself rejects bad rows, even SQL typed straight into it
 * without going through the API. Each statement names the CHECK rule that stops it.
 * Each test rolls back.
 */
@Transactional
class TC16_DatabaseRulesTest extends IntegrationTestBase {

    @Autowired EntityManager entityManager;

    private void rejectedBy(String rule, String sql) {
        assertThatThrownBy(() -> entityManager.createNativeQuery(sql).executeUpdate())
                .isInstanceOf(PersistenceException.class)
                .hasStackTraceContaining(rule.toUpperCase());
    }

    @Test
    @DisplayName("TC-16 Year level must be 1 to 6, and every account except the admin needs student details")
    void usersRules() {
        rejectedBy("chk_users_year_level",
                "UPDATE users SET year_level = 9 WHERE email = 'student2@uep.edu.ph'");
        rejectedBy("chk_users_student_details",
                "UPDATE users SET birth_date = NULL WHERE email = 'student2@uep.edu.ph'");
        // The admin is not a student, so it has no student ID, birth date, program or year level.
        Object adminStudentId = entityManager.createNativeQuery(
                "SELECT student_id FROM users WHERE role = 'ADMIN'").getSingleResult();
        assertThat(adminStudentId).isNull();
    }

    @Test
    @DisplayName("TC-16 Categories must come from the fixed lists")
    void categoryRules() {
        rejectedBy("chk_organizations_category",
                "UPDATE organizations SET category = 'Sports' WHERE name = 'Balangaw'");
        rejectedBy("chk_articles_category",
                "UPDATE articles SET category = 'Gossip'");
    }

    @Test
    @DisplayName("TC-16 Registration must end after it starts; reviews must match the application status")
    void dateAndReviewRules() {
        rejectedBy("chk_periods_dates",
                "UPDATE registration_periods SET end_date = start_date");
        rejectedBy("chk_applications_review",
                "UPDATE applications SET status = 'APPROVED', reviewed_at = NULL, reviewed_by = NULL WHERE status = 'PENDING'");
        rejectedBy("chk_applications_review",
                "UPDATE applications SET status = 'PENDING' WHERE status = 'APPROVED'");
    }
}
