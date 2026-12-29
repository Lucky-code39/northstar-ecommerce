
import { useEffect, useMemo, useState } from "react";
import {
  Search,
  ArrowUpRight,
  SlidersHorizontal,
  X,
  Sparkles,
  ChevronLeft,
  ChevronRight
} from "lucide-react";
import { useLocation, useNavigate } from "react-router-dom";
import api, { getErrorMessage } from "../api/client";
import ProductCard from "../components/ProductCard";
import { useAuth } from "../context/AuthContext";
import { useCart } from "../context/CartContext";

const PAGE_SIZE = 12;
const STORE_STATE_KEY = "northstar-store-state";

function getSavedStoreState() {
  try {
    return JSON.parse(sessionStorage.getItem(STORE_STATE_KEY) || "{}");
  } catch {
    return {};
  }
}

function Pagination({ page, totalPages, loading, onPageChange, position }) {
  if (totalPages <= 1) return null;

  return (
    <nav
      className={`pagination pagination-${position}`}
      aria-label={`Product pages, ${position}`}
    >
      <button
        className="page-button"
        disabled={page === 0 || loading}
        onClick={() => onPageChange(page - 1)}
      >
        <ChevronLeft size={16} /> Previous
      </button>

      <span className="page-status">
        Page <strong>{page + 1}</strong> of <strong>{totalPages}</strong>
      </span>

      <button
        className="page-button"
        disabled={page + 1 >= totalPages || loading}
        onClick={() => onPageChange(page + 1)}
      >
        Next <ChevronRight size={16} />
      </button>
    </nav>
  );
}

