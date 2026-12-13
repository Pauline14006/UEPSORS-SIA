package com.uep.sors;

/** A valid application form body for tests. */
final class ApplicationJson {

    private ApplicationJson() { }

    static String forOrg(long organizationId) {
        return """
                {"organizationId": %d, "contactNumber": "09171234567",
                 "reasonForJoining": "I want to serve the UEP community.",
                 "skills": "Writing and event planning."}
                """.formatted(organizationId);
    }
}
