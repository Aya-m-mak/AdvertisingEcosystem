package com.advertising.shop.controller;

import com.advertising.shop.dao.ProductDAO;
import com.advertising.shop.model.Product;
import com.advertising.shop.service.PlatformClient;
import org.springframework.http.HttpStatus;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Set;

@RestController
public class MerchantController {
    private final ProductDAO dao;
    private final PlatformClient platform;
    public MerchantController(ProductDAO dao,PlatformClient platform){this.dao=dao;this.platform=platform;}

    @GetMapping("/api/csrf")
    public Map<String,String> csrf(CsrfToken token){return Map.of("header",token.getHeaderName(),"token",token.getToken(),"parameter",token.getParameterName());}

    private Product find(Long id){
        return dao.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Product not found"));
    }
    public record ViewRequest(String userId){}
    @PostMapping("/api/products/{id}/view")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void report(@PathVariable("id")Long id,@RequestBody ViewRequest body){platform.reportView(body.userId(),find(id));}

    @PostMapping("/api/merchant/products")
    @ResponseStatus(HttpStatus.CREATED)
    public void add(@RequestBody Product product){validate(product);dao.addProduct(product);}

    @PutMapping("/api/merchant/products/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void update(@PathVariable("id")Long id,@RequestBody Product product){
        validate(product);find(id);product.setId(id);dao.updateProduct(product);
    }

    @DeleteMapping("/api/merchant/products/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id")Long id){
        // 保护原有演示商品与广告链接；新增测试商品可以删除。
        if(id<=4)throw new ResponseStatusException(HttpStatus.CONFLICT,"Seed products are protected");
        find(id);dao.deleteProduct(id);
    }
    private void validate(Product p){
        if(p.getName()==null || p.getName().isBlank() || p.getName().length()>150 ||
                p.getCategory()==null || !Set.of("数码电子","运动服饰","家居生活").contains(p.getCategory()) ||
                p.getPrice()==null || p.getPrice().signum()<0 || p.getPrice().compareTo(new BigDecimal("99999999.99"))>0 ||
                p.getPrice().scale()>2 || p.getStock()<0)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid product data");
    }
    public record AdRequest(Long productId,String title,String description,String imageUrl,BigDecimal budget){}
    @PostMapping("/api/merchant/ads")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<?,?> createAd(@RequestBody AdRequest body){
        if(body.productId()==null || body.budget()==null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Product and budget required");
        return platform.submit(find(body.productId()),body.title(),body.description(),body.imageUrl(),body.budget());
    }
}
