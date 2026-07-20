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

    int insertApprovalProject(ApprovalProject project);
}
