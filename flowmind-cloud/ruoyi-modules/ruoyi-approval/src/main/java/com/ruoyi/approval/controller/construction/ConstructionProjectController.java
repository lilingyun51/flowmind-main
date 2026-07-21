package com.ruoyi.approval.controller.construction;

import com.ruoyi.approval.domain.ApprovalProject;
import com.ruoyi.approval.domain.bo.ApprovalSubmitProjectBo;
import com.ruoyi.approval.service.IConstructionProjectService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.system.api.domain.SysUser;
import com.ruoyi.system.api.model.LoginUser;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/construction/projects")
public class ConstructionProjectController extends BaseController {
    private final IConstructionProjectService constructionProjectService;

    public ConstructionProjectController(IConstructionProjectService constructionProjectService) {
        this.constructionProjectService = constructionProjectService;
    }

    @RequiresPermissions("DigitProj-ConsUnit:myproject:list")
    @GetMapping
    public TableDataInfo list(ApprovalProject project) {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        startPage();
        List<ApprovalProject> list = constructionProjectService.selectConstructionProjects(project, currentUserId(loginUser), currentDeptId(loginUser));
        return getDataTable(list);
    }

    @RequiresPermissions("DigitProj-ConsUnit:myproject:view")
    @GetMapping("/{projectId}")
    public AjaxResult getInfo(@PathVariable Long projectId) {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        return success(constructionProjectService.selectConstructionProjectById(projectId, currentUserId(loginUser), currentDeptId(loginUser)));
    }

    @RequiresPermissions("DigitProj-ConsUnit:apply:add")
    @Log(title = "建设单位项目草稿", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ApprovalProject project) {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        constructionProjectService.createDraft(project, currentUserId(loginUser), currentUsername(loginUser), currentDeptId(loginUser));
        return success(project);
    }

    @RequiresPermissions("DigitProj-ConsUnit:apply:edit")
    @Log(title = "建设单位项目草稿", businessType = BusinessType.UPDATE)
    @PutMapping("/{projectId}")
    public AjaxResult edit(@PathVariable Long projectId, @RequestBody ApprovalProject project) {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        return toAjax(constructionProjectService.updateDraft(projectId, project, currentUserId(loginUser), currentUsername(loginUser), currentDeptId(loginUser)));
    }

    @RequiresPermissions("DigitProj-ConsUnit:apply:submit")
    @Log(title = "建设单位项目提交", businessType = BusinessType.UPDATE)
    @PostMapping("/{projectId}/submit")
    public AjaxResult submit(@PathVariable Long projectId, @RequestBody(required = false) ApprovalSubmitProjectBo bo) {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        return success(constructionProjectService.submitProject(projectId, bo, currentUserId(loginUser), currentUsername(loginUser), currentDeptId(loginUser)));
    }

    private Long currentUserId(LoginUser loginUser) {
        return loginUser == null ? SecurityUtils.getUserId() : loginUser.getUserid();
    }

    private String currentUsername(LoginUser loginUser) {
        return loginUser == null ? SecurityUtils.getUsername() : loginUser.getUsername();
    }

    private Long currentDeptId(LoginUser loginUser) {
        if (loginUser == null) {
            return null;
        }
        SysUser user = loginUser.getSysUser();
        return user == null ? null : user.getDeptId();
    }
}
