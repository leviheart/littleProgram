package com.securitytag.mall.controller;

/**
 * ========================================
 * 购物车控制器 (Cart Controller)
 * ========================================
 * 
 * 【模块概述】
 * 本控制器负责处理购物车相关的所有HTTP请求，是小程序端购物车功能的核心API入口。
 * 
 * 【技术栈说明】
 * 1. @RestController: Spring MVC注解，标识这是一个RESTful风格的控制器
 *    - 组合了@Controller和@ResponseBody两个注解
 *    - 所有方法的返回值会自动转换为JSON格式响应
 *    - 为什么用：前后端分离架构下，API接口需要返回JSON数据
 * 
 * 2. @RequestMapping: 路由映射注解，定义接口的基础路径
 *    - 所有方法的路径都会加上/cart前缀
 *    - 为什么用：统一管理同类接口的路径，避免路径冲突
 * 
 * 3. @Autowired: Spring依赖注入注解，自动装配Bean
 *    - 由Spring容器自动创建并注入CartService实例
 *    - 为什么用：实现控制反转(IoC)，降低类之间的耦合度
 * 
 * 4. @GetMapping/@PostMapping/@PutMapping/@DeleteMapping: HTTP方法映射注解
 *    - 分别对应HTTP的GET、POST、PUT、DELETE方法
 *    - 为什么用：RESTful API设计规范，不同操作使用不同HTTP方法
 * 
 * 5. @RequestBody: 请求体绑定注解
 *    - 将HTTP请求体的JSON数据自动转换为Java对象
 *    - 为什么用：POST/PUT请求通常需要在请求体中传递复杂数据
 * 
 * 6. @PathVariable: 路径变量绑定注解
 *    - 将URL路径中的变量值绑定到方法参数
 *    - 为什么用：RESTful风格中，资源ID通常放在URL路径中
 * 
 * 7. @RequestParam: 请求参数绑定注解
 *    - 将URL查询参数绑定到方法参数
 *    - 为什么用：GET请求的参数通常在URL查询字符串中
 * 
 * 8. @ApiOperation: Swagger注解，用于生成API文档
 *    - 描述接口的功能，方便前端开发人员查看
 *    - 为什么用：提高API文档的可维护性
 * 
 * 【API接口列表】
 * ┌─────────────────────────────────────────────────────────────────┐
 * │ HTTP方法 │ 路径              │ 功能描述           │ 需要登录 │
 * ├─────────────────────────────────────────────────────────────────┤
 * │ POST     │ /cart/add         │ 添加商品到购物车   │ 是       │
 * │ PUT      │ /cart/update      │ 更新商品数量       │ 是       │
 * │ DELETE   │ /cart/{id}        │ 删除购物车商品     │ 是       │
 * │ DELETE   │ /cart/batch       │ 批量删除商品       │ 是       │
 * │ GET      │ /cart/list        │ 获取购物车列表     │ 否       │
 * │ PUT      │ /cart/select      │ 选中/取消选中商品  │ 是       │
 * │ PUT      │ /cart/select-all  │ 全选/取消全选      │ 是       │
 * │ DELETE   │ /cart/clear       │ 清空购物车         │ 是       │
 * │ GET      │ /cart/count       │ 获取商品数量       │ 否       │
 * └─────────────────────────────────────────────────────────────────┘
 * 
 * 【业务流程】
 * 1. 用户浏览商品 -> 点击"加入购物车" -> 调用addToCart接口
 * 2. 用户进入购物车页面 -> 调用getCartList接口获取数据
 * 3. 用户修改商品数量 -> 调用updateCart接口
 * 4. 用户删除商品 -> 调用deleteCart接口
 * 5. 用户结算 -> 前端计算选中商品总价 -> 跳转订单页面
 * 
 * 【安全说明】
 * - 需要登录的接口通过Authentication对象获取用户ID
 * - 未登录用户调用需要登录的接口会返回"请先登录"错误
 * - 所有操作都会验证购物车项是否属于当前用户，防止越权操作
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 * @since 2024-01-01
 */

// ==================== 导入语句说明 ====================

// Result: 统一响应结果封装类，包含code、message、data三个字段
import com.securitytag.mall.common.Result;

// AddCartDTO: 添加购物车的数据传输对象，包含productId和quantity字段
import com.securitytag.mall.dto.AddCartDTO;

// UpdateCartDTO: 更新购物车的数据传输对象，包含cartId和quantity字段
import com.securitytag.mall.dto.UpdateCartDTO;

