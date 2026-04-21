// 定义包路径，用于组织和管理类文件
package com.ruoyi.web.controller.system;

// 导入 Java 工具类包，提供 List 集合操作
import java.util.List;
// 导入 jakarta.servlet.http.HttpServletResponse，用于处理 HTTP 响应
import jakarta.servlet.http.HttpServletResponse;
// 导入 Spring 框架的自动注入注解，用于依赖注入
import org.springframework.beans.factory.annotation.Autowired;
// 导入 Spring Security 的权限控制注解，用于方法级权限验证
import org.springframework.security.access.prepost.PreAuthorize;
// 导入 Spring 验证注解，用于参数校验
import org.springframework.validation.annotation.Validated;
// 导入 Spring MVC 的删除请求映射注解，处理 HTTP DELETE 请求
import org.springframework.web.bind.annotation.DeleteMapping;
// 导入 Spring MVC 的获取请求映射注解，处理 HTTP GET 请求
import org.springframework.web.bind.annotation.GetMapping;
// 导入 Spring MVC 的路径变量注解，用于提取 URL 中的参数
import org.springframework.web.bind.annotation.PathVariable;
// 导入 Spring MVC 的 post 请求映射注解，处理 HTTP POST 请求
import org.springframework.web.bind.annotation.PostMapping;
// 导入 Spring MVC 的修改请求映射注解，处理 HTTP PUT 请求
import org.springframework.web.bind.annotation.PutMapping;
// 导入 Spring MVC 的请求体注解，用于接收 HTTP 请求体中的 JSON 数据
import org.springframework.web.bind.annotation.RequestBody;
// 导入 Spring MVC 的请求映射注解，定义基础 URL 路径
import org.springframework.web.bind.annotation.RequestMapping;
// 导入 Spring MVC 的控制器注解，标识该类为 REST 控制器
import org.springframework.web.bind.annotation.RestController;
// 导入若依框架的业务日志注解，用于记录操作日志
import com.ruoyi.common.annotation.Log;
// 导入若依框架的基础控制器类，提供通用方法支持
import com.ruoyi.common.core.controller.BaseController;
// 导入若依框架的统一返回结果类，封装 API 响应
import com.ruoyi.common.core.domain.AjaxResult;
// 导入若依框架的分页表格返回类，封装表格数据
import com.ruoyi.common.core.page.TableDataInfo;
// 导入若依框架的业务类型枚举，定义操作类型
import com.ruoyi.common.enums.BusinessType;
// 导入若依框架的 Excel 工具类，用于导出 Excel 文件
import com.ruoyi.common.utils.poi.ExcelUtil;
// 导入若依框架的岗位实体类，定义数据结构
import com.ruoyi.system.domain.SysPost;
// 导入若依框架的岗位服务接口，定义业务方法
import com.ruoyi.system.service.ISysPostService;

/**
 * 岗位信息操作处理 - 处理与岗位相关的 HTTP 请求
 *
 * @author ruoyi
 */
// 标注为 REST 控制器，处理 HTTP 请求并返回数据
@RestController
// 定义基础请求路径，所有请求都以此路径开头
@RequestMapping("/system/post")
// 定义岗位控制器类，继承基础控制器获取通用功能
public class SysPostController extends BaseController
{
    // 自动注入岗位服务接口，用于调用业务逻辑方法
    @Autowired
    private ISysPostService postService;

    /**
     * 获取岗位列表 - 查询所有岗位信息并分页返回
     */
    // 权限注解，检查用户是否有 system:post:list 权限
    @PreAuthorize("@ss.hasPermi('system:post:list')")
    // 定义 GET 请求路径/list，用于获取岗位列表
    @GetMapping("/list")
    // 定义 list 方法，接收岗位查询条件参数，返回分页表格数据
    public TableDataInfo list(SysPost post)
    {
        // 调用父类方法，初始化分页参数（当前页、每页大小等）
        startPage();
        // 调用服务层方法，根据条件查询岗位列表
        List<SysPost> list = postService.selectPostList(post);
        // 调用父类方法，将查询结果封装为分页表格格式返回
        return getDataTable(list);
    }

    // 日志注解，记录"岗位管理"的导出操作日志
    @Log(title = "岗位管理", businessType = BusinessType.EXPORT)
    // 权限注解，检查用户是否有 system:post:export 权限
    @PreAuthorize("@ss.hasPermi('system:post:export')")
    // 定义 POST 请求路径/export，用于导出岗位数据
    @PostMapping("/export")
    // 定义 export 方法，接收 HTTP 响应对象和岗位查询条件
    public void export(HttpServletResponse response, SysPost post)
    {
        // 调用服务层方法，根据条件查询岗位列表
        List<SysPost> list = postService.selectPostList(post);
        // 创建 Excel 工具类实例，指定数据类型为 SysPost
        ExcelUtil<SysPost> util = new ExcelUtil<SysPost>(SysPost.class);
        // 调用工具方法，将岗位列表导出为 Excel 文件并通过响应返回
        util.exportExcel(response, list, "岗位数据");
    }

