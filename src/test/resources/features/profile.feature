Feature: User Profile Functionality
  As a logged in user
  I want to manage my profile
  So that I can update my information and change my password

  Background:
    Given user is logged in with username "validuser" and password "validpassword"
    And user is on profile page

  @smoke @regression
  Scenario: View user profile information
    Then user profile should display username "validuser"
    And user profile should display email "validuser@example.com"

  @regression
  Scenario: Change user password successfully
    When user clicks on change password button
    And user enters current password "validpassword"
    And user enters new password "newpassword123"
    And user confirms new password "newpassword123"
    And user clicks on save button
    Then user should see password change success message

  @regression
  Scenario: Unsuccessful password change with incorrect current password
    When user clicks on change password button
    And user enters current password "wrongpassword"
    And user enters new password "newpassword123"
    And user confirms new password "newpassword123"
    And user clicks on save button
    Then user should see profile error message "Current password is incorrect"

  @regression
  Scenario: Unsuccessful password change with password mismatch
    When user clicks on change password button
    And user enters current password "validpassword"
    And user enters new password "newpassword123"
    And user confirms new password "differentpassword"
    And user clicks on save button
    Then user should see profile error message "Passwords do not match"

  @regression
  Scenario: Cancel password change
    When user clicks on change password button
    And user enters current password "validpassword"
    And user enters new password "newpassword123"
    And user confirms new password "newpassword123"
    And user clicks on cancel button
    Then user is on profile page