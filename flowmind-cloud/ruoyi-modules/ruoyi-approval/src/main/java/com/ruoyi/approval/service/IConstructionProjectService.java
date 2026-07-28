package com.ruoyi.approval.service;

import com.ruoyi.approval.domain.ApprovalProject;
import com.ruoyi.approval.domain.ApprovalProjectMaterial;
import com.ruoyi.approval.domain.bo.ConstructionDocumentQueryBo;
import com.ruoyi.approval.domain.bo.ApprovalSubmitProjectBo;
import com.ruoyi.approval.domain.vo.ApprovalWorkflowStartVo;
import com.ruoyi.approval.domain.vo.ConstructionDocumentVo;

import java.util.List;

public interface IConstructionProjectService {
    List<ApprovalProject> selectConstructionProjects(ApprovalProject project, Long userId, Long deptId);

    ApprovalProject selectConstructionProjectById(Long projectId, Long userId, Long deptId);

    int createDraft(ApprovalProject project, Long userId, String username, Long deptId);

    int updateDraft(Long projectId, ApprovalProject project, Long userId, String username, Long deptId);

    ApprovalWorkflowStartVo submitProject(Long projectId, ApprovalSubmitProjectBo bo, Long userId, String username, Long deptId);

    List<ApprovalProjectMaterial> selectProjectMaterials(Long projectId, Long userId, Long deptId);

    int addProjectMaterial(Long projectId, ApprovalProjectMaterial material, String username, Long userId, Long deptId);

    List<ConstructionDocumentVo> selectConstructionDocuments(ConstructionDocumentQueryBo queryBo, Long userId, Long deptId);
}