// CartService: 购物车业务逻辑接口，定义了购物车相关的业务方法
import com.securitytag.mall.service.CartService;

// CartVO: 购物车视图对象，返回给前端的购物车数据结构
import com.securitytag.mall.vo.CartVO;

// @Api: Swagger注解，用于API文档分组
import io.swagger.annotations.Api;

// @ApiOperation: Swagger注解，描述单个API接口的功能
import io.swagger.annotations.ApiOperation;

// @Slf4j: Lombok注解，自动生成日志对象log
// 为什么用：简化日志代码编写，无需手动创建Logger对象
import lombok.extern.slf4j.Slf4j;

// @Autowired: Spring依赖注入注解
import org.springframework.beans.factory.annotation.Autowired;

// Authentication: Spring Security认证对象，存储当前登录用户信息
// 为什么用：在接口中获取当前登录用户的ID
import org.springframework.security.core.Authentication;

// @Validated: Spring参数校验注解，触发DTO中的校验规则
import org.springframework.validation.annotation.Validated;

// Spring Web MVC注解
import org.springframework.web.bind.annotation.*;

// List: Java集合框架中的列表接口
import java.util.List;

/**
 * 购物车控制器类
 * 
 * @Slf4j: Lombok提供的日志注解
 *         - 自动生成 private static final Logger log = LoggerFactory.getLogger(CartController.class);
 *         - 为什么用：避免每个类都手动创建Logger对象，减少样板代码
 *         - 使用方式：log.info("消息"), log.error("错误", e), log.debug("调试信息")
 * 
 * @RestController: Spring MVC的复合注解
 *         - 等价于 @Controller + @ResponseBody
 *         - @Controller: 标识这是一个控制器类，由Spring容器管理
 *         - @ResponseBody: 方法的返回值直接作为HTTP响应体返回，不进行视图渲染
 *         - 为什么用：RESTful API不需要返回视图页面，只需要返回JSON数据
 * 
 * @RequestMapping("/cart"): 路由映射
 *         - 定义该控制器所有方法的URL前缀
 *         - 例如：@GetMapping("/list")的完整路径是 /cart/list
 *         - 为什么用：统一管理同类接口的路径前缀，便于维护和版本控制
 * 
 * @Api(tags = "购物车模块"): Swagger文档注解
 *         - 在Swagger UI中将该控制器的接口归类到"购物车模块"分组下
 *         - 为什么用：API文档分组，便于前端开发人员查找接口
 */
@Slf4j
@RestController
@RequestMapping("/cart")
@Api(tags = "购物车模块")
public class CartController {

    /**
     * 购物车服务实例
     * 
     * @Autowired: Spring的依赖注入注解
     *             - 自动从Spring容器中获取CartService的实现类实例
     *             - 为什么用：实现控制反转(IoC)，由Spring管理对象的生命周期
     *             - 好处：降低耦合度，便于单元测试时Mock替换
     *             - 注意：CartService是一个接口，Spring会自动找到其实现类CartServiceImpl
     */
    @Autowired
    private CartService cartService;

