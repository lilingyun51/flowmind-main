package com.ruoyi.approval.service;

import com.ruoyi.approval.domain.ApprovalProject;
import com.ruoyi.approval.domain.ApprovalProjectMaterial;
import com.ruoyi.approval.domain.ApprovalReviewOpinion;
import com.ruoyi.approval.domain.bo.ApprovalSubmitExpertOpinionBo;
import com.ruoyi.approval.domain.bo.ApprovalTaskQueryBo;
import com.ruoyi.approval.domain.bo.ConstructionDocumentQueryBo;
import com.ruoyi.approval.domain.bo.ExpertReviewTaskQueryBo;
import com.ruoyi.approval.domain.vo.ApprovalWorkflowStartVo;
import com.ruoyi.approval.domain.vo.ConstructionDocumentVo;
import com.ruoyi.approval.domain.vo.ExpertReviewTaskVo;
import com.ruoyi.approval.mapper.ApprovalProjectMapper;
import com.ruoyi.approval.mapper.ApprovalProjectMaterialMapper;
import com.ruoyi.approval.mapper.ApprovalReviewOpinionMapper;
import com.ruoyi.approval.service.impl.ExpertReviewTaskServiceImpl;
import com.ruoyi.common.core.context.SecurityContextHolder;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.web.page.TableDataInfo;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ExpertReviewTaskServiceImplTest {

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.remove();
    }

    @Test
    void listUsesCurrentExpertFlowableTodoAndMapsProject() {
        CapturingWorkflowService workflowService = new CapturingWorkflowService();
        CapturingProjectMapper projectMapper = new CapturingProjectMapper();
        ExpertReviewTaskServiceImpl service = new ExpertReviewTaskServiceImpl(
                workflowService, projectMapper, new CapturingMaterialMapper(), new CapturingOpinionMapper());

        TableDataInfo table = service.selectExpertReviewTasks(new ExpertReviewTaskQueryBo());

        assertEquals(1, table.getTotal());
        assertEquals("approval_project", workflowService.query.getCategory());
        ExpertReviewTaskVo task = (ExpertReviewTaskVo) table.getRows().get(0);
        assertEquals("task-1", task.getTaskId());
        assertEquals(10L, task.getProjectId());
        assertEquals("FEASIBILITY", task.getStage());
        assertFalse(task.getResubmitFlag());
        assertEquals(0, task.getReturnOpinions().size());
    }

    @Test
    void listMarksFeasibilityCorrectedProjectAsResubmitReview() {
        CorrectedProjectMapper projectMapper = new CorrectedProjectMapper("FEASIBILITY_CORRECTED");
        CapturingOpinionMapper opinionMapper = new CapturingOpinionMapper();
        opinionMapper.returnOpinions = List.of(returnOpinion("FEASIBILITY"));
        ExpertReviewTaskServiceImpl service = new ExpertReviewTaskServiceImpl(
                new CapturingWorkflowService(), projectMapper, new CapturingMaterialMapper(), opinionMapper);

        TableDataInfo table = service.selectExpertReviewTasks(new ExpertReviewTaskQueryBo());

        ExpertReviewTaskVo task = (ExpertReviewTaskVo) table.getRows().get(0);
        assertEquals("FEASIBILITY", task.getStage());
        assertTrue(task.getResubmitFlag());
        assertEquals("FEASIBILITY", task.getResubmitStage());
        assertEquals("可研补正", task.getResubmitStageName());
        assertEquals("corrected comment", task.getCorrectionComment());
        assertEquals(1, task.getReturnOpinions().size());
        assertEquals(10L, opinionMapper.projectOpinionProjectId);
        assertEquals("FEASIBILITY", opinionMapper.projectOpinionStage);
    }

    @Test
    void listMarksStartedFeasibilityReviewAsResubmitWhenPreviousReturnOpinionExists() {
        CapturingProjectMapper projectMapper = new CapturingProjectMapper();
        CapturingOpinionMapper opinionMapper = new CapturingOpinionMapper();
        opinionMapper.returnOpinions = List.of(returnOpinion("FEASIBILITY"));
        ExpertReviewTaskServiceImpl service = new ExpertReviewTaskServiceImpl(
                new CapturingWorkflowService(), projectMapper, new CapturingMaterialMapper(), opinionMapper);

        TableDataInfo table = service.selectExpertReviewTasks(new ExpertReviewTaskQueryBo());

        ExpertReviewTaskVo task = (ExpertReviewTaskVo) table.getRows().get(0);
        assertEquals("FEASIBILITY", task.getStage());
        assertTrue(task.getResubmitFlag());
        assertEquals("FEASIBILITY", task.getResubmitStage());
        assertEquals("可研补正", task.getResubmitStageName());
        assertEquals(1, task.getReturnOpinions().size());
    }

    @Test
    void detailMarksDesignCorrectedProjectAsResubmitReviewWithEmptyReturnOpinions() {
        CorrectedProjectMapper projectMapper = new CorrectedProjectMapper("DESIGN_CORRECTED");
        CapturingWorkflowService workflowService = new CapturingWorkflowService();
        workflowService.taskDefKey = "expert_design_review";
        CapturingOpinionMapper opinionMapper = new CapturingOpinionMapper();
        ExpertReviewTaskServiceImpl service = new ExpertReviewTaskServiceImpl(
                workflowService, projectMapper, new CapturingMaterialMapper(), opinionMapper);

        ExpertReviewTaskVo detail = service.selectExpertReviewTaskByTaskId("task-1");

        assertEquals("DESIGN", detail.getStage());
        assertTrue(detail.getResubmitFlag());
        assertEquals("DESIGN", detail.getResubmitStage());
        assertEquals("初设补正", detail.getResubmitStageName());
        assertEquals("corrected comment", detail.getCorrectionComment());
        assertEquals(0, detail.getReturnOpinions().size());
        assertEquals("DESIGN", opinionMapper.projectOpinionStage);
    }

    @Test
    void listSkipsExpertTaskThatAlreadyHasSubmittedOpinion() {
        CapturingWorkflowService workflowService = new CapturingWorkflowService();
        CapturingOpinionMapper opinionMapper = new CapturingOpinionMapper();
        opinionMapper.count = 1;
        ExpertReviewTaskServiceImpl service = new ExpertReviewTaskServiceImpl(
                workflowService, new CapturingProjectMapper(), new CapturingMaterialMapper(), opinionMapper);

        TableDataInfo table = service.selectExpertReviewTasks(new ExpertReviewTaskQueryBo());

        assertEquals(0, table.getTotal());
        assertEquals(0, table.getRows().size());
    }

    @Test
    void detailRejectsTaskThatIsNotInCurrentExpertTodo() {
        ExpertReviewTaskServiceImpl service = new ExpertReviewTaskServiceImpl(
                new EmptyWorkflowService(), new CapturingProjectMapper(), new CapturingMaterialMapper(), new CapturingOpinionMapper());

        assertThrows(ServiceException.class,
                () -> service.selectExpertReviewTaskByTaskId("other-task"));

    }

    @Test
    void submitOpinionRejectsDuplicateTaskIdBeforeCompletingFlowableTask() {
        CapturingWorkflowService workflowService = new CapturingWorkflowService();
        CapturingOpinionMapper opinionMapper = new CapturingOpinionMapper();
        opinionMapper.count = 1;
        ExpertReviewTaskServiceImpl service = new ExpertReviewTaskServiceImpl(
                workflowService, new CapturingProjectMapper(), new CapturingMaterialMapper(), opinionMapper);
        ApprovalSubmitExpertOpinionBo bo = new ApprovalSubmitExpertOpinionBo();
        bo.setOpinionResult("PASS");
        bo.setOpinionContent("pass");

        assertThrows(ServiceException.class,
                () -> service.submitOpinion("task-1", bo));

        assertEquals(0, workflowService.submitCount);
    }

    @Test
    void expertOpinionBoDoesNotExposeLegacyResultFieldNames() {
        assertThrows(NoSuchFieldException.class,
                () -> ApprovalSubmitExpertOpinionBo.class.getDeclaredField("result"));
        assertThrows(NoSuchFieldException.class,
                () -> ApprovalSubmitExpertOpinionBo.class.getDeclaredField("opinion"));
    }

    @Test
    void historyListUsesCurrentExpertOpinionsAndMapsProjectFinalStatus() {
        SecurityContextHolder.setUserId("102");
        CapturingOpinionMapper opinionMapper = new CapturingOpinionMapper();
        ExpertReviewTaskServiceImpl service = new ExpertReviewTaskServiceImpl(
                new EmptyWorkflowService(), new CapturingProjectMapper(), new CapturingMaterialMapper(), opinionMapper);
        ExpertReviewTaskQueryBo queryBo = new ExpertReviewTaskQueryBo();

        TableDataInfo table = service.selectExpertReviewHistory(queryBo);

        assertEquals(1, table.getTotal());
        assertEquals(102L, opinionMapper.historyExpertUserId);
        ExpertReviewTaskVo history = (ExpertReviewTaskVo) table.getRows().get(0);
        assertEquals(10L, history.getProjectId());
        assertEquals("FEASIBILITY", history.getStage());
        assertEquals("APPROVED", history.getStatus());
        assertEquals("PASS", history.getOpinionResult());
        assertEquals("agree", history.getOpinionContent());
    }

    @Test
    void historyDetailRejectsOtherExpertOpinionAndIncludesMaterials() {
        SecurityContextHolder.setUserId("102");
        CapturingOpinionMapper opinionMapper = new CapturingOpinionMapper();
        ExpertReviewTaskServiceImpl service = new ExpertReviewTaskServiceImpl(
                new EmptyWorkflowService(), new CapturingProjectMapper(), new CapturingMaterialMapper(), opinionMapper);

        ExpertReviewTaskVo detail = service.selectExpertReviewHistoryByOpinionId(200L);

        assertEquals(200L, opinionMapper.detailOpinionId);
        assertEquals(102L, opinionMapper.detailExpertUserId);
        assertEquals("agree", detail.getOpinionContent());
        assertEquals(1, detail.getMaterials().size());
    }

    private static class CapturingWorkflowService implements IApprovalWorkflowService {
        ApprovalTaskQueryBo query;
        int submitCount;
        String taskDefKey = "expert_feasibility_review";

        @Override
        public ApprovalWorkflowStartVo submitProject(Long projectId, com.ruoyi.approval.domain.bo.ApprovalSubmitProjectBo bo) {
            return null;
        }

        @Override
        public void acceptProject(Long projectId, com.ruoyi.approval.domain.bo.ApprovalAcceptBo bo) {
        }

        @Override
        public void startExpertReview(Long projectId, com.ruoyi.approval.domain.bo.ApprovalStartExpertReviewBo bo) {
        }

        @Override
        public void submitExpertOpinion(ApprovalSubmitExpertOpinionBo bo) {
            submitCount++;
        }

        @Override
        public void submitReviewSummary(Long projectId, com.ruoyi.approval.domain.bo.ApprovalReviewSummaryBo bo) {
        }

        @Override
        public void returnProject(Long projectId, com.ruoyi.approval.domain.bo.ApprovalReviewSummaryBo bo) {
        }

        @Override
        public void submitCorrection(Long projectId, com.ruoyi.approval.domain.bo.ApprovalCorrectionBo bo) {
        }

        @Override
        public void submitDecision(Long projectId, com.ruoyi.approval.domain.bo.ApprovalDecisionBo bo) {
        }

        @Override
        public List<ApprovalReviewOpinion> selectProjectOpinions(Long projectId, String stage) {
            return List.of();
        }

        @Override
        public com.ruoyi.approval.domain.vo.ManagementProjectDetailVo selectManagementProjectDetail(Long projectId) {
            return null;
        }

        @Override
        public void claimTask(String taskId) {
        }

        @Override
        public TableDataInfo selectTodoTasks(ApprovalTaskQueryBo queryBo) {
            this.query = queryBo;
            TableDataInfo table = new TableDataInfo();
            table.setRows(List.of(Map.of(
                    "taskId", "task-1",
                    "taskName", "Expert feasibility review",
                    "taskDefKey", taskDefKey,
                    "procInsId", "proc-1",
                    "createTime", "2026-07-20 10:00:00"
            )));
            table.setTotal(1);
            return table;
        }

        @Override
        public TableDataInfo selectClaimTasks(ApprovalTaskQueryBo queryBo) {
            return null;
        }

        @Override
        public TableDataInfo selectDoneTasks(ApprovalTaskQueryBo queryBo) {
            return null;
        }
    }

    private static class CorrectedProjectMapper extends CapturingProjectMapper {
        private final String stage;

        private CorrectedProjectMapper(String stage) {
            this.stage = stage;
        }

        @Override
        public ApprovalProject selectProjectByProcessInstanceId(String processInstanceId) {
            ApprovalProject project = super.selectProjectByProcessInstanceId(processInstanceId);
            project.setStage(stage);
            project.setApprovalComment("corrected comment");
            return project;
        }
    }

    private static class EmptyWorkflowService extends CapturingWorkflowService {
        @Override
        public TableDataInfo selectTodoTasks(ApprovalTaskQueryBo queryBo) {
            TableDataInfo table = new TableDataInfo();
            table.setRows(List.of());
            table.setTotal(0);
            return table;
        }
    }

    private static class CapturingProjectMapper implements ApprovalProjectMapper {
        @Override
        public List<ApprovalProject> selectConstructionProjectList(ApprovalProject project) {
            return List.of();
        }

        @Override
        public ApprovalProject selectConstructionProjectById(Long projectId, Long constructionUnitId, Long deptId) {
            return null;
        }

        @Override
        public ApprovalProject selectProjectById(Long projectId) {
            ApprovalProject project = new ApprovalProject();
            project.setProjectId(projectId);
            project.setProjectCode("XM001");
            project.setProjectName("Test project");
            project.setProjectType("INFORMATION");
            project.setConstructionUnitName("Test construction unit");
            project.setStatus("APPROVED");
            project.setStage("FINAL_DECISION");
            project.setApprovalResult("APPROVE");
            project.setApprovalComment("approved");
            project.setMaterialCount(1);
            return project;
        }

        @Override
        public ApprovalProject selectProjectByProcessInstanceId(String processInstanceId) {
            ApprovalProject project = new ApprovalProject();
            project.setProjectId(10L);
            project.setProjectCode("XM001");
            project.setProjectName("Test project");
            project.setProjectType("INFORMATION");
            project.setConstructionUnitName("Test construction unit");
            project.setStatus("FEASIBILITY_REVIEW");
            project.setStage("FEASIBILITY_REVIEW");
            project.setMaterialCount(2);
            return project;
        }

        @Override
        public int insertApprovalProject(ApprovalProject project) {
            return 0;
        }

        @Override
        public int updateConstructionProjectDraft(ApprovalProject project) {
            return 0;
        }

        @Override
        public int updateProjectWorkflow(Long projectId, String status, String stage, String processInstanceId, String currentTaskId, String updateBy) {
            return 0;
        }

        @Override
        public int updateProjectStatus(Long projectId, String status, String stage, String currentTaskId, String approvalResult, String approvalComment, String updateBy) {
            return 0;
        }
    }

    private static class CapturingMaterialMapper implements ApprovalProjectMaterialMapper {
        @Override
        public List<ApprovalProjectMaterial> selectMaterialsByProjectId(Long projectId) {
            ApprovalProjectMaterial material = new ApprovalProjectMaterial();
            material.setMaterialId(1L);
            material.setMaterialType("PROPOSAL");
            material.setMaterialName("proposal.pdf");
            material.setUploadedTime(new Date(0));
            return List.of(material);
        }

        @Override
        public int insertProjectMaterial(ApprovalProjectMaterial material) {
            return 0;
        }

        @Override
        public List<ConstructionDocumentVo> selectConstructionDocuments(ConstructionDocumentQueryBo queryBo) {
            return List.of();
        }
    }

    private static class CapturingOpinionMapper implements ApprovalReviewOpinionMapper {
        int count;
        Long historyExpertUserId;
        Long detailOpinionId;
        Long detailExpertUserId;
        Long projectOpinionProjectId;
        String projectOpinionStage;
        List<ApprovalReviewOpinion> returnOpinions = List.of();

        @Override
        public int insertReviewOpinion(ApprovalReviewOpinion opinion) {
            return 0;
        }

        @Override
        public int countByTaskId(String taskId) {
            return count;
        }

        @Override
        public List<ApprovalReviewOpinion> selectHistoryByExpertUserId(Long expertUserId) {
            historyExpertUserId = expertUserId;
            return List.of(historyOpinion());
        }

        @Override
        public ApprovalReviewOpinion selectHistoryByOpinionIdAndExpertUserId(Long opinionId, Long expertUserId) {
            detailOpinionId = opinionId;
            detailExpertUserId = expertUserId;
            return historyOpinion();
        }

        private ApprovalReviewOpinion historyOpinion() {
            ApprovalReviewOpinion opinion = new ApprovalReviewOpinion();
            opinion.setOpinionId(200L);
            opinion.setProjectId(10L);
            opinion.setTaskId("task-done-1");
            opinion.setProcessInstanceId("proc-1");
            opinion.setStage("FEASIBILITY");
            opinion.setExpertUserId(102L);
            opinion.setExpertUserName("DigitProj-Expert");
            opinion.setOpinionResult("PASS");
            opinion.setOpinionContent("agree");
            opinion.setSubmittedTime(new Date(0));
            return opinion;
        }

        @Override
        public List<ApprovalReviewOpinion> selectByProjectId(Long projectId, String stage) {
            projectOpinionProjectId = projectId;
            projectOpinionStage = stage;
            return returnOpinions;
        }
    }

    private static ApprovalReviewOpinion returnOpinion(String stage) {
        ApprovalReviewOpinion opinion = new ApprovalReviewOpinion();
        opinion.setOpinionId(300L);
        opinion.setProjectId(10L);
        opinion.setTaskId("task-return-1");
        opinion.setProcessInstanceId("proc-1");
        opinion.setStage(stage);
        opinion.setExpertUserId(103L);
        opinion.setExpertUserName("Return expert");
        opinion.setOpinionResult("RETURN");
        opinion.setOpinionContent("please correct");
        opinion.setSubmittedTime(new Date(1000));
        return opinion;
    }
}
