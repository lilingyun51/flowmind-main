package com.ruoyi.approval.service.impl;

import com.ruoyi.approval.constant.ApprovalWorkflowConstants;
import com.ruoyi.approval.domain.ApprovalNotice;
import com.ruoyi.approval.domain.ApprovalProject;
import com.ruoyi.approval.domain.bo.ApprovalDecisionBo;
import com.ruoyi.approval.domain.bo.ApprovalReviewSummaryBo;
import com.ruoyi.approval.domain.bo.ApprovalSubmitProjectBo;
import com.ruoyi.approval.domain.bo.ApprovalStartExpertReviewBo;
import com.ruoyi.approval.domain.vo.ApprovalRuntimeTaskVo;
import com.ruoyi.approval.feign.RemoteFlowableService;
import com.ruoyi.approval.mapper.ApprovalNoticeMapper;
import com.ruoyi.approval.mapper.ApprovalProjectMapper;
import com.ruoyi.approval.mapper.ApprovalReviewOpinionMapper;
import com.ruoyi.approval.mapper.ApprovalWorkflowMapper;
import com.ruoyi.common.core.context.SecurityContextHolder;
import com.ruoyi.common.core.constant.UserConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.system.api.RemoteUserService;
import com.ruoyi.system.api.domain.SysRole;
import com.ruoyi.system.api.domain.SysUser;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.SimpleTransactionStatus;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentCaptor.forClass;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ApprovalWorkflowServiceImplTest {

    private final ApprovalProjectMapper projectMapper = mock(ApprovalProjectMapper.class);
    private final ApprovalReviewOpinionMapper reviewOpinionMapper = mock(ApprovalReviewOpinionMapper.class);
    private final ApprovalNoticeMapper noticeMapper = mock(ApprovalNoticeMapper.class);
    private final ApprovalWorkflowMapper workflowMapper = mock(ApprovalWorkflowMapper.class);
    private final RemoteFlowableService remoteFlowableService = mock(RemoteFlowableService.class);
    private final RemoteUserService remoteUserService = mock(RemoteUserService.class);
    private final PlatformTransactionManager transactionManager = mock(PlatformTransactionManager.class);
    private final ApprovalWorkflowServiceImpl service = new ApprovalWorkflowServiceImpl(
            projectMapper,
            reviewOpinionMapper,
            noticeMapper,
            workflowMapper,
            remoteFlowableService,
            remoteUserService,
            transactionManager);

    @BeforeEach
    void setUpTransactionManager() {
        when(transactionManager.getTransaction(any())).thenReturn(new SimpleTransactionStatus());
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.remove();
    }

    @Test
    void submitProjectWaitsBrieflyForGeneratedManagementTaskBeforeUpdatingProject() {
        SecurityContextHolder.setUserId("101");
        SecurityContextHolder.setUserName("DigitProj-ConsUnit");
        ApprovalProject project = project(ApprovalWorkflowConstants.STATUS_DRAFT);
        project.setProjectCode("XM001");
        project.setProjectName("测试项目");
        project.setProcessInstanceId(null);
        when(projectMapper.selectProjectById(1L)).thenReturn(project);

        Map<String, Object> startData = new HashMap<>();
        startData.put("processInstanceId", "proc-1");
        when(remoteFlowableService.startByKey(eq(ApprovalWorkflowConstants.PROCESS_KEY), org.mockito.ArgumentMatchers.anyMap()))
                .thenReturn(R.ok(startData));
        when(workflowMapper.selectCurrentTaskByProcessInstanceId("proc-1"))
                .thenReturn(null, runtimeTask("task-management-1", "proc-1"));

        service.submitProject(1L, new ApprovalSubmitProjectBo());

        verify(projectMapper).updateProjectWorkflow(
                eq(1L),
                eq(ApprovalWorkflowConstants.STATUS_SUBMITTED),
                eq(ApprovalWorkflowConstants.STATUS_SUBMITTED),
                eq("proc-1"),
                eq("task-management-1"),
                eq("DigitProj-ConsUnit"));
    }

    @Test
    void startExpertReviewRejectsRepeatedUnfinishedStage() {
        ApprovalProject project = project(ApprovalWorkflowConstants.STATUS_FEASIBILITY_REVIEW);
        project.setCurrentTaskId("summary-task-1");
        when(projectMapper.selectProjectById(1L)).thenReturn(project);
        when(workflowMapper.selectRuntimeTaskById("summary-task-1"))
                .thenReturn(runtimeTask("summary-task-1", "proc-1", "summary_feasibility"));

        assertThrows(ServiceException.class, () -> service.startExpertReview(1L, startBo(ApprovalWorkflowConstants.STAGE_FEASIBILITY, 102L)));

        verifyNoInteractions(remoteUserService, remoteFlowableService);
    }

    @Test
    void startExpertReviewAllowsRestartAfterReturnedStageCorrection() {
        SecurityContextHolder.setUserName("system");
        ApprovalProject project = project(ApprovalWorkflowConstants.STATUS_FEASIBILITY_REVIEW);
        project.setCurrentTaskId("restart-task-1");
        when(projectMapper.selectProjectById(1L)).thenReturn(project);
        when(workflowMapper.selectRuntimeTaskById("restart-task-1"))
                .thenReturn(runtimeTask("restart-task-1", "proc-1", "start_feasibility_review"));
        when(workflowMapper.selectRuntimeTaskById("task-1"))
                .thenReturn(runtimeTask("task-1", "proc-1", "start_feasibility_review"));
        when(workflowMapper.selectCurrentTaskAfterCompleted("proc-1", "task-1"))
                .thenReturn(runtimeTask("expert-task-1", "proc-1", "expert_feasibility_review"));
        when(remoteUserService.getUserInfoByUserId(anyLong(), anyString()))
                .thenReturn(R.ok(userWithRole(ApprovalWorkflowConstants.ROLE_EXPERT)));
        when(remoteFlowableService.complete(any())).thenReturn(R.ok());

        service.startExpertReview(1L, startBo(ApprovalWorkflowConstants.STAGE_FEASIBILITY, 102L));

        verify(remoteFlowableService).complete(any());
        verify(projectMapper).updateProjectStatus(
                eq(1L),
                eq(ApprovalWorkflowConstants.STATUS_FEASIBILITY_REVIEW),
                eq(ApprovalWorkflowConstants.STATUS_FEASIBILITY_REVIEW),
                eq("expert-task-1"),
                eq(null),
                anyString(),
                eq("system"));
    }

    @Test
    void startExpertReviewRejectsUserWithoutExpertRole() {
        when(projectMapper.selectProjectById(1L)).thenReturn(project(ApprovalWorkflowConstants.STATUS_SUBMITTED));
        when(remoteUserService.getUserInfoByUserId(anyLong(), anyString())).thenReturn(R.ok(userWithRole("DigitProj-ConsUnit")));

        assertThrows(ServiceException.class, () -> service.startExpertReview(1L, startBo(ApprovalWorkflowConstants.STAGE_FEASIBILITY, 101L)));

        verifyNoInteractions(workflowMapper, remoteFlowableService);
    }

    @Test
    void submitReviewSummaryCreatesReturnBusinessNoticeTypeWithoutChangingProjectStatus() {
        SecurityContextHolder.setUserName("DigitProj-Management");
        ApprovalProject project = project(ApprovalWorkflowConstants.STATUS_FEASIBILITY_REVIEW);
        project.setApplicantUserId(101L);
        project.setApplicantUserName("DigitProj-ConsUnit");
        project.setProjectName("Project A");
        when(projectMapper.selectProjectById(1L)).thenReturn(project);
        when(workflowMapper.selectRuntimeTaskById("summary-task-1")).thenReturn(runtimeTask("summary-task-1", "proc-1"));
        when(remoteFlowableService.complete(any())).thenReturn(R.ok());

        ApprovalReviewSummaryBo bo = new ApprovalReviewSummaryBo();
        bo.setTaskId("summary-task-1");
        bo.setStage(ApprovalWorkflowConstants.STAGE_FEASIBILITY);
        bo.setResult(ApprovalWorkflowConstants.RESULT_RETURN);
        bo.setComment("退回修改");

        service.submitReviewSummary(1L, bo);

        verify(projectMapper).updateProjectStatus(
                eq(1L),
                eq(ApprovalWorkflowConstants.STATUS_FEASIBILITY_RETURNED),
                eq(ApprovalWorkflowConstants.STAGE_FEASIBILITY + "_SUMMARY_" + ApprovalWorkflowConstants.RESULT_RETURN),
                any(),
                eq(ApprovalWorkflowConstants.RESULT_RETURN),
                eq("退回修改"),
                eq("DigitProj-Management"));
        var noticeCaptor = forClass(ApprovalNotice.class);
        verify(noticeMapper).insertNotice(noticeCaptor.capture());
        assertEquals(ApprovalWorkflowConstants.RESULT_RETURN, noticeCaptor.getValue().getNoticeType());
    }

    @Test
    void submitDecisionCreatesDecisionBusinessNoticeType() {
        assertDecisionNoticeType(ApprovalWorkflowConstants.DECISION_APPROVE, ApprovalWorkflowConstants.STATUS_APPROVED);
        assertDecisionNoticeType(ApprovalWorkflowConstants.DECISION_SUSPEND, ApprovalWorkflowConstants.STATUS_SUSPENDED);
        assertDecisionNoticeType(ApprovalWorkflowConstants.DECISION_TERMINATE, ApprovalWorkflowConstants.STATUS_TERMINATED);
    }

    private ApprovalProject project(String status) {
        ApprovalProject project = new ApprovalProject();
        project.setProjectId(1L);
        project.setProcessInstanceId("proc-1");
        project.setStatus(status);
        return project;
    }

    private void assertDecisionNoticeType(String decision, String expectedNoticeType) {
        ApprovalProjectMapper projectMapper = mock(ApprovalProjectMapper.class);
        ApprovalReviewOpinionMapper reviewOpinionMapper = mock(ApprovalReviewOpinionMapper.class);
        ApprovalNoticeMapper noticeMapper = mock(ApprovalNoticeMapper.class);
        ApprovalWorkflowMapper workflowMapper = mock(ApprovalWorkflowMapper.class);
        RemoteFlowableService remoteFlowableService = mock(RemoteFlowableService.class);
        ApprovalWorkflowServiceImpl service = new ApprovalWorkflowServiceImpl(
                projectMapper,
                reviewOpinionMapper,
                noticeMapper,
                workflowMapper,
                remoteFlowableService,
                remoteUserService,
                transactionManager);

        SecurityContextHolder.setUserName("DigitProj-Management");
        ApprovalProject project = project(ApprovalWorkflowConstants.STATUS_DESIGN_REVIEW);
        project.setApplicantUserId(101L);
        project.setApplicantUserName("DigitProj-ConsUnit");
        when(projectMapper.selectProjectById(1L)).thenReturn(project);
        when(workflowMapper.selectRuntimeTaskById("decision-task-" + decision)).thenReturn(runtimeTask("decision-task-" + decision, "proc-1"));
        when(remoteFlowableService.complete(any())).thenReturn(R.ok());

        ApprovalDecisionBo bo = new ApprovalDecisionBo();
        bo.setTaskId("decision-task-" + decision);
        bo.setDecision(decision);

        service.submitDecision(1L, bo);

        var noticeCaptor = forClass(ApprovalNotice.class);
        verify(noticeMapper).insertNotice(noticeCaptor.capture());
        assertEquals(expectedNoticeType, noticeCaptor.getValue().getNoticeType());
    }

    private ApprovalRuntimeTaskVo runtimeTask(String taskId, String processInstanceId) {
        ApprovalRuntimeTaskVo task = new ApprovalRuntimeTaskVo();
        task.setTaskId(taskId);
        task.setProcessInstanceId(processInstanceId);
        task.setTaskDefKey("management_accept");
        return task;
    }

    private ApprovalRuntimeTaskVo runtimeTask(String taskId, String processInstanceId, String taskDefKey) {
        ApprovalRuntimeTaskVo task = new ApprovalRuntimeTaskVo();
        task.setTaskId(taskId);
        task.setProcessInstanceId(processInstanceId);
        task.setTaskDefKey(taskDefKey);
        return task;
    }

    private ApprovalStartExpertReviewBo startBo(String stage, Long expertUserId) {
        ApprovalStartExpertReviewBo bo = new ApprovalStartExpertReviewBo();
        bo.setTaskId("task-1");
        bo.setStage(stage);
        bo.setExpertUserIds(Collections.singletonList(expertUserId));
        bo.setComment("发起评审");
        return bo;
    }

    private SysUser userWithRole(String roleKey) {
        SysUser user = new SysUser();
        user.setUserId(101L);
        user.setStatus(UserConstants.NORMAL);
        user.setDelFlag(UserConstants.NORMAL);

        SysRole role = new SysRole();
        role.setRoleKey(roleKey);
        role.setStatus(UserConstants.ROLE_NORMAL);
        user.setRoles(Collections.singletonList(role));
        return user;
    }
}
