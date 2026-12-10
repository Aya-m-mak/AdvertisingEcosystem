package com.advertising.shop.dao;

import com.advertising.shop.model.Product;
import java.util.List;
import java.util.Optional;

// 商品数据访问接口
public interface ProductDAO {

    // 查：查询所有商品
    List<Product> findAll();

    // 查：根据ID查询商品
    Optional<Product> findById(Long id);

    // 增：添加商品
    int addProduct(Product product);

    // 改：修改商品
    int updateProduct(Product product);

    // 删：删除商品
    int deleteProduct(Long id);
}