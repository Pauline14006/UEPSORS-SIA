package com.uep.sors.logging;

import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.pattern.CompositeConverter;

/** Logback converter used as %mask(...) in logback-spring.xml: every log line passes through DataMasker. */
public class MaskingConverter extends CompositeConverter<ILoggingEvent> {

    @Override
    protected String transform(ILoggingEvent event, String in) {
        return DataMasker.mask(in);
    }
}
