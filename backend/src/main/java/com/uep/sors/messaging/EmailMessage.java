package com.uep.sors.messaging;

import java.io.Serializable;

/** Message on the notification.email queue. */
public record EmailMessage(String to, String subject, String html, String type) implements Serializable { }
