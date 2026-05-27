package com.example.backup.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.Callable;

public final class RetryUtil {
    private static final Logger log = LoggerFactory.getLogger(RetryUtil.class);

    private RetryUtil() {
    }

    public static <T> T retry(Callable<T> callable, int attempts, long delayMs) throws Exception {
        Exception last = null;
        for (int i = 1; i <= attempts; i++) {
            try {
                return callable.call();
            } catch (Exception e) {
                last = e;
                log.warn("Attempt {}/{} failed: {}", i, attempts, e.toString());
                if (i < attempts) {
                    Thread.sleep(delayMs);
                }
            }
        }
        throw last;
    }
}
