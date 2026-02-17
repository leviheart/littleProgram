package com.securitytag.mall.controller;

/**
 * ========================================
 * 商品控制器 (Product Controller)
 * ========================================
 * 
 * 【模块概述】
 * 本控制器负责处理商品相关的所有HTTP请求，是商城核心业务模块之一。
 * 提供商品列表、详情、搜索、分类等功能的API接口。
 * 
 * 【技术架构说明】
 * 本控制器采用经典的三层架构模式：
 * ┌─────────────────────────────────────────────────────────┐
 * │  Controller层（本层）                                    │
 * │  - 接收HTTP请求                                          │
 * │  - 参数校验和转换                                        │
 * │  - 调用Service层处理业务                                 │
 * │  - 封装并返回响应结果                                    │
 * └─────────────────────────────────────────────────────────┘
 *                          ↓
 * ┌─────────────────────────────────────────────────────────┐
 * │  Service层                                               │
 * │  - 处理业务逻辑                                          │
 * │  - 事务管理                                              │
 * │  - 调用Mapper层访问数据库                                │
 * └─────────────────────────────────────────────────────────┘
 *                          ↓
 * ┌─────────────────────────────────────────────────────────┐
 * │  Mapper层（DAO层）                                       │
 * │  - 数据库CRUD操作                                        │
 * │  - 基于MyBatis-Plus实现                                  │
 * └─────────────────────────────────────────────────────────┘
 * 
 * 【RESTful API设计规范】
 * RESTful是一种Web API设计风格，核心原则：
 * 1. 使用HTTP动词表示操作类型：
 *    - GET: 获取资源（查询）
 *    - POST: 创建资源
 *    - PUT: 更新资源
 *    - DELETE: 删除资源
 * 2. 使用名词表示资源，不用动词：
 *    - 正确：GET /products（获取商品列表）
 *    - 错误：GET /getProducts
 * 3. 使用HTTP状态码表示结果：
 *    - 200: 成功
 *    - 400: 客户端参数错误
 *    - 401: 未授权
 *    - 404: 资源不存在
 *    - 500: 服务器内部错误
 * 
 * 【API接口列表】
 * ┌─────────────────────────────────────────────────────────────────┐
 * │ HTTP方法 │ 路径                  │ 功能描述         │ 是否公开 │
 * ├─────────────────────────────────────────────────────────────────┤
 * │ GET      │ /product/list         │ 商品列表（分页） │ 是       │
 * │ GET      │ /product/detail/{id}  │ 商品详情         │ 是       │
 * │ GET      │ /product/search       │ 商品搜索         │ 是       │
 * │ GET      │ /product/recommend    │ 推荐商品         │ 是       │
 * │ GET      │ /product/hot          │ 热销商品         │ 是       │
 * │ GET      │ /product/new          │ 新品商品         │ 是       │
 * └─────────────────────────────────────────────────────────────────┘
 * 
 * 【分页查询说明】
 * 商品列表接口支持分页查询，避免一次返回过多数据：
 * - pageNum: 页码，从1开始
 * - pageSize: 每页条数，默认10条
 * - 返回数据包含：当前页数据、总条数、总页数等
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 * @since 2024-01-01
 */

// ==================== 导入语句详解 ====================

// PageResult: 分页结果封装类
// 为什么用：统一分页数据格式，包含list、total、pageNum、pageSize等字段
import com.securitytag.mall.common.PageResult;

// Result: 统一响应结果封装类
// 为什么用：统一API响应格式，包含code、message、data三个字段
// 好处：前端可以统一处理响应逻辑
import com.securitytag.mall.common.Result;

// ProductQueryDTO: 商品查询条件数据传输对象
// DTO = Data Transfer Object，用于封装请求参数
// 为什么用：将多个查询参数封装成一个对象，便于扩展和维护
import com.securitytag.mall.dto.ProductQueryDTO;

// ProductService: 商品业务逻辑接口
// 为什么用接口：面向接口编程，降低耦合，便于单元测试Mock
import com.securitytag.mall.service.ProductService;

// CategoryVO: 分类视图对象
// VO = View Object，用于返回给前端展示的数据
// 为什么用：可能需要组合多个实体数据，或隐藏敏感字段
import com.securitytag.mall.vo.CategoryVO;

// ProductDetailVO: 商品详情视图对象
// 包含商品完整信息，用于商品详情页展示
import com.securitytag.mall.vo.ProductDetailVO;

// ProductListVO: 商品列表视图对象
// 包含商品基本信息，用于列表页展示
// 为什么单独定义：列表页不需要所有字段，减少数据传输
import com.securitytag.mall.vo.ProductListVO;

// @Api: Swagger文档分组注解
// tags: 分组名称，在Swagger UI中显示
import io.swagger.annotations.Api;

// @ApiOperation: Swagger接口描述注解
// value: 接口功能简述
import io.swagger.annotations.ApiOperation;

// @Slf4j: Lombok日志注解
// 自动生成：private static final Logger log = LoggerFactory.getLogger(类名.class);
// 为什么用：简化日志代码，无需手动创建Logger
import lombok.extern.slf4j.Slf4j;

