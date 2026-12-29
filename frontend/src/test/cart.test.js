import test from "node:test";
import assert from "node:assert/strict";
import { getDistinctProductCount } from "../utils/cart.js";

test("cart badge counts distinct products, not unit quantity", () => {
  assert.equal(getDistinctProductCount([
    { productId: 10, quantity: 10 },
    { productId: 20, quantity: 4 },
    { productId: 30, quantity: 1 }
  ]), 3);
});

test("cart badge remains one when one product has a large quantity", () => {
  assert.equal(getDistinctProductCount([{ productId: 10, quantity: 99 }]), 1);
});

test("cart badge handles an empty cart and missing product identifiers", () => {
  assert.equal(getDistinctProductCount([]), 0);
  assert.equal(getDistinctProductCount([{ quantity: 2 }, { productId: null }]), 0);
});

test("duplicate rows for the same product still count once", () => {
  assert.equal(getDistinctProductCount([
    { productId: 10, quantity: 2 },
    { productId: 10, quantity: 3 },
    { productId: 20, quantity: 1 }
  ]), 2);
});
