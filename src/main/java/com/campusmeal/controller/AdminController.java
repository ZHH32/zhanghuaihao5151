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
@Tag(name = "商家管理")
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

    @Operation(summary = "菜品列表（含下架）")
    @GetMapping("/products")
    public Result<PageVO<ProductListVO>> products(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size) {
        requireAdmin();
        return Result.success(productService.adminList(page, size));
    }

    @Operation(summary = "新增菜品")
    @PostMapping("/products")
    public Result<ProductDetailVO> createProduct(@Valid @RequestBody ProductDTO dto) {
        requireAdmin();
        return Result.success("发布成功", productService.create(dto));
    }

    @Operation(summary = "修改菜品")
    @PutMapping("/products/{id}")
    public Result<Void> updateProduct(@PathVariable Long id, @Valid @RequestBody ProductDTO dto) {
        requireAdmin();
        productService.update(id, dto);
        return Result.success("修改成功", null);
    }

    @Operation(summary = "菜品上架/下架：status=ON 或 OFF")
    @PutMapping("/products/{id}/status")
    public Result<IdStatusVO> changeProductStatus(@PathVariable Long id, @RequestParam String status) {
        requireAdmin();
        productService.changeStatus(id, status);
        return Result.success(status.equals("ON") ? "已上架" : "已下架", new IdStatusVO(id, status));
    }

    // ---------- 轮播图管理 ----------

    @Operation(summary = "轮播图列表（全部）")
    @GetMapping("/banners")
    public Result<java.util.List<BannerVO>> banners() {
        requireAdmin();
        return Result.success(bannerService.adminList());
    }

    @Operation(summary = "新增轮播图")
    @PostMapping("/banners")
    public Result<BannerVO> createBanner(@Valid @RequestBody BannerDTO dto) {
        requireAdmin();
        return Result.success("新增成功", bannerService.create(dto));
    }

    @Operation(summary = "修改轮播图")
    @PutMapping("/banners/{id}")
    public Result<Void> updateBanner(@PathVariable Long id, @Valid @RequestBody BannerDTO dto) {
        requireAdmin();
        bannerService.update(id, dto);
        return Result.success("修改成功", null);
    }

    @Operation(summary = "删除轮播图")
    @DeleteMapping("/banners/{id}")
    public Result<Void> deleteBanner(@PathVariable Long id) {
        requireAdmin();
        bannerService.delete(id);
        return Result.success("删除成功", null);
    }

    // ---------- 订单管理 ----------

    @Operation(summary = "全部订单，可按状态筛选 PENDING/ACCEPTED/DONE")
    @GetMapping("/orders")
    public Result<PageVO<OrderVO>> orders(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size) {
        requireAdmin();
        return Result.success(orderService.adminList(status, page, size));
    }

    @Operation(summary = "接单")
    @PutMapping("/orders/{id}/accept")
    public Result<IdStatusVO> acceptOrder(@PathVariable Long id) {
        requireAdmin();
        orderService.accept(id);
        return Result.success("已接单", new IdStatusVO(id, "ACCEPTED"));
    }

    // ---------- 图片上传 ----------

    @Operation(summary = "上传图片（PNG/JPG，不超过 2MB），返回可访问地址")
    @PostMapping("/upload")
    public Result<Map<String, String>> upload(@RequestParam("file") MultipartFile file) {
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
