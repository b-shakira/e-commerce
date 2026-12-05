import { formatPrice } from "../catalog.js";

function OrderCard({ order }) {
  return (
    <article className="order-card">
      <div className="order-header">
        <div>
          <span className="eyebrow">Order #{order.id}</span>
          <strong>{new Date(order.orderDate).toLocaleString()}</strong>
        </div>
        <span className="order-status">{order.status}</span>
      </div>
      <div className="order-detail-lines">
        {order.items.map((item, index) => (
          <div className="order-detail-line" key={`${order.id}-${index}`}>
            <div className="order-product-copy">
              <strong>{item.productName} <span>× {item.quantity}</span></strong>
              <small>{formatPrice(item.price)} each</small>
            </div>
            <strong>{formatPrice(item.subtotal)}</strong>
          </div>
        ))}
      </div>
      <div className="order-total"><span>Order total</span><strong>{formatPrice(order.totalAmount)}</strong></div>
    </article>
  );
}

function groupOrdersByCustomer(orders) {
  const groups = new Map();
  [...orders]
    .sort((first, second) => new Date(second.orderDate) - new Date(first.orderDate))
    .forEach((order) => {
      const key = order.customerId ?? order.customerUsername ?? order.customerName;
      if (!groups.has(key)) {
        groups.set(key, {
          name: order.customerName || order.customerUsername || "Customer",
          username: order.customerUsername,
          orders: [],
        });
      }
      groups.get(key).orders.push(order);
    });
  return Array.from(groups.values());
}

function OrdersPage({ orders, isAdmin }) {
  const customerGroups = isAdmin ? groupOrdersByCustomer(orders) : [];

  return (
    <section className="content-section">
      <div className="section-heading">
        <div><span className="eyebrow">{isAdmin ? "Store operations" : "Your account"}</span><h1>{isAdmin ? "All orders" : "Order history"}</h1></div>
        <span className="result-count">{orders.length} orders</span>
      </div>
      {orders.length ? isAdmin ? (
        <div className="customer-order-groups">
          {customerGroups.map((customer) => (
            <section className="customer-order-group" key={customer.username || customer.name}>
              <div className="customer-order-heading">
                <div><span className="eyebrow">Customer</span><h2>{customer.name}</h2></div>
                <span>{customer.username ? `@${customer.username}` : ""} · {customer.orders.length} orders</span>
              </div>
              <div className="orders-list">
                {customer.orders.map((order) => <OrderCard key={order.id} order={order} />)}
              </div>
            </section>
          ))}
        </div>
      ) : (
        <div className="orders-list">
          {orders.map((order) => <OrderCard key={order.id} order={order} />)}
        </div>
      ) : (
        <div className="empty-state">No orders yet. Your next great find is waiting.</div>
      )}
    </section>
  );
}

export default OrdersPage;
