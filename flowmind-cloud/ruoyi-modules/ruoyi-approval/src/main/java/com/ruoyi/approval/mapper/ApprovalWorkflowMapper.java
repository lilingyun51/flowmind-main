package com.ruoyi.approval.mapper;

import com.ruoyi.approval.domain.vo.ApprovalRuntimeTaskVo;
import org.apache.ibatis.annotations.Param;

public interface ApprovalWorkflowMapper {
    ApprovalRuntimeTaskVo selectRuntimeTaskById(@Param("taskId") String taskId);

    ApprovalRuntimeTaskVo selectCurrentTaskByProcessInstanceId(@Param("processInstanceId") String processInstanceId);

    ApprovalRuntimeTaskVo selectCurrentTaskAfterCompleted(@Param("processInstanceId") String processInstanceId,
                                                          @Param("completedTaskId") String completedTaskId);
}
