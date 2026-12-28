package com.group42.common.support;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.TimeoutError;
import java.util.function.Supplier;
import org.junit.jupiter.api.Assertions;

/** Assertion for UI values. Waits for the expected value first, because the page updates after a click. */
public final class Check {

    private Check() {
    }

    public static <T> void eventually(Page page, T expected, Supplier<T> actual) {
        try {
            page.waitForCondition(() -> expected.equals(actual.get()));
        } catch (TimeoutError e) {
            // the assertion below reports expected and actual
        }
        Assertions.assertEquals(expected, actual.get());
    }
}
