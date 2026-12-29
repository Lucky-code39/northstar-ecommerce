import { useEffect, useState } from "react";
import { ImagePlus, Pencil, X } from "lucide-react";
import api, { getErrorMessage } from "../api/client";
import { getProductImage } from "../utils/productImage";

const emptyProduct = { sku: "", name: "", description: "", imageUrl: "", price: "", stockQuantity: 0, categoryId: "" };

export default function Admin() {
  const [tab, setTab] = useState("products");
  const [products, setProducts] = useState([]);
  const [categories, setCategories] = useState([]);
  const [orders, setOrders] = useState([]);
  const [product, setProduct] = useState(emptyProduct);
  const [editingId, setEditingId] = useState(null);
  const [category, setCategory] = useState({ name: "", description: "" });
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");
  const [saving, setSaving] = useState(false);

  async function load() {
    try {
      const [p, c, o] = await Promise.all([
        api.get("/api/products", { params: { page: 0, size: 100, sortBy: "createdAt", direction: "desc" } }),
        api.get("/api/categories"),
        api.get("/api/admin/orders", { params: { page: 0, size: 100, sortBy: "createdAt", direction: "desc" } })
      ]);
      setProducts(p.data.content || []);
      setCategories(c.data || []);
      setOrders(o.data.content || []);
      setError("");
    } catch (e) {
      setError(getErrorMessage(e));
    }
  }

  useEffect(() => { load(); }, []);

  function startEdit(p) {
    setEditingId(p.id);
    setProduct({
      sku: p.sku || "", name: p.name || "", description: p.description || "",
      imageUrl: p.imageUrl || "", price: String(p.price ?? ""),
      stockQuantity: Number(p.stockQuantity ?? 0), categoryId: String(p.categoryId ?? "")
    });
    setNotice(`Editing ${p.name}.`);
    window.scrollTo({ top: 0, behavior: "smooth" });
  }

  function cancelEdit() {
    setEditingId(null);
    setProduct(emptyProduct);
    setNotice("Product editing cancelled.");
  }

  async function saveProduct(e) {
    e.preventDefault();
    setError(""); setNotice(""); setSaving(true);
    const payload = {
      ...product,
      imageUrl: product.imageUrl.trim() || null,
      price: Number(product.price),
      stockQuantity: Number(product.stockQuantity),
      categoryId: Number(product.categoryId)
    };
    try {
      if (editingId) {
        await api.put(`/api/products/${editingId}`, payload);
        setNotice("Product updated successfully.");
      } else {
        await api.post("/api/products", payload);
        setNotice("Product created successfully.");
      }
      setProduct(emptyProduct);
      setEditingId(null);
      await load();
    } catch (e) {
      setError(getErrorMessage(e));
    } finally {
      setSaving(false);
    }
  }

  async function createCategory(e) {
    e.preventDefault(); setError(""); setNotice("");
    try {
      await api.post("/api/categories", category);
      setCategory({ name: "", description: "" });
      setNotice("Category created.");
      await load();
    } catch (e) { setError(getErrorMessage(e)); }
  }

  async function setProductActive(id, active) {
    try {
      await api.patch(`/api/products/${id}/${active ? "activate" : "deactivate"}`);
      setNotice(`Product ${active ? "activated" : "deactivated"}.`);
      await load();
    } catch (e) { setError(getErrorMessage(e)); }
  }

  async function setCategoryActive(id, active) {
    try {
      await api.patch(`/api/categories/${id}/${active ? "activate" : "deactivate"}`);
      setNotice(`Category ${active ? "activated" : "deactivated"}.`);
      await load();
    } catch (e) { setError(getErrorMessage(e)); }
  }

  async function updateStatus(id, status) {
    try {
      await api.patch(`/api/admin/orders/${id}/status`, { status });
      setNotice("Order status updated.");
      await load();
    } catch (e) { setError(getErrorMessage(e)); }
  }

  return <div className="page-wrap admin-page">
    <div className="page-title"><p className="eyebrow">STORE MANAGEMENT</p><h1>Admin workspace</h1><p className="muted">Manage your catalogue and customer orders.</p></div>
    {error && <p className="form-error" role="alert">{error}</p>}
    {notice && <p className="notice" role="status">{notice}</p>}
    <div className="admin-tabs">{["products", "categories", "orders"].map(t => <button key={t} className={tab === t ? "active" : ""} onClick={() => setTab(t)}>{t}</button>)}</div>

    {tab === "products" && <>
      <form className="admin-form" onSubmit={saveProduct}>
        <div className="admin-form-heading"><h3>{editingId ? "Edit product" : "Add product"}</h3>{editingId && <button type="button" className="table-action" onClick={cancelEdit}><X size={14}/> Cancel edit</button>}</div>
        <div className="form-grid">
          <input required placeholder="SKU" value={product.sku} onChange={e => setProduct({ ...product, sku: e.target.value })}/>
          <input required placeholder="Product name" value={product.name} onChange={e => setProduct({ ...product, name: e.target.value })}/>
          <input required type="number" min="0.01" step="0.01" placeholder="Price" value={product.price} onChange={e => setProduct({ ...product, price: e.target.value })}/>
          <input required type="number" min="0" placeholder="Stock" value={product.stockQuantity} onChange={e => setProduct({ ...product, stockQuantity: e.target.value })}/>
          <select required value={product.categoryId} onChange={e => setProduct({ ...product, categoryId: e.target.value })}><option value="">Choose category</option>{categories.filter(c => c.active || String(c.id) === product.categoryId).map(c => <option key={c.id} value={c.id}>{c.name}</option>)}</select>
          <input placeholder="Description" value={product.description} onChange={e => setProduct({ ...product, description: e.target.value })}/>
          <input className="image-url-field" type="url" placeholder="Product image URL (HTTPS)" value={product.imageUrl} onChange={e => setProduct({ ...product, imageUrl: e.target.value })}/>
        </div>
        {product.imageUrl && <div className="admin-image-preview"><img src={product.imageUrl} alt="Product preview" onError={e => { e.currentTarget.style.visibility = "hidden"; }}/><span><ImagePlus size={14}/> Image preview</span></div>}
        <button className="button button-dark" disabled={saving}>{saving ? "Saving…" : editingId ? "Save product changes" : "Create product"}</button>
      </form>
      <DataTable headers={["Product", "SKU", "Price", "Stock", "Status", "Actions"]}>{products.map(p => <tr key={p.id}><td className="admin-product-cell"><img src={getProductImage(p)} alt=""/>{p.name}</td><td>{p.sku}</td><td>₹{p.price}</td><td>{p.stockQuantity}</td><td>{p.active ? "Active" : "Inactive"}</td><td className="admin-actions"><button className="table-action" onClick={() => startEdit(p)}><Pencil size={13}/> Edit</button><button className="table-action" onClick={() => setProductActive(p.id, !p.active)}>{p.active ? "Deactivate" : "Activate"}</button></td></tr>)}</DataTable>
    </>}

    {tab === "categories" && <>
      <form className="admin-form" onSubmit={createCategory}><h3>Add category</h3><div className="form-grid"><input required placeholder="Category name" value={category.name} onChange={e => setCategory({ ...category, name: e.target.value })}/><input placeholder="Description" value={category.description} onChange={e => setCategory({ ...category, description: e.target.value })}/></div><button className="button button-dark">Create category</button></form>
      <DataTable headers={["Category", "Description", "Status", "Action"]}>{categories.map(c => <tr key={c.id}><td>{c.name}</td><td>{c.description}</td><td>{c.active ? "Active" : "Inactive"}</td><td><button className="table-action" onClick={() => setCategoryActive(c.id, !c.active)}>{c.active ? "Deactivate" : "Activate"}</button></td></tr>)}</DataTable>
    </>}

    {tab === "orders" && <DataTable headers={["Order", "Customer address", "Total", "Status", "Update status"]}>{orders.map(o => <tr key={o.id}><td>{o.orderNumber}</td><td className="address-cell">{o.deliveryAddress}</td><td>₹{o.totalAmount}</td><td>{o.status}</td><td><select value={o.status} onChange={e => updateStatus(o.id, e.target.value)}><option value="PENDING">PENDING</option><option value="CONFIRMED">CONFIRMED</option><option value="CANCELLED">CANCELLED</option><option value="DELIVERED">DELIVERED</option></select></td></tr>)}</DataTable>}
  </div>;
}

function DataTable({ headers, children }) {
  return <div className="table-wrap"><table><thead><tr>{headers.map(h => <th key={h}>{h}</th>)}</tr></thead><tbody>{children}</tbody></table></div>;
}
