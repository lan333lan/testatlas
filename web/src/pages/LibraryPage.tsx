import { useEffect, useState, type FormEvent } from "react";
import { useQuery } from "@tanstack/react-query";
import { fetchCategories, fetchItem, fetchItems } from "../api/catalog";
import { TARGETS, TEST_TYPES, starParts, type TestItem } from "../types";

export default function LibraryPage() {
  const initial = new URLSearchParams(location.search);
  const initialCategory = initial.get("categoryId");
  const [keyword, setKeyword] = useState("");
  const [appliedKeyword, setAppliedKeyword] = useState("");
  const [categoryId, setCategoryId] = useState<number | undefined>(
    initialCategory ? Number(initialCategory) : undefined,
  );
  const [testType, setTestType] = useState<string | undefined>(initial.get("type") ?? undefined);
  const [target, setTarget] = useState<string | undefined>(initial.get("target") ?? undefined);
  const [maxDifficulty, setMaxDifficulty] = useState<number | undefined>(
    initial.get("maxDifficulty") ? Number(initial.get("maxDifficulty")) : undefined,
  );
  const [selectedId, setSelectedId] = useState<number | undefined>();

  const { data: categories } = useQuery({ queryKey: ["categories"], queryFn: fetchCategories });

  const { data: items, isLoading } = useQuery({
    queryKey: ["items", testType, target, maxDifficulty, categoryId, appliedKeyword],
    queryFn: () =>
      fetchItems({
        type: testType,
        target,
        maxDifficulty,
        categoryId,
        keyword: appliedKeyword,
      }),
  });

  const { data: detail } = useQuery({
    queryKey: ["item", selectedId],
    queryFn: () => fetchItem(selectedId as number),
    enabled: selectedId !== undefined,
  });

  useEffect(() => {
    if (selectedId === undefined && items && items.length > 0) {
      setSelectedId(items[0].id);
    }
  }, [items, selectedId]);

  function submitSearch(event: FormEvent) {
    event.preventDefault();
    setAppliedKeyword(keyword.trim());
  }

  function toggle(current: string | undefined, next: string, setter: (v: string | undefined) => void) {
    setter(current === next ? undefined : next);
  }

  return (
    <div className="library">
      <aside className="filters">
        <form className="search-box" onSubmit={submitSearch}>
          <input
            value={keyword}
            onChange={(e) => setKeyword(e.target.value)}
            placeholder="搜标题或标签，如 幂等"
          />
          <button type="submit">搜索</button>
        </form>

        <FilterGroup title="场景">
          <button
            className={`chip ${categoryId === undefined ? "active" : ""}`}
            onClick={() => setCategoryId(undefined)}
          >
            全部
          </button>
          {categories?.map((category) => (
            <button
              key={category.id}
              className={`chip ${categoryId === category.id ? "active" : ""}`}
              onClick={() => setCategoryId(categoryId === category.id ? undefined : category.id)}
            >
              {category.name}
            </button>
          ))}
        </FilterGroup>

        <FilterGroup title="测试类型">
          {Object.entries(TEST_TYPES).map(([code, label]) => (
            <button
              key={code}
              className={`chip ${testType === code ? "active" : ""}`}
              onClick={() => toggle(testType, code, setTestType)}
            >
              {label}
            </button>
          ))}
        </FilterGroup>

        <FilterGroup title="测试端">
          {Object.entries(TARGETS).map(([code, label]) => (
            <button
              key={code}
              className={`chip ${target === code ? "active" : ""}`}
              onClick={() => toggle(target, code, setTarget)}
            >
              {label}
            </button>
          ))}
        </FilterGroup>

        <FilterGroup title="难度上限">
          {[1, 2, 3, 4, 5].map((level) => (
            <button
              key={level}
              className={`chip ${maxDifficulty === level ? "active" : ""}`}
              onClick={() => setMaxDifficulty(maxDifficulty === level ? undefined : level)}
            >
              {"★".repeat(level)}
            </button>
          ))}
        </FilterGroup>
      </aside>

      <section className="item-list">
        <div className="list-head">
          <span>{isLoading ? "加载中…" : `共 ${items?.length ?? 0} 条测试项`}</span>
          {(testType || target || maxDifficulty || categoryId || appliedKeyword) && (
            <button
              className="clear-btn"
              onClick={() => {
                setTestType(undefined);
                setTarget(undefined);
                setMaxDifficulty(undefined);
                setCategoryId(undefined);
                setKeyword("");
                setAppliedKeyword("");
              }}
            >
              清空筛选
            </button>
          )}
        </div>

        <div className="cards">
          {items?.map((item) => (
            <button
              key={item.id}
              className={`item-card ${selectedId === item.id ? "selected" : ""}`}
              onClick={() => setSelectedId(item.id)}
            >
              <div className="item-card-top">
                <span className="item-title">{item.title}</span>
                <span className={`priority p-${item.priority}`}>{item.priority}</span>
              </div>
              <div className="item-meta">
                <span className="tag tag-type">{TEST_TYPES[item.testType] ?? item.testType}</span>
                <span className="tag">{TARGETS[item.target] ?? item.target}</span>
                <Stars level={item.difficulty} />
                <span className="scenario">{item.categoryName}</span>
              </div>
              <div className="item-tags">
                {item.tags.slice(0, 4).map((tag) => (
                  <span key={tag} className="tag-soft">{tag}</span>
                ))}
              </div>
            </button>
          ))}

          {!isLoading && items?.length === 0 && (
            <div className="empty">
              <p>没有匹配的测试项</p>
              <span>换个关键词，或者放宽难度上限</span>
            </div>
          )}
        </div>
      </section>

      <aside className="detail">
        {detail ? <Detail item={detail} /> : <div className="detail-empty">点左侧任意一条，查看测试步骤</div>}
      </aside>
    </div>
  );
}

function Stars({ level }: { level: number }) {
  const { filled, empty } = starParts(level);
  return (
    <span className="stars">
      <i>{filled}</i>
      {empty}
    </span>
  );
}

function FilterGroup({ title, children }: { title: string; children: React.ReactNode }) {  return (
    <div className="filter-group">
      <div className="filter-title">{title}</div>
      <div className="chips">{children}</div>
    </div>
  );
}

function Detail({ item }: { item: TestItem }) {
  return (
    <div className="detail-body">
      <div className="detail-head">
        <span className={`priority p-${item.priority}`}>{item.priority}</span>
        <span className="tag tag-type">{TEST_TYPES[item.testType] ?? item.testType}</span>
        <span className="tag">{TARGETS[item.target] ?? item.target}</span>
        <Stars level={item.difficulty} />
      </div>

      <h2>{item.title}</h2>
      <div className="detail-tags">
        {item.tags.map((tag) => (
          <span key={tag} className="tag-soft">{tag}</span>
        ))}
      </div>

      <h3>测试步骤</h3>
      <ol className="steps">
        {item.steps.map((step, index) => (
          <li key={index}>{step}</li>
        ))}
      </ol>

      <h3>预期结果</h3>
      <p className="expected">{item.expected}</p>

      {item.pitfalls && (
        <>
          <h3>常见坑</h3>
          <p className="pitfall">{item.pitfalls}</p>
        </>
      )}

      {item.tools && (
        <>
          <h3>工具</h3>
          <p className="tools">{item.tools}</p>
        </>
      )}
    </div>
  );
}
