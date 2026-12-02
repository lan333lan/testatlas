import json
import sys
from collections import Counter

sys.stdout.reconfigure(encoding="utf-8")

FILES = [
    "TestAtlas/docs/cases-1.json",
    "TestAtlas/docs/cases-2.json",
    "TestAtlas/docs/cases-3.json",
]
OUT = "TestAtlas/docs/cases-all.json"

cases = []
for path in FILES:
    with open(path, encoding="utf-8") as handle:
        cases.extend(json.load(handle))

titles = Counter(case["title"] for case in cases)
duplicates = {k: v for k, v in titles.items() if v > 1}

print("cases:", len(cases))
print("duplicates:", json.dumps(duplicates, ensure_ascii=False))
print("avg steps:", round(sum(len(c["steps"]) for c in cases) / len(cases), 1))
print("tags sample:", [c["tags"] for c in cases[:3]])

with open(OUT, "w", encoding="utf-8") as handle:
    json.dump(cases, handle, ensure_ascii=False, indent=1)
print("written", OUT)
