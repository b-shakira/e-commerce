import { categoryImages, productCategories, formatPrice } from "../catalog.js";

function ShopPage({
  products,
  displayedProducts,
  productsLoading,
  hasError,
  filters,
  setFilters,
  sortBy,
  setSortBy,
  searchProducts,
  resetSearch,
  isAdmin,
  wishlistIds,
  toggleWishlist,
  quantities,
  setQuantities,
  addToCart,
  busy,
}) {
  return (
    <>
      <section className="hero">
        <div className="hero-copy">
          <span className="eyebrow">Good finds, made simple</span>
          <h1>Everyday essentials.<br /><span>Thoughtfully chosen.</span></h1>
          <p>Discover useful pieces for work, home, and everything in between.</p>
          <a className="button button-dark" href="#catalog">Explore the collection <span aria-hidden="true">→</span></a>
        </div>
        <div className="hero-art" aria-hidden="true">
          <div className="art-card art-card-back"><span>01</span><strong>Made for<br />your day.</strong></div>
          <div className="art-card art-card-front"><span className="art-orbit" /><span className="art-caption">THE EVERYDAY EDIT</span></div>
          <span className="hero-sparkle">✳</span>
        </div>
      </section>

      <section className="catalog-section" id="catalog">
        <div className="section-heading">
          <div>
            <span className="eyebrow">Curated for you</span>
            <h2>Shop the collection</h2>
          </div>
          <span className="result-count">{products.length} items</span>
        </div>
        <div className="catalog-toolbar">
          <label className="sort-control">
            <span>Sort by</span>
            <select value={sortBy} onChange={(event) => setSortBy(event.target.value)}>
              <option value="featured">Featured</option>
              <option value="price-low">Price: low to high</option>
              <option value="price-high">Price: high to low</option>
              <option value="name">Name</option>
            </select>
          </label>
        </div>
        <form className="filter-bar" onSubmit={searchProducts}>
          <label className="filter-field">
            <span>Search products</span>
            <input value={filters.name} onChange={(event) => setFilters({ ...filters, name: event.target.value })} placeholder="Try “wireless mouse”" />
          </label>
          <label className="filter-field">
            <span>Category</span>
            <select value={filters.category} onChange={(event) => setFilters({ ...filters, category: event.target.value })}>
              <option value="">All categories</option>
              {productCategories.map((category) => <option key={category} value={category}>{category}</option>)}
            </select>
          </label>
          <label className="filter-field filter-price">
            <span>Min price</span>
            <input type="number" min="0" value={filters.minPrice} onChange={(event) => setFilters({ ...filters, minPrice: event.target.value })} placeholder="0" />
          </label>
          <label className="filter-field filter-price">
            <span>Max price</span>
            <input type="number" min="0" value={filters.maxPrice} onChange={(event) => setFilters({ ...filters, maxPrice: event.target.value })} placeholder="Any" />
          </label>
          <button className="button button-dark" type="submit" disabled={busy}>Search</button>
          <button className="button button-quiet" type="button" onClick={resetSearch}>Reset</button>
        </form>

        <div className="shop-layout">
          <div className="product-grid" aria-busy={productsLoading}>
            {productsLoading && <div className="empty-state">Loading the collection...</div>}
            {!productsLoading && displayedProducts.map((product) => (
              <article className="product-card" key={product.id}>
                <div className="product-art">
                  <img
                    className="product-image"
                    src={categoryImages[product.category] || categoryImages["Home & Living"]}
                    alt={`${product.category} product collection`}
                    loading="lazy"
                  />
                  <span className="product-category">{product.category}</span>
                  {!isAdmin && (
                    <button
                      className={wishlistIds.includes(product.id) ? "wishlist-heart active" : "wishlist-heart"}
                      type="button"
                      aria-label={wishlistIds.includes(product.id) ? `Remove ${product.name} from wishlist` : `Add ${product.name} to wishlist`}
                      aria-pressed={wishlistIds.includes(product.id)}
                      onClick={() => toggleWishlist(product)}
                      disabled={busy}
                    >
                      {wishlistIds.includes(product.id) ? "♥" : "♡"}
                    </button>
                  )}
                </div>
                <div className="product-info">
                  <div className="product-title-row">
                    <h3>{product.name}</h3>
                    <strong>{formatPrice(product.price)}</strong>
                  </div>
                  <p>{product.description || "A thoughtful pick for everyday use."}</p>
                  <div className="product-actions">
                    <span className={product.stockQuantity > 0 ? "stock-label" : "stock-label out-of-stock"}>
                      {product.stockQuantity > 0 ? `${product.stockQuantity} available` : "Out of stock"}
                    </span>
                    {!isAdmin && (
                      <div className="add-actions">
                        <input
                          aria-label={`Quantity for ${product.name}`}
                          type="number"
                          min="1"
                          max={product.stockQuantity}
                          step="1"
                          value={quantities[product.id] || 1}
                          onChange={(event) => setQuantities({ ...quantities, [product.id]: event.target.value })}
                        />
                        <button className="add-button" onClick={() => addToCart(product)} disabled={product.stockQuantity < 1 || busy}>
                          Add to bag <span aria-hidden="true">+</span>
                        </button>
                      </div>
                    )}
                  </div>
                </div>
              </article>
            ))}
            {!productsLoading && !hasError && products.length === 0 && (
              <div className="empty-state">No products match those filters. Try a broader search.</div>
            )}
          </div>
        </div>
      </section>
    </>
  );
}

export default ShopPage;
