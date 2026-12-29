import { Link, useNavigate } from "react-router-dom";
import { Minus, Plus, Trash2, ArrowRight, ShoppingBag, RefreshCw } from "lucide-react";
import { useCart } from "../context/CartContext";
import { useState } from "react";
import { getErrorMessage } from "../api/client";
import { getProductImage } from "../utils/productImage";

const money = value => `₹${Number(value || 0).toLocaleString("en-IN", { maximumFractionDigits: 2 })}`;
export default function Cart() {
  const { cart, loading, cartError, refreshCart, updateItem, removeItem, itemCount } = useCart();
  const [rowErrors, setRowErrors] = useState({});
  const [toast, setToast] = useState("");
  const [busyId, setBusyId] = useState(null);
  const [quantityDrafts, setQuantityDrafts] = useState({});
  const navigate = useNavigate();

  async function update(id, quantity) {
    if (!Number.isInteger(quantity) || quantity < 1) return;
    setBusyId(id);
    setRowErrors(current => ({ ...current, [id]: "" }));
    setToast("");
    try {
      await updateItem(id, quantity);
      setQuantityDrafts(current => { const next = { ...current }; delete next[id]; return next; });
    } catch (e) {
      const message = getErrorMessage(e);
      setRowErrors(current => ({ ...current, [id]: message }));
      setToast(message);
    } finally { setBusyId(null); }
  }

  async function remove(id) {
    setBusyId(id); setToast("");
    try {
      await removeItem(id);
      setRowErrors(current => { const next = { ...current }; delete next[id]; return next; });
    } catch (e) {
      const message = getErrorMessage(e);
      setRowErrors(current => ({ ...current, [id]: message }));
      setToast(message);
    } finally { setBusyId(null); }
  }

  if (loading && !cart) return <div className="loading">Loading your cart…</div>;
  if (!cart && cartError) return <div className="page-wrap"><p className="form-error">{cartError}</p><button className="button button-dark" onClick={() => refreshCart().catch(() => {})}><RefreshCw size={15}/> Try again</button></div>;
  const items = cart?.items || [];
  return <div className="page-wrap"><div className="page-title cart-page-title"><div><p className="eyebrow">YOUR SELECTION</p><h1>Shopping cart</h1><p className="muted">{itemCount} {itemCount === 1 ? "different product" : "different products"} in your cart</p></div><Link to="/" className="continue-link">Continue shopping <ArrowRight size={15}/></Link></div>
    {toast && <div className="cart-toast" role="alert"><span>{toast}</span><button onClick={() => setToast("")} aria-label="Dismiss message">×</button></div>}
    {items.length ? <div className="cart-layout"><div className="cart-items">{items.map(item => {
      const draft = quantityDrafts[item.id] ?? String(item.quantity);
      return <article className={`cart-row ${busyId === item.id ? "is-busy" : ""}`} key={item.id}>
        <Link to={`/products/${item.productId}`} className="mini-art"><img src={getProductImage({ name: item.productName, imageUrl: item.imageUrl })} alt={item.productName}/></Link>
        <div className="cart-item-copy"><Link to={`/products/${item.productId}`}>{item.productName}</Link><small>SKU · {item.sku}</small><strong>{money(item.price)} <span>each</span></strong></div>
        <div className="cart-quantity-wrap"><div className="quantity-control"><button onClick={() => update(item.id, item.quantity - 1)} disabled={item.quantity <= 1 || busyId === item.id} aria-label="Decrease quantity"><Minus size={14}/></button><input aria-label={`Quantity for ${item.productName}`} type="number" min="1" step="1" value={draft} disabled={busyId === item.id} onChange={e => setQuantityDrafts(current => ({ ...current, [item.id]: e.target.value }))} onBlur={() => { const value = Number(draft); if (draft !== String(item.quantity) && Number.isInteger(value) && value >= 1) update(item.id, value); else if (!Number.isInteger(value) || value < 1) setQuantityDrafts(current => ({ ...current, [item.id]: String(item.quantity) })); }} onKeyDown={e => { if (e.key === "Enter") { e.currentTarget.blur(); } }}/><button onClick={() => update(item.id, item.quantity + 1)} disabled={busyId === item.id} aria-label="Increase quantity"><Plus size={14}/></button></div>{rowErrors[item.id] && <p className="cart-row-error" role="alert">{rowErrors[item.id]}</p>}</div>
        <strong className="line-total">{money(item.subtotal)}</strong><button className="remove-button" onClick={() => remove(item.id)} disabled={busyId === item.id} aria-label={`Remove ${item.productName}`}><Trash2 size={17}/></button>
      </article>;
    })}</div><aside className="summary-card"><p className="eyebrow">ORDER SUMMARY</p><div className="summary-line"><span>Distinct products</span><span>{itemCount}</span></div><div className="summary-line"><span>Total units</span><span>{cart.totalItems}</span></div><div className="summary-line total"><span>Subtotal</span><strong>{money(cart.totalAmount)}</strong></div><p className="summary-note">Shipping and any applicable charges are calculated at checkout.</p><button className="button button-dark button-full" onClick={() => navigate("/checkout")}>Continue to checkout <ArrowRight size={17}/></button><Link to="/" className="continue-link">Continue shopping</Link></aside></div> : <div className="empty-state cart-empty"><div className="empty-icon"><ShoppingBag size={25}/></div><h3>Your cart is clear.</h3><p>Find something useful for your everyday.</p><Link className="button button-dark" to="/">Browse products</Link></div>}
  </div>;
}
