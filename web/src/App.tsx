import { Navigate, Route, Routes } from "react-router-dom";
import type { ReactElement } from "react";
import { getToken } from "./api/client";
import Layout from "./components/Layout";
import LoginPage from "./pages/LoginPage";
import LibraryPage from "./pages/LibraryPage";
import WizardPage from "./pages/WizardPage";
import ProjectsPage from "./pages/ProjectsPage";
import RequirementPage from "./pages/RequirementPage";
import AiPage from "./pages/AiPage";

function RequireAuth({ children }: { children: ReactElement }) {
  if (!getToken()) {
    return <Navigate to="/login" replace />;
  }
  return children;
}

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />
      <Route
        element={
          <RequireAuth>
            <Layout />
          </RequireAuth>
        }
      >
        <Route path="/library" element={<LibraryPage />} />
        <Route path="/wizard" element={<WizardPage />} />
        <Route path="/projects" element={<ProjectsPage />} />
        <Route path="/requirement" element={<RequirementPage />} />
        <Route path="/ai" element={<AiPage />} />
      </Route>
      <Route path="*" element={<Navigate to="/library" replace />} />
    </Routes>
  );
}
