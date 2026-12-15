Feature: 管理员下架违规回答
  作为管理员，我想在网页上软下架违规回答，同时保留已采纳的演示回答。

  Scenario: 管理员在页面下架普通回答
    Given 管理员已登录且问题下有两条回答
    When 管理员点击第二条回答的“下架回答”并确认
    Then 接口返回 204
    And 学生刷新详情页后看不到该回答
    And 已采纳的第一条回答仍可见

  Scenario: 普通学生执行下架
    Given 学生 B 已登录
    When 学生 B 直接调用 DELETE /api/v1/answers/{id}
    Then 返回 403 AUTH-403
    And 回答未被软删除

  Scenario: 下架已采纳回答
    Given 回答是问题的已采纳答案
    When 管理员打开问题详情
    Then 该回答不显示“下架回答”按钮
    And 已采纳状态与内容保持不变
