package com.ruoyi.approval.controller.expert;

import com.ruoyi.approval.domain.bo.ApprovalSubmitExpertOpinionBo;
import com.ruoyi.approval.domain.bo.ExpertReviewTaskQueryBo;
import com.ruoyi.approval.service.IExpertReviewTaskService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Expert review task endpoints.
 */
@RestController
@RequestMapping("/expert/review-tasks")
public class ExpertReviewTaskController {
    private final IExpertReviewTaskService expertReviewTaskService;

    public ExpertReviewTaskController(IExpertReviewTaskService expertReviewTaskService) {
        this.expertReviewTaskService = expertReviewTaskService;
    }

    @RequiresPermissions("DigitProj-Expert:reviewtodo:list")
    @GetMapping
    public TableDataInfo list(ExpertReviewTaskQueryBo queryBo) {
        return expertReviewTaskService.selectExpertReviewTasks(queryBo);
    }

    @RequiresPermissions("DigitProj-Expert:reviewtodo:view")
    @GetMapping("/{taskId}")
    public AjaxResult getInfo(@PathVariable String taskId) {
        return AjaxResult.success(expertReviewTaskService.selectExpertReviewTaskByTaskId(taskId));
    }

    @RequiresPermissions("DigitProj-Expert:review:submit")
    @PostMapping("/{taskId}/opinion")
    public R<Void> submitOpinion(@PathVariable String taskId, @RequestBody ApprovalSubmitExpertOpinionBo bo) {
        expertReviewTaskService.submitOpinion(taskId, bo);
        return R.ok();
    }

    @RequiresPermissions("DigitProj-Expert:review:submit")
    @PostMapping("/{taskId}/submit")
    public R<Void> submit(@PathVariable String taskId, @RequestBody ApprovalSubmitExpertOpinionBo bo) {
        expertReviewTaskService.submitOpinion(taskId, bo);
        return R.ok();
    }
}
