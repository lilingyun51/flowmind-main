package com.ruoyi.approval.controller.common;

import com.ruoyi.approval.domain.ApprovalProjectMaterial;
import com.ruoyi.approval.service.IConstructionProjectService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.system.api.domain.SysUser;
import com.ruoyi.system.api.model.LoginUser;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/projects")
public class ProjectMaterialController extends BaseController {
    private final IConstructionProjectService constructionProjectService;

    public ProjectMaterialController(IConstructionProjectService constructionProjectService) {
        this.constructionProjectService = constructionProjectService;
    }

    @RequiresPermissions("DigitProj-ConsUnit:document:list")
    @GetMapping("/{projectId}/materials")
    public AjaxResult list(@PathVariable Long projectId) {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        return success(constructionProjectService.selectProjectMaterials(projectId, currentUserId(loginUser), currentDeptId(loginUser)));
    }

    @RequiresPermissions("DigitProj-ConsUnit:document:upload")
    @Log(title = "项目立项材料元数据", businessType = BusinessType.INSERT)
    @PostMapping("/{projectId}/materials")
    public AjaxResult add(@PathVariable Long projectId, @RequestBody ApprovalProjectMaterial material) {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        constructionProjectService.addProjectMaterial(projectId, material, SecurityUtils.getUsername(), currentUserId(loginUser), currentDeptId(loginUser));
        return success(material);
    }

    private Long currentUserId(LoginUser loginUser) {
        return loginUser == null ? SecurityUtils.getUserId() : loginUser.getUserid();
    }

    private Long currentDeptId(LoginUser loginUser) {
        if (loginUser == null) {
            return null;
        }
        SysUser user = loginUser.getSysUser();
        return user == null ? null : user.getDeptId();
    }
}
