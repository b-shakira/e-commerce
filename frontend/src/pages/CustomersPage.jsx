function CustomersPage({ customers, customersLoading, onDeleteCustomer, busy }) {
  return (
    <section className="content-section">
      <div className="section-heading">
        <div><span className="eyebrow">Store operations</span><h1>Manage customers</h1></div>
        <span className="result-count">{customers.length} customers</span>
      </div>
      {customers.length ? (
        <div className="customer-list">
          {customers.map((customer) => (
            <article className="customer-row" key={customer.id}>
              <div className="customer-avatar">{(customer.fullName || customer.username).charAt(0).toUpperCase()}</div>
              <div className="customer-copy">
                <strong>{customer.fullName || customer.username}</strong>
                <span>@{customer.username} · {customer.email}</span>
                {customer.address && <span>{customer.address}</span>}
              </div>
              <button className="danger-button customer-delete" onClick={() => onDeleteCustomer(customer)} disabled={busy}>
                Delete customer
              </button>
            </article>
          ))}
        </div>
      ) : (
        <div className="empty-state">{customersLoading ? "Loading customers..." : "No customer accounts found."}</div>
      )}
    </section>
  );
}

export default CustomersPage;
