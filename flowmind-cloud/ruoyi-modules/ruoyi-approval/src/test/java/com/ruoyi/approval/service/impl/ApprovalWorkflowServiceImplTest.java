package com.ruoyi.approval.service.impl;

import com.ruoyi.approval.constant.ApprovalWorkflowConstants;
import com.ruoyi.approval.domain.ApprovalProject;
import com.ruoyi.approval.domain.bo.ApprovalStartExpertReviewBo;
import com.ruoyi.approval.feign.RemoteFlowableService;
import com.ruoyi.approval.mapper.ApprovalProjectMapper;
import com.ruoyi.approval.mapper.ApprovalReviewOpinionMapper;
import com.ruoyi.approval.mapper.ApprovalWorkflowMapper;
import com.ruoyi.common.core.constant.UserConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.system.api.RemoteUserService;
import com.ruoyi.system.api.domain.SysRole;
import com.ruoyi.system.api.domain.SysUser;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class ApprovalWorkflowServiceImplTest {

    private final ApprovalProjectMapper projectMapper = mock(ApprovalProjectMapper.class);
    private final ApprovalReviewOpinionMapper reviewOpinionMapper = mock(ApprovalReviewOpinionMapper.class);
    private final ApprovalWorkflowMapper workflowMapper = mock(ApprovalWorkflowMapper.class);
    private final RemoteFlowableService remoteFlowableService = mock(RemoteFlowableService.class);
    private final RemoteUserService remoteUserService = mock(RemoteUserService.class);
    private final ApprovalWorkflowServiceImpl service = new ApprovalWorkflowServiceImpl(
            projectMapper,
            reviewOpinionMapper,
            workflowMapper,
            remoteFlowableService,
            remoteUserService);

    @Test
    void startExpertReviewRejectsRepeatedUnfinishedStage() {
        when(projectMapper.selectProjectById(1L)).thenReturn(project(ApprovalWorkflowConstants.STATUS_FEASIBILITY_REVIEW));

        assertThrows(ServiceException.class, () -> service.startExpertReview(1L, startBo(ApprovalWorkflowConstants.STAGE_FEASIBILITY, 102L)));

        verifyNoInteractions(remoteUserService, workflowMapper, remoteFlowableService);
    }

    @Test
    void startExpertReviewRejectsUserWithoutExpertRole() {
        when(projectMapper.selectProjectById(1L)).thenReturn(project(ApprovalWorkflowConstants.STATUS_SUBMITTED));
        when(remoteUserService.getUserInfoByUserId(anyLong(), anyString())).thenReturn(R.ok(userWithRole("DigitProj-ConsUnit")));

        assertThrows(ServiceException.class, () -> service.startExpertReview(1L, startBo(ApprovalWorkflowConstants.STAGE_FEASIBILITY, 101L)));

        verifyNoInteractions(workflowMapper, remoteFlowableService);
    }

    private ApprovalProject project(String status) {
        ApprovalProject project = new ApprovalProject();
        project.setProjectId(1L);
        project.setProcessInstanceId("proc-1");
        project.setStatus(status);
        return project;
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
