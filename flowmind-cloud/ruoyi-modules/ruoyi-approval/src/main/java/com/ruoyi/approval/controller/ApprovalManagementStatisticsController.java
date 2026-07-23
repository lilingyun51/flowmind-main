package com.ruoyi.approval.controller;

import com.ruoyi.approval.service.IApprovalManagementBoardService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/management/statistics")
public class ApprovalManagementStatisticsController extends BaseController {
    private final IApprovalManagementBoardService boardService;

    public ApprovalManagementStatisticsController(IApprovalManagementBoardService boardService) {
        this.boardService = boardService;
    }

    @RequiresPermissions("DigitProj-Management:statistics:list")
    @GetMapping
    public AjaxResult getStatistics() {
        return success(boardService.getStatistics());
    }

    @RequiresPermissions("DigitProj-Management:statistics:list")
    @GetMapping("/export")
    public AjaxResult exportStatistics() {
        return success(boardService.getStatistics());
    }
}
