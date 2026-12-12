import { useEffect, useState } from "react";
import { getProducts, getOrders, placeOrder, addProduct } from "./api";
import "./App.css";

function App() {
  const [products, setProducts] = useState([]);
  const [orders, setOrders] = useState([]);
  const [quantities, setQuantities] = useState({});
  const [message, setMessage] = useState(null); // { type: "success" | "error", text }
  const [newProduct, setNewProduct] = useState({
    name: "",
    description: "",
    price: "",
    stockQuantity: "",
  });

  async function loadData() {
    try {
      setProducts(await getProducts());
      setOrders(await getOrders());
    } catch (e) {
      setMessage({ type: "error", text: "Cannot reach the server. Is the gateway running?" });
    }
  }

  useEffect(() => {
    // eslint-disable-next-line react-hooks/set-state-in-effect
    loadData();
  }, []);

  async function handleBuy(product) {
    const quantity = Number(quantities[product.id] || 1);
    try {
      const order = await placeOrder(product.id, quantity);
      setMessage({
        type: "success",
        text: `Order #${order.id} confirmed: ${order.quantity} x ${order.productName} = Rs. ${order.totalPrice}`,
      });
      loadData();
    } catch (e) {
      setMessage({ type: "error", text: e.message });
    }
  }

  async function handleAddProduct(e) {
    e.preventDefault();
    try {
      await addProduct({
        name: newProduct.name,
        description: newProduct.description,
        price: Number(newProduct.price),
        stockQuantity: Number(newProduct.stockQuantity),
      });
      setNewProduct({ name: "", description: "", price: "", stockQuantity: "" });
      setMessage({ type: "success", text: "Product added" });
      loadData();
    } catch (e) {
      setMessage({ type: "error", text: e.message });
    }
  }

  return (
    <div className="container">
      <h1>LuxeRetail Flash Sale</h1>

      {message && <div className={`message ${message.type}`}>{message.text}</div>}

      <h2>Products</h2>
      <div className="grid">
        {products.length === 0 && <p>No products yet. Add one below.</p>}
        {products.map((p) => (
          <div className="card" key={p.id}>
            <h3>{p.name}</h3>
            <p>{p.description}</p>
            <p className="price">Rs. {p.price}</p>
            <p className={p.stockQuantity === 0 ? "out" : "stock"}>
              {p.stockQuantity === 0 ? "Sold out" : `${p.stockQuantity} in stock`}
            </p>
            <div className="buy-row">
              <input
                type="number"
                min="1"
                value={quantities[p.id] || 1}
                onChange={(e) => setQuantities({ ...quantities, [p.id]: e.target.value })}
              />
              <button disabled={p.stockQuantity === 0} onClick={() => handleBuy(p)}>
                Buy
              </button>
            </div>
          </div>
        ))}
      </div>

      <h2>Add a product</h2>
      <form className="form" onSubmit={handleAddProduct}>
        <input
          placeholder="Name"
          required
          value={newProduct.name}
          onChange={(e) => setNewProduct({ ...newProduct, name: e.target.value })}
        />
        <input
          placeholder="Description"
          value={newProduct.description}
          onChange={(e) => setNewProduct({ ...newProduct, description: e.target.value })}
        />
        <input
          type="number"
          placeholder="Price"
          required
          value={newProduct.price}
          onChange={(e) => setNewProduct({ ...newProduct, price: e.target.value })}
        />
        <input
          type="number"
          placeholder="Stock quantity"
          required
          value={newProduct.stockQuantity}
          onChange={(e) => setNewProduct({ ...newProduct, stockQuantity: e.target.value })}
        />
        <button type="submit">Add product</button>
      </form>

      <h2>Orders</h2>
      <table>
        <thead>
          <tr>
            <th>#</th>
            <th>Product</th>
            <th>Qty</th>
            <th>Total</th>
            <th>Status</th>
            <th>Time</th>
          </tr>
        </thead>
        <tbody>
          {orders.map((o) => (
            <tr key={o.id}>
              <td>{o.id}</td>
              <td>{o.productName}</td>
              <td>{o.quantity}</td>
              <td>Rs. {o.totalPrice}</td>
              <td>{o.status}</td>
              <td>{new Date(o.createdAt).toLocaleString()}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

export default App;