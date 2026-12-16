export default function Footer() {
  return (
    <footer className="site-footer">
      <div className="container">
        <p className="footer-note">
          Dibuat dengan <span className="footer-heart">&hearts;</span> &middot; disimpan biar nggak hilang
        </p>
        <p className="footer-note">{new Date().getFullYear()}</p>
      </div>
    </footer>
  );
}
