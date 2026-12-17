package com.campusmeal.controller;

import com.campusmeal.common.LoginUser;
import com.campusmeal.common.PageVO;
import com.campusmeal.common.Result;
import com.campusmeal.context.UserContext;
import com.campusmeal.exception.BusinessException;
import com.campusmeal.model.dto.BannerDTO;
import com.campusmeal.model.dto.ProductDTO;
import com.campusmeal.model.vo.BannerVO;
import com.campusmeal.model.vo.IdStatusVO;
import com.campusmeal.model.vo.OrderVO;
import com.campusmeal.model.vo.ProductDetailVO;
import com.campusmeal.model.vo.ProductListVO;
import com.campusmeal.service.BannerService;
import com.campusmeal.service.OrderService;
import com.campusmeal.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Map;

/** 商家管理接口：全部需要 ADMIN 角色 */
@Slf4j
@Tag(name = "商家管理", description = "菜品增删改查、上下架、轮播图管理、接单、图片上传。需要 ADMIN 角色")
@SecurityRequirement(name = "Authorization")
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private ProductService productService;

    @Autowired
    private BannerService bannerService;

    @Autowired
    private OrderService orderService;

    @Value("${file.upload-path}")
    private String uploadPath;

    // ---------- 菜品管理 ----------

    @Operation(summary = "菜品列表（含下架）", description = "商家后台专用，包含 status=ON 和 OFF 的全部菜品")
    @GetMapping("/products")
    public Result<PageVO<ProductListVO>> products(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") long page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") long size) {
        requireAdmin();
        return Result.success(productService.adminList(page, size));
    }

    @Operation(summary = "新增菜品", description = "发布新菜品，默认上架 (ON)")
    @PostMapping("/products")
    public Result<ProductDetailVO> createProduct(
            @Parameter(description = "菜品信息：名称、分类、价格、库存、图片、描述")
            @Valid @RequestBody ProductDTO dto) {
        requireAdmin();
        return Result.success("发布成功", productService.create(dto));
    }

    @Operation(summary = "修改菜品", description = "按菜品 id 修改，字段未传的不改")
    @PutMapping("/products/{id}")
    public Result<Void> updateProduct(
            @Parameter(description = "菜品 id（种子数据可用 1001~1008）", required = true, example = "1001") @PathVariable Long id,
            @Valid @RequestBody ProductDTO dto) {
        requireAdmin();
        productService.update(id, dto);
        return Result.success("修改成功", null);
    }

    @Operation(summary = "菜品上架/下架", description = "status=ON 上架，status=OFF 下架。下架后游客端不再显示")
    @PutMapping("/products/{id}/status")
    public Result<IdStatusVO> changeProductStatus(
            @Parameter(description = "菜品 id（种子数据可用 1001~1008）", required = true, example = "1001") @PathVariable Long id,
            @Parameter(description = "目标状态：ON 或 OFF", required = true, example = "OFF") @RequestParam String status) {
        requireAdmin();
        productService.changeStatus(id, status);
        return Result.success(status.equals("ON") ? "已上架" : "已下架", new IdStatusVO(id, status));
    }

    // ---------- 轮播图管理 ----------

    @Operation(summary = "轮播图列表（全部）", description = "包含 SHOW 和 HIDE 状态，供商家管理页面使用")
    @GetMapping("/banners")
    public Result<java.util.List<BannerVO>> banners() {
        requireAdmin();
        return Result.success(bannerService.adminList());
    }

    @Operation(summary = "新增轮播图", description = "title 标题、imageUrl 图片、linkUrl 跳转菜品 id（可选）、sort 排序、status SHOW/HIDE")
    @PostMapping("/banners")
    public Result<BannerVO> createBanner(
            @Valid @RequestBody BannerDTO dto) {
        requireAdmin();
        return Result.success("新增成功", bannerService.create(dto));
    }

    @Operation(summary = "修改轮播图")
    @PutMapping("/banners/{id}")
    public Result<Void> updateBanner(
            @Parameter(description = "轮播图 id（种子数据可用 1~3）", required = true, example = "1") @PathVariable Long id,
            @Valid @RequestBody BannerDTO dto) {
        requireAdmin();
        bannerService.update(id, dto);
        return Result.success("修改成功", null);
    }

    @Operation(summary = "删除轮播图")
    @DeleteMapping("/banners/{id}")
    public Result<Void> deleteBanner(
            @Parameter(description = "轮播图 id（种子数据可用 1~3）", required = true, example = "1") @PathVariable Long id) {
        requireAdmin();
        bannerService.delete(id);
        return Result.success("删除成功", null);
    }

    // ---------- 订单管理 ----------

    @Operation(summary = "全部订单", description = "商家查看所有订单，可按状态筛选 PENDING/ACCEPTED/DONE")
    @GetMapping("/orders")
    public Result<PageVO<OrderVO>> orders(
            @Parameter(description = "筛选状态：PENDING 待接单 / ACCEPTED 已接单 / DONE 已完成（可选）")
            @RequestParam(required = false) String status,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") long page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") long size) {
        requireAdmin();
        return Result.success(orderService.adminList(status, page, size));
    }

    @Operation(summary = "接单", description = "把订单从 PENDING 改为 ACCEPTED，表示商家已接单")
    @PutMapping("/orders/{id}/accept")
    public Result<IdStatusVO> acceptOrder(
            @Parameter(description = "订单 id（下单接口返回的 data.id）", required = true, example = "5000") @PathVariable Long id) {
        requireAdmin();
        orderService.accept(id);
        return Result.success("已接单", new IdStatusVO(id, "ACCEPTED"));
    }

    // ---------- 图片上传 ----------

    @Operation(summary = "上传图片", description = "PNG/JPG，不超过 2MB。返回可访问地址 `/files/2026/12/09/img-xxxx.jpg`")
    @PostMapping("/upload")
    public Result<Map<String, String>> upload(
            @Parameter(description = "图片文件，multipart/form-data", required = true)
            @RequestParam("file") MultipartFile file) {
        requireAdmin();
        if (file == null || file.isEmpty()) {
            throw new BusinessException(400, "请选择要上传的图片文件");
        }
        String original = file.getOriginalFilename();
        String ext = null;
        if (original != null && original.contains(".")) {
            ext = original.substring(original.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
        }
        if (!"png".equals(ext) && !"jpg".equals(ext) && !"jpeg".equals(ext)) {
            throw new BusinessException(400, "仅支持 PNG/JPG 格式，且不超过 2MB");
        }
        // 校验文件魔数，防止把其他文件改名成图片后缀绕过校验
        if (!isPngOrJpg(file)) {
            throw new BusinessException(400, "仅支持 PNG/JPG 格式，且不超过 2MB");
        }

        // 按日期分目录：uploads/2026/12/09/img-xxxx.png
        String dateDir = LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String fileName = "img-" + System.currentTimeMillis() + "." + ext;
        Path dir = Path.of(uploadPath, dateDir.split("/")[0], dateDir.split("/")[1], dateDir.split("/")[2])
                .toAbsolutePath();
        try {
            Files.createDirectories(dir);
            file.transferTo(dir.resolve(fileName).toFile());
        } catch (IOException e) {
            log.error("图片保存失败", e);
            throw new BusinessException(500, "文件保存失败");
        }
        String imageUrl = "/files/" + dateDir + "/" + fileName;
        log.info("图片上传成功：{}, 原文件大小={}", imageUrl, file.getSize());
        return Result.success("上传成功", Map.of("imageUrl", imageUrl));
    }

    // ---------- 私有方法 ----------

    private void requireAdmin() {
        LoginUser loginUser = UserContext.require("ADMIN");
        log.debug("商家操作：adminId={}, username={}", loginUser.getId(), loginUser.getUsername());
    }

    /** 校验文件头：PNG 固定 8 字节签名，JPG 以 FF D8 FF 开头 */
    private boolean isPngOrJpg(MultipartFile file) {
        byte[] header = new byte[8];
        try (InputStream in = file.getInputStream()) {
            if (in.read(header) < 3) {
                return false;
            }
        } catch (IOException e) {
            return false;
        }
        boolean png = header[0] == (byte) 0x89 && header[1] == 0x50 && header[2] == 0x4E && header[3] == 0x47
                && header[4] == 0x0D && header[5] == 0x0A && header[6] == 0x1A && header[7] == 0x0A;
        boolean jpg = (header[0] & 0xFF) == 0xFF && (header[1] & 0xFF) == 0xD8 && (header[2] & 0xFF) == 0xFF;
        return png || jpg;
    }
}
