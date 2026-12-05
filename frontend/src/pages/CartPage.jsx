import { formatPrice } from "../catalog.js";

function CartPage({ cart, cartCount, removeFromCart, placeOrder, busy, onContinueShopping }) {
  return (
    <section className="content-section">
      <div className="section-heading">
        <div><span className="eyebrow">Your selection</span><h1>Your shopping bag</h1></div>
        <button className="button button-quiet" onClick={onContinueShopping}>Continue shopping</button>
      </div>
      {cart?.items?.length ? (
        <div className="checkout-layout">
          <div className="cart-page-items">
            {cart.items.map((item) => (
              <article className="cart-page-item" key={item.productId}>
                <div className="mini-product-art">{item.productName.charAt(0)}</div>
                <div className="cart-item-copy">
                  <strong>{item.productName}</strong>
                  <span>Quantity {item.quantity} · {formatPrice(item.price)} each</span>
                </div>
                <strong>{formatPrice(item.subtotal)}</strong>
                <button className="danger-button" onClick={() => removeFromCart(item.productId)} disabled={busy}>
                  Remove
                </button>
              </article>
            ))}
          </div>
          <aside className="checkout-summary">
            <span className="eyebrow">Order summary</span>
            <div className="cart-total"><span>{cartCount} items</span><strong>{formatPrice(cart.totalPrice)}</strong></div>
            <p>Review your items, then confirm to place your order.</p>
            <button className="button button-dark button-full" onClick={placeOrder} disabled={busy}>
              {busy ? "Confirming..." : "Confirm order"}
            </button>
          </aside>
        </div>
      ) : (
        <div className="empty-state cart-empty-state">
          Your shopping bag is empty.
          <button className="button button-dark" onClick={onContinueShopping}>Browse products</button>
        </div>
      )}
    </section>
  );
}

export default CartPage;