    /**
     * ========================================
     * 添加商品到购物车
     * ========================================
     * 
     * 【接口说明】
     * 将指定商品添加到当前用户的购物车中。
     * 如果购物车中已存在该商品，则累加数量。
     * 
     * 【请求示例】
     * POST /cart/add
     * Content-Type: application/json
     * Authorization: Bearer {token}
     * 
     * 请求体：
     * {
     *   "productId": 1,    // 商品ID（必填）
     *   "quantity": 2      // 数量（必填，最小为1）
     * }
     * 
     * 【响应示例】
     * 成功：{"code": 200, "message": "操作成功", "data": null}
     * 失败：{"code": 500, "message": "请先登录", "data": null}
     * 
     * 【业务规则】
     * 1. 用户必须登录才能添加商品到购物车
     * 2. 商品必须存在且已上架
     * 3. 添加数量不能超过商品库存
     * 4. 同一商品重复添加会累加数量
     * 
     * @PostMapping("/add"): 映射POST请求到/cart/add路径
     *         - POST方法语义：创建新资源
     *         - 为什么用POST：添加商品到购物车是创建新的购物车项
     * 
     * @ApiOperation("添加商品到购物车"): Swagger接口描述
     *         - 在API文档中显示该接口的功能说明
     * 
     * @Validated: 参数校验注解
     *         - 触发AddCartDTO中定义的校验规则（如@NotNull, @Min等）
     *         - 校验失败会抛出MethodArgumentNotValidException
     *         - 为什么用：在进入方法前自动校验参数，减少if-else判断
     * 
     * @RequestBody AddCartDTO dto: 请求体绑定
     *         - 将HTTP请求体中的JSON数据反序列化为AddCartDTO对象
     *         - Spring使用Jackson库完成JSON到Java对象的转换
     *         - 为什么用：POST请求的数据通常放在请求体中，便于传输复杂对象
     * 
     * Authentication authentication: Spring Security认证对象
     *         - 由Spring Security框架自动注入
     *         - 包含当前登录用户的信息
     *         - 如果用户未登录，authentication可能为null
     * 
     * @param dto 添加购物车请求参数，包含商品ID和数量
     * @param authentication Spring Security认证对象，用于获取当前用户ID
     * @return 统一响应结果
     */
    @PostMapping("/add")
    @ApiOperation("添加商品到购物车")
    public Result<Void> addToCart(@Validated @RequestBody AddCartDTO dto,
                                  Authentication authentication) {
        // 获取当前登录用户的ID
        // getUserId方法会处理authentication为null的情况
        Long userId = getUserId(authentication);
        
        // 检查用户是否登录
        if (userId == null) {
            // 未登录返回错误提示
            // Result.error(): 创建错误响应，code=500
            return Result.error("请先登录");
        }
        
        // 调用服务层添加商品到购物车
        // 业务逻辑在CartServiceImpl中实现，包括：
        // 1. 检查商品是否存在
        // 2. 检查库存是否充足
        // 3. 判断是否需要新增或更新购物车项
        boolean success = cartService.addToCart(userId, dto);
        
        // 根据操作结果返回响应
        // 三元运算符：条件 ? 真值 : 假值
        return success ? Result.success() : Result.error("添加失败");
    }

    /**
     * ========================================
     * 更新购物车商品数量
     * ========================================
     * 
     * 【接口说明】
     * 修改购物车中某个商品的数量。
     * 如果数量设置为0，则删除该购物车项。
     * 
     * 【请求示例】
     * PUT /cart/update
     * Content-Type: application/json
     * Authorization: Bearer {token}
     * 
     * 请求体：
     * {
     *   "cartId": 1,       // 购物车项ID（必填）
     *   "quantity": 3      // 新数量（必填，最小为0）
     * }
     * 
     * 【业务规则】
     * 1. 用户必须登录
     * 2. 购物车项必须存在且属于当前用户
     * 3. 数量不能超过商品库存
     * 4. 数量为0时删除该购物车项
     * 
     * @PutMapping("/update"): 映射PUT请求
     *         - PUT方法语义：更新资源
     *         - 为什么用PUT：修改购物车商品数量是更新操作
     * 
     * @param dto 更新请求参数
     * @param authentication 认证对象
     * @return 操作结果
     */
    @PutMapping("/update")
    @ApiOperation("更新购物车商品数量")
    public Result<Void> updateCart(@Validated @RequestBody UpdateCartDTO dto,
                                   Authentication authentication) {
        Long userId = getUserId(authentication);
        if (userId == null) {
            return Result.error("请先登录");
        }
        boolean success = cartService.updateCart(userId, dto);
        return success ? Result.success() : Result.error("更新失败");
    }

