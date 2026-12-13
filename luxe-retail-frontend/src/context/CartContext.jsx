import {createContext,useContext,useState,useEffect,useCallback,useRef} from 'react';
import {request,orderPayload} from '../api/client';
import {useProducts} from './ProductContext';
const CartContext=createContext();
export function CartProvider({children}) {
 const [lines,setLines]=useState([]), [orders,setOrders]=useState([]), [orderError,setOrderError]=useState('');
 const {products,refreshProducts}=useProducts();
 const busy=useRef(false);
 const cartItems=lines.map(line=>({...line,...products.find(p=>p.id===line.id),quantity:line.quantity,stockQuantity:products.find(p=>p.id===line.id)?.stockQuantity ?? 0}));
 const refreshOrders=useCallback(async()=>{try{setOrders(await request('/orders'));setOrderError('');}catch(e){setOrderError(e.message);}},[]);
 useEffect(()=>{refreshOrders();},[refreshOrders]);
 const addToCart=p=>{if(p.stockQuantity<1)return false;setLines(items=>{const old=items.find(i=>i.id===p.id);return old?items.map(i=>i.id===p.id?{...i,quantity:Math.min(i.quantity+1,p.stockQuantity)}:i):[...items,{...p,quantity:1}];});return true;};
 const removeFromCart=id=>setLines(items=>items.filter(i=>i.id!==id));
 const updateQuantity=(id,q)=>{if(q<1)return;setLines(items=>items.map(i=>i.id===id?{...i,quantity:Math.min(q,products.find(p=>p.id===id)?.stockQuantity || i.quantity)}:i));};
 const placeOrder=async()=>{
  if(busy.current)throw new Error('Checkout already in progress');
  busy.current=true;
  let completed=0;
  try {
   for(const item of cartItems){
    if(item.quantity>item.stockQuantity)throw new Error(`Insufficient stock for ${item.name}`);
    const order=await request('/orders','POST',orderPayload(item));
    setOrders(old=>[order,...old.filter(o=>o.id!==order.id)]);removeFromCart(item.id);completed++;
   }
  }catch(e){throw new Error(`${completed} order(s) confirmed. ${e.message}. Check order history before retrying; a failed response may have been processed.`);}
  finally{await Promise.all([refreshProducts(),refreshOrders()]);busy.current=false;}
 };
 return <CartContext.Provider value={{cartItems,orders,orderError,refreshOrders,addToCart,removeFromCart,updateQuantity,placeOrder,cartTotal:cartItems.reduce((s,i)=>s+i.price*i.quantity,0),cartCount:cartItems.reduce((s,i)=>s+i.quantity,0)}}>{children}</CartContext.Provider>;
}
export function useCart(){return useContext(CartContext);}
