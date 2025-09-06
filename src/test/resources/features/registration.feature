Feature: 用户注册功能
  作为一个新用户
  我想要注册一个账户
  以便访问应用程序

  Background:
    Given user is on registration page

  @smoke @regression
  Scenario: 使用有效数据成功注册用户
    When user enters registration username "newuser"
    And user enters registration email "newuser@example.com"
    And user enters registration password "Password123"
    And user confirms password "Password123"
    And user accepts terms and conditions
    And user clicks on register button
    Then user should be registered successfully

  @regression
  Scenario: 使用已存在的用户名注册失败
    When user enters registration username "existinguser"
    And user enters registration email "newuser@example.com"
    And user enters registration password "Password123"
    And user confirms password "Password123"
    And user accepts terms and conditions
    And user clicks on register button
    Then user should see registration error message "Username already exists"

  @regression
  Scenario: Unsuccessful registration with existing email
    When user enters registration username "newuser"
    And user enters registration email "existing@example.com"
    And user enters registration password "Password123"
    And user confirms password "Password123"
    And user accepts terms and conditions
    And user clicks on register button
    Then user should see registration error message "Email already exists"

  @regression
  Scenario: Unsuccessful registration with password mismatch
    When user enters registration username "newuser"
    And user enters registration email "newuser@example.com"
    And user enters registration password "Password123"
    And user confirms password "DifferentPassword"
    And user accepts terms and conditions
    And user clicks on register button
    Then user should see registration error message "Passwords do not match"

  @regression
  Scenario: Unsuccessful registration with weak password
    When user enters registration username "newuser"
    And user enters registration email "newuser@example.com"
    And user enters registration password "weak"
    And user confirms password "weak"
    And user accepts terms and conditions
    And user clicks on register button
    Then user should see registration error message "Password is too weak"

  @regression
  Scenario: Unsuccessful registration without accepting terms
    When user enters registration username "newuser"
    And user enters registration email "newuser@example.com"
    And user enters registration password "Password123"
    And user confirms password "Password123"
    And user clicks on register button
    Then user should see registration error message "You must accept the terms and conditions"

  @captcha @regression
  Scenario: Registration with captcha
    When user enters registration username "newuser"
    And user enters registration email "newuser@example.com"
    And user enters registration password "Password123"
    And user confirms password "Password123"
    And user accepts terms and conditions
    And user enters registration captcha
    And user clicks on register button
    Then user should be registered successfully

  @regression
  Scenario: Cancel registration process
    When user enters registration username "newuser"
    And user enters registration email "newuser@example.com"
    And user clicks on cancel registration button
    Then user is on login page