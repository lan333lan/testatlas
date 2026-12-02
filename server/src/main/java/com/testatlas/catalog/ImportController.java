package com.testatlas.catalog;

import com.testatlas.catalog.dto.ImportItemRequest;
import com.testatlas.catalog.dto.ImportResult;
import com.testatlas.common.ApiException;
import com.testatlas.common.ApiResponse;
import com.testatlas.common.CurrentUser;
import com.testatlas.common.UserContext;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/import")
public class ImportController {

    private final ImportService importService;

    public ImportController(ImportService importService) {
        this.importService = importService;
    }

    @PostMapping("/items")
    public ApiResponse<ImportResult> importItems(@RequestBody List<ImportItemRequest> items) {
        CurrentUser user = UserContext.current();
        if (!"ADMIN".equals(user.role())) {
            throw new ApiException(403, "需要管理员权限");
        }
        if (items == null || items.isEmpty()) {
            throw new ApiException(400, "导入内容为空");
        }
        return ApiResponse.ok(importService.importItems(items));
    }
}
