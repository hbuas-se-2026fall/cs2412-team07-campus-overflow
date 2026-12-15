Feature: 投票与声誉
  作为登录用户，我想对问题和回答投票，以便表达内容质量。

  Scenario: 对他人回答投赞成票
    Given 学生 A 已登录且不是该回答作者
    When 学生 A 投 +1 票
    Then 返回 200，scoreDelta 为 1
    And 回答作者声誉增加 10

  Scenario: 赞改踩
    Given 学生 A 已给回答投 +1
    When 学生 A 改为 -1
    Then 返回 scoreDelta 为 -2
    And 作者声誉变化为 -12

  Scenario: 给自己的内容投票
    Given 学生 B 是回答作者
    When 学生 B 给自己的回答投 +1
    Then 返回 422 和 QA-1015
