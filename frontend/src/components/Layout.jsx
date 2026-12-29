import { useState } from "react";
import { Link, NavLink, Outlet, useLocation, useNavigate } from "react-router-dom";
import { ShoppingBag, UserRound, LogOut, LayoutDashboard, Menu, X, Package } from "lucide-react";
import { useAuth } from "../context/AuthContext";
import { useCart } from "../context/CartContext";

export default function Layout() {
  const { user, logout, ready } = useAuth();
  const { itemCount } = useCart();
  const navigate = useNavigate();
  const location = useLocation();
  const [menuOpen, setMenuOpen] = useState(false);
  async function handleLogout() {
    try { await logout(); navigate("/", { replace: true }); }
    catch { navigate("/", { replace: true }); }
    finally { setMenuOpen(false); }
  }
  const closeMenu = () => setMenuOpen(false);
  return (
    <div className="app-shell">
      <div className="announcement-bar">A MORE CONSIDERED WAY TO SHOP <span>·</span> THOUGHTFUL ESSENTIALS, EVERY DAY</div>
      <header className="topbar">
        <button className="mobile-menu-toggle" onClick={() => setMenuOpen(v => !v)} aria-label={menuOpen ? "Close navigation" : "Open navigation"}>{menuOpen ? <X/> : <Menu/>}</button>
        <Link to="/" className="brand" onClick={closeMenu}><span className="brand-mark">N</span> northstar<span className="brand-dot">.</span></Link>
        <nav className={`main-nav ${menuOpen ? "is-open" : ""}`}>
          <NavLink to="/" end onClick={closeMenu}>Shop</NavLink>
          {user && <NavLink to="/orders" onClick={closeMenu}>My orders</NavLink>}
          {user && <NavLink to="/account" onClick={closeMenu}>Account</NavLink>}
          {user?.role === "ADMIN" && <NavLink to="/admin" onClick={closeMenu}><LayoutDashboard size={15}/> Admin</NavLink>}
        </nav>
        <div className="nav-actions">
          {user && <Link className="account-link" to="/orders" aria-label="Your orders"><Package size={18}/><span>Orders</span></Link>}
          <Link className="icon-link cart-nav-link" to="/cart" aria-label={`Shopping cart, ${itemCount} distinct products`}><ShoppingBag size={20}/><span className="cart-label">Cart</span>{itemCount > 0 && <span className="cart-count" aria-live="polite">{itemCount > 99 ? "99+" : itemCount}</span>}</Link>
          {user ? <><span className="user-chip"><UserRound size={15}/>{user.name?.split(" ")[0]}</span><button className="icon-button" onClick={handleLogout} title="Logout" aria-label="Logout"><LogOut size={17}/></button></> : ready && <Link className="button button-dark button-small" to="/login">Sign in</Link>}
        </div>
      </header>
      {menuOpen && <button className="mobile-menu-backdrop" aria-label="Close navigation" onClick={closeMenu}/>}
      <main key={location.pathname}><Outlet /></main>
      <footer className="footer"><span>northstar.</span><span>Thoughtful essentials. Everyday value.</span><span>Demo store · No real payments</span></footer>
    </div>
  );
}
