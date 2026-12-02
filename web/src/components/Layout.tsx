import { NavLink, Outlet, useNavigate } from "react-router-dom";
import { useQuery } from "@tanstack/react-query";
import { fetchMe } from "../api/auth";
import { clearToken } from "../api/client";

const NAV = [
  { to: "/library", label: "测试知识库" },
  { to: "/wizard", label: "测试向导" },
  { to: "/projects", label: "项目档案" },
  { to: "/requirement", label: "需求分析" },
  { to: "/ai", label: "AI 助手" },
];

export default function Layout() {
  const navigate = useNavigate();
  const { data: user } = useQuery({ queryKey: ["me"], queryFn: fetchMe });

  function logout() {
    clearToken();
    navigate("/login", { replace: true });
  }

  return (
    <div className="app">
      <header className="topbar">
        <div className="topbar-inner">
          <div className="logo">
            <span className="logo-mark">TA</span>
            <span className="logo-name">TestAtlas</span>
            <span className="logo-sub">测试知识库</span>
          </div>

          <nav className="nav">
            {NAV.map((item) => (
              <NavLink
                key={item.to}
                to={item.to}
                className={({ isActive }) => `nav-link${isActive ? " active" : ""}`}
              >
                {item.label}
              </NavLink>
            ))}
          </nav>

          <div className="topbar-user">
            <span className="user-name">{user?.nickname ?? "…"}</span>
            <button className="link-btn" onClick={logout}>退出</button>
          </div>
        </div>
      </header>

      <main className="main">
        <Outlet />
      </main>
    </div>
  );
}
