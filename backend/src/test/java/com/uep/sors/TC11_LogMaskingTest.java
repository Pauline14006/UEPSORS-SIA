package com.uep.sors;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.spi.LoggingEvent;
import com.uep.sors.logging.DataMasker;
import com.uep.sors.logging.MaskingConverter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** TC-11 (Security): emails, student numbers, phone numbers, OTPs and JWTs are masked in logs. */
class TC11_LogMaskingTest {

    @Test
    @DisplayName("TC-11 Personal data is masked")
    void masksPersonalData() {
        String line = "Application from juan.delacruz@gmail.com, student 221456, phone 09171234589, "
                + "OTP 482913, token eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJqdWFuIn0.abc123_-XYZ";
        String masked = DataMasker.mask(line);

        assertThat(masked)
                .contains("j***@gmail.com").doesNotContain("juan.delacruz")
                .contains("****56").doesNotContain("221456")
                .contains("0917*****89").doesNotContain("09171234589")
                .contains("OTP [REDACTED]").doesNotContain("482913")
                .contains("[REDACTED-JWT]").doesNotContain("eyJhbGci");
    }

    @Test
    @DisplayName("TC-11 The logback converter applies the masking to log events")
    void converterMasksLogEvents() {
        MaskingConverter converter = new MaskingConverter();
        converter.setContext(new LoggerContext());
        LoggingEvent event = new LoggingEvent();
        event.setLevel(Level.INFO);
        event.setMessage("Login OTP sent to maria.santos@uep.edu.ph");
        // transform() is what logback calls with the rendered inner pattern
        String out = (String) org.springframework.test.util.ReflectionTestUtils.invokeMethod(
                converter, "transform", event, event.getFormattedMessage());
        assertThat(out).isEqualTo("Login OTP sent to m***@uep.edu.ph");
    }
}
