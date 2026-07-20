package com.ruoyi.approval.service;

import com.ruoyi.approval.domain.ApprovalProject;
import com.ruoyi.approval.domain.ApprovalProjectMaterial;

import java.util.List;

public interface IConstructionProjectService {
    List<ApprovalProject> selectConstructionProjects(ApprovalProject project, Long userId, Long deptId);

    ApprovalProject selectConstructionProjectById(Long projectId, Long userId, Long deptId);

    int createDraft(ApprovalProject project, Long userId, String username, Long deptId);

    List<ApprovalProjectMaterial> selectProjectMaterials(Long projectId, Long userId, Long deptId);

    int addProjectMaterial(Long projectId, ApprovalProjectMaterial material, String username);
}
