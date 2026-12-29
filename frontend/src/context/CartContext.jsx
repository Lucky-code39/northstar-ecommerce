import { createContext, useCallback, useContext, useEffect, useMemo, useState } from "react";
import api from "../api/client";
import { useAuth } from "./AuthContext";
import { getDistinctProductCount } from "../utils/cart";

const CartContext = createContext(null);

export function CartProvider({ children }) {
  const { user, ready } = useAuth();
  const [cart, setCart] = useState(null);
  const [loading, setLoading] = useState(false);
  const [cartError, setCartError] = useState("");

  const refreshCart = useCallback(async () => {
    if (!user) { setCart(null); return null; }
    setLoading(true);
    try {
      const { data } = await api.get("/api/cart");
      setCart(data);
      setCartError("");
      return data;
    } catch (error) {
      setCartError(error?.response?.data?.message || "Unable to load your cart.");
      throw error;
    } finally { setLoading(false); }
  }, [user]);

  useEffect(() => {
    if (ready && user) refreshCart().catch(() => {});
    if (ready && !user) { setCart(null); setCartError(""); }
  }, [ready, user, refreshCart]);

  const addItem = useCallback(async (productId, quantity = 1) => {
    await api.post("/api/cart/items", { productId, quantity });
    return refreshCart();
  }, [refreshCart]);

  const updateItem = useCallback(async (itemId, quantity) => {
    const { data } = await api.put(`/api/cart/items/${itemId}`, { quantity });
    setCart(data);
    return data;
  }, []);

  const removeItem = useCallback(async (itemId) => {
    const { data } = await api.delete(`/api/cart/items/${itemId}`);
    setCart(data);
    return data;
  }, []);

  // The badge counts distinct cart rows/products, never summed unit quantity.
  const itemCount = getDistinctProductCount(cart?.items || []);
  const value = useMemo(() => ({ cart, loading, cartError, itemCount, refreshCart, addItem, updateItem, removeItem }), [cart, loading, cartError, itemCount, refreshCart, addItem, updateItem, removeItem]);
  return <CartContext.Provider value={value}>{children}</CartContext.Provider>;
}

export function useCart() {
  const value = useContext(CartContext);
  if (!value) throw new Error("useCart must be used inside CartProvider");
  return value;
}
