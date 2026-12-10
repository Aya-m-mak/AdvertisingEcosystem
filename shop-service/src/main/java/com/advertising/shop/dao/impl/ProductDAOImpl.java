package com.advertising.shop.dao.impl;

import com.advertising.shop.dao.ProductDAO;
import com.advertising.shop.model.Product;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

// 商品数据访问实现类
@Repository
public class ProductDAOImpl implements ProductDAO {

    private final JdbcTemplate jdbcTemplate;

    public ProductDAOImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // 数据库记录转换为商品对象
    private final RowMapper<Product> rowMapper = (rs, rowNum) -> {
        Product product = new Product();

        product.setId(rs.getLong("id"));
        product.setName(rs.getString("name"));
        product.setCategory(rs.getString("category"));
        product.setDescription(rs.getString("description"));
        product.setPrice(rs.getBigDecimal("price"));
        product.setImageUrl(rs.getString("image_url"));
        product.setStock(rs.getInt("stock"));

        return product;
    };

    // 查：查询所有商品
    @Override
    public List<Product> findAll() {
        String sql = "SELECT * FROM products ORDER BY id";

        return jdbcTemplate.query(sql, rowMapper);
    }

    // 查：根据ID查询商品
    @Override
    public Optional<Product> findById(Long id) {
        String sql = "SELECT * FROM products WHERE id = ?";

        return jdbcTemplate.query(sql, rowMapper, id)
                .stream()
                .findFirst();
    }

    // 增：添加商品
    @Override
    public int addProduct(Product product) {
        String sql = """
                INSERT INTO products
                (name, category, description, price, image_url, stock)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        return jdbcTemplate.update(sql,
                product.getName(),
                product.getCategory(),
                product.getDescription(),
                product.getPrice(),
                product.getImageUrl(),
                product.getStock());
    }

    // 改：修改商品
    @Override
    public int updateProduct(Product product) {
        String sql = """
                UPDATE products
                SET name = ?, category = ?, description = ?,
                    price = ?, image_url = ?, stock = ?
                WHERE id = ?
                """;

        return jdbcTemplate.update(sql,
                product.getName(),
                product.getCategory(),
                product.getDescription(),
                product.getPrice(),
                product.getImageUrl(),
                product.getStock(),
                product.getId());
    }

    // 删：删除商品
    @Override
    public int deleteProduct(Long id) {
        String sql = "DELETE FROM products WHERE id = ?";

        return jdbcTemplate.update(sql, id);
    }
}