package com.ruoyi.approval.controller.construction;

import com.ruoyi.approval.domain.bo.ConstructionDocumentQueryBo;
import com.ruoyi.approval.domain.vo.ConstructionDocumentVo;
import com.ruoyi.approval.service.IConstructionProjectService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.system.api.domain.SysUser;
import com.ruoyi.system.api.model.LoginUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/construction/documents")
public class ConstructionDocumentController extends BaseController {
    private final IConstructionProjectService constructionProjectService;

    public ConstructionDocumentController(IConstructionProjectService constructionProjectService) {
        this.constructionProjectService = constructionProjectService;
    }

    @RequiresPermissions("DigitProj-ConsUnit:document:list")
    @GetMapping
    public TableDataInfo list(ConstructionDocumentQueryBo queryBo) {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        startPage();
        List<ConstructionDocumentVo> list = constructionProjectService.selectConstructionDocuments(
                queryBo, currentUserId(loginUser), currentDeptId(loginUser));
        return getDataTable(list);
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
