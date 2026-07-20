package com.ruoyi.approval.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.approval.service.IApprovalManagementBoardService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.security.annotation.RequiresPermissions;

/**
 * 厅主管项目综合看板.
 */
@RestController
@RequestMapping("/management/board")
public class ApprovalManagementBoardController extends BaseController
{
    @Autowired
    private IApprovalManagementBoardService boardService;

    @RequiresPermissions("DigitProj-Management:board:list")
    @GetMapping
    public AjaxResult getBoard()
    {
        return success(boardService.getBoard());
    }
}
