import { useState } from "react";
import { useCart } from "../context/CartContext";
import { useProducts } from "../context/ProductContext";
import {
  LayoutDashboard,
  ShoppingBag,
  Package,
  Users,
  LogOut,
  Clock,
  Truck,
  CheckCircle,
  DollarSign,
  Menu,
  X,
  Plus,
  Pencil,
  Trash2,
} from "lucide-react";

function Admin() {
  const { orders, updateOrderStatus } = useCart();
  const { products, addProduct, updateProduct, deleteProduct } =
    useProducts();

  const [activePage, setActivePage] = useState("Dashboard");
  const [sidebarOpen, setSidebarOpen] = useState(false);
  const [editingProduct, setEditingProduct] = useState(null);

  const [productForm, setProductForm] = useState({
    name: "",
    category: "",
    price: "",
    oldPrice: "",
    image: "",
  });

  const totalRevenue = orders.reduce(
    (total, order) => total + order.total,
    0
  );

  const pendingOrders = orders.filter(
    (order) => order.status === "Pending"
  ).length;

  const deliveredOrders = orders.filter(
    (order) => order.status === "Delivered"
  ).length;

  const navigation = [
    { name: "Dashboard", icon: LayoutDashboard },
    { name: "Orders", icon: ShoppingBag },
    { name: "Products", icon: Package },
    { name: "Customers", icon: Users },
  ];

  const handleProductChange = (e) => {
    const { name, value } = e.target;

    setProductForm((current) => ({
      ...current,
      [name]: value,
    }));
  };

  const resetProductForm = () => {
    setProductForm({
      name: "",
      category: "",
      price: "",
      oldPrice: "",
      image: "",
    });

    setEditingProduct(null);
  };

  const handleProductSubmit = (e) => {
    e.preventDefault();

    const productData = {
      ...productForm,
      price: Number(productForm.price),
      oldPrice: productForm.oldPrice
        ? Number(productForm.oldPrice)
        : null,
    };

    if (editingProduct) {
      updateProduct({
        ...productData,
        id: editingProduct.id,
      });

      alert("Product updated successfully!");
    } else {
      addProduct(productData);
      alert("Product added successfully!");
    }

    resetProductForm();
  };

  const handleEditProduct = (product) => {
    setEditingProduct(product);

    setProductForm({
      name: product.name,
      category: product.category,
      price: String(product.price),
      oldPrice: product.oldPrice ? String(product.oldPrice) : "",
      image: product.image,
    });

    window.scrollTo({ top: 0, behavior: "smooth" });
  };

  const handleDeleteProduct = (productId) => {
    const confirmed = window.confirm(
      "Are you sure you want to delete this product?"
    );

    if (confirmed) {
      deleteProduct(productId);

      if (editingProduct?.id === productId) {
        resetProductForm();
      }
    }
  };

  return (
    <div className="admin-layout">
      {sidebarOpen && (
        <div
          className="admin-sidebar-overlay"
          onClick={() => setSidebarOpen(false)}
        />
      )}

      <aside className={`admin-sidebar ${sidebarOpen ? "open" : ""}`}>
        <div className="admin-logo">
          <h2>
            LUXE<span>RETAIL</span>
          </h2>

          <button
            className="admin-close-sidebar"
            onClick={() => setSidebarOpen(false)}
          >
            <X size={20} />
          </button>
        </div>

        <p className="admin-menu-label">MAIN MENU</p>

        <nav className="admin-navigation">
          {navigation.map((item) => {
            const Icon = item.icon;

            return (
              <button
                key={item.name}
                className={`admin-nav-item ${
                  activePage === item.name ? "active" : ""
                }`}
                onClick={() => {
                  setActivePage(item.name);
                  setSidebarOpen(false);
                }}
              >
                <Icon size={19} />
                <span>{item.name}</span>
              </button>
            );
          })}
        </nav>

        <div className="admin-sidebar-bottom">
          <div className="admin-profile">
            <div className="admin-avatar">A</div>
            <div>
              <strong>Administrator</strong>
              <span>Store Manager</span>
            </div>
          </div>

          <button
            className="admin-logout"
            onClick={() => {
              window.location.href = "/";
            }}
          >
            <LogOut size={18} />
            Back to Store
          </button>
        </div>
      </aside>

      <main className="admin-main">
        <header className="admin-topbar">
          <button
            className="admin-menu-toggle"
            onClick={() => setSidebarOpen(true)}
          >
            <Menu size={23} />
          </button>

          <div>
            <h1>{activePage}</h1>
            <p>Welcome to your store management panel.</p>
          </div>

          <div className="admin-topbar-user">
            <div className="admin-avatar">A</div>
            <span>Admin</span>
          </div>
        </header>

        {/* DASHBOARD */}
        {activePage === "Dashboard" && (
          <>
            <section className="admin-welcome">
              <div>
                <h2>Store Overview</h2>
                <p>
                  Monitor your store's performance and activities.
                </p>
              </div>
            </section>

            <section className="admin-stats">
              <div className="admin-stat-card">
                <div className="admin-stat-icon purple">
                  <ShoppingBag size={23} />
                </div>
                <div>
                  <p>Total Orders</p>
                  <h2>{orders.length}</h2>
                </div>
              </div>

              <div className="admin-stat-card">
                <div className="admin-stat-icon orange">
                  <Clock size={23} />
                </div>
                <div>
                  <p>Pending Orders</p>
                  <h2>{pendingOrders}</h2>
                </div>
              </div>

              <div className="admin-stat-card">
                <div className="admin-stat-icon green">
                  <CheckCircle size={23} />
                </div>
                <div>
                  <p>Delivered Orders</p>
                  <h2>{deliveredOrders}</h2>
                </div>
              </div>

              <div className="admin-stat-card">
                <div className="admin-stat-icon blue">
                  <DollarSign size={23} />
                </div>
                <div>
                  <p>Total Revenue</p>
                  <h2>Rs. {totalRevenue.toLocaleString()}</h2>
                </div>
              </div>
            </section>

            <OrderManagement
              orders={orders}
              updateOrderStatus={updateOrderStatus}
            />
          </>
        )}

        {/* ORDERS */}
        {activePage === "Orders" && (
          <OrderManagement
            orders={orders}
            updateOrderStatus={updateOrderStatus}
          />
        )}

        {/* PRODUCTS */}
        {activePage === "Products" && (
          <section className="admin-content-card">
            <div className="admin-section-heading">
              <div>
                <h2>Product Management</h2>
                <p>Add, edit and manage store products.</p>
              </div>
              <Package size={25} />
            </div>

            <form
              className="admin-product-form"
              onSubmit={handleProductSubmit}
            >
              <h3>
                {editingProduct ? "Edit Product" : "Add New Product"}
              </h3>

              <div className="admin-product-form-grid">
                <label>
                  Product Name
                  <input
                    type="text"
                    name="name"
                    value={productForm.name}
                    onChange={handleProductChange}
                    placeholder="Enter product name"
                    required
                  />
                </label>

                <label>
                  Category
                  <input
                    type="text"
                    name="category"
                    value={productForm.category}
                    onChange={handleProductChange}
                    placeholder="e.g. Audio, Computers"
                    required
                  />
                </label>

                <label>
                  Price (Rs.)
                  <input
                    type="number"
                    name="price"
                    value={productForm.price}
                    onChange={handleProductChange}
                    placeholder="Enter price"
                    min="1"
                    required
                  />
                </label>

                <label>
                  Old Price (Rs.)
                  <input
                    type="number"
                    name="oldPrice"
                    value={productForm.oldPrice}
                    onChange={handleProductChange}
                    placeholder="Optional"
                    min="0"
                  />
                </label>

                <label className="admin-product-image-field">
                  Product Image URL
                  <input
                    type="url"
                    name="image"
                    value={productForm.image}
                    onChange={handleProductChange}
                    placeholder="https://example.com/image.jpg"
                    required
                  />
                </label>
              </div>

              <div className="admin-product-form-actions">
                <button
                  type="submit"
                  className="admin-add-product-btn"
                >
                  {editingProduct ? (
                    <CheckCircle size={17} />
                  ) : (
                    <Plus size={17} />
                  )}
                  {editingProduct ? "Update Product" : "Add Product"}
                </button>

                {editingProduct && (
                  <button
                    type="button"
                    className="admin-cancel-btn"
                    onClick={resetProductForm}
                  >
                    Cancel
                  </button>
                )}
              </div>
            </form>

            <div className="admin-product-list-heading">
              <h3>Available Products ({products.length})</h3>
            </div>

            {products.length === 0 ? (
              <div className="admin-empty">
                <Package size={45} />
                <h3>No products available</h3>
                <p>Add your first product using the form above.</p>
              </div>
            ) : (
              <div className="admin-table-wrapper">
                <table className="admin-orders-table">
                  <thead>
                    <tr>
                      <th>Product</th>
                      <th>Category</th>
                      <th>Price</th>
                      <th>Old Price</th>
                      <th>Actions</th>
                    </tr>
                  </thead>

                  <tbody>
                    {products.map((product) => (
                      <tr key={product.id}>
                        <td>
                          <div className="admin-product-info">
                            <img
                              src={product.image}
                              alt={product.name}
                            />
                            <strong>{product.name}</strong>
                          </div>
                        </td>

                        <td>{product.category}</td>

                        <td>
                          Rs. {product.price.toLocaleString()}
                        </td>

                        <td>
                          {product.oldPrice
                            ? `Rs. ${product.oldPrice.toLocaleString()}`
                            : "-"}
                        </td>

                        <td>
                          <div className="admin-product-actions">
                            <button
                              type="button"
                              className="admin-edit-btn"
                              onClick={() => handleEditProduct(product)}
                              title="Edit product"
                            >
                              <Pencil size={17} />
                            </button>

                            <button
                              type="button"
                              className="admin-delete-btn"
                              onClick={() =>
                                handleDeleteProduct(product.id)
                              }
                              title="Delete product"
                            >
                              <Trash2 size={17} />
                            </button>
                          </div>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </section>
        )}

        {/* CUSTOMERS */}
        {activePage === "Customers" && (
          <CustomerManagement orders={orders} />
        )}
      </main>
    </div>
  );
}

// ORDER MANAGEMENT COMPONENT
function OrderManagement({ orders, updateOrderStatus }) {
  return (
    <section className="admin-orders-section">
      <div className="admin-section-heading">
        <div>
          <h2>Recent Orders</h2>
          <p>Manage customer purchases and delivery status.</p>
        </div>
        <Truck size={25} />
      </div>

      {orders.length === 0 ? (
        <div className="admin-empty">
          <ShoppingBag size={45} />
          <h3>No orders available</h3>
          <p>Customer orders will appear here.</p>
        </div>
      ) : (
        <div className="admin-table-wrapper">
          <table className="admin-orders-table">
            <thead>
              <tr>
                <th>Order ID</th>
                <th>Customer</th>
                <th>Date</th>
                <th>Amount</th>
                <th>Status</th>
                <th>Update Status</th>
              </tr>
            </thead>

            <tbody>
              {orders.map((order) => (
                <tr key={order.id}>
                  <td>#{order.id}</td>

                  <td>
                    <strong>{order.customer.fullName}</strong>
                    <span className="admin-customer-email">
                      {order.customer.email}
                    </span>
                  </td>

                  <td>{order.date}</td>

                  <td>
                    <strong>
                      Rs. {order.total.toLocaleString()}
                    </strong>
                  </td>

                  <td>
                    <span
                      className={`admin-status-badge ${order.status.toLowerCase()}`}
                    >
                      {order.status}
                    </span>
                  </td>

                  <td>
                    <select
                      className="admin-status-select"
                      value={order.status}
                      onChange={(e) =>
                        updateOrderStatus(order.id, e.target.value)
                      }
                    >
                      <option value="Pending">Pending</option>
                      <option value="Processing">Processing</option>
                      <option value="Shipped">Shipped</option>
                      <option value="Delivered">Delivered</option>
                    </select>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  );
}

// CUSTOMER MANAGEMENT COMPONENT
function CustomerManagement({ orders }) {
  const customers = Object.values(
    orders.reduce((customerList, order) => {
      const email = order.customer.email.trim().toLowerCase();

      if (!customerList[email]) {
        customerList[email] = {
          ...order.customer,
          orderCount: 0,
          totalSpent: 0,
        };
      }

      customerList[email].orderCount += 1;
      customerList[email].totalSpent += order.total;

      return customerList;
    }, {})
  );

  return (
    <section className="admin-orders-section">
      <div className="admin-section-heading">
        <div>
          <h2>Customer Management</h2>
          <p>View customers and their purchase information.</p>
        </div>
        <Users size={25} />
      </div>

      <section className="admin-stats">
        <div className="admin-stat-card">
          <div className="admin-stat-icon purple">
            <Users size={23} />
          </div>
          <div>
            <p>Total Customers</p>
            <h2>{customers.length}</h2>
          </div>
        </div>

        <div className="admin-stat-card">
          <div className="admin-stat-icon green">
            <ShoppingBag size={23} />
          </div>
          <div>
            <p>Total Customer Orders</p>
            <h2>{orders.length}</h2>
          </div>
        </div>
      </section>

      {customers.length === 0 ? (
        <div className="admin-empty">
          <Users size={45} />
          <h3>No customers available</h3>
          <p>
            Customer details will appear after someone places an order.
          </p>
        </div>
      ) : (
        <div className="admin-table-wrapper">
          <table className="admin-orders-table">
            <thead>
              <tr>
                <th>Customer</th>
                <th>Email</th>
                <th>Phone</th>
                <th>City</th>
                <th>Total Orders</th>
                <th>Total Spent</th>
              </tr>
            </thead>

            <tbody>
              {customers.map((customer) => (
                <tr key={customer.email}>
                  <td>
                    <strong>{customer.fullName}</strong>
                  </td>
                  <td>{customer.email}</td>
                  <td>{customer.phone}</td>
                  <td>{customer.city}</td>
                  <td>{customer.orderCount}</td>
                  <td>
                    <strong>
                      Rs. {customer.totalSpent.toLocaleString()}
                    </strong>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  );
}

export default Admin;
