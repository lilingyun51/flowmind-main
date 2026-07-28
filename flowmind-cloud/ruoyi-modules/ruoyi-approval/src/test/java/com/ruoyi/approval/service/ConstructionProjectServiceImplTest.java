package com.ruoyi.approval.service;

import com.ruoyi.approval.domain.ApprovalProject;
import com.ruoyi.approval.domain.ApprovalProjectMaterial;
import com.ruoyi.approval.domain.bo.ConstructionDocumentQueryBo;
import com.ruoyi.approval.domain.bo.ApprovalSubmitProjectBo;
import com.ruoyi.approval.domain.vo.ApprovalWorkflowStartVo;
import com.ruoyi.approval.domain.vo.ConstructionDocumentVo;
import com.ruoyi.approval.mapper.ApprovalProjectMapper;
import com.ruoyi.approval.mapper.ApprovalProjectMaterialMapper;
import com.ruoyi.approval.service.impl.ConstructionProjectServiceImpl;
import com.ruoyi.common.core.exception.ServiceException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ConstructionProjectServiceImplTest {

    @Test
    void createDraftDefaultsStatusAndOwnerFields() {
        CapturingProjectMapper projectMapper = new CapturingProjectMapper();
        ConstructionProjectServiceImpl service = new ConstructionProjectServiceImpl(projectMapper, new CapturingMaterialMapper(), null);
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
        ConstructionProjectServiceImpl service = new ConstructionProjectServiceImpl(projectMapper, new CapturingMaterialMapper(), null);

        service.selectConstructionProjects(new ApprovalProject(), 101L, 100L);

        assertEquals(101L, projectMapper.query.getConstructionUnitId());
        assertEquals(100L, projectMapper.query.getDeptId());
    }

    @Test
    void addMaterialDefaultsVersionAndUploader() {
        CapturingProjectMapper projectMapper = new CapturingProjectMapper();
        projectMapper.owned = ownedProject("DRAFT");
        CapturingMaterialMapper materialMapper = new CapturingMaterialMapper();
        ConstructionProjectServiceImpl service = new ConstructionProjectServiceImpl(projectMapper, materialMapper, null);
        ApprovalProjectMaterial material = new ApprovalProjectMaterial();
        material.setMaterialType("PROPOSAL");
        material.setMaterialName("建议书");

        service.addProjectMaterial(10L, material, "DigitProj-ConsUnit", 101L, 100L);

        assertEquals(10L, materialMapper.inserted.getProjectId());
        assertEquals(1, materialMapper.inserted.getVersionNo());
        assertEquals("DigitProj-ConsUnit", materialMapper.inserted.getUploadedBy());
    }

    @Test
    void addMaterialRejectsProjectOutsideCurrentConstructionUnit() {
        ConstructionProjectServiceImpl service = new ConstructionProjectServiceImpl(new CapturingProjectMapper(), new CapturingMaterialMapper(), null);
        ApprovalProjectMaterial material = new ApprovalProjectMaterial();
        material.setMaterialType("PROPOSAL");

        assertThrows(ServiceException.class, () -> service.addProjectMaterial(10L, material, "DigitProj-ConsUnit", 101L, 100L));
    }

    @Test
    void listConstructionDocumentsAppliesCurrentUnitScope() {
        CapturingMaterialMapper materialMapper = new CapturingMaterialMapper();
        ConstructionProjectServiceImpl service = new ConstructionProjectServiceImpl(new CapturingProjectMapper(), materialMapper, null);
        ConstructionDocumentQueryBo query = new ConstructionDocumentQueryBo();
        query.setProjectName("Bridge");
        query.setMaterialType("FEASIBILITY");
        query.setVersionNo(2);

        service.selectConstructionDocuments(query, 101L, 100L);

        assertEquals(101L, materialMapper.documentQuery.getConstructionUnitId());
        assertEquals(100L, materialMapper.documentQuery.getDeptId());
        assertEquals("Bridge", materialMapper.documentQuery.getProjectName());
        assertEquals("FEASIBILITY", materialMapper.documentQuery.getMaterialType());
        assertEquals(2, materialMapper.documentQuery.getVersionNo());
    }

    @Test
    void submitDraftDelegatesToWorkflowAfterOwnershipCheck() {
        CapturingProjectMapper projectMapper = new CapturingProjectMapper();
        ApprovalProject project = ownedProject("DRAFT");
        projectMapper.owned = project;
        CapturingMaterialMapper materialMapper = new CapturingMaterialMapper();
        materialMapper.materials = List.of(requiredMaterial("PROPOSAL"));
        CapturingWorkflowService workflowService = new CapturingWorkflowService();
        ConstructionProjectServiceImpl service = new ConstructionProjectServiceImpl(projectMapper, materialMapper, workflowService);
        ApprovalSubmitProjectBo bo = new ApprovalSubmitProjectBo();
        bo.setComment("提交申报");

        ApprovalWorkflowStartVo result = service.submitProject(12L, bo, 101L, "DigitProj-ConsUnit", 100L);

        assertEquals(12L, workflowService.submittedProjectId);
        assertEquals("提交申报", workflowService.submittedBo.getComment());
        assertEquals(12L, result.getProjectId());
    }

    @Test
    void submitRejectsDraftWithoutRequiredApplicationMaterial() {
        CapturingProjectMapper projectMapper = new CapturingProjectMapper();
        projectMapper.owned = ownedProject("DRAFT");
        CapturingMaterialMapper materialMapper = new CapturingMaterialMapper();
        materialMapper.materials = List.of(requiredMaterial("OTHER"));
        ConstructionProjectServiceImpl service = new ConstructionProjectServiceImpl(projectMapper, materialMapper, new CapturingWorkflowService());

        assertThrows(ServiceException.class, () -> service.submitProject(12L, new ApprovalSubmitProjectBo(), 101L, "DigitProj-ConsUnit", 100L));
    }

    @Test
    void submitAllowsDraftWithFeasibilityReportMaterial() {
        CapturingProjectMapper projectMapper = new CapturingProjectMapper();
        projectMapper.owned = ownedProject("DRAFT");
        CapturingMaterialMapper materialMapper = new CapturingMaterialMapper();
        materialMapper.materials = List.of(requiredMaterial("FEASIBILITY_REPORT"));
        CapturingWorkflowService workflowService = new CapturingWorkflowService();
        ConstructionProjectServiceImpl service = new ConstructionProjectServiceImpl(projectMapper, materialMapper, workflowService);

        service.submitProject(12L, new ApprovalSubmitProjectBo(), 101L, "DigitProj-ConsUnit", 100L);

        assertEquals(12L, workflowService.submittedProjectId);
    }

    @Test
    void submitRejectsProjectOutsideCurrentConstructionUnit() {
        ConstructionProjectServiceImpl service = new ConstructionProjectServiceImpl(new CapturingProjectMapper(), new CapturingMaterialMapper(), new CapturingWorkflowService());

        assertThrows(ServiceException.class, () -> service.submitProject(12L, new ApprovalSubmitProjectBo(), 101L, "DigitProj-ConsUnit", 100L));
    }

    @Test
    void submitRejectsNonReturnedAndNonDraftStatus() {
        CapturingProjectMapper projectMapper = new CapturingProjectMapper();
        projectMapper.owned = ownedProject("SUBMITTED");
        ConstructionProjectServiceImpl service = new ConstructionProjectServiceImpl(projectMapper, new CapturingMaterialMapper(), new CapturingWorkflowService());

        assertThrows(ServiceException.class, () -> service.submitProject(12L, new ApprovalSubmitProjectBo(), 101L, "DigitProj-ConsUnit", 100L));
    }

    @Test
    void updateAllowsReturnedProject() {
        CapturingProjectMapper projectMapper = new CapturingProjectMapper();
        projectMapper.owned = ownedProject("FEASIBILITY_RETURNED");
        ConstructionProjectServiceImpl service = new ConstructionProjectServiceImpl(projectMapper, new CapturingMaterialMapper(), new CapturingWorkflowService());
        ApprovalProject update = new ApprovalProject();
        update.setProjectName("补正后的项目");

        service.updateDraft(12L, update, 101L, "DigitProj-ConsUnit", 100L);

        assertEquals(12L, projectMapper.updated.getProjectId());
        assertEquals("补正后的项目", projectMapper.updated.getProjectName());
        assertEquals("DigitProj-ConsUnit", projectMapper.updated.getUpdateBy());
    }

    private static ApprovalProject ownedProject(String status) {
        ApprovalProject project = new ApprovalProject();
        project.setProjectId(12L);
        project.setConstructionUnitId(101L);
        project.setDeptId(100L);
        project.setStatus(status);
        project.setProcessInstanceId("process-1");
        project.setCurrentTaskId("task-1");
        return project;
    }

    private static ApprovalProjectMaterial requiredMaterial(String materialType) {
        ApprovalProjectMaterial material = new ApprovalProjectMaterial();
        material.setMaterialType(materialType);
        material.setMaterialName("申报材料");
        return material;
    }

    private static class CapturingProjectMapper implements ApprovalProjectMapper {
        ApprovalProject inserted;
        ApprovalProject query;
        ApprovalProject owned;
        ApprovalProject updated;

        @Override
        public List<ApprovalProject> selectConstructionProjectList(ApprovalProject project) {
            this.query = project;
            return List.of();
        }

        @Override
        public ApprovalProject selectConstructionProjectById(Long projectId, Long constructionUnitId, Long deptId) {
            return owned;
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
        public int updateConstructionProjectDraft(ApprovalProject project) {
            this.updated = project;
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
        ConstructionDocumentQueryBo documentQuery;
        List<ApprovalProjectMaterial> materials = List.of();

        @Override
        public List<ApprovalProjectMaterial> selectMaterialsByProjectId(Long projectId) {
            return materials;
        }

        @Override
        public int insertProjectMaterial(ApprovalProjectMaterial material) {
            this.inserted = material;
            material.setMaterialId(1L);
            return 1;
        }

        @Override
        public List<ConstructionDocumentVo> selectConstructionDocuments(ConstructionDocumentQueryBo queryBo) {
            this.documentQuery = queryBo;
            return List.of();
        }
    }

    private static class CapturingWorkflowService implements IApprovalWorkflowService {
        Long submittedProjectId;
        ApprovalSubmitProjectBo submittedBo;

        @Override
        public ApprovalWorkflowStartVo submitProject(Long projectId, ApprovalSubmitProjectBo bo) {
            this.submittedProjectId = projectId;
            this.submittedBo = bo;
            ApprovalWorkflowStartVo vo = new ApprovalWorkflowStartVo();
            vo.setProjectId(projectId);
            vo.setProcessInstanceId("process-1");
            vo.setStatus("SUBMITTED");
            vo.setStage("SUBMITTED");
            return vo;
        }

        @Override
        public void submitCorrection(Long projectId, com.ruoyi.approval.domain.bo.ApprovalCorrectionBo bo) {
        }

        @Override
        public void acceptProject(Long projectId, com.ruoyi.approval.domain.bo.ApprovalAcceptBo bo) {
        }

        @Override
        public void startExpertReview(Long projectId, com.ruoyi.approval.domain.bo.ApprovalStartExpertReviewBo bo) {
        }

        @Override
        public void submitExpertOpinion(com.ruoyi.approval.domain.bo.ApprovalSubmitExpertOpinionBo bo) {
        }

        @Override
        public void submitReviewSummary(Long projectId, com.ruoyi.approval.domain.bo.ApprovalReviewSummaryBo bo) {
        }

        @Override
        public void returnProject(Long projectId, com.ruoyi.approval.domain.bo.ApprovalReviewSummaryBo bo) {
        }

        @Override
        public void submitDecision(Long projectId, com.ruoyi.approval.domain.bo.ApprovalDecisionBo bo) {
        }

        @Override
        public java.util.List<com.ruoyi.approval.domain.ApprovalReviewOpinion> selectProjectOpinions(Long projectId, String stage) {
            return java.util.List.of();
        }

        @Override
        public com.ruoyi.approval.domain.vo.ManagementProjectDetailVo selectManagementProjectDetail(Long projectId) {
            return null;
        }

        @Override
        public void claimTask(String taskId) {
        }

        @Override
        public com.ruoyi.common.core.web.page.TableDataInfo selectTodoTasks(com.ruoyi.approval.domain.bo.ApprovalTaskQueryBo queryBo) {
            return null;
        }

        @Override
        public com.ruoyi.common.core.web.page.TableDataInfo selectClaimTasks(com.ruoyi.approval.domain.bo.ApprovalTaskQueryBo queryBo) {
            return null;
        }

        @Override
        public com.ruoyi.common.core.web.page.TableDataInfo selectDoneTasks(com.ruoyi.approval.domain.bo.ApprovalTaskQueryBo queryBo) {
            return null;
        }
    }
}
