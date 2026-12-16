package com.uep.sors.security;

import com.uep.sors.entity.Role;
import com.uep.sors.entity.User;
import org.springframework.security.access.AccessDeniedException;

/**
 * What an organization officer may publish and manage (articles and events):
 * a PIO only for their own organization; the Editor-in-Chief of the publication for the publication
 * and for campus-wide items that belong to no organization. Admins may manage everything.
 * Students and guests never get this far: the controllers' @PreAuthorize rules stop them first.
 */
public final class OfficerScope {

    private OfficerScope() {
    }

    public static boolean canManage(User user, Long organizationId) {
        return switch (user.getRole()) {
            case PIO -> organizationId != null && organizationId.equals(user.getOrganizationId());
            case EDITOR_IN_CHIEF -> organizationId == null || organizationId.equals(user.getOrganizationId());
            default -> true;
        };
    }

    /** Organization to save an item under. A PIO always posts for their own organization. */
    public static Long target(User user, Long requestedOrganizationId, String what) {
        if (user.getRole() == Role.PIO) {
            return user.getOrganizationId();
        }
        check(user, requestedOrganizationId, what);
        return requestedOrganizationId;
    }

    public static void check(User user, Long organizationId, String what) {
        if (!canManage(user, organizationId)) {
            throw new AccessDeniedException(user.getRole() == Role.EDITOR_IN_CHIEF
                    ? "The Editor-in-Chief can only manage the publication's " + what + " and campus-wide " + what + "."
                    : "PIOs can only manage their own organization's " + what + ".");
        }
    }
}
