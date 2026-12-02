import { useState, type FormEvent } from "react";
import { useNavigate } from "react-router-dom";
import { login } from "../api/auth";
import { setToken } from "../api/client";

export default function LoginPage() {
  const navigate = useNavigate();
  const [username, setUsername] = useState("demo");
  const [password, setPassword] = useState("123456");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  async function onSubmit(event: FormEvent) {
    event.preventDefault();
    setError("");
    setLoading(true);
    try {
      const result = await login(username.trim(), password);
      setToken(result.token);
      navigate("/library", { replace: true });
    } catch (e) {
      setError(e instanceof Error ? e.message : "登录失败");
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="login-page">
      <div className="login-panel">
        <div className="login-brand">
          <span className="logo-mark large">TA</span>
          <div>
            <div className="login-title">TestAtlas</div>
            <div className="login-sub">测试知识库 · 项目档案</div>
          </div>
        </div>

        <h1 className="login-headline">把测试经验<br />变成可复用的地图</h1>
        <p className="login-desc">选类型、选端、选难度，三分钟拿到一份测试清单。</p>

        <form onSubmit={onSubmit} className="login-form">
          <label>
            账号
            <input value={username} onChange={(e) => setUsername(e.target.value)} autoComplete="username" />
          </label>
          <label>
            密码
            <input
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              autoComplete="current-password"
            />
          </label>
          {error && <div className="form-error">{error}</div>}
          <button className="btn-primary" type="submit" disabled={loading}>
            {loading ? "登录中…" : "进入知识库"}
          </button>
        </form>

        <div className="login-hint">演示账号：<code>demo / 123456</code></div>
      </div>

      <div className="login-aside">
        <div className="preview-card">
          <div className="preview-head">支付-重复回调幂等</div>
          <div className="preview-meta">接口 · 后端 · ★★★☆☆ · P0</div>
          <ol className="preview-steps">
            <li>同一笔订单发送两次相同回调</li>
            <li>观察订单状态和流水条数</li>
            <li>再发送一次不同金额的回调</li>
          </ol>
          <div className="preview-foot">预期：只处理一次，流水只有一条</div>
        </div>
      </div>
    </div>
  );
}