// @Autowired: Spring依赖注入注解
// 自动装配：Spring容器会自动注入对应类型的Bean
import org.springframework.beans.factory.annotation.Autowired;

// Spring Web MVC注解
import org.springframework.web.bind.annotation.*;

// List: Java集合框架中的有序列表接口
// 为什么用List：有序、可重复、支持索引访问
import java.util.List;

/**
 * 商品控制器类
 * 
 * 【类级别注解说明】
 * 
 * @Slf4j: Lombok提供的日志注解
 *         使用方式：log.info("信息"), log.error("错误", e), log.debug("调试")
 *         日志级别：trace < debug < info < warn < error
 *         为什么用：日志是排查问题的重要手段，每个类都应该有日志能力
 * 
 * @RestController: Spring MVC的复合注解
 *         = @Controller + @ResponseBody
 *         @Controller: 标识为控制器，由Spring容器管理
 *         @ResponseBody: 方法返回值直接写入HTTP响应体
 *         为什么用：RESTful API返回JSON数据，不需要视图渲染
 * 
 * @RequestMapping("/product"): 路由映射
 *         定义该控制器所有方法的URL前缀
 *         例如：@GetMapping("/list")的完整路径是 /product/list
 *         为什么用：统一路径前缀，便于管理和版本控制
 * 
 * @Api(tags = "商品模块"): Swagger文档注解
 *         在Swagger UI中归类到"商品模块"分组
 *         为什么用：API文档分组，便于前端开发人员查找
 */
@Slf4j
@RestController
@RequestMapping("/product")
@Api(tags = "商品模块")
public class ProductController {

    /**
     * 商品服务实例
     * 
     * 【依赖注入说明】
     * @Autowired: Spring自动注入
     * - Spring容器启动时会扫描所有@Service注解的类
     * - 找到ProductService的实现类ProductServiceImpl
     * - 创建该类的单例实例并注入到这里
     * 
     * 【为什么用接口类型声明】
     * private ProductService cartService; // 接口类型
     * 而不是：
     * private ProductServiceImpl cartService; // 实现类类型
     * 
     * 原因：
     * 1. 面向接口编程，降低耦合
     * 2. 便于单元测试时Mock替换
     * 3. 便于切换实现类（如从MySQL切换到MongoDB）
     */
    @Autowired
    private ProductService productService;

    /**
     * ========================================
     * 查询商品列表（分页）
     * ========================================
     * 
     * 【接口说明】
     * 分页查询商品列表，支持多条件筛选和排序。
     * 
     * 【请求示例】
     * GET /product/list?categoryId=1&pageNum=1&pageSize=10&sortField=sales&sortOrder=desc
     * 
     * 【参数说明】
     * - categoryId: 分类ID（可选）
     * - keyword: 搜索关键词（可选）
     * - minPrice: 最低价格（可选）
     * - maxPrice: 最高价格（可选）
     * - sortField: 排序字段（可选，默认按创建时间）
     * - sortOrder: 排序方向（可选，asc/desc，默认desc）
     * - pageNum: 页码（默认1）
     * - pageSize: 每页条数（默认10）
     * 
     * 【响应示例】
     * {
     *   "code": 200,
     *   "message": "操作成功",
     *   "data": {
     *     "list": [...],      // 商品列表
     *     "total": 100,       // 总条数
     *     "pageNum": 1,       // 当前页
     *     "pageSize": 10,     // 每页条数
     *     "pages": 10         // 总页数
     *   }
     * }
     * 
     * 【@GetMapping说明】
     * @GetMapping("/list"): 映射GET请求到/product/list
     * 等价于：@RequestMapping(value = "/list", method = RequestMethod.GET)
     * 为什么用GET：查询操作不修改数据，符合RESTful规范
     * 
     * 【参数绑定说明】
     * Spring MVC会自动将URL参数绑定到DTO对象：
     * - URL中的?categoryId=1会绑定到dto.categoryId
     * - 参数名必须与DTO字段名一致
     * - 类型自动转换（String -> Integer/Long等）
     * 
     * @param dto 查询条件DTO，Spring自动创建并填充
     * @return 分页结果
     */
    @GetMapping("/list")
    @ApiOperation("商品列表")
    public Result<PageResult<ProductListVO>> getProductList(ProductQueryDTO dto) {
        // 记录日志：便于排查问题
        // {}是占位符，会被后面的参数替换
        log.info("查询商品列表，条件：{}", dto);
        
        // 调用Service层处理业务逻辑
        // Controller只负责：接收请求、调用Service、返回响应
        // 业务逻辑全部在Service层实现，职责分离
        PageResult<ProductListVO> result = productService.getProductList(dto);
        
        // 返回成功响应
        // Result.success(): 创建成功响应，code=200
        return Result.success(result);
    }

