import { useEffect, useState } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { askAi, deleteAiConfig, fetchAiConfig, saveAiConfig } from "../api/ai";
import type { AskResult } from "../types";

const PRESETS: Record<string, { baseUrl: string; model: string }> = {
  deepseek: { baseUrl: "https://api.deepseek.com", model: "deepseek-chat" },
  openai: { baseUrl: "https://api.openai.com/v1", model: "gpt-4o-mini" },
};

export default function AiPage() {
  const queryClient = useQueryClient();
  const { data: config } = useQuery({ queryKey: ["ai-config"], queryFn: fetchAiConfig });

  const [provider, setProvider] = useState("deepseek");
  const [baseUrl, setBaseUrl] = useState(PRESETS.deepseek.baseUrl);
  const [model, setModel] = useState(PRESETS.deepseek.model);
  const [apiKey, setApiKey] = useState("");
  const [configMsg, setConfigMsg] = useState("");

  const [question, setQuestion] = useState("支付回调重复了怎么办？");
  const [answer, setAnswer] = useState<AskResult | null>(null);

  useEffect(() => {
    if (config?.configured) {
      setProvider(config.provider);
      setBaseUrl(config.baseUrl);
      setModel(config.model);
    }
  }, [config]);

  const saveMutation = useMutation({
    mutationFn: saveAiConfig,
    onSuccess: () => {
      setApiKey("");
      setConfigMsg("已保存，Key 加密存储");
      void queryClient.invalidateQueries({ queryKey: ["ai-config"] });
    },
    onError: (e) => setConfigMsg(e instanceof Error ? e.message : "保存失败"),
  });

  const deleteMutation = useMutation({
    mutationFn: deleteAiConfig,
    onSuccess: () => {
      setConfigMsg("已删除，之后只返回本地结果");
      void queryClient.invalidateQueries({ queryKey: ["ai-config"] });
    },
  });

  const askMutation = useMutation({
    mutationFn: askAi,
    onSuccess: (data) => setAnswer(data),
  });

  function pickProvider(value: string) {
    setProvider(value);
    const preset = PRESETS[value];
    if (preset) {
      setBaseUrl(preset.baseUrl);
      setModel(preset.model);
    }
  }

  return (
    <div className="ai-page">
      <section className="panel">
        <div className="panel-title">AI 配置（可选）</div>
        <p className="ai-desc">
          不配也能用：先查本地知识库。配了之后，回答 = 本地建议 + AI 补充；AI 失败自动降级，不影响使用。
          Key 用 AES-GCM 加密存储，前端只显示掩码。
        </p>

        <div className="form-row">
          <label>
            服务商
            <select value={provider} onChange={(e) => pickProvider(e.target.value)}>
              <option value="deepseek">DeepSeek</option>
              <option value="openai">OpenAI</option>
              <option value="custom">自定义（OpenAI 兼容）</option>
            </select>
          </label>
          <label>
            模型
            <input value={model} onChange={(e) => setModel(e.target.value)} placeholder="deepseek-chat" />
          </label>
        </div>

        <label>
          Base URL
          <input value={baseUrl} onChange={(e) => setBaseUrl(e.target.value)} placeholder="https://api.deepseek.com" />
        </label>

        <label>
          API Key {config?.configured && <span className="ai-masked">当前：{config.keyMasked}</span>}
          <input
            type="password"
            value={apiKey}
            onChange={(e) => setApiKey(e.target.value)}
            placeholder={config?.configured ? "留空则保持不变" : "sk-..."}
          />
        </label>

        <div className="ai-actions">
          <button
            className="btn-primary"
            disabled={saveMutation.isPending || !baseUrl || !model || (!apiKey && !config?.configured)}
            onClick={() => saveMutation.mutate({ provider, baseUrl, apiKey, model })}
          >
            {saveMutation.isPending ? "保存中…" : "保存配置"}
          </button>
          {config?.configured && (
            <button className="link-btn" onClick={() => deleteMutation.mutate()}>删除配置</button>
          )}
        </div>
        {configMsg && <div className="ai-msg">{configMsg}</div>}
      </section>

      <section className="panel">
        <div className="panel-title">问一个测试问题</div>
        <textarea
          className="ai-input"
          rows={4}
          value={question}
          onChange={(e) => setQuestion(e.target.value)}
          placeholder="例如：支付回调重复了怎么办？"
        />
        <div className="ai-actions">
          <button
            className="btn-primary"
            disabled={askMutation.isPending || !question.trim()}
            onClick={() => askMutation.mutate(question.trim())}
          >
            {askMutation.isPending ? "思考中…" : "提问"}
          </button>
        </div>

        {answer && (
          <div className="ai-answer">
            {answer.degraded && (
              <div className="ai-degraded">
                {answer.reason}。以下为本地知识库结果，AI 未参与。
              </div>
            )}

            <div className="ai-block">
              <div className="ai-block-title">本地知识库（{answer.localHints.length}）</div>
              {answer.localHints.length === 0 && <p className="ai-empty">没有匹配的测试项</p>}
              {answer.localHints.map((hint) => (
                <div key={hint.id} className="ai-hint">
                  <div className="ai-hint-title">{hint.title}</div>
                  <div className="ai-hint-expected">{hint.expected}</div>
                </div>
              ))}
            </div>

            {answer.aiAnswer && (
              <div className="ai-block">
                <div className="ai-block-title">AI 回答</div>
                <pre className="ai-text">{answer.aiAnswer}</pre>
              </div>
            )}
          </div>
        )}
      </section>
    </div>
  );
}
