package com.example.demo.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.entity.Product;
import com.example.demo.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/list")
    public String list(Integer pageNum, Integer pageSize,
                       String name, Double minPrice, Double maxPrice, Integer status, Model model) {

        if (pageNum == null) pageNum = 1;
        if (pageSize == null) pageSize = 5;

        Page<Product> page = new Page<>(pageNum, pageSize);
        IPage<Product> productPage = productService.search(page, name, minPrice, maxPrice, status);

        model.addAttribute("page", productPage);
        model.addAttribute("name", name);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("status", status);

        return "product_list";
    }

    @GetMapping("/add")
    public String addPage(Model model) {
        model.addAttribute("product", new Product());
        return "product_form";
    }

    @PostMapping("/save")
    public String save(Product product) {
        if (product.getId() == null) productService.save(product);
        else productService.update(product);

        return "redirect:/products/list";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("product", productService.findById(id));
        return "product_form";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        productService.deleteById(id);
        return "redirect:/products/list";
    }

    @PostMapping("/delete/batch")
    public String deleteBatch(@RequestParam("ids") java.util.List<Long> ids) {
        if (ids != null && !ids.isEmpty()) {
            productService.deleteByIds(ids);
        }
        return "redirect:/products/list";
    }

    @GetMapping("/detail/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("product", productService.findById(id));
        return "product_detail";
    }
}
