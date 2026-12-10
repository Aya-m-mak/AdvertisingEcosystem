package com.advertising.shop.controller;

import com.advertising.shop.dao.ProductDAO;
import com.advertising.shop.model.Product;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// 商品控制器
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductDAO productDAO;

    public ProductController(ProductDAO productDAO) {
        this.productDAO = productDAO;
    }

    // 查询所有商品
    @GetMapping
    public List<Product> getAllProducts() {
        return productDAO.findAll();
    }

    // 根据ID查询商品
    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(
            @PathVariable("id") Long id) {

        return productDAO.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() ->
                        ResponseEntity.notFound().build());
    }
}