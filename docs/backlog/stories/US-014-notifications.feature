Feature: 通知与已读
  作为用户，我想收到回答、采纳和提及通知，并只标记自己的通知为已读。

  Scenario: 回答被采纳后收到通知
    Given 学生 B 的回答被学生 A 采纳
    When 学生 B 打开通知页
    Then 列表中出现 ANSWER_ACCEPTED 通知
    And 顶部未读数包含该通知

  Scenario: 标记自己的通知为已读
    Given 学生 B 已登录且有一条未读通知
    When 学生 B 标记该通知为已读
    Then 返回 204
    And 未读数减 1

  Scenario: 标记他人的通知
    Given 通知属于学生 B
    When 学生 A 调用标记已读接口
    Then 返回 403 和 DIS-3001
