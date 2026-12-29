import { useState } from "react";
import { Link } from "react-router-dom";
import { ShoppingCart, Check, ArrowUpRight } from "lucide-react";
import { getProductImage } from "../utils/productImage";

export default function ProductCard({ product, onAdd }) {
  const [adding, setAdding] = useState(false);
  const [added, setAdded] = useState(false);
  const [imageFailed, setImageFailed] = useState(false);
  const outOfStock = Number(product.stockQuantity) < 1;
  const image = imageFailed ? getProductImage({ ...product, imageUrl: null }) : getProductImage(product);

  async function handleAdd() {
    if (adding || outOfStock) return;
    setAdding(true);
    try {
      const addedSuccessfully = await onAdd(product.id);
      if (addedSuccessfully !== false) {
        setAdded(true);
        window.setTimeout(() => setAdded(false), 1800);
      }
    } finally {
      setAdding(false);
    }
  }

  return (
    <article className="product-card">
      <Link to={`/products/${product.id}`} className="product-art product-image-link" aria-label={`View ${product.name}`}>
        <img className="product-photo" src={image} alt={product.name} loading="lazy" onError={() => setImageFailed(true)} />
        <span className="art-category">{product.categoryName || "ESSENTIAL"}</span>
        <span className="quick-view">Quick view <ArrowUpRight size={13}/></span>
      </Link>
      <div className="product-info">
        <div><p className="eyebrow">{product.categoryName || "NORTHSTAR SELECT"}</p><Link to={`/products/${product.id}`} className="product-name">{product.name}</Link></div>
        <div className="product-bottom"><strong>₹{Number(product.price).toLocaleString("en-IN")}</strong><button className={`add-button ${added ? "is-added" : ""}`} onClick={handleAdd} disabled={outOfStock || adding} aria-label={outOfStock ? "Out of stock" : `Add ${product.name} to cart`}>{adding ? <span className="button-spinner"/> : added ? <Check size={17}/> : <ShoppingCart size={17}/>}</button></div>
        <p className={`card-stock ${outOfStock ? "out" : ""}`}>{outOfStock ? "Out of stock" : Number(product.stockQuantity) <= 5 ? `Only ${product.stockQuantity} left` : "In stock"}</p>
      </div>
    </article>
  );
}
