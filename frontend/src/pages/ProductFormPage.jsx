import { productCategories } from "../catalog.js";

function ProductFormPage({ productForm, setProductForm, editingProductId, saveProduct, onCancel, busy }) {
  return (
    <section className="content-section narrow-content">
      <div className="section-heading">
        <div><span className="eyebrow">Store operations</span><h1>{editingProductId ? "Edit product" : "Add a product"}</h1></div>
        <button className="button button-quiet" onClick={onCancel}>Back to products</button>
      </div>
      <div className="admin-layout single-form-layout">
        <form className="form-card product-form" onSubmit={saveProduct}>
          <div className="form-card-heading">
            <span className="eyebrow">{editingProductId ? `Editing product #${editingProductId}` : "Inventory"}</span>
            <h2>{editingProductId ? "Update product" : "Add a product"}</h2>
          </div>
          <label>Product name<input value={productForm.name} onChange={(event) => setProductForm({ ...productForm, name: event.target.value })} required /></label>
          <label>Description<textarea rows="3" value={productForm.description} onChange={(event) => setProductForm({ ...productForm, description: event.target.value })} /></label>
          <label>Category
            <select value={productForm.category} onChange={(event) => setProductForm({ ...productForm, category: event.target.value })} required>
              <option value="" disabled>Choose a category</option>
              {productCategories.map((category) => <option key={category} value={category}>{category}</option>)}
            </select>
          </label>
          <div className="form-row">
            <label>Price<input type="number" min="0.01" step="0.01" value={productForm.price} onChange={(event) => setProductForm({ ...productForm, price: event.target.value })} required /></label>
            <label>Stock<input type="number" min="0" step="1" value={productForm.stockQuantity} onChange={(event) => setProductForm({ ...productForm, stockQuantity: event.target.value })} required /></label>
          </div>
          <button className="button button-dark button-full" type="submit" disabled={busy}>{editingProductId ? "Save changes" : "Add product"}</button>
          <button className="button button-quiet button-full" type="button" onClick={onCancel}>Cancel</button>
        </form>
      </div>
    </section>
  );
}

export default ProductFormPage;