export default function Store() {
  const savedStoreState = getSavedStoreState();

  const [products, setProducts] = useState([]);
  const [categories, setCategories] = useState([]);

  const [category, setCategory] = useState(savedStoreState.category ?? "all");
  const [search, setSearch] = useState(savedStoreState.search ?? "");
  const [debouncedSearch, setDebouncedSearch] = useState(savedStoreState.search ?? "");
  const [sort, setSort] = useState(savedStoreState.sort ?? "createdAt,desc");
  const [minPrice, setMinPrice] = useState(savedStoreState.minPrice ?? "");
  const [maxPrice, setMaxPrice] = useState(savedStoreState.maxPrice ?? "");
  const [inStock, setInStock] = useState(savedStoreState.inStock ?? false);
  const [page, setPage] = useState(savedStoreState.page ?? 0);

  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");
  const [showFilters, setShowFilters] = useState(false);
  const [reloadVersion, setReloadVersion] = useState(0);

  const { user } = useAuth();
  const { addItem } = useCart();

  const navigate = useNavigate();
  const location = useLocation();

  // Save catalogue filters and pagination before leaving the Store page.
  useEffect(() => {
    sessionStorage.setItem(
      STORE_STATE_KEY,
      JSON.stringify({
        category,
        search,
        sort,
        minPrice,
        maxPrice,
        inStock,
        page
      })
    );
  }, [category, search, sort, minPrice, maxPrice, inStock, page]);

  useEffect(() => {
    api.get("/api/categories")
      .then(({ data }) => {
        setCategories(Array.isArray(data) ? data : []);
      })
      .catch(() => setCategories([]));
  }, []);

  useEffect(() => {
    const timer = window.setTimeout(
      () => setDebouncedSearch(search.trim()),
      300
    );

    return () => window.clearTimeout(timer);
  }, [search]);

  useEffect(() => {
    let active = true;

    async function load() {
      setLoading(true);
      setError("");

      try {
        const params = {
          page,
          size: PAGE_SIZE,
          sortBy: sort.split(",")[0],
          direction: sort.split(",")[1],
          q: debouncedSearch || undefined,
          categoryId: category === "all" ? undefined : Number(category),
          minPrice: minPrice === "" ? undefined : Number(minPrice),
          maxPrice: maxPrice === "" ? undefined : Number(maxPrice),
          inStock
        };

        const { data } = await api.get("/api/products", { params });

        if (!active) return;

        const content = Array.isArray(data?.content) ? data.content : [];
        const pageMetadata = data?.page || data;

        const elements = Number(
          pageMetadata?.totalElements ??
          data?.totalElements ??
          content.length
        );

        const pages = Number(
          pageMetadata?.totalPages ??
          data?.totalPages ??
          Math.ceil(elements / PAGE_SIZE)
        );

        setProducts(content);
        setTotalPages(pages);
        setTotalElements(elements);
      } catch (err) {
        if (active) {
          setError(getErrorMessage(err));
        }
      } finally {
        if (active) {
          setLoading(false);
        }
      }
    }

    load();

    return () => {
      active = false;
    };
  }, [
    page,
    category,
    sort,
    debouncedSearch,
    minPrice,
    maxPrice,
    inStock,
    reloadVersion
  ]);

  function changeFilter(setter, value) {
    setter(value);
    setPage(0);
  }

  async function handleAdd(productId) {
    if (!user) {
      navigate("/login", {
        state: {
          from: location,
          message: "Please sign in to add products to your cart."
        }
      });

      return false;
    }

    try {
      await addItem(productId, 1);
      setNotice("Added to your cart.");
      window.setTimeout(() => setNotice(""), 2400);
      return true;
    } catch (err) {
      setNotice(getErrorMessage(err));
      return false;
    }
  }

  const clearFilters = () => {
    setSearch("");
    setDebouncedSearch("");
    setCategory("all");
    setSort("createdAt,desc");
    setMinPrice("");
    setMaxPrice("");
    setInStock(false);
    setPage(0);
  };

  const hasFilters = Boolean(
    search ||
    category !== "all" ||
    sort !== "createdAt,desc" ||
    minPrice ||
    maxPrice ||
    inStock
  );

  const pageLabel = useMemo(() => {
    const count = totalElements || products.length;

    return count === 0
      ? "No matching products"
      : `${count} ${count === 1 ? "product" : "products"}`;
  }, [totalElements, products.length]);

  function goToPage(nextPage) {
    setPage(nextPage);

    document.getElementById("catalog")?.scrollIntoView({
      behavior: "smooth",
      block: "start"
    });
  }

  return (
    <>
      <section className="hero">
        <div className="hero-copy">
          <p className="eyebrow light">THE NORTHSTAR EDIT · 2026</p>
          <h1>Good things.<br /><em>Chosen well.</em></h1>
          <p className="hero-sub">
            A considered collection of everyday essentials.
            Useful by design, made to fit your life.
          </p>
          <a href="#catalog" className="button button-light">
            Explore the collection <ArrowUpRight size={17} />
          </a>
          <div className="hero-proof">
            <Sparkles size={14} /> Carefully selected. Straightforward value.
          </div>
        </div>

        <div className="hero-graphic">
          <div className="hero-ring ring-one" />
          <div className="hero-ring ring-two" />
          <div className="hero-sphere">N<span>.</span></div>
          <div className="hero-caption">LESS, BUT BETTER</div>
        </div>

        <div className="hero-index">01 / 04</div>
      </section>

      <section className="catalog section-wrap" id="catalog">
        <div className="section-heading">
          <div>
            <p className="eyebrow">CURATED FOR EVERYDAY</p>
            <h2>Shop the collection</h2>
          </div>
          <p className="muted">
            Useful objects. Fair prices. No unnecessary noise.
          </p>
        </div>

        <div className="catalog-toolbar">
          <div className="category-tabs">
            <button
              className={category === "all" ? "active" : ""}
              onClick={() => changeFilter(setCategory, "all")}
            >
              All products
            </button>

            {categories
              .filter(c => c.active !== false)
              .map(c => (
                <button
                  key={c.id}
                  className={String(category) === String(c.id) ? "active" : ""}
                  onClick={() => changeFilter(setCategory, String(c.id))}
                >
                  {c.name}
                </button>
              ))}
          </div>

          <button
            className="filter-toggle"
            onClick={() => setShowFilters(v => !v)}
            aria-expanded={showFilters}
          >
            <SlidersHorizontal size={15} /> Filters
          </button>
        </div>

        <div className={`catalog-tools ${showFilters ? "filters-open" : ""}`}>
          <label className="search-box">
            <Search size={16} />

            <input
              value={search}
              onChange={e => changeFilter(setSearch, e.target.value)}
              placeholder="Search name, SKU or category…"
              aria-label="Search products"
            />

            {search && (
              <button
                type="button"
                onClick={() => changeFilter(setSearch, "")}
                aria-label="Clear search"
              >
                <X size={14} />
              </button>
            )}
          </label>

          <label className="sort-control">
            <span>Sort by</span>
            <select
              value={sort}
              onChange={e => changeFilter(setSort, e.target.value)}
            >
              <option value="createdAt,desc">Recently added</option>
              <option value="price,asc">Price: low to high</option>
              <option value="price,desc">Price: high to low</option>
              <option value="name,asc">Name: A–Z</option>
            </select>
          </label>

          <div className="price-filters">
            <label>
              Min ₹
              <input
                aria-label="Minimum price"
                type="number"
                min="0"
                value={minPrice}
                onChange={e => changeFilter(setMinPrice, e.target.value)}
                placeholder="0"
              />
            </label>

            <label>
              Max ₹
              <input
                aria-label="Maximum price"
                type="number"
                min="0"
                value={maxPrice}
                onChange={e => changeFilter(setMaxPrice, e.target.value)}
                placeholder="Any"
              />
            </label>

            <label className="stock-filter">
              <input
                type="checkbox"
                checked={inStock}
                onChange={e => changeFilter(setInStock, e.target.checked)}
              />
              In stock only
            </label>
          </div>
        </div>

        {notice && <p className="notice" role="status">{notice}</p>}

        <div className="results-meta">
          <span>{loading ? "Finding your next favourite…" : pageLabel}</span>
          {hasFilters && <button onClick={clearFilters}>Clear filters</button>}
        </div>

        {!loading && !error && totalPages > 1 && (
          <Pagination
            page={page}
            totalPages={totalPages}
            loading={loading}
            onPageChange={goToPage}
            position="top"
          />
        )}

        {loading ? (
          <div className="product-grid">
            {Array.from({ length: PAGE_SIZE }, (_, i) => (
              <div className="product-skeleton" key={i}>
                <div />
                <span />
                <span />
              </div>
            ))}
          </div>
        ) : error ? (
          <div className="empty-state">
            <h3>We couldn't load the collection.</h3>
            <p>{error}</p>
            <button
              className="button button-dark"
              onClick={() => setReloadVersion(v => v + 1)}
            >
              Try again
            </button>
          </div>
        ) : products.length ? (
          <>
            <div className="product-grid">
              {products.map(p => (
                <ProductCard
                  key={p.id}
                  product={p}
                  onAdd={handleAdd}
                />
              ))}
            </div>

            <Pagination
              page={page}
              totalPages={totalPages}
              loading={loading}
              onPageChange={goToPage}
              position="bottom"
            />
          </>
        ) : (
          <div className="empty-state">
            <h3>No products found</h3>
            <p>Try another search or remove some filters.</p>
            <button className="button button-dark" onClick={clearFilters}>
              Clear filters
            </button>
          </div>
        )}
      </section>

      <section className="promise-band">
        <span>01 — CONSIDERED DESIGN</span>
        <span>02 — EVERYDAY UTILITY</span>
        <span>03 — STRAIGHTFORWARD VALUE</span>
      </section>
    </>
  );
}
