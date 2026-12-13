import {useState} from 'react';
import {Link,useNavigate} from 'react-router-dom';
import {useCart} from '../context/CartContext';
export default function Checkout(){
 const {cartItems,cartTotal,placeOrder}=useCart();
 const [busy,setBusy]=useState(false),[error,setError]=useState('');const navigate=useNavigate();
 async function submit(e){e.preventDefault();setBusy(true);setError('');try{await placeOrder();navigate('/orders');}catch(e){setError(e.message);}finally{setBusy(false);}}
 return <main className="checkout-page"><div className="checkout-heading"><h1>Checkout</h1><p>Each product is submitted as a separate order. Delivery and payment are not implemented by the backend.</p></div><div className="checkout-layout"><form className="checkout-form" onSubmit={submit}><h2>Confirm order</h2>{error&&<p role="alert">{error}</p>}<button className="place-order-btn" disabled={busy||!cartItems.length}>{busy?'Submitting…':'Place Order'}</button><Link to="/cart">Back to cart</Link></form><aside className="checkout-summary"><h2>Your Order</h2>{cartItems.map(i=><div className="checkout-product" key={i.id}>{i.name} × {i.quantity}<strong>Rs. {(i.price*i.quantity).toLocaleString()}</strong></div>)}<div className="checkout-total">Estimated total: Rs. {cartTotal.toLocaleString()}</div></aside></div></main>;
}
