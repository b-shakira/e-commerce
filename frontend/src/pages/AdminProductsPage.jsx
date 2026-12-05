import { categoryImages, formatPrice, productCategories } from "../catalog.js";

function AdminProductsPage({ products, onAddProduct, onViewOrders, onEditProduct, onDeleteProduct }) {
  const groupedProducts = new Map();
  products.forEach((product) => {
    if (!groupedProducts.has(product.category)) {
      groupedProducts.set(product.category, []);
    }
    groupedProducts.get(product.category).push(product);
  });
  const categories = [
    ...productCategories.filter((category) => groupedProducts.has(category)),
    ...Array.from(groupedProducts.keys()).filter((category) => !productCategories.includes(category)).sort(),
  ];

  return (
    <section className="content-section">
      <div className="section-heading">
        <div><span className="eyebrow">Store operations</span><h1>Product management</h1></div>
        <div className="section-actions">
          <button className="button button-quiet" onClick={onViewOrders}>View all orders →</button>
          <button className="button button-dark" onClick={onAddProduct}>Add product <span aria-hidden="true">+</span></button>
        </div>
      </div>
      <div className="inventory-list">
        <div className="inventory-heading"><h2>Products by category</h2><span>{products.length} items</span></div>
        {categories.length ? categories.map((category, index) => (
          <details className="inventory-category" key={category} open={index === 0}>
            <summary><strong>{category}</strong><span>{groupedProducts.get(category).length} products</span></summary>
            <div className="inventory-category-products">
              {groupedProducts.get(category).map((product) => (
                <article className="inventory-row" key={product.id}>
                  <img className="inventory-image" src={categoryImages[product.category] || categoryImages["Home & Living"]} alt="" loading="lazy" />
                  <div className="inventory-copy"><strong>{product.name}</strong><span>{product.stockQuantity} in stock</span></div>
                  <strong>{formatPrice(product.price)}</strong>
                  <button className="text-button" onClick={() => onEditProduct(product)}>Edit</button>
                  <button className="danger-button" onClick={() => onDeleteProduct(product)}>Delete</button>
                </article>
              ))}
            </div>
          </details>
        )) : <div className="empty-state">No products in inventory yet.</div>}
      </div>
    </section>
  );
}

export default AdminProductsPage;
