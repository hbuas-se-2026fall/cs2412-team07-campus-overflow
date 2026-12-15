Feature: 管理员审批校园身份
  作为管理员，我想在网页上查看待认证学生并通过认证。

  Scenario: 通过待认证学生
    Given 管理员已登录
    And 存在一个 verified=false 的学生
    When 管理员打开“管理台”并点击“通过认证”
    Then 接口返回 204
    And 该学生从待认证列表消失
    And 审计日志记录 USER_VERIFIED

  Scenario: 普通学生访问管理台
    Given 学生 A 已登录但角色为 STUDENT
    When 学生 A 直接访问 /api/v1/admin/users?verified=false
    Then 返回 403 AUTH-403
    And 前端导航不显示“管理台”入口

  Scenario: 管理员创建教职工账号
    Given 管理员已登录
    When 填写 4–20 位工号、姓名、邮箱、合法密码并选择 TEACHER
    Then 返回 201
    And 创建的账号 verified=true，可直接登录
