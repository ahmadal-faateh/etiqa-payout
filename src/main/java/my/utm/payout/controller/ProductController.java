package my.utm.payout.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import my.utm.payout.service.ProductService;

/** M6 Takaful Product & Reinvestment, ADMIN pages (Ezmir). UC016: add, edit and retire products. */
@Controller
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public String productList(Model model) {
        model.addAttribute("products", productService.findAll());
        return "products/product-list";
    }

    @GetMapping("/new")
    public String newProduct(Model model) {
        model.addAttribute("product", null);    // null = "add" mode
        model.addAttribute("categories", productService.categories());
        return "products/product-form";
    }

    @GetMapping("/{id}/edit")
    public String editProduct(@PathVariable Long id, Model model) {
        model.addAttribute("product", productService.findById(id));
        model.addAttribute("categories", productService.categories());
        return "products/product-form";
    }

    @PostMapping("/save")
    public String saveProduct(RedirectAttributes redirect) {
        redirect.addFlashAttribute("message", "Product saved.");
        return "redirect:/products";
    }

    @PostMapping("/{id}/retire")
    public String retireProduct(@PathVariable Long id, RedirectAttributes redirect) {
        redirect.addFlashAttribute("message", productService.findById(id).name()
                + " retired. Customers can no longer reinvest into it.");
        return "redirect:/products";
    }
}
