package com.example.demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.entity.Product;
import com.example.demo.mapper.ProductMapper;
import com.example.demo.service.ProductService;
import org.springframework.stereotype.Service;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductMapper productMapper;

    public ProductServiceImpl(ProductMapper productMapper) {
        this.productMapper = productMapper;
    }

    @Override
    public IPage<Product> search(Page<Product> page,String name,Double minPrice,Double maxPrice,Integer status){
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        if(name!=null&& !name.isEmpty()) wrapper.like(Product::getName,name);
        if(minPrice!=null) wrapper.ge(Product::getPrice,minPrice);
        if(maxPrice!=null) wrapper.le(Product::getPrice,maxPrice);
        if(status!=null) wrapper.eq(Product::getStatus,status);

        return productMapper.selectPage(page,wrapper);
    }

    @Override public void save(Product p){ productMapper.insert(p); }
    @Override public void update(Product p){ productMapper.updateById(p); }
    @Override public void deleteById(Long id){ productMapper.deleteById(id); }
    @Override public void deleteByIds(java.util.List<Long> ids){ productMapper.deleteBatchIds(ids); }
    @Override public Product findById(Long id){ return productMapper.selectById(id); }
}
