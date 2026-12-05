import { useEffect, useState } from "react";
import { apiRequest } from "./api.js";
import AccountPage from "./pages/AccountPage.jsx";
import AdminProductsPage from "./pages/AdminProductsPage.jsx";
import CartPage from "./pages/CartPage.jsx";
import CustomersPage from "./pages/CustomersPage.jsx";
import OrdersPage from "./pages/OrdersPage.jsx";
import ProfilePage from "./pages/ProfilePage.jsx";
import ProductFormPage from "./pages/ProductFormPage.jsx";
import ShopPage from "./pages/ShopPage.jsx";
import WishlistPage from "./pages/WishlistPage.jsx";

const emptyProduct = {
  name: "",
  description: "",
  category: "",
  price: "",
  stockQuantity: "",
};

function buildProductQuery(filters) {
  const params = new URLSearchParams();
  Object.entries(filters).forEach(([key, value]) => {
    if (value.trim()) {
      params.set(key, value.trim());
    }
  });
  return params.size ? `/search?${params.toString()}` : "";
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
  const [productsLoading, setProductsLoading] = useState(true);
  const [cart, setCart] = useState(null);
  const [orders, setOrders] = useState([]);
  const [customers, setCustomers] = useState([]);
  const [customersLoading, setCustomersLoading] = useState(false);
  const [profile, setProfile] = useState(null);
  const [profileLoading, setProfileLoading] = useState(false);
  const [wishlist, setWishlist] = useState([]);
  const [wishlistLoading, setWishlistLoading] = useState(false);
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");
  const [busy, setBusy] = useState(false);
  const [filters, setFilters] = useState({ name: "", category: "", minPrice: "", maxPrice: "" });
  const [quantities, setQuantities] = useState({});
  const [productForm, setProductForm] = useState(emptyProduct);
  const [editingProductId, setEditingProductId] = useState(null);
  const [sortBy, setSortBy] = useState("featured");
  const isAdmin = session?.role === "ADMIN";

  useEffect(() => {
    loadProducts().catch((requestError) => setError(requestError.message));
  }, []);

  useEffect(() => {
    if (!session) {
      setCart(null);
      setOrders([]);
      setProfile(null);
      setWishlist([]);
      return;
    }
    loadCart(session).catch((requestError) => setError(requestError.message));
  }, [session]);

  useEffect(() => {
    if (!session || isAdmin) {
      setWishlist([]);
      return;
    }
    loadWishlist(session).catch((requestError) => setError(requestError.message));
  }, [session, isAdmin]);

  useEffect(() => {
    if (view === "orders" && session) {
      loadOrders(session).catch((requestError) => setError(requestError.message));
    }
  }, [view, session]);

  useEffect(() => {
    if (view === "customers" && isAdmin && session) {
      loadCustomers(session).catch((requestError) => setError(requestError.message));
    }
  }, [view, session, isAdmin]);

  useEffect(() => {
    if (view === "profile" && session && !isAdmin) {
      loadProfile(session).catch((requestError) => setError(requestError.message));
    }
  }, [view, session, isAdmin]);

  async function loadProducts(query = "") {
    setProductsLoading(true);
    try {
      setProducts(await apiRequest(`/api/products${query}`));
    } finally {
      setProductsLoading(false);
    }
  }

  async function loadCart(currentSession) {
    setCart(await apiRequest("/api/cart", { token: currentSession.token }));
  }

  async function loadOrders(currentSession) {
    setError("");
    const endpoint = currentSession.role === "ADMIN" ? "/api/orders/all" : "/api/orders/history";
    setOrders(await apiRequest(endpoint, { token: currentSession.token }));
  }

  async function loadCustomers(currentSession) {
    setError("");
    setCustomersLoading(true);
    try {
      const users = await apiRequest("/api/users", { token: currentSession.token });
      setCustomers(users.filter((user) => user.role === "CUSTOMER"));
    } finally {
      setCustomersLoading(false);
    }
  }

  async function loadProfile(currentSession) {
    setError("");
    setProfileLoading(true);
    try {
      setProfile(await apiRequest("/api/users/me", { token: currentSession.token }));
    } finally {
      setProfileLoading(false);
    }
  }

  async function loadWishlist(currentSession) {
    setError("");
    setWishlistLoading(true);
    try {
      setWishlist(await apiRequest("/api/wishlist", { token: currentSession.token }));
    } finally {
      setWishlistLoading(false);
    }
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
    if (filters.minPrice && filters.maxPrice && Number(filters.minPrice) > Number(filters.maxPrice)) {
      setNotice("");
      setError("Minimum price cannot be greater than maximum price.");
      return;
    }
    await runAction(() => loadProducts(buildProductQuery(filters)), "");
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
    if (!Number.isInteger(quantity) || quantity < 1 || quantity > product.stockQuantity) {
      setNotice("");
      setError(`Choose a quantity between 1 and ${product.stockQuantity}.`);
      return;
    }
    await runAction(async () => {
      const params = new URLSearchParams({ productId: product.id, quantity });
      setCart(await apiRequest(`/api/cart/items?${params}`, {
        method: "POST",
        token: session.token,
      }));
      setView("cart");
    }, `${product.name} added to your cart.`);
  }

  async function removeFromCart(productId) {
    await runAction(async () => {
      setCart(await apiRequest(`/api/cart/items/${productId}`, {
        method: "DELETE",
        token: session.token,
      }));
    }, "Item removed from your cart.");
  }

  async function placeOrder() {
    await runAction(async () => {
      await apiRequest("/api/orders", { method: "POST", token: session.token });
      setCart(await apiRequest("/api/cart", { token: session.token }));
      setView("orders");
    }, "Your order has been placed.");
  }

  async function toggleWishlist(product) {
    if (!session || isAdmin) {
      setView("account");
      setError("Sign in as a customer to save products to your wishlist.");
      return;
    }

    const alreadySaved = wishlist.some((item) => item.id === product.id);
    await runAction(async () => {
      if (alreadySaved) {
        await apiRequest(`/api/wishlist/${product.id}`, {
          method: "DELETE",
          token: session.token,
        });
        setWishlist((current) => current.filter((item) => item.id !== product.id));
      } else {
        const savedProduct = await apiRequest(`/api/wishlist/${product.id}`, {
          method: "POST",
          token: session.token,
        });
        setWishlist((current) => current.some((item) => item.id === savedProduct.id)
          ? current
          : [...current, savedProduct]);
      }
    }, alreadySaved ? "Removed from your wishlist." : "Added to your wishlist.");
  }

  async function saveProfile(event) {
    event.preventDefault();
    await runAction(async () => {
      const updatedProfile = await apiRequest("/api/users/me", {
        method: "PUT",
        body: { fullName: profile.fullName, address: profile.address },
        token: session.token,
      });
      setProfile(updatedProfile);
    }, "Profile updated.");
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
    setView("product-form");
  }

  function resetProductForm() {
    setEditingProductId(null);
    setProductForm(emptyProduct);
  }

  function startNewProduct() {
    resetProductForm();
    setView("product-form");
  }

  async function saveProduct(event) {
    event.preventDefault();
    const body = {
      ...productForm,
      price: Number(productForm.price),
      stockQuantity: Number(productForm.stockQuantity),
    };
    await runAction(async () => {
      const endpoint = editingProductId ? `/api/products/${editingProductId}` : "/api/products";
      await apiRequest(endpoint, {
        method: editingProductId ? "PUT" : "POST",
        body,
        token: session.token,
      });
      resetProductForm();
      await loadProducts();
      setView("admin");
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

  async function deleteCustomer(customer) {
    if (!window.confirm(`Delete ${customer.fullName || customer.username}? Their cart and order history will also be deleted.`)) {
      return;
    }
    await runAction(async () => {
      await apiRequest(`/api/users/${customer.id}`, {
        method: "DELETE",
        token: session.token,
      });
      await loadCustomers(session);
    }, "Customer deleted.");
  }

  const cartCount = cart?.items?.reduce((total, item) => total + item.quantity, 0) || 0;
  const displayedProducts = [...products];
  if (sortBy === "price-low") {
    displayedProducts.sort((first, second) => first.price - second.price);
  } else if (sortBy === "price-high") {
    displayedProducts.sort((first, second) => second.price - first.price);
  } else if (sortBy === "name") {
    displayedProducts.sort((first, second) => first.name.localeCompare(second.name));
  }

  return (
    <div className="app-shell">
      <header className="topbar">
        <button className="brand" onClick={() => setView("shop")} aria-label="Go to shop">
          <span className="brand-mark">E</span>
          <span>everyday<span className="brand-light">/market</span></span>
        </button>
        <nav className="main-nav" aria-label="Main navigation">
          <button className={view === "shop" ? "nav-link active" : "nav-link"} onClick={() => setView("shop")}>Shop</button>
          {session && (
            <button className={view === "orders" ? "nav-link active" : "nav-link"} onClick={() => setView("orders")}>
              {isAdmin ? "Orders" : "My orders"}
            </button>
          )}
          {session && !isAdmin && (
            <>
              <button className={view === "profile" ? "nav-link active" : "nav-link"} onClick={() => setView("profile")}>Profile</button>
              <button className={view === "wishlist" ? "nav-link active" : "nav-link"} onClick={() => setView("wishlist")}>Wishlist</button>
            </>
          )}
          {isAdmin && (
            <>
              <button className={view === "admin" || view === "product-form" ? "nav-link active" : "nav-link"} onClick={() => setView("admin")}>
                Manage products
              </button>
              <button className={view === "customers" ? "nav-link active" : "nav-link"} onClick={() => setView("customers")}>
                Customers
              </button>
            </>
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
                <button className="cart-button" onClick={() => setView("cart")} aria-label={`Cart with ${cartCount} items`}>
                  Bag <span>{cartCount}</span>
                </button>
              )}
              <button className="text-button" onClick={signOut}>Sign out</button>
            </>
          ) : (
            <button className="button button-dark button-small" onClick={() => setView("account")}>Sign in</button>
          )}
        </div>
      </header>

      <main className="page">
        {error && <div className="alert alert-error" role="alert">{error}</div>}
        {notice && <div className="alert alert-success" role="status">{notice}</div>}

        {view === "shop" && (
          <ShopPage
            products={products}
            displayedProducts={displayedProducts}
            productsLoading={productsLoading}
            hasError={Boolean(error)}
            filters={filters}
            setFilters={setFilters}
            sortBy={sortBy}
            setSortBy={setSortBy}
            searchProducts={searchProducts}
            resetSearch={resetSearch}
            isAdmin={isAdmin}
            wishlistIds={wishlist.map((item) => item.id)}
            toggleWishlist={toggleWishlist}
            quantities={quantities}
            setQuantities={setQuantities}
            addToCart={addToCart}
            busy={busy}
          />
        )}
        {view === "account" && <AccountPage authMode={authMode} setAuthMode={setAuthMode} submitAuth={submitAuth} busy={busy} />}
        {view === "orders" && session && <OrdersPage orders={orders} isAdmin={isAdmin} />}
        {view === "profile" && session && !isAdmin && (
          <ProfilePage
            profile={profile}
            setProfile={setProfile}
            profileLoading={profileLoading}
            onSave={saveProfile}
            busy={busy}
          />
        )}
        {view === "wishlist" && session && !isAdmin && (
          <WishlistPage
            products={wishlist}
            loading={wishlistLoading}
            onRemove={toggleWishlist}
            onAddToCart={addToCart}
            busy={busy}
          />
        )}
        {view === "cart" && session && !isAdmin && (
          <CartPage
            cart={cart}
            cartCount={cartCount}
            removeFromCart={removeFromCart}
            placeOrder={placeOrder}
            busy={busy}
            onContinueShopping={() => setView("shop")}
          />
        )}
        {view === "admin" && isAdmin && (
          <AdminProductsPage
            products={products}
            onAddProduct={startNewProduct}
            onViewOrders={() => setView("orders")}
            onEditProduct={startProductEdit}
            onDeleteProduct={deleteProduct}
          />
        )}
        {view === "product-form" && isAdmin && (
          <ProductFormPage
            productForm={productForm}
            setProductForm={setProductForm}
            editingProductId={editingProductId}
            saveProduct={saveProduct}
            onCancel={() => {
              resetProductForm();
              setView("admin");
            }}
            busy={busy}
          />
        )}
        {view === "customers" && isAdmin && (
          <CustomersPage
            customers={customers}
            customersLoading={customersLoading}
            onDeleteCustomer={deleteCustomer}
            busy={busy}
          />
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
