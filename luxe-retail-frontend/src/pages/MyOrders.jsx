import { Link } from "react-router-dom";
import { useCart } from "../context/CartContext";
import { Package, ShoppingBag } from "lucide-react";

function MyOrders() {
  const { orders } = useCart();

  return (
    <main className="orders-page">
      <div className="orders-heading">
        <span className="eyebrow">YOUR PURCHASE HISTORY</span>
        <h1>My Orders</h1>
        <p>View and track your previous purchases.</p>
      </div>

      {orders.length === 0 ? (
        <div className="empty-orders">
          <ShoppingBag size={60} />
          <h2>No orders yet</h2>
          <p>Your placed orders will appear here.</p>

          <Link to="/products" className="primary-btn">
            Start Shopping
          </Link>
        </div>
      ) : (
        <div className="orders-list">
          {orders.map((order) => (
            <article className="order-card" key={order.id}>
              <div className="order-card-header">
                <div>
                  <span>ORDER NUMBER</span>
                  <h3>#{order.id}</h3>
                </div>

                <span className="order-status">
                  {order.status}
                </span>
              </div>

              <div className="order-information">
                <p>
                  <strong>Order Date:</strong> {order.date}
                </p>

                <p>
                  <strong>Customer:</strong>{" "}
                  {order.customer.fullName}
                </p>

                <p>
                  <strong>Delivery City:</strong>{" "}
                  {order.customer.city}
                </p>
              </div>

              <div className="ordered-products">
                {order.items.map((item) => (
                  <div
                    className="ordered-product"
                    key={item.id}
                  >
                    <img src={item.image} alt={item.name} />

                    <div>
                      <strong>{item.name}</strong>
                      <p>Quantity: {item.quantity}</p>
                    </div>

                    <strong>
                      Rs. {(item.price * item.quantity).toLocaleString()}
                    </strong>
                  </div>
                ))}
              </div>

              <div className="order-total">
                <Package size={19} />
                <span>Order Total</span>
                <strong>
                  Rs. {order.total.toLocaleString()}
                </strong>
              </div>
            </article>
          ))}
        </div>
      )}
    </main>
  );
}

export default MyOrders;
