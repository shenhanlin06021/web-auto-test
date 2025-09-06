Feature: 登录功能
  作为一个用户
  我想要能够登录到应用程序
  以便访问我的账户

  Background:
    Given user is on login page

  @smoke @regression
  Scenario: 使用有效凭据成功登录
    When user enters username "validuser"
    And user enters password "validpassword"
    And user clicks on login button
    Then user should be logged in successfully

  @regression
  Scenario: 使用无效凭据登录失败
    When user enters username "invaliduser"
    And user enters password "invalidpassword"
    And user clicks on login button
    Then user should see error message "Invalid credentials"

  @regression
  Scenario: Unsuccessful login with empty username
    When user enters username ""
    And user enters password "validpassword"
    And user clicks on login button
    Then user should see error message "Username is required"

  @regression
  Scenario: Unsuccessful login with empty password
    When user enters username "validuser"
    And user enters password ""
    And user clicks on login button
    Then user should see error message "Password is required"

  @regression
  Scenario: Login with remember me option
    When user enters username "validuser"
    And user enters password "validpassword"
    And user selects remember me option
    And user clicks on login button
    Then user should be logged in successfully

  @captcha @regression
  Scenario: Login with captcha
    When user enters username "validuser"
    And user enters password "validpassword"
    And user enters captcha
    And user clicks on login button
    Then user should be logged in successfully

  @smoke @regression
  Scenario Outline: Login with different user roles
    When user enters username "<username>"
    And user enters password "<password>"
    And user clicks on login button
    Then user should be logged in successfully

    Examples:
      | username  | password      |
      | admin     | adminpass     |
      | manager   | managerpass   |
      | user      | userpass      |

