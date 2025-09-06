Feature: Forgot Password Functionality
  As a user
  I want to reset my password
  So that I can regain access to my account

  Background:
    Given user is on forgot password page

  @smoke @regression
  Scenario: Successful password reset with valid email
    When user enters email "validuser@example.com" for password reset
    And user clicks on reset password button
    Then user should see password reset confirmation message

  @regression
  Scenario: Unsuccessful password reset with invalid email
    When user enters email "invalid@example.com" for password reset
    And user clicks on reset password button
    Then user should see password reset error message "Email not found"

  @regression
  Scenario: Unsuccessful password reset with empty email
    When user enters email "" for password reset
    And user clicks on reset password button
    Then user should see password reset error message "Email is required"

  @captcha @regression
  Scenario: Password reset with captcha
    When user enters email "validuser@example.com" for password reset
    And user enters forgot password captcha
    And user clicks on reset password button
    Then user should see password reset confirmation message

  @regression
  Scenario: Cancel password reset process
    When user enters email "validuser@example.com" for password reset
    And user clicks on cancel password reset button
    Then user is on login page