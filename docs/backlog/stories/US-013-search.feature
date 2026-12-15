Feature: 中文搜索与筛选
  作为用户，我想用中文关键词和标签查找问题。

  Scenario: 中文关键词命中
    Given 问题标题包含“红黑树”
    When 搜索关键词“红黑树”
    Then 返回结果包含该问题
    And 结果标记是否已采纳

  Scenario: 单字关键词
    Given 已登录或未登录用户
    When 搜索关键词“树”
    Then 返回 422 和 DIS-1001

  Scenario: 按标签和未回答筛选
    Given 多个问题带有不同标签和回答数
    When 选择标签“java”并勾选“仅看未回答”
    Then 只返回同时满足两个条件的问题
