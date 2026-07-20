package com.ruoyi.approval.service.impl;

import com.ruoyi.approval.constant.ApprovalWorkflowConstants;
import com.ruoyi.approval.domain.ApprovalProject;
import com.ruoyi.approval.domain.ApprovalReviewOpinion;
import com.ruoyi.approval.domain.bo.*;
import com.ruoyi.approval.domain.vo.ApprovalRuntimeTaskVo;
import com.ruoyi.approval.domain.vo.ApprovalWorkflowStartVo;
import com.ruoyi.approval.feign.ApprovalFlowableQuery;
import com.ruoyi.approval.feign.ApprovalFlowableTaskBo;
import com.ruoyi.approval.feign.RemoteFlowableService;
import com.ruoyi.approval.mapper.ApprovalProjectMapper;
import com.ruoyi.approval.mapper.ApprovalReviewOpinionMapper;
import com.ruoyi.approval.mapper.ApprovalWorkflowMapper;
import com.ruoyi.approval.service.IApprovalWorkflowService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.security.utils.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Service
public class ApprovalWorkflowServiceImpl implements IApprovalWorkflowService {
    private final ApprovalProjectMapper projectMapper;
    private final ApprovalReviewOpinionMapper reviewOpinionMapper;
    private final ApprovalWorkflowMapper workflowMapper;
    private final RemoteFlowableService remoteFlowableService;

