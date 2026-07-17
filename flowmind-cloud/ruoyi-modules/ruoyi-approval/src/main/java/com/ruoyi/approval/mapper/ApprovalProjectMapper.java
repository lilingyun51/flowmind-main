package com.ruoyi.approval.mapper;

import com.ruoyi.approval.domain.ApprovalProject;
import org.apache.ibatis.annotations.Param;

public interface ApprovalProjectMapper {
    ApprovalProject selectProjectById(@Param("projectId") Long projectId);

    int updateProjectWorkflow(@Param("projectId") Long projectId,
                              @Param("status") String status,
                              @Param("stage") String stage,
                              @Param("processInstanceId") String processInstanceId,
                              @Param("currentTaskId") String currentTaskId,
                              @Param("updateBy") String updateBy);

    int updateProjectStatus(@Param("projectId") Long projectId,
                            @Param("status") String status,
                            @Param("stage") String stage,
                            @Param("currentTaskId") String currentTaskId,
                            @Param("approvalResult") String approvalResult,
                            @Param("approvalComment") String approvalComment,
                            @Param("updateBy") String updateBy);
}
