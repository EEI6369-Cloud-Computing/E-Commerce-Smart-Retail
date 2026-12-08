import { createContext, useContext, useState } from "react";

const ProductContext = createContext();

const initialProducts = [
  {
    id: 1,
    name: "Wireless Headphones",
    category: "Audio",
    price: 12500,
    oldPrice: 15900,
    image: "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=600",
  },
  {
    id: 2,
    name: "Smart Watch",
    category: "Wearables",
    price: 18900,
    oldPrice: 22900,
    image: "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=600",
  },
  {
    id: 3,
    name: "Premium Camera",
    category: "Photography",
    price: 45900,
    oldPrice: 52900,
    image: "https://images.unsplash.com/photo-1516035069371-29a1b244cc32?w=600",
  },
  {
    id: 4,
    name: "Modern Laptop",
    category: "Computers",
    price: 125000,
    oldPrice: 139000,
    image: "https://images.unsplash.com/photo-1496181133206-80ce9b88a853?w=600",
  },
  {
    id: 5,
    name: "Bluetooth Speaker",
    category: "Audio",
    price: 8500,
    oldPrice: 10500,
    image: "https://images.unsplash.com/photo-1608043152269-423dbba4e7e1?w=600",
  },
  {
    id: 6,
    name: "Tablet",
    category: "Computers",
    price: 65000,
    oldPrice: 72000,
    image: "https://images.unsplash.com/photo-1544244015-0df4b3ffc6b0?w=600",
  },
  {
    id: 7,
    name: "Digital Camera",
    category: "Photography",
    price: 38000,
    oldPrice: 42000,
    image: "https://images.unsplash.com/photo-1516035069371-29a1b244cc32?w=600",
  },
  {
    id: 8,
    name: "Fitness Watch",
    category: "Wearables",
    price: 14500,
    oldPrice: 17500,
    image: "https://images.unsplash.com/photo-1508685096489-7aacd43bd3b1?w=600",
  },
];

export function ProductProvider({ children }) {
  const [products, setProducts] = useState(initialProducts);

  const addProduct = (product) => {
    const newProduct = {
      ...product,
      id: Date.now(),
    };

    setProducts((current) => [...current, newProduct]);
  };

  const updateProduct = (updatedProduct) => {
    setProducts((current) =>
      current.map((product) =>
        product.id === updatedProduct.id
          ? updatedProduct
          : product
      )
    );
  };

  const deleteProduct = (productId) => {
    setProducts((current) =>
      current.filter((product) => product.id !== productId)
    );
  };

  return (
    <ProductContext.Provider
      value={{
        products,
        addProduct,
        updateProduct,
        deleteProduct,
      }}
    >
      {children}
    </ProductContext.Provider>
  );
}

export function useProducts() {
  return useContext(ProductContext);
}
