package com.campusoverflow.bootstrap.demo;

import com.campusoverflow.identity.api.IdentityApi;
import com.campusoverflow.identity.application.AdminUserService;
import com.campusoverflow.identity.application.CourseService;
import com.campusoverflow.identity.application.CreateCourseCommand;
import com.campusoverflow.identity.application.CreateStaffCommand;
import com.campusoverflow.identity.application.RegisterUserCommand;
import com.campusoverflow.identity.application.UserRegistrationService;
import com.campusoverflow.identity.domain.CourseRole;
import com.campusoverflow.qa.application.command.AnswerCommandService;
import com.campusoverflow.qa.application.command.CommentService;
import com.campusoverflow.qa.application.command.PostCommentCommand;
import com.campusoverflow.qa.application.command.PostQuestionCommand;
import com.campusoverflow.qa.application.command.QuestionCommandService;
import com.campusoverflow.qa.application.command.VoteService;
import com.campusoverflow.qa.domain.TargetType;
import com.campusoverflow.reputation.application.BountyService;
import com.campusoverflow.shared.security.Actor;
import com.campusoverflow.shared.security.Role;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 演示数据（仅 demo profile 生效）：一门课、6 个账号、20 个问题，覆盖提问→回答→投票→认证→采纳→评论→悬赏全链路。
 * 密码只从 {@code co.demo.password} 注入，不写入源码或日志。
 */
