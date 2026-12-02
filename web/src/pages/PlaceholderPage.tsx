interface Props {
  title: string;
  description: string;
}

export default function PlaceholderPage({ title, description }: Props) {
  return (
    <div className="placeholder">
      <div className="placeholder-badge">建设中</div>
      <h2>{title}</h2>
      <p>{description}</p>
      <span>这一模块会在下一轮补上，先去看测试知识库和测试向导。</span>
    </div>
  );
}
