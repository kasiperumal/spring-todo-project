package com.kasiperumal.todo;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.kasiperumal.todo.api.RequestLoggingFilter;
import java.util.List;
import org.slf4j.LoggerFactory;

/**
 * Karate Java-interop helper: captures formatted log messages from
 * {@link RequestLoggingFilter} for the duration between {@link #start()} and
 * {@link #stop()}.
 *
 * <p>Returns {@code false} from {@link #start()} when running against an
 * external server (i.e. the {@code baseUrl} system property is set), because
 * logs from a remote process are not accessible in-process. Callers should
 * guard assertions with the returned flag.
 */
public class LogCapture {

    private static ListAppender<ILoggingEvent> active;

    /** Starts capturing; returns {@code false} when in external-server mode. */
    public static boolean start() {
        if (!System.getProperty("baseUrl", "").isBlank()) {
            return false;
        }
        active = new ListAppender<>();
        active.start();
        filterLogger().addAppender(active);
        return true;
    }

    /** Stops capturing and returns formatted message strings. */
    public static List<String> stop() {
        if (active == null) {
            return List.of();
        }
        filterLogger().detachAppender(active);
        List<String> messages = active.list.stream()
                .map(ILoggingEvent::getFormattedMessage)
                .toList();
        active = null;
        return messages;
    }

    private static Logger filterLogger() {
        return (Logger) LoggerFactory.getLogger(RequestLoggingFilter.class);
    }
}
