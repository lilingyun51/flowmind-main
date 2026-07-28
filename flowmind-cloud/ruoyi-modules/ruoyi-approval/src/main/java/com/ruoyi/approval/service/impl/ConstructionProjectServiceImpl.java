package com.ruoyi.approval.service.impl;

import com.ruoyi.approval.constant.ApprovalWorkflowConstants;
import com.ruoyi.approval.domain.ApprovalProject;
import com.ruoyi.approval.domain.ApprovalProjectMaterial;
import com.ruoyi.approval.domain.bo.ApprovalCorrectionBo;
import com.ruoyi.approval.domain.bo.ConstructionDocumentQueryBo;
import com.ruoyi.approval.domain.bo.ApprovalSubmitProjectBo;
import com.ruoyi.approval.domain.vo.ApprovalWorkflowStartVo;
import com.ruoyi.approval.domain.vo.ConstructionDocumentVo;
import com.ruoyi.approval.mapper.ApprovalProjectMapper;
import com.ruoyi.approval.mapper.ApprovalProjectMaterialMapper;
import com.ruoyi.approval.service.IApprovalWorkflowService;
import com.ruoyi.approval.service.IConstructionProjectService;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
public class ConstructionProjectServiceImpl implements IConstructionProjectService {
    private static final String STATUS_DRAFT = "DRAFT";
    private static final String STATUS_FEASIBILITY_RETURNED = "FEASIBILITY_RETURNED";
    private static final String STATUS_DESIGN_RETURNED = "DESIGN_RETURNED";
    private static final String STAGE_APPLY = "APPLY";
    private static final String DEL_FLAG_NORMAL = "0";
    private static final String MATERIAL_TYPE_PROPOSAL = "PROPOSAL";
    private static final String MATERIAL_TYPE_FEASIBILITY_REPORT = "FEASIBILITY_REPORT";

    private final ApprovalProjectMapper projectMapper;
    private final ApprovalProjectMaterialMapper materialMapper;
    private final IApprovalWorkflowService approvalWorkflowService;

    public ConstructionProjectServiceImpl(ApprovalProjectMapper projectMapper,
                                          ApprovalProjectMaterialMapper materialMapper,
                                          IApprovalWorkflowService approvalWorkflowService) {
        this.projectMapper = projectMapper;
        this.materialMapper = materialMapper;
        this.approvalWorkflowService = approvalWorkflowService;
    }

    @Override
    public List<ApprovalProject> selectConstructionProjects(ApprovalProject project, Long userId, Long deptId) {
        project.setConstructionUnitId(userId);
        project.setDeptId(deptId);
        return projectMapper.selectConstructionProjectList(project);
    }

    @Override
    public ApprovalProject selectConstructionProjectById(Long projectId, Long userId, Long deptId) {
        return projectMapper.selectConstructionProjectById(projectId, userId, deptId);
    }

