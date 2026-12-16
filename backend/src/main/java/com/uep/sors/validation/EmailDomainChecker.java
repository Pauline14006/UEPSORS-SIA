package com.uep.sors.validation;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.naming.NameNotFoundException;
import javax.naming.NamingException;
import javax.naming.directory.Attribute;
import javax.naming.directory.DirContext;
import javax.naming.directory.InitialDirContext;
import java.util.Hashtable;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Checks that an email domain has a mail server (a DNS MX record), so login codes are not sent
 * to a mistyped domain such as "gmial.com". If DNS itself cannot be reached the check passes,
 * so an outage never blocks sign-up; results are cached per domain.
 */
@Component
public class EmailDomainChecker {

    private static final Logger log = LoggerFactory.getLogger(EmailDomainChecker.class);
    private final Map<String, Boolean> cache = new ConcurrentHashMap<>();

    public boolean canReceiveMail(String domain) {
        if (domain == null || domain.isBlank()) return false;
        String key = domain.toLowerCase();
        Boolean known = cache.get(key);
        if (known != null) return known;
        Boolean result = lookup(key);
        if (result == null) return true;   // DNS unreachable: let it through, ask again next time
        cache.put(key, result);
        return result;
    }

    /** true or false from DNS, or null when DNS could not be reached. */
    private Boolean lookup(String domain) {
        Hashtable<String, String> env = new Hashtable<>();
        env.put("java.naming.factory.initial", "com.sun.jndi.dns.DnsContextFactory");
        env.put("com.sun.jndi.dns.timeout.initial", "2000");
        env.put("com.sun.jndi.dns.timeout.retries", "1");
        DirContext ctx = null;
        try {
            ctx = new InitialDirContext(env);
            Attribute mx = ctx.getAttributes(domain, new String[]{"MX"}).get("MX");
            return mx != null && mx.size() > 0;
        } catch (NameNotFoundException e) {
            return false;
        } catch (NamingException e) {
            log.warn("Email domain check skipped for {}: {}", domain, e.getMessage());
            return null;
        } finally {
            if (ctx != null) try { ctx.close(); } catch (NamingException ignored) { }
        }
    }
}
