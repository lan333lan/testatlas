import { useEffect, useState, type FormEvent } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { fetchItems } from "../api/catalog";
import {
  addRecord,
  createProject,
  fetchProject,
  fetchProjects,
  fetchSimilar,
} from "../api/projects";

export default function ProjectsPage() {
  const queryClient = useQueryClient();
  const [keyword, setKeyword] = useState("");
  const [applied, setApplied] = useState("");
  const [selectedId, setSelectedId] = useState<number | undefined>();
  const [showForm, setShowForm] = useState(false);

  const [title, setTitle] = useState("");
  const [productType, setProductType] = useState("");
  const [tags, setTags] = useState("");
  const [description, setDescription] = useState("");

  const [recordItemId, setRecordItemId] = useState("");
  const [result, setResult] = useState("PASS");
  const [howTested, setHowTested] = useState("");
  const [specialTest, setSpecialTest] = useState("");
  const [error, setError] = useState("");

  const { data: projects } = useQuery({
    queryKey: ["projects", applied],
    queryFn: () => fetchProjects(applied),
  });

  const { data: detail } = useQuery({
    queryKey: ["project", selectedId],
    queryFn: () => fetchProject(selectedId as number),
    enabled: selectedId !== undefined,
  });

  useEffect(() => {
    if (selectedId === undefined && projects && projects.length > 0) {
      setSelectedId(projects[0].id);
    }
  }, [projects, selectedId]);

  const { data: items } = useQuery({
    queryKey: ["items", "all"],
    queryFn: () => fetchItems({}),
  });

  const tagText = detail?.project.tags.join(",") ?? "";
  const { data: similar } = useQuery({
    queryKey: ["similar", tagText, selectedId],
    queryFn: () => fetchSimilar(tagText, selectedId),
    enabled: Boolean(detail && tagText),
  });

  const createMutation = useMutation({
    mutationFn: createProject,
    onSuccess: (project) => {
      setShowForm(false);
      setTitle("");
      setProductType("");
      setTags("");
      setDescription("");
      setSelectedId(project.id);
      void queryClient.invalidateQueries({ queryKey: ["projects"] });
    },
    onError: (e) => setError(e instanceof Error ? e.message : "创建失败"),
  });

  const recordMutation = useMutation({
    mutationFn: (body: { testItemId?: number; result?: string; howTested?: string; specialTest?: string }) =>
      addRecord(selectedId as number, body),
    onSuccess: () => {
      setRecordItemId("");
      setHowTested("");
      setSpecialTest("");
      setResult("PASS");
      void queryClient.invalidateQueries({ queryKey: ["project", selectedId] });
      void queryClient.invalidateQueries({ queryKey: ["projects"] });
    },
    onError: (e) => setError(e instanceof Error ? e.message : "保存失败"),
  });

  function submitProject(event: FormEvent) {
    event.preventDefault();
    setError("");
    if (!title.trim()) {
      setError("标题不能为空");
      return;
    }
    createMutation.mutate({ title: title.trim(), productType, tags, description });
  }

  function submitRecord(event: FormEvent) {
    event.preventDefault();
    if (selectedId === undefined) {
      return;
    }
    setError("");
    recordMutation.mutate({
      testItemId: recordItemId ? Number(recordItemId) : undefined,
      result,
      howTested,
      specialTest,
    });
  }

  return (
    <div className="projects">
      <aside className="project-list">
        <div className="project-list-head">
          <h2>项目档案</h2>
          <button className="btn-small" onClick={() => setShowForm((v) => !v)}>
            {showForm ? "取消" : "+ 新建"}
          </button>
        </div>

        <form
          className="search-box"
          onSubmit={(e) => {
            e.preventDefault();
            setApplied(keyword.trim());
          }}
        >
          <input value={keyword} onChange={(e) => setKeyword(e.target.value)} placeholder="搜项目标题或标签" />
          <button type="submit">搜索</button>
        </form>

        {projects?.map((project) => (
          <button
            key={project.id}
            className={`project-card ${selectedId === project.id ? "selected" : ""}`}
            onClick={() => setSelectedId(project.id)}
          >
            <div className="project-title">{project.title}</div>
            <div className="project-meta">
              {project.productType && <span className="tag">{project.productType}</span>}
              <span className="scenario">{project.recordCount} 条记录</span>
            </div>
            <div className="item-tags">
              {project.tags.slice(0, 4).map((tag) => (
                <span key={tag} className="tag-soft">{tag}</span>
              ))}
            </div>
          </button>
        ))}

        {projects?.length === 0 && !showForm && (
          <div className="empty compact">
            <p>还没有项目</p>
            <span>建一个，把这次测试记下来</span>
          </div>
        )}
      </aside>

      <section className="project-main">
        {showForm && (
          <form className="panel form-panel" onSubmit={submitProject}>
            <h3>新建项目</h3>
            <label>
              标题
              <input value={title} onChange={(e) => setTitle(e.target.value)} placeholder="某电商支付模块测试" />
            </label>
            <div className="form-row">
              <label>
                产品类型
                <input value={productType} onChange={(e) => setProductType(e.target.value)} placeholder="电商 / 支付" />
              </label>
              <label>
                标签（逗号分隔）
                <input value={tags} onChange={(e) => setTags(e.target.value)} placeholder="支付,回调,对账" />
              </label>
            </div>
            <label>
              项目描述
              <textarea
                value={description}
                onChange={(e) => setDescription(e.target.value)}
                rows={3}
                placeholder="日订单 10 万，微信+支付宝，回调延迟 30 秒"
              />
            </label>
            {error && <div className="form-error">{error}</div>}
            <button className="btn-primary" type="submit" disabled={createMutation.isPending}>
              {createMutation.isPending ? "保存中…" : "保存项目"}
            </button>
          </form>
        )}

        {detail ? (
          <>
            <header className="panel project-head">
              <div className="project-head-top">
                <h2>{detail.project.title}</h2>
                {detail.project.productType && <span className="tag">{detail.project.productType}</span>}
              </div>
              {detail.project.description && <p className="project-desc">{detail.project.description}</p>}
              <div className="item-tags">
                {detail.project.tags.map((tag) => (
                  <span key={tag} className="tag-soft">{tag}</span>
                ))}
              </div>
            </header>

            {similar && similar.length > 0 && (
              <div className="panel similar-panel">
                <div className="panel-title">相似项目（标签重合）</div>
                <div className="similar-list">
                  {similar.map((project) => (
                    <button key={project.id} className="similar-item" onClick={() => setSelectedId(project.id)}>
                      {project.title}
                      <span>{project.recordCount} 条</span>
                    </button>
                  ))}
                </div>
              </div>
            )}

            <div className="panel">
              <div className="panel-title">测试记录（{detail.records.length}）</div>

              {detail.records.map((record) => (
                <div key={record.id} className="record">
                  <div className="record-top">
                    <span className={`result r-${record.result}`}>{record.result}</span>
                    <span className="record-title">
                      {record.testItemTitle ?? "自定义测试记录"}
                    </span>
                  </div>
                  {record.howTested && <p className="record-text">怎么测的：{record.howTested}</p>}
                  {record.specialTest && (
                    <p className="record-special">特殊测试：{record.specialTest}</p>
                  )}
                </div>
              ))}

              {detail.records.length === 0 && (
                <div className="empty compact"><p>还没有记录</p><span>把这次怎么测的写下来</span></div>
              )}
            </div>

            <form className="panel form-panel" onSubmit={submitRecord}>
              <h3>添加测试记录</h3>
              <div className="form-row">
                <label>
                  关联测试项
                  <select value={recordItemId} onChange={(e) => setRecordItemId(e.target.value)}>
                    <option value="">不关联（自定义）</option>
                    {items?.map((item) => (
                      <option key={item.id} value={item.id}>{item.title}</option>
                    ))}
                  </select>
                </label>
                <label>
                  结果
                  <select value={result} onChange={(e) => setResult(e.target.value)}>
                    <option value="PASS">PASS</option>
                    <option value="FAIL">FAIL</option>
                    <option value="BLOCKED">BLOCKED</option>
                  </select>
                </label>
              </div>
              <label>
                怎么测的
                <textarea
                  value={howTested}
                  onChange={(e) => setHowTested(e.target.value)}
                  rows={3}
                  placeholder="用 Postman 重放两次回调，查流水只有一条"
                />
              </label>
              <label>
                这个项目特有的测试（知识库里没有的）
                <textarea
                  value={specialTest}
                  onChange={(e) => setSpecialTest(e.target.value)}
                  rows={3}
                  placeholder="渠道回调延迟 30 秒，补了延迟回调用例"
                />
              </label>
              {error && <div className="form-error">{error}</div>}
              <button className="btn-primary" type="submit" disabled={recordMutation.isPending}>
                {recordMutation.isPending ? "保存中…" : "保存记录"}
              </button>
            </form>
          </>
        ) : (
          !showForm && (
            <div className="placeholder">
              <h2>选一个项目，或新建一个</h2>
              <p>记录你怎么测的、遇到哪些特殊场景，下次遇到相似项目可以直接搜出来。</p>
            </div>
          )
        )}
      </section>
    </div>
  );
}
