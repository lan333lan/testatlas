import { useState } from "react";
import { useQuery } from "@tanstack/react-query";
import { fetchWizard } from "../api/catalog";
import { TARGETS, TEST_TYPES, starParts } from "../types";

const LEVEL_LABEL: Record<number, string> = {
  1: "入门 · 谁都能上手",
  2: "基础 · 常规场景",
  3: "进阶 · 需要设计",
  4: "困难 · 并发与一致性",
  5: "专家 · 故障与极端",
};

export default function WizardPage() {
  const autoRun = new URLSearchParams(location.search).get("run") === "1";
  const [target, setTarget] = useState("BACKEND");
  const [testType, setTestType] = useState("");
  const [maxDifficulty, setMaxDifficulty] = useState(3);
  const [submitted, setSubmitted] = useState(autoRun);

  const { data, isFetching, refetch } = useQuery({
    queryKey: ["wizard", target, testType, maxDifficulty, submitted],
    queryFn: () => fetchWizard({ target, type: testType, maxDifficulty }),
    enabled: submitted,
  });

  function generate() {
    setSubmitted(true);
    void refetch();
  }

  const grouped = [1, 2, 3, 4, 5]
    .map((level) => ({ level, items: data?.items.filter((item) => item.difficulty === level) ?? [] }))
    .filter((group) => group.items.length > 0);

  return (
    <div className="wizard">
      <header className="page-head">
        <div>
          <h1>测试向导</h1>
          <p>选几个条件，按由易到难生成一份测试清单。</p>
        </div>
      </header>

      <section className="wizard-form">
        <div className="wizard-row">
          <span className="wizard-label">测哪一端</span>
          <div className="chips">
            {Object.entries(TARGETS).map(([code, label]) => (
              <button
                key={code}
                className={`chip ${target === code ? "active" : ""}`}
                onClick={() => setTarget(code)}
              >
                {label}
              </button>
            ))}
          </div>
        </div>

        <div className="wizard-row">
          <span className="wizard-label">测试类型</span>
          <div className="chips">
            <button className={`chip ${testType === "" ? "active" : ""}`} onClick={() => setTestType("")}>
              不限
            </button>
            {Object.entries(TEST_TYPES).map(([code, label]) => (
              <button
                key={code}
                className={`chip ${testType === code ? "active" : ""}`}
                onClick={() => setTestType(code)}
              >
                {label}
              </button>
            ))}
          </div>
        </div>

        <div className="wizard-row">
          <span className="wizard-label">难度上限</span>
          <div className="chips">
            {[1, 2, 3, 4, 5].map((level) => (
              <button
                key={level}
                className={`chip ${maxDifficulty === level ? "active" : ""}`}
                onClick={() => setMaxDifficulty(level)}
              >
                {"★".repeat(level)}
              </button>
            ))}
          </div>
        </div>

        <button className="btn-primary generate" onClick={generate} disabled={isFetching}>
          {isFetching ? "生成中…" : "生成测试清单"}
        </button>
      </section>

      {submitted && data && (
        <section className="wizard-result">
          <div className="result-summary">
            <div className="summary-main">
              <span className="summary-number">{data.total}</span>
              <span className="summary-label">条测试项，已按难度排序</span>
            </div>
            <div className="summary-dist">
              {Object.entries(data.distribution).map(([level, count]) => (
                <span key={level} className="dist-item">
                  {level} <b>{count}</b>
                </span>
              ))}
            </div>
          </div>

          {grouped.map((group) => (
            <div key={group.level} className="level-group">
              <div className="level-head">
                <span className="level-title">{LEVEL_LABEL[group.level]}</span>
                <span className="stars">
                  <i>{starParts(group.level).filled}</i>
                  {starParts(group.level).empty}
                </span>
                <span className="level-count">{group.items.length} 条</span>
              </div>

              {group.items.map((item) => (
                <article key={item.id} className="plan-item">
                  <div className="plan-top">
                    <span className="plan-title">{item.title}</span>
                    <span className={`priority p-${item.priority}`}>{item.priority}</span>
                  </div>
                  <div className="plan-meta">
                    <span className="tag tag-type">{TEST_TYPES[item.testType] ?? item.testType}</span>
                    <span className="tag">{TARGETS[item.target] ?? item.target}</span>
                    <span className="scenario">{item.categoryName}</span>
                  </div>
                  <ol className="plan-steps">
                    {item.steps.slice(0, 3).map((step, index) => (
                      <li key={index}>{step}</li>
                    ))}
                  </ol>
                  {item.steps.length > 3 && (
                    <div className="plan-more">共 {item.steps.length} 步，去知识库看完整步骤</div>
                  )}
                </article>
              ))}
            </div>
          ))}
        </section>
      )}
    </div>
  );
}
