package com.ruoyi.approval.controller;

import com.ruoyi.approval.domain.bo.*;
import com.ruoyi.approval.domain.vo.ApprovalWorkflowStartVo;
import com.ruoyi.approval.service.IApprovalWorkflowService;
import com.ruoyi.common.core.web.page.TableDataInfo;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertSame;

class ApprovalWorkflowControllerTest {

    @Test
    void managementTodoListDelegatesToWorkflowTodoQuery() {
        CapturingWorkflowService service = new CapturingWorkflowService();
        ApprovalWorkflowController controller = new ApprovalWorkflowController(service);
        ApprovalTaskQueryBo query = new ApprovalTaskQueryBo();
        query.setProcessName("项目立项审批流程");

        TableDataInfo result = controller.managementTodoList(query);

        assertSame(service.todoResult, result);
        assertSame(query, service.todoQuery);
    }

    private static class CapturingWorkflowService implements IApprovalWorkflowService {
        ApprovalTaskQueryBo todoQuery;
        TableDataInfo todoResult = new TableDataInfo();

        @Override
        public ApprovalWorkflowStartVo submitProject(Long projectId, ApprovalSubmitProjectBo bo) {
            return null;
        }

        @Override
        public void acceptProject(Long projectId, ApprovalAcceptBo bo) {
        }

        @Override
        public void startExpertReview(Long projectId, ApprovalStartExpertReviewBo bo) {
        }

        @Override
        public void submitExpertOpinion(ApprovalSubmitExpertOpinionBo bo) {
        }

        @Override
        public void submitReviewSummary(Long projectId, ApprovalReviewSummaryBo bo) {
        }

        @Override
        public void returnProject(Long projectId, ApprovalReviewSummaryBo bo) {
        }

        @Override
        public void submitCorrection(Long projectId, ApprovalCorrectionBo bo) {
        }

        @Override
        public void submitDecision(Long projectId, ApprovalDecisionBo bo) {
        }

        @Override
        public java.util.List<com.ruoyi.approval.domain.ApprovalReviewOpinion> selectProjectOpinions(Long projectId, String stage) {
            return java.util.List.of();
        }

        @Override
        public com.ruoyi.approval.domain.vo.ManagementProjectDetailVo selectManagementProjectDetail(Long projectId) {
            return null;
        }

        @Override
        public void claimTask(String taskId) {
        }

        @Override
        public TableDataInfo selectTodoTasks(ApprovalTaskQueryBo queryBo) {
            this.todoQuery = queryBo;
            return todoResult;
        }

        @Override
        public TableDataInfo selectClaimTasks(ApprovalTaskQueryBo queryBo) {
            return null;
        }

        @Override
        public TableDataInfo selectDoneTasks(ApprovalTaskQueryBo queryBo) {
            return null;
        }
    }
}
