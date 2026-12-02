package com.testatlas.requirement;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.testatlas.catalog.TestItemMapper;
import com.testatlas.requirement.dto.AnalysisResult;
import com.testatlas.requirement.dto.FlowStep;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * 需求 → 测试流程/要素。
 * 不依赖 AI：关键词命中场景模板 + 通用清单，结果稳定、可解释。
 */
@Service
public class RequirementService {

    private final RequirementMapper requirementMapper;
    private final TestItemMapper testItemMapper;
    private final ObjectMapper objectMapper;

    public RequirementService(RequirementMapper requirementMapper,
                              TestItemMapper testItemMapper,
                              ObjectMapper objectMapper) {
        this.requirementMapper = requirementMapper;
        this.testItemMapper = testItemMapper;
        this.objectMapper = objectMapper;
    }

    public AnalysisResult analyze(long userId, String rawText) {
        String text = rawText == null ? "" : rawText;
        List<SceneTemplate> matched = TEMPLATES.stream()
                .filter(template -> template.keywords.stream().anyMatch(text::contains))
                .toList();

        Set<String> scenes = new LinkedHashSet<>();
        Set<String> scope = new LinkedHashSet<>();
        Set<String> elements = new LinkedHashSet<>();
        Set<String> risks = new LinkedHashSet<>();

        if (matched.isEmpty()) {
            scenes.add("通用业务功能");
            scope.addAll(GENERIC_SCOPE);
            elements.addAll(GENERIC_ELEMENTS);
            risks.addAll(GENERIC_RISKS);
        } else {
            matched.forEach(template -> {
                scenes.add(template.name);
                scope.addAll(template.scope);
                elements.addAll(template.elements);
                risks.addAll(template.risks);
            });
        }

        List<FlowStep> flow = new ArrayList<>();
        int order = 1;
        for (String[] step : GENERIC_FLOW) {
            flow.add(new FlowStep(order++, step[0], step[1], step[2]));
        }
        for (SceneTemplate template : matched) {
            for (String[] step : template.flow) {
                flow.add(new FlowStep(order++, step[0], step[1], step[2]));
            }
        }

        String relatedKeyword = matched.isEmpty() ? "登录" : matched.get(0).keywords.get(0);
        List<String> related = testItemMapper.search(null, null, null, null, relatedKeyword)
                .stream().limit(5).map(item -> item.getTitle()).toList();

        AnalysisResult result = new AnalysisResult(
                List.copyOf(scenes),
                List.copyOf(scope),
                flow,
                List.copyOf(elements),
                List.copyOf(risks),
                related);

        try {
            RequirementAnalysis record = new RequirementAnalysis();
            record.setUserId(userId);
            record.setRawText(text);
            record.setOutputJson(objectMapper.writeValueAsString(result));
            requirementMapper.insert(record);
        } catch (Exception ignored) {
            // 历史记录失败不影响主流程
        }
        return result;
    }

    public List<RequirementAnalysis> recent(long userId) {
        return requirementMapper.recent(userId);
    }

    // ---------------- 模板 ----------------

    private static final List<String[]> GENERIC_FLOW = List.of(
            new String[]{"入门", "读懂需求，列出功能点与状态机", "把需求拆成「功能 × 规则 × 状态」，标出异常分支"},
            new String[]{"入门", "正常流（Happy Path）", "每条核心链路至少一条正向用例，先确认能走通"},
            new String[]{"基础", "参数校验与边界", "必填、类型、长度、范围、枚举、特殊字符、空值"},
            new String[]{"基础", "业务异常与状态非法", "状态不允许、额度不足、重复操作、超时"},
            new String[]{"进阶", "权限与越权", "换角色、换 ID、直接调接口，验证数据归属"},
            new String[]{"进阶", "并发与幂等", "同一请求重复提交、两人同时操作同一资源"},
            new String[]{"困难", "数据一致性与补偿", "事务边界、失败重试、对账/补偿、历史数据兼容"},
            new String[]{"困难", "性能与故障", "P99、并发、依赖超时、降级、恢复"}
    );

