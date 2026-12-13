import { useState } from "react";
import { useCart } from "../context/CartContext";
import { useProducts } from "../context/ProductContext";
import {
  LayoutDashboard,
  ShoppingBag,
  Package,
  LogOut,
  Clock,
  CheckCircle,
  DollarSign,
  Menu,
  X,
  Plus,
  Pencil,
  Trash2,
} from "lucide-react";

function Admin() {
  const { orders, orderError, refreshOrders } = useCart();
  const { products, error, refreshProducts, addProduct, updateProduct, deleteProduct } =
    useProducts();

  const [activePage, setActivePage] = useState("Dashboard");
  const [sidebarOpen, setSidebarOpen] = useState(false);
  const [editingProduct, setEditingProduct] = useState(null);

  const [productForm, setProductForm] = useState({
    name: "",
    description: "",
    price: "",
    stockQuantity: "0",

  });

  const totalRevenue = orders.reduce(
    (total, order) => total + Number(order.totalPrice),
    0
  );

  const pendingOrders = orders.filter(
    (order) => order.status === "CONFIRMED"
  ).length;



  const navigation = [
    { name: "Dashboard", icon: LayoutDashboard },
    { name: "Orders", icon: ShoppingBag },
    { name: "Products", icon: Package },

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
      description: "",
      price: "",
      stockQuantity: "0",
  
    });

    setEditingProduct(null);
  };

  const handleProductSubmit = async (e) => {
    e.preventDefault();

    const productData = {
      ...productForm,
      price: Number(productForm.price),
      stockQuantity: Number(productForm.stockQuantity),
    };

    try {
    if (editingProduct) {
      await updateProduct({
        ...productData,
        id: editingProduct.id,
      });

      alert("Product updated successfully!");
    } else {
      await addProduct(productData);
      alert("Product added successfully!");
    }

    resetProductForm();
    } catch(e) { alert(e.message); }
  };

  const handleEditProduct = (product) => {
    setEditingProduct(product);

    setProductForm({
      name: product.name,
      description: product.description || "",
      price: String(product.price),
      stockQuantity: String(product.stockQuantity),

    });

    window.scrollTo({ top: 0, behavior: "smooth" });
  };

  const handleDeleteProduct = async (productId) => {
    const confirmed = window.confirm(
      "Are you sure you want to delete this product?"
    );

    if (confirmed) {
      try { await deleteProduct(productId); } catch(e) { alert(e.message); return; }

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

        {(error || orderError) && <p role="alert">{error || orderError}</p>}
        <button onClick={()=>{refreshProducts();refreshOrders();}}>Refresh data</button>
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
                  <p>Confirmed Orders</p>
                  <h2>{pendingOrders}</h2>
                </div>
              </div>

              <div className="admin-stat-card">
                <div className="admin-stat-icon green">
                  <CheckCircle size={23} />
                </div>
                <div>
                  <p>Products in Stock</p>
                  <h2>{products.filter(p=>p.stockQuantity>0).length}</h2>
                </div>
              </div>

              <div className="admin-stat-card">
                <div className="admin-stat-icon blue">
                  <DollarSign size={23} />
                </div>
                <div>
                  <p>Confirmed Order Value</p>
                  <h2>Rs. {totalRevenue.toLocaleString()}</h2>
                </div>
              </div>
            </section>

            <OrderManagement
              orders={orders}
              
            />
          </>
        )}

        {/* ORDERS */}
        {activePage === "Orders" && (
          <OrderManagement
            orders={orders}
            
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
                  Description
                  <input
                    type="text"
                    name="description"
                    value={productForm.description}
                    onChange={handleProductChange}
                    placeholder="Product description"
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
                    min="0.01" step="0.01"
                    required
                  />
                </label>

                <label>
                  Stock Quantity
                  <input
                    type="number"
                    name="stockQuantity"
                    value={productForm.stockQuantity}
                    onChange={handleProductChange}
                    required step="1"
                    min="0"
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
                      <th>Description</th>
                      <th>Price</th>
                      <th>Stock</th>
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

                        <td>{product.description}</td>

                        <td>
                          Rs. {product.price.toLocaleString()}
                        </td>

                        <td>
                          {product.stockQuantity}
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

      </main>
    </div>
  );
}

function OrderManagement({orders}) {return <section className="admin-content-card"><h2>Orders</h2><div className="admin-table-wrapper"><table className="admin-orders-table"><thead><tr><th>ID</th><th>Product</th><th>Quantity</th><th>Date</th><th>Total</th><th>Status</th></tr></thead><tbody>{orders.map(o=><tr key={o.id}><td>{o.id}</td><td>{o.productName}</td><td>{o.quantity}</td><td>{o.createdAt}</td><td>Rs. {Number(o.totalPrice).toLocaleString()}</td><td>{o.status}</td></tr>)}</tbody></table></div></section>;}
export default Admin;
