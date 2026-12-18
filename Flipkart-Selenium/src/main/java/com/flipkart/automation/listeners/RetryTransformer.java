package com.flipkart.automation.listeners;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import org.testng.IAnnotationTransformer;
import org.testng.annotations.ITestAnnotation;

/**
 * Gives every test the {@link RetryAnalyzer}, so no test needs its own {@code retryAnalyzer} attribute.
 * TestNG only accepts annotation transformers from the suite file or the command line, so the Surefire
 * configuration in pom.xml registers it for every way of running the tests.
 */
public class RetryTransformer implements IAnnotationTransformer {

    @Override
    @SuppressWarnings("rawtypes") // TestNG declares these parameters as raw types.
    public void transform(ITestAnnotation annotation, Class testClass, Constructor testConstructor, Method testMethod) {
        annotation.setRetryAnalyzer(RetryAnalyzer.class);
    }
}
