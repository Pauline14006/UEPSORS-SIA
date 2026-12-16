package com.uep.sors.entity;

public enum Role {
    STUDENT, ADMIN, PIO, EDITOR_IN_CHIEF, GUEST;

    /** Officer accounts that run one organization: a PIO, or the Editor-in-Chief of a publication. */
    public boolean isOrganizationOfficer() {
        return this == PIO || this == EDITOR_IN_CHIEF;
    }

    /** Position shown in the organization's officer list. */
    public String officerTitle() {
        return this == EDITOR_IN_CHIEF ? "Editor-in-Chief" : "PIO";
    }
}
