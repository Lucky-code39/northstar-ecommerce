import { Navigate, Route, Routes } from "react-router-dom";
import Layout from "./components/Layout";
import RequireAuth from "./components/RequireAuth";
import Store from "./pages/Store";
import ProductDetails from "./pages/ProductDetails";
import { Login, Register, ForgotPassword, ResetPassword } from "./pages/AuthPages";
import Cart from "./pages/Cart";
import Checkout from "./pages/Checkout";
import Orders from "./pages/Orders";
import Admin from "./pages/Admin";
import Account from "./pages/Account";
import { passwordResetEnabled } from "./config/features";

export default function App() {
  return <Routes><Route element={<Layout/>}>
    <Route index element={<Store/>}/><Route path="products/:id" element={<ProductDetails/>}/>
    <Route path="login" element={<Login/>}/><Route path="register" element={<Register/>}/>
    {passwordResetEnabled && <>
      <Route path="forgot-password" element={<ForgotPassword/>}/>
      <Route path="reset-password" element={<ResetPassword/>}/>
    </>}
    <Route path="cart" element={<RequireAuth><Cart/></RequireAuth>}/>
    <Route path="checkout" element={<RequireAuth><Checkout/></RequireAuth>}/>
    <Route path="account" element={<RequireAuth><Account/></RequireAuth>}/>
    <Route path="orders" element={<RequireAuth><Orders/></RequireAuth>}/><Route path="orders/:id" element={<RequireAuth><Orders/></RequireAuth>}/>
    <Route path="admin" element={<RequireAuth admin><Admin/></RequireAuth>}/><Route path="*" element={<Navigate to="/" replace/>}/>
  </Route></Routes>;
}
