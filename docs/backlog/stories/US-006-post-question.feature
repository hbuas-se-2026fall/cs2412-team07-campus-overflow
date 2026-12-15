Feature: 发布带标签的问题
  作为学生，我想发布带标签的问题，以便同学按主题找到它。

  Scenario: 发布合法问题
    Given 学生 A 已登录且已加入课程
    When 提交 10–150 字标题、至少 20 字正文和 1–5 个标签
    Then 返回 201
    And 问题出现在最新列表首位
    And 标签已转为小写并去重

  Scenario: 标签数量为 0 或 6
    Given 学生 A 已登录
    When 提交 0 个标签或 6 个标签
    Then 返回 422 和 QA-1005
    And 问题不被保存

  Scenario: 未登录发布
    Given 访客未登录
    When 调用发布问题接口
    Then 返回 401 AUTH-401
