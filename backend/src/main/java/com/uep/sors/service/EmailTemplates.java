package com.uep.sors.service;

import com.uep.sors.messaging.EmailMessage;
import org.springframework.web.util.HtmlUtils;

/** HTML email bodies. Pure functions: no sending happens here. */
public final class EmailTemplates {

    private EmailTemplates() { }

    private static String frame(String inner) {
        return """
                <div style="font-family:Arial,sans-serif;max-width:480px;margin:auto;border:1px solid #ddd;border-radius:12px;overflow:hidden;">
                  <div style="background:#131045;padding:24px;text-align:center;">
                    <h2 style="color:#FFD700;margin:0;">UEP SORS</h2>
                    <p style="color:#fff;margin:4px 0 0;">Student Organization Registration System</p>
                  </div>
                  <div style="padding:32px;background:#ffffff;">%s</div>
                </div>
                """.formatted(inner);
    }

    public static EmailMessage otp(String to, String code, String type) {
        boolean login = "LOGIN".equals(type);
        String subject = login ? "UEP SORS - Your Login Verification Code" : "UEP SORS - Verify Your Email";
        String action = login ? "log in" : "complete your registration";
        String inner = """
                <p style="font-size:16px;color:#333;">Use the code below to %s:</p>
                <div style="text-align:center;margin:24px 0;">
                  <span style="display:inline-block;background:#FFD700;color:#131045;font-size:36px;font-weight:700;letter-spacing:10px;padding:16px 32px;border-radius:10px;">%s</span>
                </div>
                <p style="font-size:14px;color:#666;">This code expires in <strong>10 minutes</strong>.</p>
                <p style="font-size:14px;color:#999;">If you did not request this, please ignore this email.</p>
                """.formatted(action, code);
        return new EmailMessage(to, subject, frame(inner), "OTP_" + type);
    }

    public static EmailMessage applicationStatus(String to, String name, String org, String status, String notes) {
        boolean approved = "APPROVED".equals(status);
        String subject = approved ? "UEP SORS - Your application to " + org + " was approved"
                : "UEP SORS - Update on your application to " + org;
        String inner = """
                <p style="font-size:16px;color:#333;">Hi %s,</p>
                <p style="font-size:16px;color:#333;">Your application to <strong>%s</strong> is now <strong>%s</strong>.</p>
                %s
                <p style="font-size:14px;color:#999;">Log in to UEP SORS to see the details.</p>
                """.formatted(HtmlUtils.htmlEscape(name), HtmlUtils.htmlEscape(org), status,
                notes == null || notes.isBlank() ? ""
                        : "<p style=\"font-size:14px;color:#666;\">Notes from the officer: " + HtmlUtils.htmlEscape(notes) + "</p>");
        return new EmailMessage(to, subject, frame(inner), "APPLICATION_" + status);
    }
}
