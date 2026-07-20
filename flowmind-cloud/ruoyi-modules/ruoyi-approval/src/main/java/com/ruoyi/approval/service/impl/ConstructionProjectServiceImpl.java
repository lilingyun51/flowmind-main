package com.ruoyi.approval.service.impl;

import com.ruoyi.approval.domain.ApprovalProject;
import com.ruoyi.approval.domain.ApprovalProjectMaterial;
import com.ruoyi.approval.mapper.ApprovalProjectMapper;
import com.ruoyi.approval.mapper.ApprovalProjectMaterialMapper;
import com.ruoyi.approval.service.IConstructionProjectService;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class ConstructionProjectServiceImpl implements IConstructionProjectService {
    private static final String STATUS_DRAFT = "DRAFT";
    private static final String STAGE_APPLY = "APPLY";
    private static final String DEL_FLAG_NORMAL = "0";

    private final ApprovalProjectMapper projectMapper;
    private final ApprovalProjectMaterialMapper materialMapper;

    public ConstructionProjectServiceImpl(ApprovalProjectMapper projectMapper, ApprovalProjectMaterialMapper materialMapper) {
        this.projectMapper = projectMapper;
        this.materialMapper = materialMapper;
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
    public List<ApprovalProjectMaterial> selectProjectMaterials(Long projectId, Long userId, Long deptId) {
        ApprovalProject project = selectConstructionProjectById(projectId, userId, deptId);
        if (project == null) {
            return List.of();
        }
        return materialMapper.selectMaterialsByProjectId(projectId);
    }

    @Override
    public int addProjectMaterial(Long projectId, ApprovalProjectMaterial material, String username) {
        material.setProjectId(projectId);
        if (material.getVersionNo() == null) {
            material.setVersionNo(1);
        }
        if (material.getFileSize() == null) {
            material.setFileSize(0L);
        }
        if (StringUtils.isBlank(material.getStage())) {
            material.setStage(STAGE_APPLY);
        }
        material.setUploadedBy(username);
        material.setUploadedTime(new Date());
        material.setDelFlag(DEL_FLAG_NORMAL);
        return materialMapper.insertProjectMaterial(material);
    }

    private String nextProjectCode() {
        return "XM" + DateUtils.dateTimeNow("yyyyMMddHHmmssSSS");
    }
}
