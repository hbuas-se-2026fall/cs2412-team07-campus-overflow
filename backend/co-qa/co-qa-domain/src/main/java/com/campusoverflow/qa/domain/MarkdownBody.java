package com.campusoverflow.qa.domain;

import com.campusoverflow.shared.domain.Guard;

/** 问题/回答正文：上限 30000，长度不合法错误码 QA-1002。 */
public record MarkdownBody(String value) {

    /**
     * 问题正文工厂：问题正文长度规则（下限口径待团队统一后确认）。
     */
    public static MarkdownBody ofQuestion(String raw) {
        String checked = Guard.requireText(raw, 10, 30000, "QA-1002", "问题正文");
        return new MarkdownBody(checked);
    }

    /**
     * 回答正文工厂：回答正文长度规则（下限口径待团队统一后确认）。
     */
    public static MarkdownBody ofAnswer(String raw) {
        String checked = Guard.requireText(raw, 5, 30000, "QA-1002", "回答正文");
        return new MarkdownBody(checked);
    }
}
