package demo.sec.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class AuditLog {
    private static final Logger LOG = LogManager.getLogger("audit");

    private AuditLog() {}

    public static void info(String actor, String message) {
        LOG.info("actor=" + actor + " " + message);
    }

    public static void warn(String actor, String message) {
        LOG.warn("actor=" + actor + " " + message);
    }
}