    private static final List<String> GENERIC_SCOPE = List.of(
            "核心正向流程",
            "参数校验与边界值",
            "业务异常与状态非法",
            "权限与数据归属",
            "重复提交与并发",
            "数据落库与一致性"
    );

    private static final List<String> GENERIC_ELEMENTS = List.of(
            "需求背景与目标用户",
            "功能清单与优先级",
            "业务流程图（含异常分支）",
            "状态机：状态、动作、合法/非法迁移",
            "字段规则：类型、长度、必填、默认值、校验",
            "接口契约：入参、出参、错误码",
            "权限矩阵：角色 × 操作",
            "验收标准（Given-When-Then）",
            "影响范围与回归清单"
    );

    private static final List<String> GENERIC_RISKS = List.of(
            "只测正向，异常分支遗漏",
            "权限只在前端控制，接口可绕过",
            "并发下重复写入或超卖",
            "历史数据未兼容，上线后旧数据展示异常"
    );

    private static final List<SceneTemplate> TEMPLATES = List.of(
            new SceneTemplate(
                    "支付退款",
                    List.of("支付", "退款", "回调", "金额", "手续费", "渠道"),
                    List.of("全额支付", "部分退款", "多次退款", "退款到余额/原路", "支付回调", "重复回调", "金额不一致", "签名校验"),
                    List.of(
                            new String[]{"基础", "回调验签与幂等", "同一回调重复到达只处理一次，签名错误直接拒绝"},
                            new String[]{"进阶", "退款金额与订单金额勾稽", "累计退款不能超过实付，精度到分"},
                            new String[]{"困难", "渠道对账与差错处理", "平台与渠道单边、金额不符、状态不符"}
                    ),
                    List.of("退款状态机", "退款金额计算规则", "回调地址与重试策略", "渠道签名算法", "退款单号唯一性"),
                    List.of("重复回调导致重复退款", "退款金额用 double 丢精度", "回调先处理业务后验签")
            ),
            new SceneTemplate(
                    "订单库存",
                    List.of("订单", "库存", "下单", "购买", "商品", "超卖"),
                    List.of("正常下单", "库存不足", "库存为 0", "并发抢购", "重复提交", "取消订单", "超时未支付"),
                    List.of(
                            new String[]{"基础", "库存扣减原子性", "条件更新或唯一约束，库存不能为负"},
                            new String[]{"进阶", "并发下单不超卖", "多请求同时抢同一库存，成功数等于库存"},
                            new String[]{"困难", "取消/超时后的库存回补", "回补幂等，不能多补或漏补"}
                    ),
                    List.of("库存扣减时机", "订单状态机", "取消与超时规则", "幂等键", "超卖兜底策略"),
                    List.of("先查后扣导致超卖", "取消订单重复回补库存", "支付超时未释放库存")
            ),
            new SceneTemplate(
                    "登录认证",
                    List.of("登录", "注册", "密码", "token", "认证", "账号"),
                    List.of("正确登录", "密码错误", "账号不存在", "连续失败锁定", "token 过期", "退出登录", "多端登录"),
                    List.of(
                            new String[]{"基础", "密码错误提示不泄露账号是否存在", "统一提示，响应时间接近"},
                            new String[]{"进阶", "token 过期与退出后失效", "旧 token 不能继续访问"},
                            new String[]{"困难", "暴力破解与撞库防护", "限流、锁定、验证码、异常登录告警"}
                    ),
                    List.of("密码存储方式", "token 有效期与刷新", "失败次数阈值", "多端互踢策略"),
                    List.of("提示语区分账号不存在", "退出只清前端 token", "无限重试可爆破")
            ),
            new SceneTemplate(
                    "权限控制",
                    List.of("权限", "角色", "越权", "管理员", "审批人"),
                    List.of("角色可见范围", "按钮级权限", "接口级权限", "数据归属", "横向越权", "纵向越权"),
                    List.of(
                            new String[]{"基础", "低权限账号看不到管理入口", "前端隐藏 + 后端拒绝"},
                            new String[]{"进阶", "改 ID 访问他人数据被拒绝", "详情/修改/删除都要校验归属"},
                            new String[]{"困难", "权限变更后的会话一致性", "降权后旧 token 不能继续操作"}
                    ),
                    List.of("角色与权限矩阵", "数据归属字段", "越权返回码", "权限缓存与失效"),
                    List.of("只在前端隐藏按钮", "列表过滤但详情不校验", "权限缓存未失效")
            ),
            new SceneTemplate(
                    "对账结算",
                    List.of("对账", "结算", "账单", "清分", "差错"),
                    List.of("双边一致", "单边差异", "金额不符", "状态不符", "重复流水", "跨天/跨月", "重复对账"),
                    List.of(
                            new String[]{"基础", "双边完全一致时零差异", "匹配数 = 两边笔数，汇总金额相等"},
                            new String[]{"进阶", "差异分类正确", "长款/短款/单边/金额不符分别落池"},
                            new String[]{"困难", "重复对账幂等", "同一天跑两次不重复记账"}
                    ),
                    List.of("对账维度与匹配键", "差异分类定义", "差错处理流程", "日切规则", "金额精度"),
                    List.of("金额用浮点比较", "差异只统计不落明细", "重复对账重复记账")
            ),
            new SceneTemplate(
                    "消息通知",
                    List.of("消息", "通知", "推送", "站内信", "短信", "邮件"),
                    List.of("实时收发", "离线消息", "断线重连", "重复消息", "乱序", "敏感词", "多端已读"),
                    List.of(
                            new String[]{"基础", "在线实时到达", "延迟可接受，顺序正确"},
                            new String[]{"进阶", "断网重连补消息", "按序号补齐，不丢不重"},
                            new String[]{"困难", "多端已读位点同步", "一端已读，另一端同步"}
                    ),
                    List.of("消息序号生成", "离线存储与拉取", "重连补偿", "去重键", "敏感词策略"),
                    List.of("只重连不补消息", "服务端生成 ID 无法去重", "已读位点按端存储不一致")
            ),
            new SceneTemplate(
                    "文件上传",
                    List.of("上传", "文件", "附件", "图片", "下载"),
                    List.of("正常上传", "超大文件", "错误类型", "伪装类型", "断点续传", "并发上传", "文件名特殊字符"),
                    List.of(
                            new String[]{"基础", "大小与类型限制", "超限返回明确错误，不 OOM"},
                            new String[]{"进阶", "按文件头校验真实类型", "改扩展名不能绕过"},
                            new String[]{"困难", "分片/断点续传一致性", "重传不产生重复文件"}
                    ),
                    List.of("大小上限", "允许的类型", "存储路径与命名", "访问权限", "病毒扫描"),
                    List.of("只看扩展名", "用户文件名拼路径导致穿越", "内存一次性读大文件")
            ),
            new SceneTemplate(
                    "审批流程",
                    List.of("审批", "流程", "会签", "驳回", "工单", "状态流转"),
                    List.of("提交", "多级审批", "会签/或签", "驳回重提", "撤回", "超时", "转交"),
                    List.of(
                            new String[]{"基础", "合法流转走通", "状态、审批人、通知都正确"},
                            new String[]{"进阶", "非法流转被拒绝", "跳级、重复审批、越权审批返回 409/403"},
                            new String[]{"困难", "并发审批与超时", "两人同时审批只生效一次，超时自动流转"}
                    ),
                    List.of("状态机与流转规则", "审批人计算规则", "驳回后的重提策略", "超时规则", "操作日志"),
                    List.of("状态机只在页面控制", "并发审批重复通过", "驳回后数据未重置")
            )
    );

    private record SceneTemplate(
            String name,
            List<String> keywords,
            List<String> scope,
            List<String[]> flow,
            List<String> elements,
            List<String> risks) {
    }
}
