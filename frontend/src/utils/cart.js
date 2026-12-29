export function getDistinctProductCount(items = []) {
  return new Set(items.map((item) => item.productId).filter((id) => id != null)).size;
}
