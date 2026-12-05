import { categoryImages, formatPrice } from "../catalog.js";

function WishlistPage({ products, loading, onRemove, onAddToCart, busy }) {
  return (
    <section className="content-section">
      <div className="section-heading">
        <div><span className="eyebrow">Saved for later</span><h1>Your wishlist</h1></div>
        <span className="result-count">{products.length} items</span>
      </div>
      {loading ? (
        <div className="empty-state">Loading your wishlist...</div>
      ) : products.length ? (
        <div className="product-grid">
          {products.map((product) => (
            <article className="product-card" key={product.id}>
              <div className="product-art">
                <img
                  className="product-image"
                  src={categoryImages[product.category] || categoryImages["Home & Living"]}
                  alt={`${product.category} product collection`}
                  loading="lazy"
                />
                <span className="product-category">{product.category}</span>
                <button className="wishlist-heart active" type="button" aria-label={`Remove ${product.name} from wishlist`} onClick={() => onRemove(product)} disabled={busy}>
                  ♥
                </button>
              </div>
              <div className="product-info">
                <div className="product-title-row">
                  <h3>{product.name}</h3>
                  <strong>{formatPrice(product.price)}</strong>
                </div>
                <p>{product.description || "A thoughtful pick for everyday use."}</p>
                <div className="wishlist-actions">
                  <span className={product.stockQuantity > 0 ? "stock-label" : "stock-label out-of-stock"}>
                    {product.stockQuantity > 0 ? `${product.stockQuantity} available` : "Out of stock"}
                  </span>
                  <button className="add-button" onClick={() => onAddToCart(product)} disabled={product.stockQuantity < 1 || busy}>
                    Add to bag <span aria-hidden="true">+</span>
                  </button>
                </div>
              </div>
            </article>
          ))}
        </div>
      ) : (
        <div className="empty-state">Your wishlist is empty. Save a product with the heart icon to find it here.</div>
      )}
    </section>
  );
}

export default WishlistPage;
