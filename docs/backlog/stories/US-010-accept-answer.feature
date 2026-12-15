Feature: 采纳最佳答案
  作为提问者，我想采纳一个答案，以便告诉后来者哪个方案有效。

  Scenario: 提问者采纳他人回答
    Given 学生 A 是提问者且问题尚未采纳
    When 学生 A 采纳学生 B 的回答
    Then 返回 204
    And 该回答置顶并标记为已采纳
    And 学生 B 的声誉增加 15
    And 学生 B 收到 ANSWER_ACCEPTED 通知

  Scenario: 非提问者采纳
    Given 学生 B 不是提问者
    When 学生 B 调用采纳接口
    Then 返回 403 和 QA-3001
    And 问题的 acceptedAnswerId 不变

  Scenario: 重复采纳
    Given 问题已经采纳了回答
    When 提问者再次采纳另一条回答
    Then 返回 409 和 QA-2002
