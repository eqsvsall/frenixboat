export default function Header() {
  return (
    <header className="site-header">
      <div className="container">
        <div className="brand">
          <span className="brand-dot" aria-hidden="true" />
          Galeri Kenangan
        </div>
        <span className="nav-year">{new Date().getFullYear()}</span>
      </div>
    </header>
  );
}