    /**
     * 根据岗位编号获取详细信息 - 查询单个岗位的完整信息
     */
    // 权限注解，检查用户是否有 system:post:query 权限
    @PreAuthorize("@ss.hasPermi('system:post:query')")
    // 定义 GET 请求路径/{postId}，用于获取指定岗位的详细信息
    @GetMapping(value = "/{postId}")
    // 定义 getInfo 方法，接收路径中的岗位 ID 参数，返回统一结果
    public AjaxResult getInfo(@PathVariable Long postId)
    {
        // 调用服务层方法查询岗位详情，并封装为成功响应返回
        return success(postService.selectPostById(postId));
    }

    /**
     * 新增岗位 - 创建新的岗位记录
     */
    // 权限注解，检查用户是否有 system:post:add 权限
    @PreAuthorize("@ss.hasPermi('system:post:add')")
    // 日志注解，记录"岗位管理"的新增操作日志
    @Log(title = "岗位管理", businessType = BusinessType.INSERT)
    // 定义 POST 请求路径（根路径），用于新增岗位
    @PostMapping
    // 定义 add 方法，接收经过校验的岗位数据请求体，返回统一结果
    public AjaxResult add(@Validated @RequestBody SysPost post)
    {
        // 调用服务层方法检查岗位名称是否唯一
        if (!postService.checkPostNameUnique(post))
        {
            // 名称不唯一则返回错误提示
            return error("新增岗位'" + post.getPostName() + "'失败，岗位名称已存在");
        }
        // 名称唯一则继续检查岗位编码是否唯一
        else if (!postService.checkPostCodeUnique(post))
        {
            // 编码不唯一则返回错误提示
            return error("新增岗位'" + post.getPostName() + "'失败，岗位编码已存在");
        }
        // 通过验证后，设置创建人为当前登录用户
        post.setCreateBy(getUsername());
        // 调用服务层方法插入岗位记录，返回操作结果
        return toAjax(postService.insertPost(post));
    }

    /**
     * 修改岗位 - 更新现有岗位记录
     */
    // 权限注解，检查用户是否有 system:post:edit 权限
    @PreAuthorize("@ss.hasPermi('system:post:edit')")
    // 日志注解，记录"岗位管理"的修改操作日志
    @Log(title = "岗位管理", businessType = BusinessType.UPDATE)
    // 定义 PUT 请求路径（根路径），用于修改岗位
    @PutMapping
    // 定义 edit 方法，接收经过校验的岗位数据请求体，返回统一结果
    public AjaxResult edit(@Validated @RequestBody SysPost post)
    {
        // 调用服务层方法检查岗位名称是否唯一（排除当前岗位）
        if (!postService.checkPostNameUnique(post))
        {
            // 名称不唯一则返回错误提示
            return error("修改岗位'" + post.getPostName() + "'失败，岗位名称已存在");
        }
        // 名称唯一则继续检查岗位编码是否唯一（排除当前岗位）
        else if (!postService.checkPostCodeUnique(post))
        {
            // 编码不唯一则返回错误提示
            return error("修改岗位'" + post.getPostName() + "'失败，岗位编码已存在");
        }
        // 通过验证后，设置更新人为当前登录用户
        post.setUpdateBy(getUsername());
        // 调用服务层方法更新岗位记录，返回操作结果
        return toAjax(postService.updatePost(post));
    }

    /**
     * 删除岗位 - 根据 ID 批量删除岗位记录
     */
    // 权限注解，检查用户是否有 system:post:remove 权限
    @PreAuthorize("@ss.hasPermi('system:post:remove')")
    // 日志注解，记录"岗位管理"的删除操作日志
    @Log(title = "岗位管理", businessType = BusinessType.DELETE)
    // 定义 DELETE 请求路径/{postIds}，用于删除指定岗位
    @DeleteMapping("/{postIds}")
    // 定义 remove 方法，接收路径中的岗位 ID 数组参数，返回统一结果
    public AjaxResult remove(@PathVariable Long[] postIds)
    {
        // 调用服务层方法批量删除岗位记录，返回操作结果
        return toAjax(postService.deletePostByIds(postIds));
    }

    /**
     * 获取岗位选择框列表 - 查询所有岗位用于下拉框选择
     */
    // 定义 GET 请求路径/optionselect，用于获取岗位选项列表
    @GetMapping("/optionselect")
    // 定义 optionselect 方法，无需权限，返回统一结果
    public AjaxResult optionselect()
    {
        // 调用服务层方法查询所有岗位信息
        List<SysPost> posts = postService.selectPostAll();
        // 将岗位列表封装为成功响应返回
        return success(posts);
    }
}
