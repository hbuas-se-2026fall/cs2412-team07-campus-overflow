Feature: 回答问题
  作为学生，我想回答同学的问题，以便分享解决方案。

  Scenario: 回答未删除的问题
    Given 学生 B 已登录且问题处于开放状态
    When 学生 B 提交至少 10 字的回答
    Then 返回 201
    And 问题的回答数加 1
    And 提问者收到回答通知

  Scenario: 回答已删除的问题
    Given 问题已被软删除
    When 学生 B 提交回答
    Then 返回 422 和 QA-1020
    And 不新增回答记录

  Scenario: 回答正文过短
    Given 学生 B 已登录
    When 提交不足 10 字的回答
    Then 返回 422 和 QA-1002
