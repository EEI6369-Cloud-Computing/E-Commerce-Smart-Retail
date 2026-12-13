import { createContext, useContext, useState, useEffect, useCallback } from 'react';
import { request, productPayload, productView } from '../api/client';
const ProductContext = createContext();
export function ProductProvider({children}) {
  const [products,setProducts] = useState([]);
  const [error,setError] = useState('');
  const [loading,setLoading] = useState(true);
  const refreshProducts = useCallback(async () => {
    setLoading(true);
    try { setProducts((await request('/products')).map(productView)); setError(''); }
    catch(e) { setError(e.message); }
    finally { setLoading(false); }
  }, []);
  useEffect(() => { refreshProducts(); }, [refreshProducts]);
  const addProduct = async p => { const saved = productView(await request('/products','POST',productPayload(p))); setProducts(items=>[...items,saved]); };
  const updateProduct = async p => { const saved = productView(await request(`/products/${p.id}`,'PUT',productPayload(p))); setProducts(items=>items.map(i=>i.id===saved.id?saved:i)); };
  const deleteProduct = async id => { await request(`/products/${id}`,'DELETE'); setProducts(items=>items.filter(i=>i.id!==id)); };
  return <ProductContext.Provider value={{products,error,loading,refreshProducts,addProduct,updateProduct,deleteProduct}}>{children}</ProductContext.Provider>;
}
export function useProducts(){return useContext(ProductContext);}
