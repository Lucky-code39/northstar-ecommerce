import test from "node:test";
import assert from "node:assert/strict";
import { getProductImage } from "../utils/productImage.js";

test("uses the persisted HTTPS product image when available", () => {
  assert.equal(getProductImage({ imageUrl: "https://cdn.example.com/mouse.jpg", name: "Mouse" }), "https://cdn.example.com/mouse.jpg");
});

test("selects a relevant catalogue photograph from product name", () => {
  assert.match(getProductImage({ name: "Wireless Mouse" }), /photo-1527814050087/);
});

test("uses category-appropriate photos for clothing and phones", () => {
  assert.match(getProductImage({ name: "Mens Cotton T-Shirt", categoryName: "Mens Clothing" }), /photo-(1521572163474|1516826957135|1503342217505)/);
  assert.match(getProductImage({ name: "Nova X1", categoryName: "Smartphones" }), /photo-(1511707171634|1592750475338)/);
});

test("uses different category photo pools instead of the old universal fallback", () => {
  const mens = getProductImage({ name: "Mens Casual Shirt", categoryName: "Mens Clothing" });
  const womens = getProductImage({ name: "Womens Summer Dress", categoryName: "Womens Clothing" });
  assert.notEqual(mens, womens);
  assert.match(getProductImage({ name: "Mystery item" }), /images\.unsplash\.com/);
});

test("does not trust non-HTTPS persisted image URLs", () => {
  assert.match(getProductImage({ imageUrl: "http://example.com/unsafe.jpg", name: "Wireless Mouse" }), /photo-1527814050087/);
});
