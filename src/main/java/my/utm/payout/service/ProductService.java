package my.utm.payout.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;

import my.utm.payout.domain.Product;

/**
 * M6 Takaful Product management (Ezmir).
 * Phase 1: hard-coded sample products. Phase 2: a ProductDAO and the products table.
 */
@Service
public class ProductService {

    private final List<Product> products = List.of(
            new Product(1L, "TKF-FP01", "Takaful Family Protect", "Family Takaful", "Life protection with savings for your family.", new BigDecimal("100.00"), "Active"),
            new Product(2L, "TKF-MD02", "Takaful Medical Plus", "Medical", "Hospital and surgical cover with a yearly limit.", new BigDecimal("50.00"), "Active"),
            new Product(3L, "INS-ED03", "Education Saver", "Investment-linked", "Save for your child's education with protection.", new BigDecimal("200.00"), "Active"),
            new Product(4L, "TKF-MT04", "Takaful Motor Top-up", "General Takaful", "Add cover for windscreen, flood and roadside help.", new BigDecimal("30.00"), "Active"),
            new Product(5L, "INS-RT05", "Retirement Growth", "Investment-linked", "Long-term growth fund for retirement.", new BigDecimal("500.00"), "Active"),
            new Product(6L, "TKF-HM06", "Home Shield (2019)", "General Takaful", "Home contents cover. Replaced by Home Shield Plus.", new BigDecimal("80.00"), "Retired"));

    public List<Product> findAll() {
        return products;
    }

    /** Customers can only reinvest into active products. */
    public List<Product> findActive() {
        return products.stream().filter(p -> p.status().equals("Active")).toList();
    }

    public Product findById(Long id) {
        return products.stream().filter(p -> p.id().equals(id)).findFirst().orElse(null);
    }

    public List<String> categories() {
        return List.of("Family Takaful", "Medical", "General Takaful", "Investment-linked");
    }
}
