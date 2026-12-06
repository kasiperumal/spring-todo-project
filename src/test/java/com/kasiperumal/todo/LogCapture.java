package com.kasiperumal.todo;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.kasiperumal.todo.api.RequestLoggingFilter;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.LoggerFactory;

/**
 * Captures log lines from {@link RequestLoggingFilter} so Karate scenarios can assert on them
 * via {@code Java.type('com.kasiperumal.todo.LogCapture')}.
 */
public class LogCapture {

    private static final ListAppender<ILoggingEvent> appender = new ListAppender<>();
    private static volatile boolean installed = false;

    private static synchronized void install() {
        if (!installed) {
            Logger logger = (Logger) LoggerFactory.getLogger(RequestLoggingFilter.class);
            appender.start();
            logger.addAppender(appender);
            installed = true;
        }
    }

    public static void clear() {
        install();
        synchronized (appender.list) {
            appender.list.clear();
        }
    }

    public static String getLastLine() {
        install();
        synchronized (appender.list) {
            List<ILoggingEvent> copy = new ArrayList<>(appender.list);
            return copy.isEmpty() ? null : copy.get(copy.size() - 1).getFormattedMessage();
        }
    }
}
