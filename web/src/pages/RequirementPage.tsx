import { useState } from "react";
import { useMutation } from "@tanstack/react-query";
import { analyzeRequirement } from "../api/requirements";
import type { AnalysisResult } from "../types";

const SAMPLE = `订单支持部分退款，退款金额不能超过实付金额，支持多次退款；
退款需要财务审批，审批通过后退回原支付渠道；
退款失败要能重试，且不能重复退款。`;

const LEVEL_CLASS: Record<string, string> = {
  入门: "lv-1",
  基础: "lv-2",
  进阶: "lv-3",
  困难: "lv-4",
};

export default function RequirementPage() {
  const [text, setText] = useState(SAMPLE);
  const [result, setResult] = useState<AnalysisResult | null>(null);
  const [error, setError] = useState("");

  const mutation = useMutation({
    mutationFn: analyzeRequirement,
    onSuccess: (data) => {
      setResult(data);
      setError("");
    },
    onError: (e) => setError(e instanceof Error ? e.message : "分析失败"),
  });

  function submit() {
    if (!text.trim()) {
      setError("先贴一段需求");
      return;
    }
    mutation.mutate(text.trim());
  }

  return (
    <div className="requirement">
      <aside className="req-input panel">
        <div className="panel-title">需求描述</div>
        <textarea
          value={text}
          onChange={(e) => setText(e.target.value)}
          rows={12}
          placeholder="把产品给的需求粘进来：背景、功能、规则、异常都可以"
        />
        <div className="req-actions">
          <button className="btn-primary" onClick={submit} disabled={mutation.isPending}>
            {mutation.isPending ? "分析中…" : "生成测试流程"}
          </button>
          <button className="link-btn" onClick={() => setText(SAMPLE)}>填入示例</button>
        </div>
        {error && <div className="form-error">{error}</div>}
        <p className="req-tip">
          不依赖 AI：按关键词识别场景，套用测试模板。结果是稳定的，可以逐条追问“为什么”。
        </p>
      </aside>

      <section className="req-result">
        {!result && (
          <div className="placeholder">
            <h2>把需求贴进来</h2>
            <p>会给出测试范围、由易到难的测试流程、提测要素清单和风险点。</p>
          </div>
        )}

        {result && (
          <>
            <div className="panel">
              <div className="panel-title">识别到的场景</div>
              <div className="item-tags">
                {result.scenes.map((scene) => (
                  <span key={scene} className="tag tag-type">{scene}</span>
                ))}
              </div>
            </div>

            <div className="panel">
              <div className="panel-title">测试范围</div>
              <ul className="plain-list">
                {result.scope.map((item) => <li key={item}>{item}</li>)}
              </ul>
            </div>

            <div className="panel">
              <div className="panel-title">测试流程（由易到难）</div>
              <div className="flow">
                {result.flow.map((step) => (
                  <div key={step.order} className="flow-step">
                    <span className={`flow-level ${LEVEL_CLASS[step.level] ?? "lv-2"}`}>{step.level}</span>
                    <div className="flow-body">
                      <div className="flow-title">{step.order}. {step.title}</div>
                      <div className="flow-detail">{step.detail}</div>
                    </div>
                  </div>
                ))}
              </div>
            </div>

            <div className="req-grid">
              <div className="panel">
                <div className="panel-title">提测要素（给研发）</div>
                <ul className="plain-list">
                  {result.elements.map((item) => <li key={item}>{item}</li>)}
                </ul>
              </div>
              <div className="panel">
                <div className="panel-title">风险点</div>
                <ul className="plain-list risk">
                  {result.risks.map((item) => <li key={item}>{item}</li>)}
                </ul>
              </div>
            </div>

            {result.relatedItemTitles.length > 0 && (
              <div className="panel">
                <div className="panel-title">知识库里相关的测试项</div>
                <div className="item-tags">
                  {result.relatedItemTitles.map((title) => (
                    <span key={title} className="tag-soft">{title}</span>
                  ))}
                </div>
              </div>
            )}
          </>
        )}
      </section>
    </div>
  );
}