    @Override
    public int createDraft(ApprovalProject project, Long userId, String username, Long deptId) {
        project.setProjectCode(nextProjectCode());
        project.setConstructionUnitId(userId);
        if (StringUtils.isBlank(project.getConstructionUnitName())) {
            project.setConstructionUnitName(username);
        }
        project.setApplicantUserId(userId);
        project.setApplicantUserName(username);
        project.setStatus(STATUS_DRAFT);
        project.setStage(STAGE_APPLY);
        project.setDeptId(deptId);
        project.setCreateBy(username);
        project.setCreateTime(new Date());
        project.setDelFlag(DEL_FLAG_NORMAL);
        return projectMapper.insertApprovalProject(project);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateDraft(Long projectId, ApprovalProject project, Long userId, String username, Long deptId) {
        ApprovalProject existing = requireOwnedEditableProject(projectId, userId, deptId);
        requireEditableStatus(existing);

        project.setProjectId(projectId);
        project.setUpdateBy(username);
        return projectMapper.updateConstructionProjectDraft(project);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ApprovalWorkflowStartVo submitProject(Long projectId, ApprovalSubmitProjectBo bo, Long userId, String username, Long deptId) {
        ApprovalProject project = requireOwnedEditableProject(projectId, userId, deptId);
        requireSubmittableStatus(project);
        requireRequiredApplicationMaterial(projectId);

        if (STATUS_DRAFT.equals(project.getStatus())) {
            return approvalWorkflowService.submitProject(projectId, bo == null ? new ApprovalSubmitProjectBo() : bo);
        }

        ApprovalCorrectionBo correctionBo = new ApprovalCorrectionBo();
        correctionBo.setTaskId(project.getCurrentTaskId());
        correctionBo.setStage(toCorrectionStage(project.getStatus()));
        correctionBo.setComment(bo == null ? null : bo.getComment());
        approvalWorkflowService.submitCorrection(projectId, correctionBo);

        ApprovalProject updated = projectMapper.selectProjectById(projectId);
        ApprovalWorkflowStartVo vo = new ApprovalWorkflowStartVo();
        vo.setProjectId(projectId);
        vo.setProcessInstanceId(updated == null ? project.getProcessInstanceId() : updated.getProcessInstanceId());
        vo.setCurrentTaskId(updated == null ? null : updated.getCurrentTaskId());
        vo.setStatus(updated == null ? null : updated.getStatus());
        vo.setStage(updated == null ? null : updated.getStage());
        return vo;
    }

    @Override
    public List<ApprovalProjectMaterial> selectProjectMaterials(Long projectId, Long userId, Long deptId) {
        ApprovalProject project = selectConstructionProjectById(projectId, userId, deptId);
        if (project == null) {
            return List.of();
        }
        return materialMapper.selectMaterialsByProjectId(projectId);
    }

    @Override
    public int addProjectMaterial(Long projectId, ApprovalProjectMaterial material, String username, Long userId, Long deptId) {
        requireOwnedProject(projectId, userId, deptId);
        material.setProjectId(projectId);
        if (material.getVersionNo() == null) {
            material.setVersionNo(1);
        }
        if (material.getFileSize() == null) {
            material.setFileSize(0L);
        }
        if (StringUtils.isBlank(material.getMaterialName())) {
            material.setMaterialName(material.getFileName());
        }
        if (StringUtils.isBlank(material.getStage())) {
            material.setStage(STAGE_APPLY);
        }
        material.setUploadedBy(username);
        material.setUploadedTime(new Date());
        material.setDelFlag(DEL_FLAG_NORMAL);
        return materialMapper.insertProjectMaterial(material);
    }

    @Override
    public List<ConstructionDocumentVo> selectConstructionDocuments(ConstructionDocumentQueryBo queryBo, Long userId, Long deptId) {
        ConstructionDocumentQueryBo query = queryBo == null ? new ConstructionDocumentQueryBo() : queryBo;
        query.setConstructionUnitId(userId);
        query.setDeptId(deptId);
        return materialMapper.selectConstructionDocuments(query);
    }

    private String nextProjectCode() {
        return "XM" + DateUtils.dateTimeNow("yyyyMMddHHmmssSSS");
    }

    private ApprovalProject requireOwnedEditableProject(Long projectId, Long userId, Long deptId) {
        ApprovalProject project = requireOwnedProject(projectId, userId, deptId);
        return project;
    }

    private ApprovalProject requireOwnedProject(Long projectId, Long userId, Long deptId) {
        if (projectId == null) {
            throw new ServiceException("项目ID不能为空");
        }
        ApprovalProject project = selectConstructionProjectById(projectId, userId, deptId);
        if (project == null) {
            throw new ServiceException("项目不存在或不属于当前建设单位");
        }
        return project;
    }

    private void requireEditableStatus(ApprovalProject project) {
        if (!isEditableStatus(project.getStatus())) {
            throw new ServiceException("当前项目状态不允许修改");
        }
    }

    private void requireSubmittableStatus(ApprovalProject project) {
        if (!isEditableStatus(project.getStatus())) {
            throw new ServiceException("当前项目状态不允许提交");
        }
        if (!STATUS_DRAFT.equals(project.getStatus()) && StringUtils.isBlank(project.getCurrentTaskId())) {
            throw new ServiceException("退回项目缺少当前补正任务，不能再次提交");
        }
    }

    private void requireRequiredApplicationMaterial(Long projectId) {
        List<ApprovalProjectMaterial> materials = materialMapper.selectMaterialsByProjectId(projectId);
        boolean hasRequiredMaterial = materials != null && materials.stream().anyMatch(this::isRequiredApplicationMaterial);
        if (!hasRequiredMaterial) {
            throw new ServiceException("提交申报前请至少上传项目建议书或可研报告");
        }
    }

    private boolean isRequiredApplicationMaterial(ApprovalProjectMaterial material) {
        if (material == null) {
            return false;
        }
        return MATERIAL_TYPE_PROPOSAL.equals(material.getMaterialType())
                || MATERIAL_TYPE_FEASIBILITY_REPORT.equals(material.getMaterialType());
    }

    private boolean isEditableStatus(String status) {
        return STATUS_DRAFT.equals(status)
                || STATUS_FEASIBILITY_RETURNED.equals(status)
                || STATUS_DESIGN_RETURNED.equals(status);
    }

    private String toCorrectionStage(String status) {
        if (STATUS_FEASIBILITY_RETURNED.equals(status)) {
            return ApprovalWorkflowConstants.STAGE_FEASIBILITY;
        }
        if (STATUS_DESIGN_RETURNED.equals(status)) {
            return ApprovalWorkflowConstants.STAGE_DESIGN;
        }
        return STAGE_APPLY;
    }
}
