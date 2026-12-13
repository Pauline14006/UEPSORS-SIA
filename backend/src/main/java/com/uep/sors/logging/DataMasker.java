package com.uep.sors.logging;

import java.util.regex.Pattern;

/**
 * Masks personal data before it is written to logs or the audit trail.
 *
 *   juan.delacruz@gmail.com -> j***@gmail.com
 *   09171234589             -> 0917*****89
 *   221456 (student number) -> ****56
 *   OTP / code 123456       -> OTP [REDACTED]
 *   eyJhbGciOi... (JWT)     -> [REDACTED-JWT]
 */
public final class DataMasker {

    private DataMasker() { }

    private static final Pattern JWT = Pattern.compile("eyJ[A-Za-z0-9_-]+\\.[A-Za-z0-9_-]+\\.[A-Za-z0-9_-]+");
    private static final Pattern BEARER = Pattern.compile("(?i)(bearer\\s+)[A-Za-z0-9._-]+");
    private static final Pattern EMAIL = Pattern.compile(
            "\\b([A-Za-z0-9])[A-Za-z0-9._%+-]*@([A-Za-z0-9.-]+\\.[A-Za-z]{2,})\\b");
    private static final Pattern PHONE = Pattern.compile("(?<!\\d)(09\\d{2})\\d{5}(\\d{2})(?!\\d)");
    private static final Pattern OTP = Pattern.compile("(?i)\\b(otp|code)(\\W{0,3})\\d{6}(?!\\d)");
    private static final Pattern STUDENT_NO = Pattern.compile("(?<![\\d-])\\d{4}(\\d{2})(?![\\d-])");
    private static final Pattern PASSWORD = Pattern.compile("(?i)(\"?password\"?\\s*[=:]\\s*\"?)[^\\s\",}]+");

    public static String mask(String input) {
        if (input == null || input.isEmpty()) return input;
        String s = JWT.matcher(input).replaceAll("[REDACTED-JWT]");
        s = BEARER.matcher(s).replaceAll("$1[REDACTED]");
        s = PASSWORD.matcher(s).replaceAll("$1[REDACTED]");
        s = EMAIL.matcher(s).replaceAll("$1***@$2");
        s = PHONE.matcher(s).replaceAll("$1*****$2");
        s = OTP.matcher(s).replaceAll("$1$2[REDACTED]");
        s = STUDENT_NO.matcher(s).replaceAll("****$1");
        return s;
    }
}
