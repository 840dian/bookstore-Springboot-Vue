package com.imooc.mall.service;

import com.imooc.mall.model.Category;
import com.imooc.mall.model.Product;
import com.imooc.mall.repository.CategoryRepository;
import com.imooc.mall.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

@Service
public class ProductService {

    @Resource
    private ProductRepository productRepository;

    @Resource
    private CategoryRepository categoryRepository;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    private static final String USER_FAVORITES_KEY = "user:favorites:";

    /** 保存商品 */
    public Product saveProduct(Product product) {
        product.setCreateTime(new Date());
        product.setUpdateTime(new Date());
        if (product.getStatus() == null) {
            product.setStatus(1);
        }
        if (product.getSales() == null) {
            product.setSales(0);
        }
        // 自动检测库存，如果库存为0且状态为上架，则设置为待补货
        if (product.getStock() != null && product.getStock() == 0 && product.getStatus() == 1) {
            product.setStatus(2); // 待补货
        }
        return productRepository.save(product);
    }

    /** 更新商品 */
    public Product updateProduct(Product product) {
        product.setUpdateTime(new Date());
        // 自动检测库存，如果库存为0且状态为上架，则设置为待补货
        if (product.getStock() != null && product.getStock() == 0 && product.getStatus() == 1) {
            product.setStatus(2); // 待补货
        }
        // 如果库存大于0且状态为待补货，则自动恢复为上架
        if (product.getStock() != null && product.getStock() > 0 && product.getStatus() == 2) {
            product.setStatus(1); // 上架
        }
        Product saved = productRepository.save(product);
        return saved;
    }

    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }

    public Product getProductById(Long id) {
        Optional<Product> opt = productRepository.findById(id);
        return opt.orElse(null);
    }

    public Page<Product> getProducts(Integer status, Long categoryId, String keyword, String sortBy, String sortOrder, int page, int size) {
        // 构建排序对象
        Sort sort;
        if (sortBy != null && !sortBy.isEmpty()) {
            Sort.Direction direction = "asc".equalsIgnoreCase(sortOrder) ? Sort.Direction.ASC : Sort.Direction.DESC;
            sort = Sort.by(direction, sortBy);
        } else {
            // 默认按创建时间降序
            sort = Sort.by(Sort.Direction.DESC, "createTime");
        }
        
        Pageable pageable = PageRequest.of(page, size, sort);
        
        // 如果没有指定status参数，默认只查询上架的书籍（前台用户）
        // 如果指定了status参数，则按指定状态查询（后台管理）
        Integer queryStatus = status;
        
        // 组合查询条件
        if (keyword != null && !keyword.isEmpty() && categoryId != null) {
            // 关键词 + 分类
            if (queryStatus != null) {
                return productRepository.findByStatusAndCategoryIdAndNameContaining(queryStatus, categoryId, keyword, pageable);
            }
            // 不指定状态时查询所有状态
            return productRepository.findByCategoryIdAndNameContaining(categoryId, keyword, pageable);
        }
        
        if (keyword != null && !keyword.isEmpty()) {
            // 仅关键词
            if (queryStatus != null) {
                return productRepository.findByStatusAndNameContaining(queryStatus, keyword, pageable);
            }
            // 不指定状态时查询所有状态
            return productRepository.findByNameContaining(keyword, pageable);
        }
        
        if (categoryId != null) {
            // 仅分类
            if (queryStatus != null) {
                return productRepository.findByStatusAndCategoryId(queryStatus, categoryId, pageable);
            }
            // 不指定状态时查询所有状态
            return productRepository.findByCategoryId(categoryId, pageable);
        }
        
        if (queryStatus != null) {
            return productRepository.findByStatus(queryStatus, pageable);
        }
        
        // 不指定状态时查询所有状态（后台管理需求）
        return productRepository.findAll(pageable);
    }

    public List<Product> getHotProducts(int limit) {
        Pageable pageable = PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "sales"));
        return productRepository.findByStatus(1, pageable).getContent();
    }


    public void addFavorite(Long userId, Long productId) {
        String key = USER_FAVORITES_KEY + userId;
        redisTemplate.opsForSet().add(key, productId.toString());
    }

    public void removeFavorite(Long userId, Long productId) {
        String key = USER_FAVORITES_KEY + userId;
        redisTemplate.opsForSet().remove(key, productId.toString());
    }

    public boolean isFavorite(Long userId, Long productId) {
        String key = USER_FAVORITES_KEY + userId;
        return Boolean.TRUE.equals(redisTemplate.opsForSet().isMember(key, productId.toString()));
    }

    public List<Product> getFavorites(Long userId) {
        String key = USER_FAVORITES_KEY + userId;
        Set<Object> ids = redisTemplate.opsForSet().members(key);
        List<Product> products = new ArrayList<>();
        if (ids != null) {
            for (Object id : ids) {
                Product product = getProductById(Long.parseLong((String) id));
                if (product != null) {
                    products.add(product);
                }
            }
        }
        return products;
    }

    public Category saveCategory(Category category) {
        category.setCreateTime(new Date());
        category.setUpdateTime(new Date());
        if (category.getStatus() == null) {
            category.setStatus(1);
        }
        return categoryRepository.save(category);
    }

    public List<Category> getAllCategories() {
        return categoryRepository.findByStatusOrderBySortAsc(1);
    }

    public void deleteCategory(Long id) {
        categoryRepository.deleteById(id);
    }

    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalProducts", productRepository.count());
        stats.put("activeProducts", productRepository.countByStatus(1)); // 上架
        stats.put("offShelfProducts", productRepository.countByStatus(0)); // 下架
        stats.put("restockingProducts", productRepository.countByStatus(2)); // 待补货
        stats.put("totalCategories", categoryRepository.count());
        return stats;
    }
}
