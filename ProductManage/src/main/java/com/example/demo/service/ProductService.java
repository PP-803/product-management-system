package com.example.demo.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.entity.Product;

public interface ProductService {

    IPage<Product> search(Page<Product> page, String name, Double minPrice, Double maxPrice, Integer status);

    void save(Product product);

    void update(Product product);

    void deleteById(Long id);

    void deleteByIds(java.util.List<Long> ids);

    Product findById(Long id);
}
