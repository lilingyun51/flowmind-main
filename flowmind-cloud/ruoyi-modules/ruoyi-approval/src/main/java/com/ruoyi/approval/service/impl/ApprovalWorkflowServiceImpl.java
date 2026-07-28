package com.ruoyi.approval.service.impl;

import com.ruoyi.approval.constant.ApprovalWorkflowConstants;
import com.ruoyi.approval.domain.ApprovalNotice;
import com.ruoyi.approval.domain.ApprovalProject;
import com.ruoyi.approval.domain.ApprovalProjectMaterial;
import com.ruoyi.approval.domain.ApprovalReviewOpinion;
import com.ruoyi.approval.domain.bo.*;
import com.ruoyi.approval.domain.vo.ApprovalRuntimeTaskVo;
import com.ruoyi.approval.domain.vo.ApprovalWorkflowStartVo;
import com.ruoyi.approval.domain.vo.ManagementProjectDetailVo;
import com.ruoyi.approval.feign.ApprovalFlowableQuery;
import com.ruoyi.approval.feign.ApprovalFlowableTaskBo;
import com.ruoyi.approval.feign.RemoteFlowableService;
import com.ruoyi.approval.mapper.ApprovalNoticeMapper;
import com.ruoyi.approval.mapper.ApprovalProjectMaterialMapper;
import com.ruoyi.approval.mapper.ApprovalProjectMapper;
import com.ruoyi.approval.mapper.ApprovalReviewOpinionMapper;
import com.ruoyi.approval.mapper.ApprovalWorkflowMapper;
import com.ruoyi.approval.service.IApprovalWorkflowService;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.constant.UserConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.system.api.RemoteUserService;
import com.ruoyi.system.api.domain.SysRole;
import com.ruoyi.system.api.domain.SysUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ApprovalWorkflowServiceImpl implements IApprovalWorkflowService {
    private static final int CURRENT_TASK_WAIT_ATTEMPTS = 5;
    private static final long CURRENT_TASK_WAIT_INTERVAL_MS = 100L;
    private static final String STAGE_FEASIBILITY_CORRECTED = "FEASIBILITY_CORRECTED";
    private static final String STAGE_DESIGN_CORRECTED = "DESIGN_CORRECTED";
    private static final String TASK_MANAGEMENT_ACCEPT = "management_accept";
    private static final String TASK_START_FEASIBILITY_REVIEW = "start_feasibility_review";
    private static final String TASK_START_DESIGN_REVIEW = "start_design_review";
    private static final String TASK_SUMMARY_FEASIBILITY = "summary_feasibility";
    private static final String TASK_SUMMARY_DESIGN = "summary_design";
    private static final String TASK_CONSTRUCTION_SUPPLEMENT = "construction_supplement";
    private static final String TASK_REVISE_FEASIBILITY = "revise_feasibility";
    private static final String TASK_REVISE_DESIGN = "revise_design";

    private final ApprovalProjectMapper projectMapper;
    private final ApprovalProjectMaterialMapper materialMapper;
    private final ApprovalReviewOpinionMapper reviewOpinionMapper;
    private final ApprovalNoticeMapper noticeMapper;
    private final ApprovalWorkflowMapper workflowMapper;
    private final RemoteFlowableService remoteFlowableService;
    private final RemoteUserService remoteUserService;
    private final TransactionTemplate currentTaskTransactionTemplate;

    public ApprovalWorkflowServiceImpl(ApprovalProjectMapper projectMapper,
                                       ApprovalProjectMaterialMapper materialMapper,
                                       ApprovalReviewOpinionMapper reviewOpinionMapper,
                                       ApprovalNoticeMapper noticeMapper,
                                       ApprovalWorkflowMapper workflowMapper,
                                       RemoteFlowableService remoteFlowableService,
                                       RemoteUserService remoteUserService,
                                       PlatformTransactionManager transactionManager) {
        this.projectMapper = projectMapper;
        this.materialMapper = materialMapper;
        this.reviewOpinionMapper = reviewOpinionMapper;
        this.noticeMapper = noticeMapper;
        this.workflowMapper = workflowMapper;
        this.remoteFlowableService = remoteFlowableService;
        this.remoteUserService = remoteUserService;
        this.currentTaskTransactionTemplate = new TransactionTemplate(transactionManager);
        this.currentTaskTransactionTemplate.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        this.currentTaskTransactionTemplate.setReadOnly(true);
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
        requireTaskDefKey(project, bo.getTaskId(), TASK_MANAGEMENT_ACCEPT);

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
        if (ApprovalWorkflowConstants.RESULT_RETURN.equals(bo.getAcceptResult())) {
            createProjectNotice(project, noticeTypeForStatus(status), noticeTitle(status), noticeContent(project, status, bo.getComment()));
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void startExpertReview(Long projectId, ApprovalStartExpertReviewBo bo) {
        ApprovalProject project = requireProject(projectId);
        requireText(bo.getTaskId(), "任务ID不能为空");
        requireText(bo.getStage(), "评审阶段不能为空");
        validateReviewStage(bo.getStage());

        String status = reviewStageToStatus(bo.getStage());
        if (isStageAlreadyInProgress(project, bo.getStage(), status)) {
            throw new ServiceException("当前阶段评审已发起，不能重复发起");
        }
        requireTaskDefKey(project, bo.getTaskId(), startReviewTaskKey(bo.getStage()));
        validateExpertUserIds(bo.getExpertUserIds());

        Map<String, Object> variables = new HashMap<>();
        variables.put(ApprovalWorkflowConstants.VAR_REVIEW_STAGE, bo.getStage());
        variables.put(ApprovalWorkflowConstants.VAR_EXPERT_USER_IDS, bo.getExpertUserIds());
        complete(project, bo.getTaskId(), bo.getComment(), variables);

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
        validateReviewStage(bo.getStage());
        requireTaskDefKey(project, bo.getTaskId(), summaryTaskKey(bo.getStage()));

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
        if (ApprovalWorkflowConstants.RESULT_RETURN.equals(bo.getResult())) {
            createProjectNotice(project, noticeTypeForStatus(status), noticeTitle(status), noticeContent(project, status, bo.getComment()));
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void returnProject(Long projectId, ApprovalReviewSummaryBo bo) {
        requireText(bo.getStage(), "review stage is required");
        bo.setResult(ApprovalWorkflowConstants.RESULT_RETURN);
        submitReviewSummary(projectId, bo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitCorrection(Long projectId, ApprovalCorrectionBo bo) {
        ApprovalProject project = requireProject(projectId);
        requireText(bo.getTaskId(), "任务ID不能为空");
        requireText(bo.getStage(), "补正阶段不能为空");
        requireTaskDefKey(project, bo.getTaskId(), correctionTaskKey(bo.getStage()));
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
        createProjectNotice(project, noticeTypeForStatus(status), noticeTitle(status), noticeContent(project, status, bo.getComment()));
    }

    @Override
    public List<ApprovalReviewOpinion> selectProjectOpinions(Long projectId, String stage) {
        requireProject(projectId);
        return reviewOpinionMapper.selectByProjectId(projectId, stage);
    }

    @Override
    public ManagementProjectDetailVo selectManagementProjectDetail(Long projectId) {
        ApprovalProject project = requireProject(projectId);
        List<ApprovalProjectMaterial> materials = materialMapper.selectMaterialsByProjectId(projectId);

        ManagementProjectDetailVo vo = new ManagementProjectDetailVo();
        vo.setProjectId(project.getProjectId());
        vo.setProjectCode(project.getProjectCode());
        vo.setProjectName(project.getProjectName());
        vo.setProjectType(project.getProjectType());
        vo.setConstructionUnitName(project.getConstructionUnitName());
        vo.setApplicantUserName(project.getApplicantUserName());
        vo.setStatus(project.getStatus());
        vo.setStage(project.getStage());
        vo.setApprovalResult(project.getApprovalResult());
        vo.setApprovalComment(project.getApprovalComment());
        vo.setRemark(project.getRemark());
        vo.setCreateTime(project.getCreateTime());
        vo.setMaterials(materials);

        String resubmitStage = resubmitStageOf(project.getStage());
        if (StringUtils.isNotBlank(resubmitStage)) {
            vo.setResubmitFlag(Boolean.TRUE);
            vo.setResubmitStage(resubmitStage);
            vo.setResubmitStageName(resubmitStageName(resubmitStage));
            vo.setCorrectionComment(project.getApprovalComment());
            List<ApprovalReviewOpinion> opinions = reviewOpinionMapper.selectByProjectId(projectId, resubmitStage);
            vo.setReturnOpinions(opinions == null ? null : opinions.stream()
                    .filter(opinion -> opinion != null && ApprovalWorkflowConstants.RESULT_RETURN.equals(opinion.getOpinionResult()))
                    .collect(Collectors.toList()));
        }
        return vo;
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
        for (int i = 0; i < CURRENT_TASK_WAIT_ATTEMPTS; i++) {
            currentTask = currentTaskTransactionTemplate.execute(status -> StringUtils.isBlank(completedTaskId)
                    ? workflowMapper.selectCurrentTaskByProcessInstanceId(processInstanceId)
                    : workflowMapper.selectCurrentTaskAfterCompleted(processInstanceId, completedTaskId));
            if (currentTask != null) {
                return currentTask;
            }
            try {
                Thread.sleep(CURRENT_TASK_WAIT_INTERVAL_MS);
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

    private void validateReviewStage(String stage) {
        if (!ApprovalWorkflowConstants.STAGE_FEASIBILITY.equals(stage)
                && !ApprovalWorkflowConstants.STAGE_DESIGN.equals(stage)) {
            throw new ServiceException("不支持的评审阶段：" + stage);
        }
    }

    private String reviewStageToStatus(String stage) {
        return ApprovalWorkflowConstants.STAGE_DESIGN.equals(stage)
                ? ApprovalWorkflowConstants.STATUS_DESIGN_REVIEW
                : ApprovalWorkflowConstants.STATUS_FEASIBILITY_REVIEW;
    }

    private String resubmitStageOf(String stage) {
        if (STAGE_FEASIBILITY_CORRECTED.equals(stage)) {
            return ApprovalWorkflowConstants.STAGE_FEASIBILITY;
        }
        if (STAGE_DESIGN_CORRECTED.equals(stage)) {
            return ApprovalWorkflowConstants.STAGE_DESIGN;
        }
        return null;
    }

    private String resubmitStageName(String stage) {
        return ApprovalWorkflowConstants.STAGE_DESIGN.equals(stage) ? "初设补正" : "可研补正";
    }

    private void requireTaskDefKey(ApprovalProject project, String taskId, String expectedTaskDefKey) {
        ApprovalRuntimeTaskVo task = workflowMapper.selectRuntimeTaskById(taskId);
        if (task == null) {
            throw new ServiceException("当前任务不存在或已办理");
        }
        if (!task.getProcessInstanceId().equals(project.getProcessInstanceId())) {
            throw new ServiceException("任务不属于当前项目流程");
        }
        if (!expectedTaskDefKey.equals(task.getTaskDefKey())) {
            throw new ServiceException("当前任务节点与操作不匹配");
        }
    }

    private String startReviewTaskKey(String stage) {
        return ApprovalWorkflowConstants.STAGE_DESIGN.equals(stage)
                ? TASK_START_DESIGN_REVIEW
                : TASK_START_FEASIBILITY_REVIEW;
    }

    private String summaryTaskKey(String stage) {
        return ApprovalWorkflowConstants.STAGE_DESIGN.equals(stage)
                ? TASK_SUMMARY_DESIGN
                : TASK_SUMMARY_FEASIBILITY;
    }

    private String correctionTaskKey(String stage) {
        if (ApprovalWorkflowConstants.STAGE_DESIGN.equals(stage)) {
            return TASK_REVISE_DESIGN;
        }
        if (ApprovalWorkflowConstants.STAGE_FEASIBILITY.equals(stage)) {
            return TASK_REVISE_FEASIBILITY;
        }
        return TASK_CONSTRUCTION_SUPPLEMENT;
    }

    private boolean isStageAlreadyInProgress(ApprovalProject project, String stage, String targetStatus) {
        if (!targetStatus.equals(project.getStatus())) {
            return false;
        }
        if (StringUtils.isBlank(project.getCurrentTaskId())) {
            return false;
        }
        ApprovalRuntimeTaskVo currentTask = workflowMapper.selectRuntimeTaskById(project.getCurrentTaskId());
        if (currentTask == null || StringUtils.isBlank(currentTask.getTaskDefKey())) {
            return false;
        }
        if (ApprovalWorkflowConstants.STAGE_FEASIBILITY.equals(stage)) {
            return "expert_feasibility_review".equals(currentTask.getTaskDefKey())
                    || "summary_feasibility".equals(currentTask.getTaskDefKey());
        }
        if (ApprovalWorkflowConstants.STAGE_DESIGN.equals(stage)) {
            return "expert_design_review".equals(currentTask.getTaskDefKey())
                    || "summary_design".equals(currentTask.getTaskDefKey());
        }
        return false;
    }

    private void validateExpertUserIds(List<Long> expertUserIds) {
        if (expertUserIds == null || expertUserIds.isEmpty()) {
            throw new ServiceException("专家列表不能为空");
        }

        Set<Long> distinctUserIds = new HashSet<>();
        for (Long expertUserId : expertUserIds) {
            if (expertUserId == null) {
                throw new ServiceException("专家用户ID不能为空");
            }
            if (!distinctUserIds.add(expertUserId)) {
                throw new ServiceException("专家列表不能包含重复用户：" + expertUserId);
            }
            validateExpertUser(expertUserId);
        }
    }

    private void validateExpertUser(Long expertUserId) {
        R<SysUser> userResult = remoteUserService.getUserInfoByUserId(expertUserId, SecurityConstants.INNER);
        if (userResult == null || R.isError(userResult) || userResult.getData() == null) {
            throw new ServiceException("专家用户不存在：" + expertUserId);
        }

        SysUser user = userResult.getData();
        if (!UserConstants.NORMAL.equals(user.getStatus()) || !UserConstants.NORMAL.equals(user.getDelFlag())) {
            throw new ServiceException("专家用户不可用：" + expertUserId);
        }

        List<SysRole> roles = user.getRoles();
        if (roles == null || roles.stream().noneMatch(this::isExpertRole)) {
            throw new ServiceException("所选用户不是专家角色：" + expertUserId);
        }
    }

    private boolean isExpertRole(SysRole role) {
        return role != null
                && ApprovalWorkflowConstants.ROLE_EXPERT.equals(role.getRoleKey())
                && UserConstants.ROLE_NORMAL.equals(role.getStatus());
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

    private void createProjectNotice(ApprovalProject project, String noticeType, String title, String content) {
        if (project.getApplicantUserId() == null) {
            return;
        }
        ApprovalNotice notice = new ApprovalNotice();
        notice.setProjectId(project.getProjectId());
        notice.setReceiverUserId(project.getApplicantUserId());
        notice.setReceiverUserName(StringUtils.defaultIfBlank(project.getApplicantUserName(), project.getConstructionUnitName()));
        notice.setNoticeType(noticeType);
        notice.setNoticeTitle(title);
        notice.setNoticeContent(content);
        notice.setReadStatus("0");
        notice.setCreateBy(currentUsername());
        notice.setCreateTime(new Date());
        noticeMapper.insertNotice(notice);
    }

    private String noticeTypeForStatus(String status) {
        if (ApprovalWorkflowConstants.STATUS_FEASIBILITY_RETURNED.equals(status)
                || ApprovalWorkflowConstants.STATUS_DESIGN_RETURNED.equals(status)) {
            return ApprovalWorkflowConstants.RESULT_RETURN;
        }
        if (ApprovalWorkflowConstants.STATUS_APPROVED.equals(status)
                || ApprovalWorkflowConstants.STATUS_SUSPENDED.equals(status)
                || ApprovalWorkflowConstants.STATUS_TERMINATED.equals(status)) {
            return status;
        }
        throw new ServiceException("Unsupported notice status: " + status);
    }

    private String noticeTitle(String status) {
        if (ApprovalWorkflowConstants.STATUS_APPROVED.equals(status)) {
            return "项目已同意立项";
        }
        if (ApprovalWorkflowConstants.STATUS_SUSPENDED.equals(status)) {
            return "项目已暂停";
        }
        if (ApprovalWorkflowConstants.STATUS_TERMINATED.equals(status)) {
            return "项目已终止";
        }
        if (ApprovalWorkflowConstants.STATUS_DESIGN_RETURNED.equals(status)) {
            return "初设评审已退回";
        }
        if (ApprovalWorkflowConstants.STATUS_FEASIBILITY_RETURNED.equals(status)) {
            return "可研评审已退回";
        }
        return "项目状态已更新";
    }

    private String noticeContent(ApprovalProject project, String status, String comment) {
        StringBuilder content = new StringBuilder();
        content.append("项目【")
                .append(StringUtils.defaultIfBlank(project.getProjectName(), String.valueOf(project.getProjectId())))
                .append("】状态已更新为 ")
                .append(status);
        if (StringUtils.isNotBlank(comment)) {
            content.append("，意见：").append(comment);
        }
        return content.toString();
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