    /**
     * ========================================
     * 获取商品详情
     * ========================================
     * 
     * 【接口说明】
     * 根据商品ID获取商品完整信息，用于商品详情页展示。
     * 
     * 【请求示例】
     * GET /product/detail/123
     * 
     * 【RESTful路径变量说明】
     * URL中的123是商品ID，这种设计符合RESTful规范：
     * - 资源ID放在URL路径中，而不是查询参数
     * - 例如：GET /product/123 比 GET /product?id=123 更符合规范
     * 
     * 【@PathVariable说明】
     * @PathVariable Long id: 绑定URL路径中的变量
     * - {id}是路径变量，会被@PathVariable捕获
     * - 例如：GET /product/detail/123，id的值就是123
     * - 类型自动转换：String -> Long
     * 
     * 【为什么用Long类型】
     * - 数据库主键通常是BIGINT，对应Java的Long
     * - Long可以表示很大的数字（最大922亿亿）
     * - 避免使用int，可能不够用
     * 
     * @param id 商品ID
     * @return 商品详情
     */
    @GetMapping("/detail/{id}")
    @ApiOperation("商品详情")
    public Result<ProductDetailVO> getProductDetail(@PathVariable Long id) {
        log.info("查询商品详情，id={}", id);
        
        // 调用Service获取商品详情
        ProductDetailVO detail = productService.getProductDetail(id);
        
        return Result.success(detail);
    }

    /**
     * ========================================
     * 搜索商品
     * ========================================
     * 
     * 【接口说明】
     * 根据关键词搜索商品，支持模糊匹配商品名称和副标题。
     * 
     * 【请求示例】
     * GET /product/search?keyword=RFID&pageNum=1&pageSize=10
     * 
     * 【@RequestParam说明】
     * @RequestParam: 绑定URL查询参数
     * - required: 是否必填，默认true
     * - defaultValue: 默认值
     * 
     * 例如：@RequestParam(required = false) String keyword
     * - keyword参数可选，不传时为null
     * 
     * 例如：@RequestParam(defaultValue = "1") Integer pageNum
     * - pageNum参数可选，不传时默认为1
     * 
     * 【参数校验】
     * 这里没有使用@Validated，因为是简单参数
     * 复杂参数校验建议使用DTO + @Validated
     * 
     * @param keyword  搜索关键词（可选）
     * @param pageNum  页码（默认1）
     * @param pageSize 每页条数（默认10）
     * @return 分页结果
     */
    @GetMapping("/search")
    @ApiOperation("商品搜索")
    public Result<PageResult<ProductListVO>> searchProducts(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        log.info("搜索商品，keyword={}", keyword);
        
        PageResult<ProductListVO> result = productService.searchProducts(keyword, pageNum, pageSize);
        
        return Result.success(result);
    }

    /**
     * ========================================
     * 获取推荐商品
     * ========================================
     * 
     * 【接口说明】
     * 获取推荐商品列表，用于首页推荐区域展示。
     * 推荐规则：优先展示is_recommend=1的商品，按创建时间倒序。
     * 
     * 【请求示例】
     * GET /product/recommend?limit=6
     * 
     * 【为什么不用分页】
     * 推荐商品通常只展示少量（如6-10个），
     * 不需要分页，使用limit参数限制数量即可。
     * 
     * @param limit 数量限制，默认10
     * @return 商品列表
     */
    @GetMapping("/recommend")
    @ApiOperation("推荐商品")
    public Result<List<ProductListVO>> getRecommendProducts(
            @RequestParam(defaultValue = "10") Integer limit) {
        log.info("获取推荐商品，limit={}", limit);
        
        List<ProductListVO> products = productService.getRecommendProducts(limit);
        
        return Result.success(products);
    }

    /**
     * ========================================
     * 获取热销商品
     * ========================================
     * 
     * 【接口说明】
     * 获取热销商品列表，用于首页热销区域展示。
     * 热销规则：is_hot=1的商品，按销量倒序排列。
     * 
     * 【请求示例】
     * GET /product/hot?limit=6
     * 
     * 【业务场景】
     * 热销商品展示在首页，吸引用户购买，
     * 通常展示销量最高的几个商品。
     * 
     * @param limit 数量限制，默认10
     * @return 商品列表
     */
    @GetMapping("/hot")
    @ApiOperation("热销商品")
    public Result<List<ProductListVO>> getHotProducts(
            @RequestParam(defaultValue = "10") Integer limit) {
        log.info("获取热销商品，limit={}", limit);
        
        List<ProductListVO> products = productService.getHotProducts(limit);
        
        return Result.success(products);
    }

    /**
     * ========================================
     * 获取新品商品
     * ========================================
     * 
     * 【接口说明】
     * 获取新品商品列表，用于首页新品区域展示。
     * 新品规则：is_new=1的商品，按创建时间倒序排列。
     * 
     * 【请求示例】
     * GET /product/new?limit=6
     * 
     * @param limit 数量限制，默认10
     * @return 商品列表
     */
    @GetMapping("/new")
    @ApiOperation("新品商品")
    public Result<List<ProductListVO>> getNewProducts(
            @RequestParam(defaultValue = "10") Integer limit) {
        log.info("获取新品商品，limit={}", limit);
        
        List<ProductListVO> products = productService.getNewProducts(limit);
        
        return Result.success(products);
    }
}
