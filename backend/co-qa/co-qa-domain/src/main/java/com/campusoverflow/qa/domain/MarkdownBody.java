package com.campusoverflow.qa.domain;

import com.campusoverflow.shared.domain.Guard;

/** 问题/回答正文：问题 20–30000、回答 10–30000，长度不合法错误码 QA-1002。 */
public record MarkdownBody(String value) {

    /**
     * 问题正文工厂：问题正文 20–30000 字符。
     */
    public static MarkdownBody ofQuestion(String raw) {
        String checked = Guard.requireText(raw, 20, 30000, "QA-1002", "问题正文");
        return new MarkdownBody(checked);
    }

    /**
     * 回答正文工厂：回答正文 10–30000 字符。
     */
    public static MarkdownBody ofAnswer(String raw) {
        String checked = Guard.requireText(raw, 10, 30000, "QA-1002", "回答正文");
        return new MarkdownBody(checked);
    }
}
