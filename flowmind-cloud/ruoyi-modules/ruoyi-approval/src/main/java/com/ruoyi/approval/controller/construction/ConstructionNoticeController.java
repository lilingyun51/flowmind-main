package com.ruoyi.approval.controller.construction;

import com.ruoyi.approval.domain.ApprovalNotice;
import com.ruoyi.approval.service.IConstructionNoticeService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.system.api.model.LoginUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/construction/notices")
public class ConstructionNoticeController extends BaseController {
    private final IConstructionNoticeService constructionNoticeService;

    public ConstructionNoticeController(IConstructionNoticeService constructionNoticeService) {
        this.constructionNoticeService = constructionNoticeService;
    }

    @RequiresPermissions("DigitProj-ConsUnit:notice:list")
    @GetMapping
    public TableDataInfo list(ApprovalNotice notice) {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        startPage();
        List<ApprovalNotice> list = constructionNoticeService.selectConstructionNotices(notice, currentUserId(loginUser));
        return getDataTable(list);
    }

    @RequiresPermissions("DigitProj-ConsUnit:notice:read")
    @Log(title = "Construction notice read", businessType = BusinessType.UPDATE)
    @PutMapping("/{noticeId}/read")
    public AjaxResult read(@PathVariable Long noticeId) {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        return toAjax(constructionNoticeService.markNoticeRead(noticeId, currentUserId(loginUser), currentUsername(loginUser)));
    }

    private Long currentUserId(LoginUser loginUser) {
        return loginUser == null ? SecurityUtils.getUserId() : loginUser.getUserid();
    }

    private String currentUsername(LoginUser loginUser) {
        return loginUser == null ? SecurityUtils.getUsername() : loginUser.getUsername();
    }
}
