package com.ruoyi.approval.service;

import com.ruoyi.approval.domain.ApprovalProject;
import com.ruoyi.approval.domain.ApprovalProjectMaterial;
import com.ruoyi.approval.mapper.ApprovalProjectMapper;
import com.ruoyi.approval.mapper.ApprovalProjectMaterialMapper;
import com.ruoyi.approval.service.impl.ConstructionProjectServiceImpl;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class ConstructionProjectServiceImplTest {

    @Test
    void createDraftDefaultsStatusAndOwnerFields() {
        CapturingProjectMapper projectMapper = new CapturingProjectMapper();
        ConstructionProjectServiceImpl service = new ConstructionProjectServiceImpl(projectMapper, new CapturingMaterialMapper());
        ApprovalProject project = new ApprovalProject();
        project.setProjectName("测试项目");
        project.setProjectType("INFORMATION");

        service.createDraft(project, 101L, "DigitProj-ConsUnit", 100L);

        assertEquals("DRAFT", projectMapper.inserted.getStatus());
        assertEquals(101L, projectMapper.inserted.getConstructionUnitId());
        assertEquals("DigitProj-ConsUnit", projectMapper.inserted.getApplicantUserName());
        assertNotNull(projectMapper.inserted.getProjectCode());
    }

    @Test
    void listConstructionProjectsAppliesCurrentUserScope() {
        CapturingProjectMapper projectMapper = new CapturingProjectMapper();
        ConstructionProjectServiceImpl service = new ConstructionProjectServiceImpl(projectMapper, new CapturingMaterialMapper());

        service.selectConstructionProjects(new ApprovalProject(), 101L, 100L);

        assertEquals(101L, projectMapper.query.getConstructionUnitId());
        assertEquals(100L, projectMapper.query.getDeptId());
    }

    @Test
    void addMaterialDefaultsVersionAndUploader() {
        CapturingMaterialMapper materialMapper = new CapturingMaterialMapper();
        ConstructionProjectServiceImpl service = new ConstructionProjectServiceImpl(new CapturingProjectMapper(), materialMapper);
        ApprovalProjectMaterial material = new ApprovalProjectMaterial();
        material.setMaterialType("PROPOSAL");
        material.setMaterialName("建议书");

        service.addProjectMaterial(10L, material, "DigitProj-ConsUnit");

        assertEquals(10L, materialMapper.inserted.getProjectId());
        assertEquals(1, materialMapper.inserted.getVersionNo());
        assertEquals("DigitProj-ConsUnit", materialMapper.inserted.getUploadedBy());
    }

    private static class CapturingProjectMapper implements ApprovalProjectMapper {
        ApprovalProject inserted;
        ApprovalProject query;

        @Override
        public List<ApprovalProject> selectConstructionProjectList(ApprovalProject project) {
            this.query = project;
            return List.of();
        }

        @Override
        public ApprovalProject selectConstructionProjectById(Long projectId, Long constructionUnitId, Long deptId) {
            return null;
        }

        @Override
        public ApprovalProject selectProjectById(Long projectId) {
            return null;
        }

        @Override
        public ApprovalProject selectProjectByProcessInstanceId(String processInstanceId) {
            return null;
        }

        @Override
        public int insertApprovalProject(ApprovalProject project) {
            this.inserted = project;
            project.setProjectId(1L);
            return 1;
        }

        @Override
        public int updateProjectWorkflow(Long projectId, String status, String stage, String processInstanceId, String currentTaskId, String updateBy) {
            return 1;
        }

        @Override
        public int updateProjectStatus(Long projectId, String status, String stage, String currentTaskId, String approvalResult, String approvalComment, String updateBy) {
            return 1;
        }
    }

    private static class CapturingMaterialMapper implements ApprovalProjectMaterialMapper {
        ApprovalProjectMaterial inserted;

        @Override
        public List<ApprovalProjectMaterial> selectMaterialsByProjectId(Long projectId) {
            return List.of();
        }

        @Override
        public int insertProjectMaterial(ApprovalProjectMaterial material) {
            this.inserted = material;
            material.setMaterialId(1L);
            return 1;
        }
    }
}
