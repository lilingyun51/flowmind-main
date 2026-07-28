package com.ruoyi.approval.controller;

import com.ruoyi.approval.domain.bo.*;
import com.ruoyi.approval.service.IApprovalWorkflowService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping
public class ApprovalWorkflowController {
    private final IApprovalWorkflowService approvalWorkflowService;

    public ApprovalWorkflowController(IApprovalWorkflowService approvalWorkflowService) {
        this.approvalWorkflowService = approvalWorkflowService;
    }

    @RequiresPermissions("DigitProj-ConsUnit:project:submit")
    @PostMapping("/projects/{projectId}/submit")
    public R<?> submitProject(@PathVariable Long projectId, @RequestBody ApprovalSubmitProjectBo bo) {
        return R.ok(approvalWorkflowService.submitProject(projectId, bo));
    }

    @RequiresPermissions("DigitProj-ConsUnit:project:correction")
    @PostMapping("/projects/{projectId}/correction")
    public R<Void> submitCorrection(@PathVariable Long projectId, @RequestBody ApprovalCorrectionBo bo) {
        approvalWorkflowService.submitCorrection(projectId, bo);
        return R.ok();
    }

    @RequiresPermissions("DigitProj-Management:project:accept")
    @PostMapping("/management/projects/{projectId}/accept")
    public R<Void> acceptProject(@PathVariable Long projectId, @RequestBody ApprovalAcceptBo bo) {
        approvalWorkflowService.acceptProject(projectId, bo);
        return R.ok();
    }

    @RequiresPermissions("DigitProj-Management:todo:list")
    @GetMapping("/management/projects/{projectId}/detail")
    public R<?> getManagementProjectDetail(@PathVariable Long projectId) {
        return R.ok(approvalWorkflowService.selectManagementProjectDetail(projectId));
    }

    @RequiresPermissions("DigitProj-Management:expert-review:start")
    @PostMapping("/management/projects/{projectId}/expert-review/start")
    public R<Void> startExpertReview(@PathVariable Long projectId, @RequestBody ApprovalStartExpertReviewBo bo) {
        approvalWorkflowService.startExpertReview(projectId, bo);
        return R.ok();
    }

    @RequiresPermissions("DigitProj-Management:review-summary:submit")
    @PostMapping("/management/projects/{projectId}/review-summary")
    public R<Void> submitReviewSummary(@PathVariable Long projectId, @RequestBody ApprovalReviewSummaryBo bo) {
        approvalWorkflowService.submitReviewSummary(projectId, bo);
        return R.ok();
    }

    @RequiresPermissions("DigitProj-Management:review-summary:submit")
    @GetMapping("/management/projects/{projectId}/opinions")
    public R<?> listProjectOpinions(@PathVariable Long projectId,
                                    @RequestParam(required = false) String stage) {
        return R.ok(approvalWorkflowService.selectProjectOpinions(projectId, stage));
    }

    @RequiresPermissions("DigitProj-Management:review-summary:submit")
    @PostMapping("/management/projects/{projectId}/return")
    public R<Void> returnProject(@PathVariable Long projectId, @RequestBody ApprovalReviewSummaryBo bo) {
        approvalWorkflowService.returnProject(projectId, bo);
        return R.ok();
    }

    @RequiresPermissions("DigitProj-Management:decision:submit")
    @PostMapping("/management/projects/{projectId}/decision")
    public R<Void> submitDecision(@PathVariable Long projectId, @RequestBody ApprovalDecisionBo bo) {
        approvalWorkflowService.submitDecision(projectId, bo);
        return R.ok();
    }


    @PostMapping("/workflow/tasks/{taskId}/claim")
    public R<Void> claimTask(@PathVariable String taskId) {
        approvalWorkflowService.claimTask(taskId);
        return R.ok();
    }

    @GetMapping("/workflow/todo")
    public TableDataInfo todoList(ApprovalTaskQueryBo queryBo) {
        return approvalWorkflowService.selectTodoTasks(queryBo);
    }

    @RequiresPermissions("DigitProj-Management:todo:list")
    @GetMapping("/management/todos")
    public TableDataInfo managementTodoList(ApprovalTaskQueryBo queryBo) {
        return approvalWorkflowService.selectTodoTasks(queryBo);
    }

    @GetMapping("/workflow/claim")
    public TableDataInfo claimList(ApprovalTaskQueryBo queryBo) {
        return approvalWorkflowService.selectClaimTasks(queryBo);
    }

    @GetMapping("/workflow/done")
    public TableDataInfo doneList(ApprovalTaskQueryBo queryBo) {
        return approvalWorkflowService.selectDoneTasks(queryBo);
    }
}