@Component
@Profile("demo")
public class DemoDataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataSeeder.class);

    private final IdentityApi identity;
    private final UserRegistrationService registration;
    private final AdminUserService admins;
    private final CourseService courses;
    private final QuestionCommandService questions;
    private final AnswerCommandService answers;
    private final VoteService votes;
    private final CommentService comments;
    private final BountyService bounties;
    private final String password;

    public DemoDataSeeder(IdentityApi identity, UserRegistrationService registration, AdminUserService admins,
                          CourseService courses, QuestionCommandService questions, AnswerCommandService answers,
                          VoteService votes, CommentService comments, BountyService bounties,
                          @Value("${co.demo.password}") String password) {
        this.identity = identity;
        this.registration = registration;
        this.admins = admins;
        this.courses = courses;
        this.questions = questions;
        this.answers = answers;
        this.votes = votes;
        this.comments = comments;
        this.bounties = bounties;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (identity.findByDisplayName("系统管理员").isPresent()) {
            log.info("演示数据已存在，跳过初始化");
            return;
        }
        Actor system = new Actor(0L, "system", Role.ADMIN); // 引导用虚拟主体，仅用于创建第一个管理员

        long adminId = admins.createStaff(system, new CreateStaffCommand("admin01", "系统管理员",
                "admin@campus.edu.cn", password, Role.ADMIN, "信息中心"));
        Actor admin = new Actor(adminId, "系统管理员", Role.ADMIN);

        long teacherId = admins.createStaff(admin, new CreateStaffCommand("T2001", "王老师", "wang@campus.edu.cn",
                password, Role.TEACHER, "计算机工程学院"));
        long taId = admins.createStaff(admin, new CreateStaffCommand("TA3001", "李助教", "li@campus.edu.cn",
                password, Role.TA, "计算机工程学院"));
        Actor teacher = new Actor(teacherId, "王老师", Role.TEACHER);
        Actor ta = new Actor(taId, "李助教", Role.TA);

        long mingId = registration.register(new RegisterUserCommand("2023001", "小明", "ming@campus.edu.cn",
                password, "计算机工程学院", "计科2301"));
        long hongId = registration.register(new RegisterUserCommand("2023002", "小红", "hong@campus.edu.cn",
                password, "计算机工程学院", "计科2301"));
        long gangId = registration.register(new RegisterUserCommand("2023003", "小刚", "gang@campus.edu.cn",
                password, "计算机工程学院", "计科2302"));
        Actor ming = new Actor(mingId, "小明", Role.STUDENT);
        Actor hong = new Actor(hongId, "小红", Role.STUDENT);
        Actor gang = new Actor(gangId, "小刚", Role.STUDENT);
        List.of(mingId, hongId, gangId).forEach(id -> admins.verify(admin, id));

        long courseId = courses.create(teacher, new CreateCourseCommand("CS2001", "数据结构", "2026-秋"));
        courses.join(ta, courseId);
        courses.assignRole(teacher, courseId, taId, CourseRole.TA);
        List.of(ming, hong, gang).forEach(s -> courses.join(s, courseId));

        long q1 = questions.post(ming, new PostQuestionCommand(courseId, "红黑树插入新节点后为什么必须旋转？",
                """
                课上讲到红黑树插入后要做变色和旋转，我理解变色是为了维持“红节点不能相邻”，
                但是为什么某些情况下仅靠变色不够、一定要旋转？有没有一个直观的解释方式？

                ```java
                void insertFixup(Node z) { /* ... */ }
                ```
                """, List.of("数据结构", "红黑树")));

        long a1 = answers.submit(hong, q1, """
                关键在于**黑高**这个不变量：变色只能在局部交换红黑属性，不能改变某条路径上的黑节点个数分布；
                当“父节点与叔节点”颜色不同（叔节点为黑）时，单纯变色会破坏黑高平衡，只能通过旋转把子树结构改成
                可以合法变色的形态。可以这样记：**叔红变色、叔黑旋转**。
                """);
        answers.submit(teacher, q1, """
                补充一个动手的办法：用 5、3、7、1、2 这个序列手工插入一遍，
                在每一步画出树并标注黑高，你会看到第 5 个元素插入时不旋转必然出现两个相邻红节点。
                """);

        votes.cast(gang, TargetType.ANSWER, a1, 1);
        votes.cast(ming, TargetType.ANSWER, a1, 1);
        votes.cast(gang, TargetType.QUESTION, q1, 1);
        answers.endorse(teacher, a1);
        answers.accept(ming, q1, a1);
        comments.post(gang, new PostCommentCommand(TargetType.ANSWER, a1, null, "@小红 “叔红变色、叔黑旋转”这个口诀太好记了，谢谢！"));

        long q2 = questions.post(gang, new PostQuestionCommand(courseId,
                "Spring Boot 中 @Transactional 为什么在同类方法调用时会失效？",
                """
                我在 Service 里写了 `public void a() { b(); }`，其中 `b()` 上标了 `@Transactional`，
                但是抛异常后数据并没有回滚。换成从另一个 Bean 调用 `b()` 就正常了，这是为什么？
                """, List.of("java", "spring-boot", "事务")));
        bounties.open(teacher, q2, 50, 7);

        questions.post(hong, new PostQuestionCommand(courseId, "MySQL 的 ngram 全文索引是如何支持中文检索的？",
                """
                默认的全文索引按空格分词，对中文几乎无效。课程项目里用到了 `WITH PARSER ngram`，
                想知道它的分词粒度 `ngram_token_size` 如何影响检索效果和索引体积？
                """, List.of("mysql", "全文检索")));

        List<SeedQuestion> additional = List.of(
                new SeedQuestion("Java 中 HashMap 扩容为什么使用 2 的幂？", "想理解位运算、哈希分布和扩容迁移之间的关系，请结合一个小例子说明。", List.of("java", "数据结构")),
                new SeedQuestion("Spring 事务传播行为 REQUIRED 与 REQUIRES_NEW 有什么区别？", "课程项目里既有主事务又有审计记录，怎样选择传播行为才能避免意外回滚？", List.of("java", "spring-boot", "事务")),
                new SeedQuestion("MySQL 联合索引为什么要遵守最左前缀？", "请从 B+ 树的排序方式解释最左前缀，并说明范围查询后的列为何可能失效。", List.of("mysql", "数据库")),
                new SeedQuestion("Redis 缓存穿透、击穿和雪崩如何区分？", "三个术语很容易混淆，希望给出触发条件、影响和常用治理方法的对照。", List.of("redis", "缓存")),
                new SeedQuestion("React useEffect 的清理函数什么时候执行？", "轮询通知数量时需要避免组件卸载后继续更新状态，清理函数具体在哪些时机运行？", List.of("react", "前端")),
                new SeedQuestion("TypeScript 中 unknown 为什么比 any 更安全？", "处理后端错误响应时应该选择 unknown 还是 any，怎样做类型收窄比较合适？", List.of("typescript", "前端")),
                new SeedQuestion("REST API 的幂等性应该如何设计？", "重复提交投票和事件消费都需要幂等，希望了解幂等键、唯一约束和状态机的取舍。", List.of("rest", "架构")),
                new SeedQuestion("DDD 聚合边界应该如何确定？", "一个业务操作涉及问题、回答和声誉时，哪些对象应该放在同一个聚合里？", List.of("ddd", "架构")),
                new SeedQuestion("Outbox 模式怎样保证事件最终送达？", "请解释本地事务、轮询发布、重试和消费者幂等之间的配合关系。", List.of("outbox", "架构")),
                new SeedQuestion("Docker Compose 健康检查与 depends_on 有什么关系？", "服务启动顺序不能代表真正可用，怎样用健康检查避免后端过早连接数据库？", List.of("docker", "运维")),
                new SeedQuestion("Prometheus counter 和 gauge 应该怎样选择？", "请求数、在线会话数和队列积压分别适合哪种指标类型，为什么？", List.of("prometheus", "运维")),
                new SeedQuestion("JUnit 5 参数化测试适合哪些场景？", "领域边界值很多，怎样用参数化测试减少重复同时保持失败信息清晰？", List.of("java", "测试")),
                new SeedQuestion("ArchUnit 如何约束分层架构？", "希望禁止领域层依赖 Spring 和 JPA，同时限制跨上下文访问，应该写哪些规则？", List.of("archunit", "测试", "ddd")),
                new SeedQuestion("中文全文检索如何验证召回率？", "除了搜索一个固定词，还应准备哪些同义词、短语和边界用例来评估搜索效果？", List.of("全文检索", "测试")),
                new SeedQuestion("软删除数据为什么还需要查询过滤？", "记录标记 deleted 后，列表、详情、搜索索引和缓存分别应如何处理？", List.of("数据库", "架构")),
                new SeedQuestion("Web 会话过期后前端应如何提示？", "接口返回 401 时怎样保留用户输入、跳转登录并避免无限重试？", List.of("安全", "前端")),
                new SeedQuestion("Markdown 内容如何防止 XSS？", "既要支持代码块和链接，又不能执行 script 或危险 URL，前后端应如何分层净化？", List.of("安全", "前端"))
        );
        int index = 0;
        for (SeedQuestion seed : additional) {
            Actor author = index++ % 3 == 0 ? ming : index % 3 == 0 ? hong : gang;
            questions.post(author, new PostQuestionCommand(courseId, seed.title(), seed.body(), seed.tags()));
        }

        log.info("演示数据初始化完成：管理员 admin01 / 教师 T2001 / 助教 TA3001 / 学生 2023001-2023003；密码由运行环境提供");
    }

    private record SeedQuestion(String title, String body, List<String> tags) {
    }
}
