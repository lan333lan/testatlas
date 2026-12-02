import json
import re
import sys

import docx

sys.stdout.reconfigure(encoding="utf-8")

PATH = "TestAtlas/docs/source.docx"
OUT = "TestAtlas/docs/parsed.json"

doc = docx.Document(PATH)

SECTION_MAP = {
    "功能测试类": ("FUNCTION", "BACKEND"),
    "接口": ("API", "BACKEND"),
    "前端测试类": ("FUNCTION", "FRONTEND"),
    "数据库测试类": ("DATA", "DATABASE"),
    "性能测试类": ("PERFORMANCE", "BACKEND"),
    "安全测试类": ("SECURITY", "BACKEND"),
    "兼容性测试类": ("COMPATIBILITY", "FRONTEND"),
    "专项测试类": ("FUNCTION", "BACKEND"),
}

items = []
current = None
section = ""


def flush():
    if current is not None:
        items.append(current)


for paragraph in doc.paragraphs:
    text = paragraph.text.strip()
    if not text:
        continue
    style = paragraph.style.name or ""
    if style == "Heading 2":
        section = text
        continue
    if style == "Heading 3":
        flush()
        current = {"section": section, "title": text, "lines": []}
        continue
    if current is not None:
        current["lines"].append(text)

flush()

print("raw items:", len(items))

LABELS = ["测试场景", "测试目的", "前置条件", "测试步骤", "预期结果", "涉及工具"]
SPLIT = re.compile("(" + "|".join(LABELS) + r")[:：]")


def parse_item(raw):
    full = "\n".join(raw["lines"])
    parts = SPLIT.split(full)
    fields = {}
    index = 1
    while index < len(parts) - 1:
        label = parts[index]
        content = parts[index + 1].strip()
        fields[label] = content
        index += 2

    def clean_lines(content):
        rows = []
        for line in content.split("\n"):
            line = re.sub(r"^\s*\d+\s*[.、)）]\s*", "", line).strip()
            line = re.sub(r"^\s*[（(]\d+[)）]\s*", "", line).strip()
            if line:
                rows.append(line)
        return rows

    steps = clean_lines(fields.get("测试步骤", ""))
    expected_rows = clean_lines(fields.get("预期结果", ""))
    expected = "；".join(expected_rows) if expected_rows else ""

    title = re.sub(r"^方案\s*\d+\s*[:：]\s*", "", raw["title"]).strip()
    return {
        "section": raw["section"],
        "title": title,
        "scenario": fields.get("测试场景", ""),
        "purpose": fields.get("测试目的", ""),
        "precondition": fields.get("前置条件", ""),
        "steps": steps,
        "expected": expected,
        "tools": fields.get("涉及工具", ""),
    }


parsed = [parse_item(item) for item in items]

# 统计
sections = {}
for item in parsed:
    sections[item["section"]] = sections.get(item["section"], 0) + 1
print("sections:", json.dumps(sections, ensure_ascii=False))
print("no steps:", sum(1 for i in parsed if not i["steps"]))
print("no expected:", sum(1 for i in parsed if not i["expected"]))
print("no tools:", sum(1 for i in parsed if not i["tools"]))
print("avg steps:", round(sum(len(i["steps"]) for i in parsed) / len(parsed), 1))
print("long expected(>450):", sum(1 for i in parsed if len(i["expected"]) > 450))

with open(OUT, "w", encoding="utf-8") as handle:
    json.dump(parsed, handle, ensure_ascii=False, indent=1)

print("written", OUT)
for item in parsed[:3]:
    print(json.dumps(item, ensure_ascii=False)[:500])
