import json
import re
import sys
from collections import Counter

sys.stdout.reconfigure(encoding="utf-8")

SOURCE = "TestAtlas/docs/parsed.json"
OUT = "TestAtlas/docs/import-items.json"

SECTION_RULES = [
    ("功能测试类", "FUNC", "FUNCTION", "BACKEND"),
    ("接口", "API", "API", "BACKEND"),
    ("前端测试类", "FE", "FUNCTION", "FRONTEND"),
    ("数据库测试类", "DB", "DATA", "DATABASE"),
    ("性能测试类", "PERF", "PERFORMANCE", "BACKEND"),
    ("安全测试类", "SEC", "SECURITY", "BACKEND"),
    ("兼容性测试类", "COMPAT", "COMPATIBILITY", "FRONTEND"),
    ("专项测试类", "SPECIAL", "FUNCTION", "BACKEND"),
]

PITFALLS = {
    "FUNC": "只测正向容易漏异常分支；注意前后空格、大小写和重复提交",
    "API": "注意 HTTP 状态码与业务 code 不一致；越权要用低权限账号验证",
    "FE": "注意空态、加载态和错误态；按钮隐藏不等于权限",
    "DB": "注意事务边界与并发写；金额用 decimal，不要用 float",
    "PERF": "压测要记录环境和数据量；只看平均响应会掩盖长尾",
    "SEC": "注意越权、注入和敏感信息回显；不要只测前端拦截",
    "COMPAT": "覆盖主流浏览器和分辨率；注意字体、滚动条和输入法差异",
    "SPECIAL": "注意与其他模块的联动；准备可回滚的数据和开关",
}

P0_WORDS = ("登录", "注册", "支付", "下单", "订单", "权限", "退款", "安全", "密码", "数据")


def difficulty_of(step_count):
    if step_count <= 3:
        return 1
    if step_count <= 6:
        return 2
    if step_count <= 8:
        return 3
    if step_count <= 11:
        return 4
    return 5


def clean_expected(text):
    # "4-6. " 这类跨段编号替换成分隔符，避免两句话粘在一起
    text = re.sub(r"\d+\s*[-~至]\s*\d+\s*[.、]\s*", "；", text)
    text = re.sub(r"(?<=[；。])\s*\d+\s*[.、]\s*", "；", text)
    text = re.sub(r"[；;]{2,}", "；", text)
    text = text.replace(" ；", "；").replace("； ", "；")
    text = re.sub(r"\s+", " ", text).strip("； ")
    if len(text) > 480:
        text = text[:478] + "…"
    return text


def section_short(section):
    text = section.split("（")[0]
    text = re.sub(r"^[一二三四五六七八九十]+、", "", text)
    return text.replace("测试类", "测试").strip()


def tags_of(title, section):
    cleaned = re.sub(r"(功能|测试|验证|检查|场景|方案)", " ", title)
    words = [w for w in re.split(r"[\s/、，,（）()]+", cleaned) if len(w) >= 2]
    tags = words[:4]
    short = section_short(section)
    if short and short not in tags:
        tags.append(short)
    return tags[:5]


def main():
    with open(SOURCE, encoding="utf-8") as handle:
        parsed = json.load(handle)

    result = []
    for item in parsed:
        code, test_type, target = "FUNC", "FUNCTION", "BACKEND"
        for keyword, c, t, g in SECTION_RULES:
            if keyword in item["section"]:
                code, test_type, target = c, t, g
                break

        steps = [s for s in item["steps"] if s]
        if not steps:
            steps = ["按测试场景准备数据并执行", "观察实际结果是否符合预期"]

        title = item["title"].strip()
        expected = clean_expected(item["expected"])
        priority = "P0" if any(word in title for word in P0_WORDS) and code in ("FUNC", "API") else "P1"
        if code in ("COMPAT", "SPECIAL"):
            priority = "P2"

        result.append({
            "categoryCode": code,
            "title": title,
            "testType": test_type,
            "target": target,
            "difficulty": difficulty_of(len(steps)),
            "priority": priority,
            "scenario": item["scenario"][:60] or title,
            "tags": tags_of(title, item["section"]),
            "steps": steps,
            "expected": expected or "符合需求描述",
            "tools": item["tools"][:100],
            "pitfalls": PITFALLS[code],
        })

    titles = Counter(item["title"] for item in result)
    duplicate = {k: v for k, v in titles.items() if v > 1}
    print("total:", len(result))
    print("by category:", json.dumps(dict(Counter(i["categoryCode"] for i in result)), ensure_ascii=False))
    print("by difficulty:", json.dumps(dict(Counter(i["difficulty"] for i in result)), ensure_ascii=False))
    print("duplicate titles:", json.dumps(duplicate, ensure_ascii=False))
    print("sample tags:", result[0]["tags"])
    print("sample expected:", result[0]["expected"][:160])

    with open(OUT, "w", encoding="utf-8") as handle:
        json.dump(result, handle, ensure_ascii=False, indent=1)
    print("written", OUT)


if __name__ == "__main__":
    main()
