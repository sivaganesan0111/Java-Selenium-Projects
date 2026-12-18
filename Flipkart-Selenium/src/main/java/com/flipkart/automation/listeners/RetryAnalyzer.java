package com.flipkart.automation.listeners;

import com.flipkart.automation.config.ConfigReader;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/**
 * Re-runs a test that failed because of the browser or the live site, up to {@code retry.count} times.
 * Assertion failures are real defects and website restrictions (rate limits, block pages) do not clear up
 * on an immediate retry, so neither is retried.
 */
public class RetryAnalyzer implements IRetryAnalyzer {

    private static final Logger LOG = LogManager.getLogger(RetryAnalyzer.class);
    static final String RESTRICTION = "Website restriction";

    // One analyzer can serve every row of a data provider, so attempts are counted per parameter set.
    private final Map<List<Object>, Integer> attempts = new ConcurrentHashMap<>();

    @Override
    public boolean retry(ITestResult result) {
        Throwable failure = result.getThrowable();
        if (!isRetryable(failure)) {
            return false;
        }
        int used = attempts.merge(Arrays.asList(result.getParameters()), 1, Integer::sum);
        boolean retry = used <= ConfigReader.getInt("retry.count");
        if (retry) {
            LOG.warn("RETRY {} (attempt {}) after: {}", result.getMethod().getMethodName(), used + 1, failure.toString());
        }
        return retry;
    }

    private static boolean isRetryable(Throwable failure) {
        if (failure == null || failure instanceof AssertionError) {
            return false;
        }
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
            if (cause.getMessage() != null && cause.getMessage().contains(RESTRICTION)) {
                return false;
            }
        }
        return true;
    }
}