    /**
     * ========================================
     * 删除购物车商品
     * ========================================
     * 
     * 【接口说明】
     * 从购物车中删除指定的商品。
     * 
     * 【请求示例】
     * DELETE /cart/123
     * Authorization: Bearer {token}
     * 
     * 【RESTful设计说明】
     * 路径中的123是购物车项ID，这种设计符合RESTful规范：
     * - DELETE /cart/{id} 表示删除指定ID的资源
     * - 资源ID放在URL路径中而不是查询参数中
     * 
     * @DeleteMapping("/{id}"): 映射DELETE请求
     *         - {id}是路径变量，会被@PathVariable注解捕获
     *         - 为什么用DELETE：删除资源使用DELETE方法符合RESTful规范
     * 
     * @PathVariable Long id: 路径变量绑定
     *         - 将URL路径中的{id}值绑定到方法参数id
     *         - 例如：DELETE /cart/123，id的值就是123
     *         - 为什么用：RESTful风格中，资源ID通常放在URL路径中
     * 
     * @param id 购物车项ID
     * @param authentication 认证对象
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    @ApiOperation("删除购物车商品")
    public Result<Void> deleteCart(@PathVariable Long id,
                                   Authentication authentication) {
        Long userId = getUserId(authentication);
        if (userId == null) {
            return Result.error("请先登录");
        }
        // 调用服务层删除购物车项
        // 服务层会验证该购物车项是否属于当前用户，防止越权删除
        boolean success = cartService.deleteCart(userId, id);
        return success ? Result.success() : Result.error("删除失败");
    }

    /**
     * ========================================
     * 批量删除购物车商品
     * ========================================
     * 
     * 【接口说明】
     * 一次性删除多个购物车商品。
     * 
     * 【请求示例】
     * DELETE /cart/batch
     * Content-Type: application/json
     * 
     * 请求体：
     * [1, 2, 3]  // 购物车项ID数组
     * 
     * @RequestBody List<Long> cartIds: 请求体绑定到List集合
     *         - Spring会将JSON数组转换为List<Long>
     *         - 为什么用List：批量操作需要传递多个ID
     * 
     * @param cartIds 购物车项ID列表
     * @param authentication 认证对象
     * @return 操作结果
     */
    @DeleteMapping("/batch")
    @ApiOperation("批量删除购物车商品")
    public Result<Void> batchDeleteCart(@RequestBody List<Long> cartIds,
                                        Authentication authentication) {
        Long userId = getUserId(authentication);
        if (userId == null) {
            return Result.error("请先登录");
        }
        boolean success = cartService.batchDeleteCart(userId, cartIds);
        return success ? Result.success() : Result.error("删除失败");
    }

    /**
     * ========================================
     * 获取购物车列表
     * ========================================
     * 
     * 【接口说明】
     * 获取当前用户购物车中的所有商品信息。
     * 未登录用户调用返回null。
     * 
     * 【请求示例】
     * GET /cart/list
     * Authorization: Bearer {token} (可选)
     * 
     * 【响应示例】
     * {
     *   "code": 200,
     *   "message": "操作成功",
     *   "data": {
     *     "items": [
     *       {
     *         "cartId": 1,
     *         "productId": 1,
     *         "productName": "RFID防盗标签",
     *         "productImage": "https://...",
     *         "price": 0.15,
     *         "quantity": 100,
     *         "subtotal": 15.00,
     *         "selected": 1
     *       }
     *     ],
     *     "totalCount": 100,
     *     "selectedCount": 100,
     *     "selectedAmount": 15.00,
     *     "allSelected": true
     *   }
     * }
     * 
     * 【为什么未登录也能调用】
     * 这个接口设计为未登录用户也可以调用（返回null），
     * 这样前端购物车页面可以统一处理，不需要额外判断登录状态。
     * 
     * @GetMapping("/list"): 映射GET请求
     *         - GET方法语义：获取资源
     *         - 为什么用GET：查询操作不修改数据，使用GET符合RESTful规范
     * 
     * @param authentication 认证对象（可能为null）
     * @return 购物车数据，未登录返回null
     */
    @GetMapping("/list")
    @ApiOperation("获取购物车列表")
    public Result<CartVO> getCartList(Authentication authentication) {
        Long userId = getUserId(authentication);
        // 未登录用户返回null，前端会显示空购物车状态
        if (userId == null) {
            return Result.success(null);
        }
        // 调用服务层获取购物车数据
        // CartVO包含：购物车项列表、总数量、选中数量、选中金额、是否全选
        CartVO cartVO = cartService.getCartList(userId);
        return Result.success(cartVO);
    }

    /**
     * ========================================
     * 选中/取消选中购物车商品
     * ========================================
     * 
     * 【接口说明】
     * 切换购物车中某个商品的选中状态。
     * 选中的商品会参与结算金额计算。
     * 
     * 【请求示例】
     * PUT /cart/select?cartId=1&selected=1
     * 
     * @RequestParam: 查询参数绑定注解
     *         - 将URL查询字符串中的参数绑定到方法参数
     *         - 例如：?cartId=1&selected=1
     *         - 为什么用：GET/PUT请求的简单参数通常放在URL查询字符串中
     * 
     * @param cartId 购物车项ID
     * @param selected 选中状态：1-选中，0-未选中
     * @param authentication 认证对象
     * @return 操作结果
     */
    @PutMapping("/select")
    @ApiOperation("选中/取消选中购物车商品")
    public Result<Void> selectCart(@RequestParam Long cartId,
                                   @RequestParam Integer selected,
                                   Authentication authentication) {
        Long userId = getUserId(authentication);
        if (userId == null) {
            return Result.error("请先登录");
        }
        boolean success = cartService.selectCart(userId, cartId, selected);
        return success ? Result.success() : Result.error("操作失败");
    }