    public ApprovalWorkflowServiceImpl(ApprovalProjectMapper projectMapper,
                                       ApprovalReviewOpinionMapper reviewOpinionMapper,
                                       ApprovalWorkflowMapper workflowMapper,
                                       RemoteFlowableService remoteFlowableService) {
        this.projectMapper = projectMapper;
        this.reviewOpinionMapper = reviewOpinionMapper;
        this.workflowMapper = workflowMapper;
        this.remoteFlowableService = remoteFlowableService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ApprovalWorkflowStartVo submitProject(Long projectId, ApprovalSubmitProjectBo bo) {
        ApprovalProject project = requireProject(projectId);
        if (StringUtils.isNotBlank(project.getProcessInstanceId())) {
            throw new ServiceException("项目已启动流程，不能重复提交");
        }

        Map<String, Object> variables = new HashMap<>();
        variables.put(ApprovalWorkflowConstants.VAR_PROJECT_ID, project.getProjectId());
        variables.put(ApprovalWorkflowConstants.VAR_PROJECT_CODE, project.getProjectCode());
        variables.put(ApprovalWorkflowConstants.VAR_PROJECT_NAME, project.getProjectName());
        variables.put(ApprovalWorkflowConstants.VAR_INITIATOR, String.valueOf(SecurityUtils.getUserId()));

        R<Map<String, Object>> startResult = remoteFlowableService.startByKey(ApprovalWorkflowConstants.PROCESS_KEY, variables);
        assertRemoteSuccess(startResult, "启动项目立项流程失败");

        String processInstanceId = String.valueOf(startResult.getData().get("processInstanceId"));
        ApprovalRuntimeTaskVo currentTask = waitForCurrentTask(processInstanceId, null);
        String currentTaskId = currentTask == null ? null : currentTask.getTaskId();

        projectMapper.updateProjectWorkflow(projectId,
                ApprovalWorkflowConstants.STATUS_SUBMITTED,
                ApprovalWorkflowConstants.STATUS_SUBMITTED,
                processInstanceId,
                currentTaskId,
                currentUsername());

        ApprovalWorkflowStartVo vo = new ApprovalWorkflowStartVo();
        vo.setProjectId(projectId);
        vo.setProcessInstanceId(processInstanceId);
        vo.setCurrentTaskId(currentTaskId);
        vo.setStatus(ApprovalWorkflowConstants.STATUS_SUBMITTED);
        vo.setStage(ApprovalWorkflowConstants.STATUS_SUBMITTED);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void acceptProject(Long projectId, ApprovalAcceptBo bo) {
        ApprovalProject project = requireProject(projectId);
        requireText(bo.getTaskId(), "任务ID不能为空");
        requireText(bo.getAcceptResult(), "受理结果不能为空");

        Map<String, Object> variables = new HashMap<>();
        variables.put(ApprovalWorkflowConstants.VAR_ACCEPT_RESULT, bo.getAcceptResult());
        complete(project, bo.getTaskId(), bo.getComment(), variables);

        String status = ApprovalWorkflowConstants.RESULT_RETURN.equals(bo.getAcceptResult())
                ? ApprovalWorkflowConstants.STATUS_FEASIBILITY_RETURNED
                : ApprovalWorkflowConstants.STATUS_SUBMITTED;
        String stage = ApprovalWorkflowConstants.RESULT_RETURN.equals(bo.getAcceptResult())
                ? "ACCEPT_RETURNED"
                : "ACCEPT_PASSED";
        updateProjectAfterFlow(projectId, project.getProcessInstanceId(), status, stage, bo.getAcceptResult(), bo.getComment(), bo.getTaskId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void startExpertReview(Long projectId, ApprovalStartExpertReviewBo bo) {
        ApprovalProject project = requireProject(projectId);
        requireText(bo.getTaskId(), "任务ID不能为空");
        requireText(bo.getStage(), "评审阶段不能为空");
        if (bo.getExpertUserIds() == null || bo.getExpertUserIds().isEmpty()) {
            throw new ServiceException("专家列表不能为空");
        }

        Map<String, Object> variables = new HashMap<>();
        variables.put(ApprovalWorkflowConstants.VAR_REVIEW_STAGE, bo.getStage());
        variables.put(ApprovalWorkflowConstants.VAR_EXPERT_USER_IDS, bo.getExpertUserIds());
        complete(project, bo.getTaskId(), bo.getComment(), variables);

        String status = ApprovalWorkflowConstants.STAGE_DESIGN.equals(bo.getStage())
                ? ApprovalWorkflowConstants.STATUS_DESIGN_REVIEW
                : ApprovalWorkflowConstants.STATUS_FEASIBILITY_REVIEW;
        updateProjectAfterFlow(projectId, project.getProcessInstanceId(), status, status, null, bo.getComment(), bo.getTaskId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitExpertOpinion(ApprovalSubmitExpertOpinionBo bo) {
        ApprovalProject project = requireProject(bo.getProjectId());
        requireText(bo.getTaskId(), "任务ID不能为空");
        requireText(bo.getStage(), "评审阶段不能为空");

        ApprovalReviewOpinion opinion = new ApprovalReviewOpinion();
        Date now = new Date();
        opinion.setProjectId(bo.getProjectId());
        opinion.setTaskId(bo.getTaskId());
        opinion.setProcessInstanceId(project.getProcessInstanceId());
        opinion.setStage(bo.getStage());
        opinion.setExpertUserId(SecurityUtils.getUserId());
        opinion.setExpertUserName(currentUsername());
        opinion.setOpinionResult(bo.getOpinionResult());
        opinion.setOpinionContent(bo.getOpinionContent());
        opinion.setSubmittedTime(now);
        opinion.setCreateBy(currentUsername());
        opinion.setCreateTime(now);
        opinion.setUpdateBy(currentUsername());
        opinion.setUpdateTime(now);
        reviewOpinionMapper.insertReviewOpinion(opinion);

        complete(project, bo.getTaskId(), bo.getOpinionContent(), null);
        updateProjectAfterFlow(bo.getProjectId(), project.getProcessInstanceId(), project.getStatus(), project.getStage(), bo.getOpinionResult(), bo.getOpinionContent(), bo.getTaskId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitReviewSummary(Long projectId, ApprovalReviewSummaryBo bo) {
        ApprovalProject project = requireProject(projectId);
        requireText(bo.getTaskId(), "任务ID不能为空");
        requireText(bo.getStage(), "评审阶段不能为空");
        requireText(bo.getResult(), "汇总结果不能为空");

        Map<String, Object> variables = new HashMap<>();
        String resultVariable = ApprovalWorkflowConstants.STAGE_DESIGN.equals(bo.getStage())
                ? ApprovalWorkflowConstants.VAR_DESIGN_RESULT
                : ApprovalWorkflowConstants.VAR_FEASIBILITY_RESULT;
        variables.put(resultVariable, bo.getResult());
        complete(project, bo.getTaskId(), bo.getComment(), variables);

        String status;
        if (ApprovalWorkflowConstants.STAGE_DESIGN.equals(bo.getStage())) {
            status = ApprovalWorkflowConstants.RESULT_RETURN.equals(bo.getResult())
                    ? ApprovalWorkflowConstants.STATUS_DESIGN_RETURNED
                    : ApprovalWorkflowConstants.STATUS_DESIGN_REVIEW;
        } else {
            status = ApprovalWorkflowConstants.RESULT_RETURN.equals(bo.getResult())
                    ? ApprovalWorkflowConstants.STATUS_FEASIBILITY_RETURNED
                    : ApprovalWorkflowConstants.STATUS_FEASIBILITY_REVIEW;
        }
        String stage = bo.getStage() + "_SUMMARY_" + bo.getResult();
        updateProjectAfterFlow(projectId, project.getProcessInstanceId(), status, stage, bo.getResult(), bo.getComment(), bo.getTaskId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitCorrection(Long projectId, ApprovalCorrectionBo bo) {
        ApprovalProject project = requireProject(projectId);
        requireText(bo.getTaskId(), "任务ID不能为空");
        requireText(bo.getStage(), "补正阶段不能为空");
        complete(project, bo.getTaskId(), bo.getComment(), null);

        String status;
        if (ApprovalWorkflowConstants.STAGE_DESIGN.equals(bo.getStage())) {
            status = ApprovalWorkflowConstants.STATUS_DESIGN_REVIEW;
        } else if (ApprovalWorkflowConstants.STAGE_FEASIBILITY.equals(bo.getStage())) {
            status = ApprovalWorkflowConstants.STATUS_FEASIBILITY_REVIEW;
        } else {
            status = ApprovalWorkflowConstants.STATUS_SUBMITTED;
        }
        updateProjectAfterFlow(projectId, project.getProcessInstanceId(), status, bo.getStage() + "_CORRECTED", null, bo.getComment(), bo.getTaskId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitDecision(Long projectId, ApprovalDecisionBo bo) {
        ApprovalProject project = requireProject(projectId);
        requireText(bo.getTaskId(), "任务ID不能为空");
        requireText(bo.getDecision(), "决策结果不能为空");

        Map<String, Object> variables = new HashMap<>();
        variables.put(ApprovalWorkflowConstants.VAR_DECISION, bo.getDecision());
        complete(project, bo.getTaskId(), bo.getComment(), variables);

        String status = decisionToStatus(bo.getDecision());
        updateProjectAfterFlow(projectId, project.getProcessInstanceId(), status, ApprovalWorkflowConstants.STAGE_FINAL_DECISION, bo.getDecision(), bo.getComment(), bo.getTaskId());
    }

    @Override
    public void claimTask(String taskId) {
        requireText(taskId, "任务ID不能为空");
        ApprovalFlowableTaskBo taskBo = new ApprovalFlowableTaskBo();
        taskBo.setTaskId(taskId);
        R<Void> result = remoteFlowableService.claim(taskBo);
        assertRemoteSuccess(result, "签收任务失败");
    }

    @Override
    public TableDataInfo selectTodoTasks(ApprovalTaskQueryBo queryBo) {
        return remoteFlowableService.todoList(toFlowableQuery(queryBo));
    }

    @Override
    public TableDataInfo selectClaimTasks(ApprovalTaskQueryBo queryBo) {
        return remoteFlowableService.claimList(toFlowableQuery(queryBo));
    }

    @Override
    public TableDataInfo selectDoneTasks(ApprovalTaskQueryBo queryBo) {
        return remoteFlowableService.finishedList(toFlowableQuery(queryBo));
    }

    private void complete(ApprovalProject project, String taskId, String comment, Map<String, Object> variables) {
        ApprovalRuntimeTaskVo task = workflowMapper.selectRuntimeTaskById(taskId);
        if (task == null) {
            throw new ServiceException("当前任务不存在或已办理");
        }
        if (!task.getProcessInstanceId().equals(project.getProcessInstanceId())) {
            throw new ServiceException("任务不属于当前项目流程");
        }

        ApprovalFlowableTaskBo taskBo = new ApprovalFlowableTaskBo();
        taskBo.setTaskId(taskId);
        taskBo.setProcInsId(project.getProcessInstanceId());
        taskBo.setComment(comment);
        taskBo.setVariables(variables);
        R<Void> result = remoteFlowableService.complete(taskBo);
        assertRemoteSuccess(result, "办理任务失败");
    }

    private void updateProjectAfterFlow(Long projectId, String processInstanceId, String status, String stage, String result, String comment, String completedTaskId) {
        ApprovalRuntimeTaskVo currentTask = waitForCurrentTask(processInstanceId, completedTaskId);
        String currentTaskId = isTerminalStatus(status) ? null : currentTask == null ? null : currentTask.getTaskId();
        projectMapper.updateProjectStatus(projectId, status, stage, currentTaskId, result, comment, currentUsername());
    }

    private ApprovalRuntimeTaskVo waitForCurrentTask(String processInstanceId, String completedTaskId) {
        ApprovalRuntimeTaskVo currentTask = null;
        for (int i = 0; i < 5; i++) {
            currentTask = StringUtils.isBlank(completedTaskId)
                    ? workflowMapper.selectCurrentTaskByProcessInstanceId(processInstanceId)
                    : workflowMapper.selectCurrentTaskAfterCompleted(processInstanceId, completedTaskId);
            if (currentTask != null) {
                return currentTask;
            }
            try {
                Thread.sleep(100L);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return null;
            }
        }
        return currentTask;
    }

    private boolean isTerminalStatus(String status) {
        return ApprovalWorkflowConstants.STATUS_APPROVED.equals(status)
                || ApprovalWorkflowConstants.STATUS_SUSPENDED.equals(status)
                || ApprovalWorkflowConstants.STATUS_TERMINATED.equals(status);
    }

    private ApprovalProject requireProject(Long projectId) {
        if (projectId == null) {
            throw new ServiceException("项目ID不能为空");
        }
        ApprovalProject project = projectMapper.selectProjectById(projectId);
        if (project == null) {
            throw new ServiceException("项目不存在或已删除");
        }
        return project;
    }

    private void requireText(String value, String message) {
        if (StringUtils.isBlank(value)) {
            throw new ServiceException(message);
        }
    }

    private void assertRemoteSuccess(R<?> result, String message) {
        if (result == null || R.isError(result)) {
            throw new ServiceException(result == null || StringUtils.isBlank(result.getMsg()) ? message : result.getMsg());
        }
    }

    private String decisionToStatus(String decision) {
        if (ApprovalWorkflowConstants.DECISION_APPROVE.equals(decision)) {
            return ApprovalWorkflowConstants.STATUS_APPROVED;
        }
        if (ApprovalWorkflowConstants.DECISION_SUSPEND.equals(decision)) {
            return ApprovalWorkflowConstants.STATUS_SUSPENDED;
        }
        if (ApprovalWorkflowConstants.DECISION_TERMINATE.equals(decision)) {
            return ApprovalWorkflowConstants.STATUS_TERMINATED;
        }
        throw new ServiceException("不支持的决策结果：" + decision);
    }

    private ApprovalFlowableQuery toFlowableQuery(ApprovalTaskQueryBo queryBo) {
        ApprovalFlowableQuery query = new ApprovalFlowableQuery();
        if (queryBo == null) {
            query.setPageNum(1);
            query.setPageSize(10);
            query.setCategory("approval_project");
            return query;
        }
        query.setPageNum(queryBo.getPageNum());
        query.setPageSize(queryBo.getPageSize());
        query.setProcessName(queryBo.getProcessName());
        query.setCategory(StringUtils.isBlank(queryBo.getCategory()) ? "approval_project" : queryBo.getCategory());
        return query;
    }

    private String currentUsername() {
        return StringUtils.defaultIfBlank(SecurityUtils.getUsername(), "system");
    }
}
