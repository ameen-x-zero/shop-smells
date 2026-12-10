package shop;

import java.util.ArrayList;
import java.util.List;

public class InventoryService {
    private final ProductRepository productRepo = new ProductRepository();

    public void addProduct(Product p) { productRepo.save(p); }

    public Product findProduct(int productId) { return productRepo.find(productId); }

    public boolean checkStock(Product p, int qty) { return p.getStock() >= qty; }

    public void reduceStock(Product p, int qty) { p.setStock(p.getStock() - qty); }

    public void increaseStock(Product p, int qty) { p.setStock(p.getStock() + qty); }

    public void restock(int productId, int qty) {
        Product p = productRepo.find(productId);
        if (p != null) {
            increaseStock(p, qty);
            Logger.log("Restocked " + p.getName() + " +" + qty);
        }
    }

    public void returnItemsToStock(Order o) {
        for (OrderItem i : o.getItems()) {
            increaseStock(i.getProduct(), i.getQuantity());
        }
    }

    public List<Product> lowStockProducts(int threshold) {
        List<Product> result = new ArrayList<>();
        for (Product p : productRepo.all()) {
            if (p.getStock() < threshold) result.add(p);
        }
        return result;
    }
}
