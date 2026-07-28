package com.ruoyi.approval.service;

import com.ruoyi.approval.domain.bo.*;
import com.ruoyi.approval.domain.ApprovalReviewOpinion;
import com.ruoyi.approval.domain.vo.ManagementProjectDetailVo;
import com.ruoyi.approval.domain.vo.ApprovalWorkflowStartVo;
import com.ruoyi.common.core.web.page.TableDataInfo;

import java.util.List;

public interface IApprovalWorkflowService {
    ApprovalWorkflowStartVo submitProject(Long projectId, ApprovalSubmitProjectBo bo);

    void acceptProject(Long projectId, ApprovalAcceptBo bo);

    void startExpertReview(Long projectId, ApprovalStartExpertReviewBo bo);

    void submitExpertOpinion(ApprovalSubmitExpertOpinionBo bo);

    void submitReviewSummary(Long projectId, ApprovalReviewSummaryBo bo);

    void returnProject(Long projectId, ApprovalReviewSummaryBo bo);

    void submitCorrection(Long projectId, ApprovalCorrectionBo bo);

    void submitDecision(Long projectId, ApprovalDecisionBo bo);

    List<ApprovalReviewOpinion> selectProjectOpinions(Long projectId, String stage);

    ManagementProjectDetailVo selectManagementProjectDetail(Long projectId);

    void claimTask(String taskId);

    TableDataInfo selectTodoTasks(ApprovalTaskQueryBo queryBo);

    TableDataInfo selectClaimTasks(ApprovalTaskQueryBo queryBo);

    TableDataInfo selectDoneTasks(ApprovalTaskQueryBo queryBo);
}
