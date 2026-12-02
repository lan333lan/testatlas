import sys
import docx

path = sys.argv[1] if len(sys.argv) > 1 else "TestAtlas/docs/source.docx"
doc = docx.Document(path)

print("paragraphs:", len(doc.paragraphs), "tables:", len(doc.tables))

print("\n===== 段落（前 120 条非空） =====")
count = 0
for index, paragraph in enumerate(doc.paragraphs):
    text = paragraph.text.strip()
    if not text:
        continue
    style = paragraph.style.name if paragraph.style else ""
    print(f"[{index}][{style}] {text}")
    count += 1
    if count >= 120:
        break

print("\n===== 表格（前 3 个） =====")
for table_index, table in enumerate(doc.tables[:3]):
    print(f"\n-- table {table_index}: rows={len(table.rows)} cols={len(table.columns)}")
    for row in table.rows[:6]:
        cells = [cell.text.strip().replace("\n", " ") for cell in row.cells]
        print(" | ".join(cells))
