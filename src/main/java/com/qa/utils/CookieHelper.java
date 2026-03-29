package com.qa.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.Cookie;
import org.openqa.selenium.WebDriver;

import java.util.Set;

/**
 * CookieHelper — utility methods for cookie and session management assertions.
 * Covers: HttpOnly, Secure flags, SameSite attribute, cookie retrieval and deletion.
 */
public class CookieHelper {

    private static final Logger logger = LogManager.getLogger(CookieHelper.class);

    private CookieHelper() {}

    /**
     * Returns all cookies for the current domain.
     */
    public static Set<Cookie> getAllCookies(WebDriver driver) {
        Set<Cookie> cookies = driver.manage().getCookies();
        logger.info("Total cookies found: {}", cookies.size());
        cookies.forEach(c -> logger.debug("Cookie -> name={} | httpOnly={} | secure={} | sameSite={}",
                c.getName(), c.isHttpOnly(), c.isSecure(), c.getSameSite()));
        return cookies;
    }

    /**
     * Returns a specific cookie by name, or null if not found.
     */
    public static Cookie getCookieByName(WebDriver driver, String name) {
        Cookie cookie = driver.manage().getCookieNamed(name);
        if (cookie == null) {
            logger.warn("Cookie '{}' not found in current session.", name);
        } else {
            logger.info("Cookie found -> name={} | httpOnly={} | secure={} | domain={} | sameSite={}",
                    cookie.getName(), cookie.isHttpOnly(), cookie.isSecure(),
                    cookie.getDomain(), cookie.getSameSite());
        }
        return cookie;
    }

    /**
     * Checks if the given cookie has the HttpOnly flag.
     */
    public static boolean isHttpOnly(Cookie cookie) {
        boolean result = cookie != null && cookie.isHttpOnly();
        logger.info("Cookie '{}' HttpOnly flag: {}", cookie != null ? cookie.getName() : "null", result);
        return result;
    }

    /**
     * Checks if the given cookie has the Secure flag.
     */
    public static boolean isSecure(Cookie cookie) {
        boolean result = cookie != null && cookie.isSecure();
        logger.info("Cookie '{}' Secure flag: {}", cookie != null ? cookie.getName() : "null", result);
        return result;
    }

    /**
     * Deletes all cookies — simulates a session logout on browser level.
     */
    public static void deleteAllCookies(WebDriver driver) {
        driver.manage().deleteAllCookies();
        logger.info("All cookies deleted from current browser session.");
    }

    /**
     * Saves the current session cookies for later re-injection (session replay test).
     */
    public static Set<Cookie> captureSessionSnapshot(WebDriver driver) {
        Set<Cookie> snapshot = driver.manage().getCookies();
        logger.info("Session snapshot captured — {} cookies stored.", snapshot.size());
        return snapshot;
    }

    /**
     * Re-injects a previously captured set of cookies (session replay attack simulation).
     */
    public static void reInjectCookies(WebDriver driver, Set<Cookie> cookies) {
        cookies.forEach(c -> {
            try {
                driver.manage().addCookie(c);
                logger.info("Re-injected cookie: {}", c.getName());
            } catch (Exception e) {
                logger.warn("Could not re-inject cookie '{}': {}", c.getName(), e.getMessage());
            }
        });
    }
}
