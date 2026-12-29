import { useEffect, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { ArrowLeft, ShieldCheck } from "lucide-react";
import api, { getErrorMessage } from "../api/client";
import { useCart } from "../context/CartContext";

export default function Checkout() {
  const [cart, setCart] = useState(null);
  const [address, setAddress] = useState("");
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);
  const navigate = useNavigate();
  const { refreshCart } = useCart();

  useEffect(() => {
    let active = true;
    api.get("/api/cart").then(r => { if (active) setCart(r.data); }).catch(e => { if (active) setError(getErrorMessage(e)); });
    return () => { active = false; };
  }, []);

  async function submit(e) {
    e.preventDefault(); setBusy(true); setError("");
    try {
      const { data } = await api.post("/api/orders/checkout", { deliveryAddress: address.trim() });
      await refreshCart().catch(() => {});
      navigate(`/orders/${data.id}`, { state: { order: data }, replace: true });
    } catch (e) { setError(getErrorMessage(e)); }
    finally { setBusy(false); }
  }
  if (!cart && !error) return <div className="loading">Preparing checkout…</div>;
  if (error && !cart) return <div className="page-wrap narrow"><p className="form-error">{error}</p><Link to="/cart" className="continue-link">Return to cart</Link></div>;
  return <div className="page-wrap narrow"><Link to="/cart" className="back-link"><ArrowLeft size={15}/> Back to cart</Link><div className="page-title"><p className="eyebrow">ALMOST THERE</p><h1>Delivery details</h1><p className="muted">This is a simulated checkout. No payment is collected.</p></div>
    {error && <p className="form-error" role="alert">{error}</p>}
    {cart?.items?.length ? <form className="checkout-card form-stack" onSubmit={submit}><label className="field"><span>Delivery address</span><textarea required minLength="10" maxLength="500" rows="4" value={address} onChange={e => setAddress(e.target.value)} placeholder="House/flat, street, area, city, state, PIN code"/><small>{address.length}/500 characters</small></label><div className="checkout-summary"><div><span>{cart.items.length} distinct products</span><strong>₹{Number(cart.totalAmount).toLocaleString("en-IN")}</strong></div><small>Final total · simulated order, no payment required</small></div><button className="button button-dark button-full" disabled={busy || address.trim().length < 10}>{busy ? "Placing order…" : "Place order"}</button><p className="secure-note"><ShieldCheck size={15}/> Your order is submitted securely to Northstar.</p></form> : <div className="empty-state"><h3>Your cart is empty.</h3><p>Add products before checking out.</p><Link to="/" className="button button-dark">Explore products</Link></div>}
  </div>;
}
