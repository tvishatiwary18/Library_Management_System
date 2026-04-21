import { Link, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

export default function Navbar() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate("/login");
  };

  return (
      <nav className="navbar navbar-expand-lg navbar-dark" style={{ backgroundColor: "#1a3c5e" }}>
        <div className="container">
          <Link className="navbar-brand" to="/">LibraryMS</Link>

          <div className="collapse navbar-collapse">
            <ul className="navbar-nav me-auto">
              <li className="nav-item">
                <Link className="nav-link" to="/">Home</Link>
              </li>

              <li className="nav-item">
                <Link className="nav-link" to="/books">Books</Link>
              </li>

              {user && (
                  <li className="nav-item">
                    <Link className="nav-link" to="/dashboard">Dashboard</Link>
                  </li>
              )}

              {user?.role === "ADMIN" && (
                  <li className="nav-item">
                    <Link className="nav-link" to="/admin">Admin</Link>
                  </li>
              )}
            </ul>

            <ul className="navbar-nav ms-auto">
              {user ? (
                  <>
                    <li className="nav-item">
                      <span className="nav-link">{user?.name || "User"}</span>
                    </li>

                    <li className="nav-item">
                      <button className="btn btn-danger btn-sm" onClick={handleLogout}>
                        Logout
                      </button>
                    </li>
                  </>
              ) : (
                  <li className="nav-item">
                    <Link className="nav-link" to="/login">Login</Link>
                  </li>
              )}
            </ul>
          </div>
        </div>
      </nav>
  );
}