    /**
     * ========================================
     * 全选/取消全选
     * ========================================
     * 
     * 【接口说明】
     * 一次性设置所有购物车商品的选中状态。
     * 
     * 【请求示例】
     * PUT /cart/select-all?selected=1
     * 
     * @param selected 选中状态：1-全选，0-取消全选
     * @param authentication 认证对象
     * @return 操作结果
     */
    @PutMapping("/select-all")
    @ApiOperation("全选/取消全选")
    public Result<Void> selectAll(@RequestParam Integer selected,
                                  Authentication authentication) {
        Long userId = getUserId(authentication);
        if (userId == null) {
            return Result.error("请先登录");
        }
        boolean success = cartService.selectAll(userId, selected);
        return success ? Result.success() : Result.error("操作失败");
    }

    /**
     * ========================================
     * 清空购物车
     * ========================================
     * 
     * 【接口说明】
     * 删除当前用户购物车中的所有商品。
     * 
     * 【请求示例】
     * DELETE /cart/clear
     * 
     * @param authentication 认证对象
     * @return 操作结果
     */
    @DeleteMapping("/clear")
    @ApiOperation("清空购物车")
    public Result<Void> clearCart(Authentication authentication) {
        Long userId = getUserId(authentication);
        if (userId == null) {
            return Result.error("请先登录");
        }
        boolean success = cartService.clearCart(userId);
        return success ? Result.success() : Result.error("清空失败");
    }

    /**
     * ========================================
     * 获取购物车商品数量
     * ========================================
     * 
     * 【接口说明】
     * 获取当前用户购物车中的商品总数量。
     * 通常用于在TabBar上显示购物车角标。
     * 
     * 【请求示例】
     * GET /cart/count
     * 
     * 【响应示例】
     * {"code": 200, "message": "操作成功", "data": 5}
     * 
     * 【为什么未登录也能调用】
     * 这个接口设计为未登录用户也可以调用（返回0），
     * 这样前端TabBar角标可以统一显示，不需要额外判断登录状态。
     * 
     * @param authentication 认证对象（可能为null）
     * @return 商品数量，未登录返回0
     */
    @GetMapping("/count")
    @ApiOperation("获取购物车商品数量")
    public Result<Integer> getCartCount(Authentication authentication) {
        Long userId = getUserId(authentication);
        // 未登录用户返回0，前端TabBar角标不显示
        if (userId == null) {
            return Result.success(0);
        }
        Integer count = cartService.getCartCount(userId);
        return Result.success(count);
    }
    
    /**
     * ========================================
     * 私有方法：从认证对象中获取用户ID
     * ========================================
     * 
     * 【方法说明】
     * 安全地从Spring Security的Authentication对象中提取用户ID。
     * 处理各种异常情况，确保不会抛出NullPointerException。
     * 
     * 【为什么需要这个方法】
     * 1. Authentication可能为null（未登录）
     * 2. getPrincipal()可能返回null
     * 3. 类型转换可能失败
     * 
     * 【private关键字说明】
     * - private: 访问修饰符，表示该方法只能在当前类内部调用
     * - 为什么用private：这是内部辅助方法，不需要暴露给外部
     * - 好处：封装内部实现细节，便于后续修改
     * 
     * 【Long vs long说明】
     * - Long: 包装类型，可以为null
     * - long: 基本类型，不能为null
     * - 为什么用Long：方法可能返回null（未登录情况）
     * 
     * @param authentication Spring Security认证对象
     * @return 用户ID，未登录或异常时返回null
     */
    private Long getUserId(Authentication authentication) {
        // 第一层检查：authentication对象是否为null
        // 为什么检查：未登录用户调用接口时，authentication可能为null
        if (authentication == null || authentication.getPrincipal() == null) {
            return null;
        }
        
        // 使用try-catch处理类型转换异常
        // 为什么用try-catch：getPrincipal()返回Object类型，强制转换可能失败
        try {
            // getPrincipal(): 获取认证主体
            // 在JwtAuthenticationFilter中，我们将用户ID作为principal存入
            // 所以这里可以直接强转为Long
            return (Long) authentication.getPrincipal();
        } catch (Exception e) {
            // 捕获所有异常，返回null
            // 为什么捕获Exception：任何异常都应该优雅处理，不应该影响接口响应
            // 实际生产环境应该记录日志
            return null;
        }
    }
}
