Feature: 使用 JSON 数据进行 Google 搜索
  作为一个用户
  我想使用 JSON 文件中的数据在 Google 上搜索
  以便验证数据驱动的搜索功能

#  Background:
#    Given user is on Google home page

  @google @dataDriven
  Scenario: 使用 JSON 中的查询词在 Google 上搜索
    Given user is on Google home page
#    When user searches Google with query from json file "search/google_search.json" for index 0
#    Then Google results should contain keyword from json

#  @google @dataDriven
#  Scenario Outline: Search Google with query from JSON
#    When user searches Google with query from json file "<jsonFile>" for index <index>
#    Then Google results should contain keyword from json
#
#    Examples:
#      | jsonFile                      | index |
#      | search/google_search.json     | 0     |
#      | search/google_search.json     | 1     |