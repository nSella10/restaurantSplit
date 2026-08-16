package com.dinesync.backend.menu;

import com.dinesync.backend.menu.dto.MenuUploadResponse;
import com.dinesync.backend.security.AdminPrincipal;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@RestController
@RequestMapping("/api/admin/restaurants/{restaurantId}/menu")
public class AdminMenuController {

    private final MenuService menuService;

    public AdminMenuController(MenuService menuService) {
        this.menuService = menuService;
    }

    @PostMapping(path = "/upload", consumes = "multipart/form-data")
    public MenuUploadResponse upload(@PathVariable UUID restaurantId,
                                      @RequestParam("file") MultipartFile file,
                                      @AuthenticationPrincipal AdminPrincipal principal) {
        return menuService.uploadMenu(restaurantId, file, principal);
    }
}
