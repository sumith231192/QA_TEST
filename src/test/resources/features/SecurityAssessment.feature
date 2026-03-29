# ============================================================
# QA Security Assessment — Feature File
# Tasks: 1 (Secure Login), 2 (XSS & Input Validation), 3 (Session Management)
# Framework: Java + Selenium + Cucumber JUnit
# ============================================================

@Security
Feature: QA Security Assessment — Login, XSS, and Session Tests

  Background:
    Given the user is on the login page

  # ============================================================
  # TASK 1 — Secure Login Automation
  # ============================================================

  @Task1 @Login @ValidLogin
  Scenario: Valid credentials should authenticate the user successfully
    When the user enters valid username and valid password
    And the user clicks the login button
    Then the user should be redirected to the dashboard
    And the dashboard heading should confirm successful login

  @Task1 @Login @InvalidLogin @LogFail
  Scenario: Invalid credentials should display an error message and capture a screenshot
    When the user enters invalid username and invalid password
    And the user clicks the login button
    Then an error message should be displayed on the login page
    And a screenshot should be captured on authentication failure

  @Task1 @Login @CaptchaMFA
  Scenario: CAPTCHA and MFA challenges should be detected but not bypassed
    When the user enters valid username and valid password
    And the user clicks the login button
    Then the system should detect CAPTCHA presence if it exists
    And the system should detect MFA challenge if it is triggered
    And no automated bypass should be applied to CAPTCHA or MFA

#  @Task1 @Login @BotDetection
#  Scenario: Rapid automated requests should trigger bot detection responses
#    When the user sends rapid repeated login requests with invalid credentials
#    Then the application should trigger a bot detection or rate-limit response
#    And the response should indicate temporary access denial

  # ============================================================
  # TASK 2 — XSS & Input Validation Testing
  # ============================================================

  @Task2 @XSS @InputValidation
  Scenario: Basic XSS script injection in username field should be blocked
    When the user injects XSS payload type "basic-script" into the username field
    And the user enters any password and submits the form
    Then no JavaScript alert should be triggered on the page
    And the page source should not contain unescaped script tags

  @Task2 @XSS @InputValidation
  Scenario: Image-based XSS payload in password field should be sanitized
    When the user injects XSS payload type "basic-script" into the password field
    And the user submits the form
    Then no JavaScript alert should be triggered on the page
    And the input should be sanitized in the DOM

  @Task2 @XSS @InputValidation
  Scenario: Special characters in login fields should be handled safely
    When the user enters special characters into the username field
    And the user enters special characters into the password field
    And the user submits the form
    Then no system error or stack trace should be exposed in the response
    And the error message should be consistent and non-revealing

  @Task2 @XSS @InputValidation
  Scenario: Error messages should not reveal sensitive security details
    When the user enters an invalid username with value "admin"
    And the user enters an invalid password with value "wrong"
    And the user clicks the login button
    Then the error message should not reveal whether the username or password is incorrect


  # ============================================================
  # TASK 3 — Session Management Validation
  # ============================================================

  @Task3 @Session @TokenReuse
  Scenario: Old session token should be rejected after logout
    When the user logs in with valid credentials
    And the session cookies are captured before logout
    And the user logs out of the application
    And the user attempts to reuse the old session token by re-injecting cookies
    Then the application should reject the old session token

  @Task3 @Session @ConcurrentSessions
  Scenario: Multiple active sessions should invalidate redundant session tokens
    When the user logs in from the first browser session
    And the user logs in from a second browser session with the same credentials
    Then the first session token should be invalidated or flagged as redundant
    And the second session should be the only active valid session

  @Task3 @Session @CookieFlags
  Scenario: Session cookies should have Secure and HttpOnly flags set
    When the user logs in with valid credentials
    And the session cookies are retrieved from the browser
    Then the session cookie should have the HttpOnly flag enabled
    And the session cookie should have the Secure flag enabled
    And the cookie should not be accessible via JavaScript
