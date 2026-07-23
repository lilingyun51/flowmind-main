package com.ruoyi.approval.controller.expert;

import com.ruoyi.approval.domain.bo.ExpertReviewTaskQueryBo;
import com.ruoyi.approval.service.IExpertReviewTaskService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/expert/history")
public class ExpertReviewHistoryController extends BaseController {
    private final IExpertReviewTaskService expertReviewTaskService;

    public ExpertReviewHistoryController(IExpertReviewTaskService expertReviewTaskService) {
        this.expertReviewTaskService = expertReviewTaskService;
    }

    @RequiresPermissions("DigitProj-Expert:history:list")
    @GetMapping
    public TableDataInfo list(ExpertReviewTaskQueryBo queryBo) {
        return expertReviewTaskService.selectExpertReviewHistory(queryBo);
    }

    @RequiresPermissions("DigitProj-Expert:history:view")
    @GetMapping("/{opinionId}")
    public AjaxResult detail(@PathVariable Long opinionId) {
        return AjaxResult.success(expertReviewTaskService.selectExpertReviewHistoryByOpinionId(opinionId));
    }
}
