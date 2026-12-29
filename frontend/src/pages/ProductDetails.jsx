
import { useEffect, useState } from "react";
import { Link, useLocation, useNavigate, useParams } from "react-router-dom";
import {
  ArrowLeft,
  ShoppingCart,
  Minus,
  Plus,
  Check,
  PackageCheck
} from "lucide-react";
import api, { getErrorMessage } from "../api/client";
import { useAuth } from "../context/AuthContext";
import { useCart } from "../context/CartContext";
import { getProductImage } from "../utils/productImage";

export default function ProductDetails() {
  const { id } = useParams();

  const [product, setProduct] = useState(null);
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");
  const [quantity, setQuantity] = useState(1);
  const [adding, setAdding] = useState(false);
  const [imageFailed, setImageFailed] = useState(false);

  const { user } = useAuth();
  const { addItem } = useCart();

  const navigate = useNavigate();
  const location = useLocation();

  function goBack() {
    if (window.history.state?.idx > 0) {
      navigate(-1);
    } else {
      navigate("/");
    }
  }

  useEffect(() => {
    let active = true;

    setProduct(null);
    setError("");
    setQuantity(1);
    setImageFailed(false);

    api.get(`/api/products/${id}`)
      .then(r => {
        if (active) setProduct(r.data);
      })
      .catch(e => {
        if (active) setError(getErrorMessage(e));
      });

    return () => {
      active = false;
    };
  }, [id]);

  async function add() {
    if (!user) {
      navigate("/login", {
        state: {
          from: location,
          message: "Please sign in to add products to your cart."
        }
      });
      return;
    }

    setAdding(true);
    setNotice("");

    try {
      await addItem(product.id, quantity);
      setNotice(`${product.name} added to your cart.`);
    } catch (e) {
      setNotice(getErrorMessage(e));
    } finally {
      setAdding(false);
    }
  }

  if (error) {
    return (
      <div className="page-wrap">
        <p className="form-error">{error}</p>
        <button type="button" className="back-link" onClick={goBack}>
          <ArrowLeft size={16} />
          Back to collection
        </button>
      </div>
    );
  }

  if (!product) {
    return <div className="loading">Loading product…</div>;
  }

  const stock = Number(product.stockQuantity) || 0;

  return (
    <div className="detail-page page-wrap">
      <button
        type="button"
        className="back-link"
        onClick={goBack}
      >
        <ArrowLeft size={16} />
        Back to collection
      </button>

      <div className="detail-layout">
        <div className="detail-art detail-photo-wrap">
          <img
            className="detail-photo"
            src={
              imageFailed
                ? getProductImage({ ...product, imageUrl: null })
                : getProductImage(product)
            }
            alt={product.name}
            onError={() => setImageFailed(true)}
          />
          <small>{product.categoryName || "NORTHSTAR SELECT"}</small>
        </div>

        <div className="detail-copy">
          <p className="eyebrow">
            {product.categoryName || "NORTHSTAR SELECT"}
          </p>

          <h1>{product.name}</h1>

          <p className="detail-sku">SKU · {product.sku}</p>

          <h2>₹{Number(product.price).toLocaleString("en-IN")}</h2>

          <p className="detail-description">
            {product.description ||
              "A practical addition to your everyday essentials collection."}
          </p>

          <p className={`stock ${stock > 0 ? "in-stock" : "out-stock"}`}>
            {stock > 0 ? (
              <>
                <PackageCheck size={15} />
                {stock <= 5
                  ? `Only ${stock} left in stock`
                  : `${stock} available`}
              </>
            ) : (
              "Currently unavailable"
            )}
          </p>

          <div className="detail-buy-row">
            <div className="quantity-control detail-quantity">
              <button
                onClick={() => setQuantity(q => Math.max(1, q - 1))}
                disabled={quantity <= 1}
                aria-label="Decrease quantity"
              >
                <Minus size={15} />
              </button>

              <span>{quantity}</span>

              <button
                onClick={() => setQuantity(q => Math.min(stock, q + 1))}
                disabled={quantity >= stock}
                aria-label="Increase quantity"
              >
                <Plus size={15} />
              </button>
            </div>

            <button
              className="button button-dark detail-add"
              onClick={add}
              disabled={stock < 1 || adding}
            >
              {adding ? (
                "Adding…"
              ) : (
                <>
                  <ShoppingCart size={17} />
                  Add to cart
                </>
              )}
            </button>
          </div>

          {notice && (
            <p className="notice" role="status">
              {notice}
            </p>
          )}

          <div className="detail-assurance">
            <span><Check size={14} /> Secure account checkout</span>
            <span><Check size={14} /> Live inventory</span>
          </div>
        </div>
      </div>
    </div>
  );
}
