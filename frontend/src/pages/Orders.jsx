import { useEffect, useState } from "react";
import { Link, useParams, useLocation } from "react-router-dom";
import { Package, ArrowLeft } from "lucide-react";
import api, { getErrorMessage } from "../api/client";

const money = value => `₹${Number(value || 0).toLocaleString("en-IN", { maximumFractionDigits: 2 })}`;
export default function Orders() {
  const { id } = useParams();
  const location = useLocation();
  const [orders, setOrders] = useState([]);
  const [selected, setSelected] = useState(location.state?.order || null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    let active = true;
    setLoading(true); setError("");
    const request = id
      ? api.get(`/api/orders/${id}`).then(r => { if (active) setSelected(r.data); })
      : api.get("/api/orders", { params: { page: 0, size: 50, sortBy: "createdAt", direction: "desc" } }).then(r => { if (active) setOrders(r.data?.content || []); });
    request.catch(e => { if (active) setError(getErrorMessage(e)); }).finally(() => { if (active) setLoading(false); });
    return () => { active = false; };
  }, [id]);

  if (loading) return <div className="loading">Loading your orders…</div>;
  if (error) return <div className="page-wrap"><p className="form-error">{error}</p><Link to="/" className="continue-link">Back to shop</Link></div>;
  if (id) return <div className="page-wrap narrow"><Link to="/orders" className="back-link"><ArrowLeft size={15}/> All orders</Link><div className="page-title"><p className="eyebrow">ORDER CONFIRMATION</p><h1>Order details</h1><p className="muted">Your order has been recorded in the Northstar demo store.</p></div>{selected && <OrderCard order={selected}/>}</div>;
  return <div className="page-wrap"><div className="page-title"><p className="eyebrow">YOUR PURCHASES</p><h1>Order history</h1><p className="muted">A record of everything you've ordered.</p></div>{orders.length ? <div className="orders-list">{orders.map(o => <Link to={`/orders/${o.id}`} className="order-list-card" key={o.id}><div className="order-list-icon"><Package size={19}/></div><div className="order-list-main"><small>{o.orderNumber}</small><strong>{new Date(o.createdAt).toLocaleDateString("en-IN", { day: "numeric", month: "long", year: "numeric" })}</strong></div><span className={`status status-${o.status?.toLowerCase()}`}>{o.status}</span><strong>{money(o.totalAmount)}</strong></Link>)}</div> : <div className="empty-state"><h3>No orders yet.</h3><p>Your orders will appear here after checkout.</p><Link to="/" className="button button-dark">Explore products</Link></div>}</div>;
}
function OrderCard({ order }) {
  return <div className="order-detail-card"><div className="order-detail-head"><div><small>{order.orderNumber}</small><h2>{money(order.totalAmount)}</h2></div><span className={`status status-${order.status?.toLowerCase()}`}>{order.status}</span></div><p className="muted">{order.deliveryAddress}</p><div className="order-lines">{order.items?.map(item => <div key={item.id}><span>{item.productName} × {item.quantity}</span><strong>{money(item.subtotal)}</strong></div>)}</div><div className="order-detail-foot"><span>Order reference</span><strong>{order.orderNumber}</strong></div></div>;
}
