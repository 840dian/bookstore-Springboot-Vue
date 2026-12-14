package com.imooc.mall.controller;

import com.imooc.mall.model.Category;
import com.imooc.mall.model.Product;
import com.imooc.mall.service.ProductService;
import com.imooc.mall.utils.ResultInfo;
import com.imooc.mall.utils.ResultInfoUtil;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ProductController {

    @Resource
    private ProductService productService;

    @Resource
    private HttpServletRequest request;

    /** 获取书籍列表（支持按状态、分类、关键词筛选及排序分页） */
    @GetMapping("/products")
    public ResultInfo<Page<Product>> getProducts(
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String sortOrder,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<Product> products = productService.getProducts(status, categoryId, keyword, sortBy, sortOrder, page, size);
        return ResultInfoUtil.buildSuccess(request.getServletPath(), products);
    }

    /** 根据书籍ID查询书籍详情 */
    @GetMapping("/products/{id}")
    public ResultInfo<Product> getProduct(@PathVariable Long id,
                                          @RequestParam(required = false) Long userId) {
        Product product = productService.getProductById(id);
        return ResultInfoUtil.buildSuccess(request.getServletPath(), product);
    }

    /** 获取热门书籍列表（按销量排序） */
    @GetMapping("/products/hot")
    public ResultInfo<List<Product>> getHotProducts(@RequestParam(defaultValue = "10") int limit) {
        List<Product> products = productService.getHotProducts(limit);
        return ResultInfoUtil.buildSuccess(request.getServletPath(), products);
    }

    /** 创建书籍 */
    @PostMapping("/products")
    public ResultInfo<Product> createProduct(@RequestBody Product product) {
        Product saved = productService.saveProduct(product);
        return ResultInfoUtil.buildSuccess(request.getServletPath(), saved);
    }

    /** 更新书籍信息 */
    @PutMapping("/products/{id}")
    public ResultInfo<Product> updateProduct(@PathVariable Long id, @RequestBody Product product) {
        product.setId(id);
        Product updated = productService.updateProduct(product);
        return ResultInfoUtil.buildSuccess(request.getServletPath(), updated);
    }

    /** 删除书籍 */
    @DeleteMapping("/products/{id}")
    public ResultInfo<String> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResultInfoUtil.buildSuccess(request.getServletPath(), "删除成功");
    }

    /** 添加收藏 */
    @PostMapping("/products/favorite")
    public ResultInfo<String> addFavorite(@RequestParam Long userId, @RequestParam Long productId) {
        productService.addFavorite(userId, productId);
        return ResultInfoUtil.buildSuccess(request.getServletPath(), "收藏成功");
    }

    /** 取消收藏 */
    @DeleteMapping("/products/favorite")
    public ResultInfo<String> removeFavorite(@RequestParam Long userId, @RequestParam Long productId) {
        productService.removeFavorite(userId, productId);
        return ResultInfoUtil.buildSuccess(request.getServletPath(), "取消收藏成功");
    }

    /** 获取用户收藏列表 */
    @GetMapping("/products/favorite/{userId}")
    public ResultInfo<List<Product>> getFavorites(@PathVariable Long userId) {
        List<Product> products = productService.getFavorites(userId);
        return ResultInfoUtil.buildSuccess(request.getServletPath(), products);
    }

    /** 检查是否已收藏 */
    @GetMapping("/products/favorite/check")
    public ResultInfo<Boolean> isFavorite(@RequestParam Long userId, @RequestParam Long productId) {
        boolean result = productService.isFavorite(userId, productId);
        return ResultInfoUtil.buildSuccess(request.getServletPath(), result);
    }

    /** 获取分类列表 */
    @GetMapping("/categories")
    public ResultInfo<List<Category>> getCategories() {
        List<Category> categories = productService.getAllCategories();
        return ResultInfoUtil.buildSuccess(request.getServletPath(), categories);
    }

    /** 创建分类 */
    @PostMapping("/categories")
    public ResultInfo<Category> createCategory(@RequestBody Category category) {
        Category saved = productService.saveCategory(category);
        return ResultInfoUtil.buildSuccess(request.getServletPath(), saved);
    }

    /** 删除分类 */
    @DeleteMapping("/categories/{id}")
    public ResultInfo<String> deleteCategory(@PathVariable Long id) {
        productService.deleteCategory(id);
        return ResultInfoUtil.buildSuccess(request.getServletPath(), "删除成功");
    }

    /** 获取书籍统计数据 */
    @GetMapping("/products/statistics")
    public ResultInfo<Map<String, Object>> getProductStatistics() {
        Map<String, Object> stats = productService.getStatistics();
        return ResultInfoUtil.buildSuccess(request.getServletPath(), stats);
    }
}
