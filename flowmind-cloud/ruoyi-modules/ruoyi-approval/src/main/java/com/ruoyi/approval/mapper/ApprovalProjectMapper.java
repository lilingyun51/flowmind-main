package com.ruoyi.approval.mapper;

import com.ruoyi.approval.domain.ApprovalProject;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ApprovalProjectMapper {
    List<ApprovalProject> selectConstructionProjectList(ApprovalProject project);

    ApprovalProject selectConstructionProjectById(@Param("projectId") Long projectId,
                                                  @Param("constructionUnitId") Long constructionUnitId,
                                                  @Param("deptId") Long deptId);

    ApprovalProject selectProjectById(@Param("projectId") Long projectId);

    ApprovalProject selectProjectByProcessInstanceId(@Param("processInstanceId") String processInstanceId);

    int insertApprovalProject(ApprovalProject project);

    int updateConstructionProjectDraft(ApprovalProject project);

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
