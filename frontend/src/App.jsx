import { useEffect, useState } from "react";
import { apiRequest } from "./api.js";

const emptyProduct = {
  name: "",
  description: "",
  category: "",
  price: "",
  stockQuantity: "",
};

const priceFormatter = new Intl.NumberFormat("en-IN", {
  style: "currency",
  currency: "INR",
});

function formatPrice(value) {
  return priceFormatter.format(Number(value));
}

function readSession() {
  try {
    const stored = sessionStorage.getItem("ecommerce-session");
    return stored ? JSON.parse(stored) : null;
  } catch {
    sessionStorage.removeItem("ecommerce-session");
    return null;
  }
}

function App() {
  const [session, setSession] = useState(readSession);
  const [view, setView] = useState("shop");
  const [authMode, setAuthMode] = useState("login");
  const [products, setProducts] = useState([]);
  const [cart, setCart] = useState(null);
  const [orders, setOrders] = useState([]);
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");
  const [busy, setBusy] = useState(false);
  const [filters, setFilters] = useState({ name: "", category: "", minPrice: "", maxPrice: "" });
  const [quantities, setQuantities] = useState({});
  const [productForm, setProductForm] = useState(emptyProduct);
  const [editingProductId, setEditingProductId] = useState(null);
  const isAdmin = session?.role === "ADMIN";

  useEffect(() => {
    loadProducts().catch((requestError) => setError(requestError.message));
  }, []);

  useEffect(() => {
    if (!session) {
      setCart(null);
      setOrders([]);
      return;
    }
    loadCart(session).catch((requestError) => setError(requestError.message));
  }, [session]);

  useEffect(() => {
    if (view === "orders" && session) {
      loadOrders(session).catch((requestError) => setError(requestError.message));
    }
  }, [view, session]);

  async function loadProducts(query = "") {
    const result = await apiRequest(`/api/products${query}`);
    setProducts(result);
  }

  async function loadCart(currentSession) {
    setCart(await apiRequest("/api/cart", { token: currentSession.token }));
  }

  async function loadOrders(currentSession) {
    setError("");
    const endpoint = currentSession.role === "ADMIN" ? "/api/orders/all" : "/api/orders/history";
    setOrders(await apiRequest(endpoint, { token: currentSession.token }));
  }

  async function runAction(action, successMessage) {
    setError("");
    setNotice("");
    setBusy(true);
    try {
      await action();
      if (successMessage) {
        setNotice(successMessage);
      }
    } catch (requestError) {
      setError(requestError.message);
    } finally {
      setBusy(false);
    }
  }

  async function submitAuth(event) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    const username = form.get("username");
    const password = form.get("password");
    const requestBody =
      authMode === "login"
        ? { username, password }
        : {
            username,
            password,
            email: form.get("email"),
            fullName: form.get("fullName"),
            address: form.get("address"),
          };

    await runAction(async () => {
      if (authMode === "register") {
        await apiRequest("/api/auth/register", { method: "POST", body: requestBody });
      }
      const response = await apiRequest("/api/auth/login", {
        method: "POST",
        body: { username, password },
      });
      const nextSession = {
        token: response.token,
        username: response.username,
        role: response.role,
      };
      sessionStorage.setItem("ecommerce-session", JSON.stringify(nextSession));
      setSession(nextSession);
      setView("shop");
    }, authMode === "register" ? "Account created. You are now signed in." : "Welcome back.");
  }

  async function signOut() {
    await runAction(async () => {
      if (session?.token) {
        await apiRequest("/api/auth/logout", { method: "POST", token: session.token });
      }
      sessionStorage.removeItem("ecommerce-session");
      setSession(null);
      setView("shop");
    }, "You have signed out.");
  }

  async function searchProducts(event) {
    event.preventDefault();
    const params = new URLSearchParams();
    Object.entries(filters).forEach(([key, value]) => {
      if (value.trim()) {
        params.set(key, value.trim());
      }
    });
    await runAction(
      () => loadProducts(params.size ? `/search?${params.toString()}` : ""),
      "",
    );
  }

  async function resetSearch() {
    setFilters({ name: "", category: "", minPrice: "", maxPrice: "" });
    await runAction(() => loadProducts(), "");
  }

  async function addToCart(product) {
    if (!session) {
      setView("account");
      setError("Sign in to add products to your cart.");
      return;
    }
    const quantity = Number(quantities[product.id] || 1);
    await runAction(async () => {
      const params = new URLSearchParams({ productId: product.id, quantity });
      const nextCart = await apiRequest(`/api/cart/items?${params}`, {
        method: "POST",
        token: session.token,
      });
      setCart(nextCart);
    }, `${product.name} added to your cart.`);
  }

  async function removeFromCart(productId) {
    await runAction(async () => {
      setCart(
        await apiRequest(`/api/cart/items/${productId}`, {
          method: "DELETE",
          token: session.token,
        }),
      );
    }, "Item removed from your cart.");
  }

  async function placeOrder() {
    await runAction(async () => {
      await apiRequest("/api/orders", { method: "POST", token: session.token });
      setCart(await apiRequest("/api/cart", { token: session.token }));
      setView("orders");
    }, "Your order has been placed.");
  }

  function startProductEdit(product) {
    setEditingProductId(product.id);
    setProductForm({
      name: product.name,
      description: product.description || "",
      category: product.category,
      price: String(product.price),
      stockQuantity: String(product.stockQuantity),
    });
  }

  function resetProductForm() {
    setEditingProductId(null);
    setProductForm(emptyProduct);
  }

  async function saveProduct(event) {
    event.preventDefault();
    const body = {
      ...productForm,
      price: Number(productForm.price),
      stockQuantity: Number(productForm.stockQuantity),
    };
    await runAction(async () => {
      const endpoint = editingProductId
        ? `/api/products/${editingProductId}`
        : "/api/products";
      await apiRequest(endpoint, {
        method: editingProductId ? "PUT" : "POST",
        body,
        token: session.token,
      });
      resetProductForm();
      await loadProducts();
    }, editingProductId ? "Product updated." : "Product created.");
  }

  async function deleteProduct(product) {
    if (!window.confirm(`Delete "${product.name}"?`)) {
      return;
    }
    await runAction(async () => {
      await apiRequest(`/api/products/${product.id}`, {
        method: "DELETE",
        token: session.token,
      });
      await loadProducts();
    }, "Product deleted.");
  }

  const cartCount = cart?.items?.reduce((total, item) => total + item.quantity, 0) || 0;

  return (
    <div className="app-shell">
      <header className="topbar">
        <button className="brand" onClick={() => setView("shop")} aria-label="Go to shop">
          <span className="brand-mark">E</span>
          <span>everyday<span className="brand-light">/market</span></span>
        </button>
        <nav className="main-nav" aria-label="Main navigation">
          <button className={view === "shop" ? "nav-link active" : "nav-link"} onClick={() => setView("shop")}>
            Shop
          </button>
          {session && (
            <button className={view === "orders" ? "nav-link active" : "nav-link"} onClick={() => setView("orders")}>
              {isAdmin ? "Orders" : "My orders"}
            </button>
          )}
          {isAdmin && (
            <button className={view === "admin" ? "nav-link active" : "nav-link"} onClick={() => setView("admin")}>
              Manage products
            </button>
          )}
        </nav>
        <div className="header-actions">
          {session ? (
            <>
              <span className="user-label">
                <span className="status-dot" />
                {session.username} <span className="role-label">{session.role}</span>
              </span>
              {!isAdmin && (
                <button className="cart-button" onClick={() => setView("shop")} aria-label={`Cart with ${cartCount} items`}>
                  Bag <span>{cartCount}</span>
                </button>
              )}
              <button className="text-button" onClick={signOut}>Sign out</button>
            </>
          ) : (
            <button className="button button-dark button-small" onClick={() => setView("account")}>
              Sign in
            </button>
          )}
        </div>
      </header>

      <main className="page">
        {error && <div className="alert alert-error" role="alert">{error}</div>}
        {notice && <div className="alert alert-success" role="status">{notice}</div>}

        {view === "shop" && (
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
              <form className="filter-bar" onSubmit={searchProducts}>
                <label className="filter-field">
                  <span>Search products</span>
                  <input value={filters.name} onChange={(event) => setFilters({ ...filters, name: event.target.value })} placeholder="Try “wireless mouse”" />
                </label>
                <label className="filter-field">
                  <span>Category</span>
                  <input value={filters.category} onChange={(event) => setFilters({ ...filters, category: event.target.value })} placeholder="Electronics, books..." />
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

              <div className={session && !isAdmin ? "shop-layout has-cart" : "shop-layout"}>
                <div className="product-grid">
                  {products.map((product, index) => (
                    <article className="product-card" key={product.id}>
                      <div className={`product-art product-art-${index % 4}`}>
                        <span className="product-category">{product.category}</span>
                        <span className="product-symbol">{["✳", "◒", "▱", "◈"][index % 4]}</span>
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
                                value={quantities[product.id] || 1}
                                onChange={(event) => setQuantities({ ...quantities, [product.id]: event.target.value })}
                              />
                              <button className="add-button" onClick={() => addToCart(product)} disabled={product.stockQuantity < 1 || busy}>
                                Add <span aria-hidden="true">+</span>
                              </button>
                            </div>
                          )}
                        </div>
                      </div>
                    </article>
                  ))}
                  {products.length === 0 && <div className="empty-state">No products match those filters. Try a broader search.</div>}
                </div>

                {session && !isAdmin && (
                  <aside className="cart-panel">
                    <div className="cart-panel-heading">
                      <div><span className="eyebrow">Your selection</span><h2>Your bag <span>{cartCount}</span></h2></div>
                      <span className="bag-icon">⌑</span>
                    </div>
                    {cart?.items?.length ? (
                      <>
                        <div className="cart-items">
                          {cart.items.map((item) => (
                            <div className="cart-item" key={item.productId}>
                              <div className="mini-product-art">{item.productName.charAt(0)}</div>
                              <div className="cart-item-copy">
                                <strong>{item.productName}</strong>
                                <span>Qty {item.quantity} · {formatPrice(item.price)}</span>
                              </div>
                              <div className="cart-item-end">
                                <strong>{formatPrice(item.subtotal)}</strong>
                                <button onClick={() => removeFromCart(item.productId)} aria-label={`Remove ${item.productName}`}>Remove</button>
                              </div>
                            </div>
                          ))}
                        </div>
                        <div className="cart-total"><span>Subtotal</span><strong>{formatPrice(cart.totalPrice)}</strong></div>
                        <button className="button button-dark button-full" onClick={placeOrder} disabled={busy}>Place order <span aria-hidden="true">→</span></button>
                      </>
                    ) : (
                      <p className="empty-cart">Your bag is ready for something good.</p>
                    )}
                  </aside>
                )}
              </div>
            </section>
          </>
        )}

        {view === "account" && (
          <section className="account-layout">
            <div className="account-intro">
              <span className="eyebrow">Your everyday, elevated</span>
              <h1>{authMode === "login" ? "Welcome back." : "A good choice."}</h1>
              <p>Sign in to manage your bag and keep track of your orders.</p>
              <div className="account-note"><span>✳</span> One account, a smoother shopping experience.</div>
            </div>
            <form className="form-card auth-card" onSubmit={submitAuth}>
              <div className="form-card-heading">
                <span className="eyebrow">{authMode === "login" ? "Your account" : "Join the community"}</span>
                <h2>{authMode === "login" ? "Sign in" : "Create account"}</h2>
              </div>
              {authMode === "register" && (
                <>
                  <label>Full name<input name="fullName" autoComplete="name" /></label>
                  <label>Email<input name="email" type="email" autoComplete="email" required /></label>
                </>
              )}
              <label>Username<input name="username" autoComplete="username" required /></label>
              <label>Password<input name="password" type="password" autoComplete={authMode === "login" ? "current-password" : "new-password"} required /></label>
              {authMode === "register" && <label>Address<input name="address" autoComplete="street-address" /></label>}
              <button className="button button-dark button-full" type="submit" disabled={busy}>
                {busy ? "Please wait..." : authMode === "login" ? "Sign in" : "Create account"}
              </button>
              <p className="form-switch">
                {authMode === "login" ? "New here?" : "Already have an account?"}{" "}
                <button type="button" onClick={() => setAuthMode(authMode === "login" ? "register" : "login")}>
                  {authMode === "login" ? "Create an account" : "Sign in"}
                </button>
              </p>
            </form>
          </section>
        )}

        {view === "orders" && (
          <section className="content-section">
            <div className="section-heading">
              <div><span className="eyebrow">{isAdmin ? "Store operations" : "Your account"}</span><h1>{isAdmin ? "All orders" : "Order history"}</h1></div>
              <span className="result-count">{orders.length} orders</span>
            </div>
            {orders.length ? (
              <div className="orders-list">
                {orders.map((order) => (
                  <article className="order-card" key={order.id}>
                    <div className="order-header">
                      <div><span className="eyebrow">Order #{order.id}</span><strong>{new Date(order.orderDate).toLocaleDateString()}</strong></div>
                      <span className="order-status">{order.status}</span>
                    </div>
                    <div className="order-items">
                      {order.items.map((item, index) => <span key={`${order.id}-${index}`}>{item.productName} <small>× {item.quantity}</small></span>)}
                    </div>
                    <div className="order-total"><span>Total</span><strong>{formatPrice(order.totalAmount)}</strong></div>
                  </article>
                ))}
              </div>
            ) : <div className="empty-state">No orders yet. Your next great find is waiting.</div>}
          </section>
        )}

        {view === "admin" && isAdmin && (
          <section className="content-section">
            <div className="section-heading">
              <div><span className="eyebrow">Store operations</span><h1>Product management</h1></div>
              <button className="button button-quiet" onClick={() => setView("orders")}>View all orders →</button>
            </div>
            <div className="admin-layout">
              <form className="form-card product-form" onSubmit={saveProduct}>
                <div className="form-card-heading">
                  <span className="eyebrow">{editingProductId ? `Editing product #${editingProductId}` : "Inventory"}</span>
                  <h2>{editingProductId ? "Update product" : "Add a product"}</h2>
                </div>
                <label>Product name<input value={productForm.name} onChange={(event) => setProductForm({ ...productForm, name: event.target.value })} required /></label>
                <label>Description<textarea rows="3" value={productForm.description} onChange={(event) => setProductForm({ ...productForm, description: event.target.value })} /></label>
                <label>Category<input value={productForm.category} onChange={(event) => setProductForm({ ...productForm, category: event.target.value })} required /></label>
                <div className="form-row">
                  <label>Price<input type="number" min="0.01" step="0.01" value={productForm.price} onChange={(event) => setProductForm({ ...productForm, price: event.target.value })} required /></label>
                  <label>Stock<input type="number" min="0" step="1" value={productForm.stockQuantity} onChange={(event) => setProductForm({ ...productForm, stockQuantity: event.target.value })} required /></label>
                </div>
                <button className="button button-dark button-full" type="submit" disabled={busy}>{editingProductId ? "Save changes" : "Add product"}</button>
                {editingProductId && <button className="button button-quiet button-full" type="button" onClick={resetProductForm}>Cancel editing</button>}
              </form>
              <div className="inventory-list">
                <div className="inventory-heading"><h2>Current products</h2><span>{products.length} items</span></div>
                {products.map((product) => (
                  <article className="inventory-row" key={product.id}>
                    <div className="mini-product-art">{product.name.charAt(0)}</div>
                    <div className="inventory-copy"><strong>{product.name}</strong><span>{product.category} · {product.stockQuantity} in stock</span></div>
                    <strong>{formatPrice(product.price)}</strong>
                    <button className="text-button" onClick={() => startProductEdit(product)}>Edit</button>
                    <button className="danger-button" onClick={() => deleteProduct(product)}>Delete</button>
                  </article>
                ))}
              </div>
            </div>
          </section>
        )}
      </main>
      <footer className="footer">
        <span className="footer-brand">everyday/market</span>
        <span>Good things for the everyday.</span>
        <span>© {new Date().getFullYear()} Everyday Market</span>
      </footer>
    </div>
  );
}

export default App;
