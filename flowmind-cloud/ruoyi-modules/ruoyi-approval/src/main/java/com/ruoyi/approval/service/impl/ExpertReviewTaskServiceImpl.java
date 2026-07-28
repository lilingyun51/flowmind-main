package com.ruoyi.approval.service.impl;

import com.ruoyi.approval.constant.ApprovalWorkflowConstants;
import com.ruoyi.approval.domain.ApprovalProject;
import com.ruoyi.approval.domain.ApprovalProjectMaterial;
import com.ruoyi.approval.domain.ApprovalReviewOpinion;
import com.ruoyi.approval.domain.bo.ApprovalSubmitExpertOpinionBo;
import com.ruoyi.approval.domain.bo.ApprovalTaskQueryBo;
import com.ruoyi.approval.domain.bo.ExpertReviewTaskQueryBo;
import com.ruoyi.approval.domain.vo.ExpertReviewTaskVo;
import com.ruoyi.approval.mapper.ApprovalProjectMapper;
import com.ruoyi.approval.mapper.ApprovalProjectMaterialMapper;
import com.ruoyi.approval.mapper.ApprovalReviewOpinionMapper;
import com.ruoyi.approval.service.IApprovalWorkflowService;
import com.ruoyi.approval.service.IExpertReviewTaskService;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.security.utils.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class ExpertReviewTaskServiceImpl implements IExpertReviewTaskService {
    private static final String TASK_DEF_FEASIBILITY = "expert_feasibility_review";
    private static final String TASK_DEF_DESIGN = "expert_design_review";
    private static final String STAGE_FEASIBILITY_CORRECTED = "FEASIBILITY_CORRECTED";
    private static final String STAGE_DESIGN_CORRECTED = "DESIGN_CORRECTED";
    private static final int MAX_TODO_PAGE_SIZE = 1000;

    private final IApprovalWorkflowService approvalWorkflowService;
    private final ApprovalProjectMapper projectMapper;
    private final ApprovalProjectMaterialMapper materialMapper;
    private final ApprovalReviewOpinionMapper reviewOpinionMapper;

    public ExpertReviewTaskServiceImpl(IApprovalWorkflowService approvalWorkflowService,
                                       ApprovalProjectMapper projectMapper,
                                       ApprovalProjectMaterialMapper materialMapper,
                                       ApprovalReviewOpinionMapper reviewOpinionMapper) {
        this.approvalWorkflowService = approvalWorkflowService;
        this.projectMapper = projectMapper;
        this.materialMapper = materialMapper;
        this.reviewOpinionMapper = reviewOpinionMapper;
    }

    @Override
    public TableDataInfo selectExpertReviewTasks(ExpertReviewTaskQueryBo queryBo) {
        List<ExpertReviewTaskVo> allTasks = selectCurrentExpertReviewTasks();
        List<ExpertReviewTaskVo> filtered = filterTasks(allTasks, queryBo);
        List<ExpertReviewTaskVo> pageRows = page(filtered, queryBo);
        TableDataInfo table = new TableDataInfo();
        table.setCode(200);
        table.setMsg("查询成功");
        table.setRows(pageRows);
        table.setTotal(filtered.size());
        return table;
    }

    @Override
    public ExpertReviewTaskVo selectExpertReviewTaskByTaskId(String taskId) {
        if (reviewOpinionMapper.countByTaskId(taskId) > 0) {
            throw new ServiceException("Review task opinion has already been submitted");
        }
        ExpertReviewTaskVo task = requireCurrentExpertTask(taskId);
        task.setMaterials(buildMaterials(task.getProjectId()));
        task.setMaterialCount(task.getMaterials().size());
        return task;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitOpinion(String taskId, ApprovalSubmitExpertOpinionBo bo) {
        if (bo == null) {
            throw new ServiceException("评审意见参数不能为空");
        }
        ExpertReviewTaskVo task = requireCurrentExpertTask(taskId);
        if (reviewOpinionMapper.countByTaskId(taskId) > 0) {
            throw new ServiceException("该评审任务已提交意见，请勿重复提交");
        }

        bo.setTaskId(taskId);
        bo.setProjectId(task.getProjectId());
        bo.setStage(normalizeReviewStage(StringUtils.defaultIfBlank(bo.getStage(), task.getStage())));

        if (StringUtils.isBlank(bo.getOpinionResult())) {
            throw new ServiceException("评审结论不能为空");
        }
        if (StringUtils.isBlank(bo.getOpinionContent())) {
            throw new ServiceException("评审意见不能为空");
        }

        approvalWorkflowService.submitExpertOpinion(bo);
    }

    @Override
    public TableDataInfo selectExpertReviewHistory(ExpertReviewTaskQueryBo queryBo) {
        List<ExpertReviewTaskVo> allHistory = selectCurrentExpertHistory();
        List<ExpertReviewTaskVo> filtered = filterTasks(allHistory, queryBo);
        List<ExpertReviewTaskVo> pageRows = page(filtered, queryBo);
        TableDataInfo table = new TableDataInfo();
        table.setCode(200);
        table.setMsg("查询成功");
        table.setRows(pageRows);
        table.setTotal(filtered.size());
        return table;
    }

    @Override
    public ExpertReviewTaskVo selectExpertReviewHistoryByOpinionId(Long opinionId) {
        if (opinionId == null) {
            throw new ServiceException("意见ID不能为空");
        }
        ApprovalReviewOpinion opinion = reviewOpinionMapper.selectHistoryByOpinionIdAndExpertUserId(opinionId, currentExpertUserId());
        if (opinion == null) {
            throw new ServiceException("历史办理不存在或无权查看");
        }
        ExpertReviewTaskVo history = buildHistory(opinion);
        if (history == null) {
            throw new ServiceException("历史办理关联项目不存在");
        }
        history.setMaterials(buildMaterials(history.getProjectId()));
        history.setMaterialCount(history.getMaterials().size());
        return history;
    }

    private List<ExpertReviewTaskVo> selectCurrentExpertHistory() {
        List<ApprovalReviewOpinion> opinions = reviewOpinionMapper.selectHistoryByExpertUserId(currentExpertUserId());
        List<ExpertReviewTaskVo> history = new ArrayList<>();
        if (opinions == null) {
            return history;
        }
        for (ApprovalReviewOpinion opinion : opinions) {
            ExpertReviewTaskVo vo = buildHistory(opinion);
            if (vo != null) {
                history.add(vo);
            }
        }
        return history;
    }

    private List<ExpertReviewTaskVo> selectCurrentExpertReviewTasks() {
        ApprovalTaskQueryBo flowableQuery = new ApprovalTaskQueryBo();
        flowableQuery.setPageNum(1);
        flowableQuery.setPageSize(MAX_TODO_PAGE_SIZE);
        flowableQuery.setCategory("approval_project");
        TableDataInfo todoTable = approvalWorkflowService.selectTodoTasks(flowableQuery);
        List<ExpertReviewTaskVo> tasks = new ArrayList<>();
        if (todoTable == null || todoTable.getRows() == null) {
            return tasks;
        }

        for (Object row : todoTable.getRows()) {
            if (!isExpertTask(row)) {
                continue;
            }
            String taskId = field(row, "taskId");
            if (StringUtils.isBlank(taskId) || reviewOpinionMapper.countByTaskId(taskId) > 0) {
                continue;
            }
            String processInstanceId = field(row, "procInsId", "processInstanceId");
            if (StringUtils.isBlank(processInstanceId)) {
                continue;
            }
            ApprovalProject project = projectMapper.selectProjectByProcessInstanceId(processInstanceId);
            if (project == null) {
                continue;
            }
            tasks.add(buildTask(row, project));
        }
        return tasks;
    }

    private ExpertReviewTaskVo requireCurrentExpertTask(String taskId) {
        if (StringUtils.isBlank(taskId)) {
            throw new ServiceException("任务ID不能为空");
        }
        return selectCurrentExpertReviewTasks().stream()
                .filter(task -> Objects.equals(taskId, task.getTaskId()))
                .findFirst()
                .orElseThrow(() -> new ServiceException("当前专家无权查看或办理该评审任务"));
    }

    private ExpertReviewTaskVo buildTask(Object row, ApprovalProject project) {
        ExpertReviewTaskVo task = new ExpertReviewTaskVo();
        String taskDefKey = field(row, "taskDefKey");
        task.setTaskId(field(row, "taskId"));
        task.setTaskDefKey(taskDefKey);
        task.setProcessInstanceId(field(row, "procInsId", "processInstanceId"));
        task.setTaskName(field(row, "taskName"));
        task.setProjectId(project.getProjectId());
        task.setProjectCode(project.getProjectCode());
        task.setProjectName(project.getProjectName());
        task.setProjectType(project.getProjectType());
        task.setConstructionUnitName(project.getConstructionUnitName());
        task.setStage(taskDefKeyToStage(taskDefKey, project.getStage()));
        task.setStatus(project.getStatus());
        task.setMaterialCount(project.getMaterialCount() == null ? 0 : project.getMaterialCount());
        task.setCreateTime(formatDate(value(row, "createTime")));
        task.setDueTime("");
        task.setApprovalResult(project.getApprovalResult());
        task.setApprovalComment(project.getApprovalComment());
        enrichResubmitInfo(task, project);
        return task;
    }

    private List<ExpertReviewTaskVo.MaterialVo> buildMaterials(Long projectId) {
        List<ExpertReviewTaskVo.MaterialVo> materialVos = new ArrayList<>();
        List<ApprovalProjectMaterial> materials = materialMapper.selectMaterialsByProjectId(projectId);
        if (materials == null) {
            return materialVos;
        }
        for (ApprovalProjectMaterial material : materials) {
            ExpertReviewTaskVo.MaterialVo vo = new ExpertReviewTaskVo.MaterialVo();
            vo.setMaterialId(material.getMaterialId());
            vo.setMaterialType(material.getMaterialType());
            vo.setMaterialName(StringUtils.defaultIfBlank(material.getMaterialName(), material.getFileName()));
            vo.setFileName(material.getFileName());
            vo.setFileUrl(material.getFileUrl());
            vo.setUploadedTime(formatDate(material.getUploadedTime()));
            materialVos.add(vo);
        }
        return materialVos;
    }

    private ExpertReviewTaskVo buildHistory(ApprovalReviewOpinion opinion) {
        if (opinion == null || opinion.getProjectId() == null) {
            return null;
        }
        ApprovalProject project = projectMapper.selectProjectById(opinion.getProjectId());
        if (project == null) {
            return null;
        }

        ExpertReviewTaskVo history = new ExpertReviewTaskVo();
        history.setOpinionId(opinion.getOpinionId());
        history.setTaskId(opinion.getTaskId());
        history.setProcessInstanceId(opinion.getProcessInstanceId());
        history.setProjectId(project.getProjectId());
        history.setProjectCode(project.getProjectCode());
        history.setProjectName(project.getProjectName());
        history.setProjectType(project.getProjectType());
        history.setConstructionUnitName(project.getConstructionUnitName());
        history.setStage(normalizeReviewStage(opinion.getStage()));
        history.setStatus(project.getStatus());
        history.setMaterialCount(project.getMaterialCount() == null ? 0 : project.getMaterialCount());
        history.setApprovalResult(project.getApprovalResult());
        history.setApprovalComment(project.getApprovalComment());
        history.setOpinionResult(opinion.getOpinionResult());
        history.setOpinionContent(opinion.getOpinionContent());
        history.setExpertUserName(opinion.getExpertUserName());
        history.setSubmittedTime(formatDate(opinion.getSubmittedTime()));
        history.setCreateTime(formatDate(opinion.getSubmittedTime()));
        enrichResubmitInfo(history, project);
        return history;
    }

    private List<ExpertReviewTaskVo> filterTasks(List<ExpertReviewTaskVo> tasks, ExpertReviewTaskQueryBo queryBo) {
        if (queryBo == null) {
            return tasks;
        }
        List<ExpertReviewTaskVo> filtered = new ArrayList<>();
        String projectName = queryBo.getProjectName();
        String stage = queryBo.getStage();
        for (ExpertReviewTaskVo task : tasks) {
            if (StringUtils.isNotBlank(projectName)
                    && (task.getProjectName() == null || !task.getProjectName().contains(projectName))) {
                continue;
            }
            if (StringUtils.isNotBlank(stage) && !Objects.equals(normalizeReviewStage(stage), task.getStage())) {
                continue;
            }
            filtered.add(task);
        }
        return filtered;
    }

    private List<ExpertReviewTaskVo> page(List<ExpertReviewTaskVo> tasks, ExpertReviewTaskQueryBo queryBo) {
        int pageNum = queryBo == null || queryBo.getPageNum() == null || queryBo.getPageNum() < 1 ? 1 : queryBo.getPageNum();
        int pageSize = queryBo == null || queryBo.getPageSize() == null || queryBo.getPageSize() < 1 ? 10 : queryBo.getPageSize();
        int from = Math.min((pageNum - 1) * pageSize, tasks.size());
        int to = Math.min(from + pageSize, tasks.size());
        return new ArrayList<>(tasks.subList(from, to));
    }

    private boolean isExpertTask(Object row) {
        String taskDefKey = field(row, "taskDefKey");
        return TASK_DEF_FEASIBILITY.equals(taskDefKey) || TASK_DEF_DESIGN.equals(taskDefKey);
    }

    private String taskDefKeyToStage(String taskDefKey, String fallbackStage) {
        if (TASK_DEF_DESIGN.equals(taskDefKey)) {
            return ApprovalWorkflowConstants.STAGE_DESIGN;
        }
        if (TASK_DEF_FEASIBILITY.equals(taskDefKey)) {
            return ApprovalWorkflowConstants.STAGE_FEASIBILITY;
        }
        return normalizeReviewStage(fallbackStage);
    }

    private String normalizeReviewStage(String stage) {
        if ("DESIGN_REVIEW".equals(stage)) {
            return ApprovalWorkflowConstants.STAGE_DESIGN;
        }
        if ("FEASIBILITY_REVIEW".equals(stage)) {
            return ApprovalWorkflowConstants.STAGE_FEASIBILITY;
        }
        return stage;
    }

    private void enrichResubmitInfo(ExpertReviewTaskVo task, ApprovalProject project) {
        if (task == null || project == null) {
            return;
        }
        String resubmitStage = resubmitStageOf(project.getStage());
        List<ApprovalReviewOpinion> returnOpinions = List.of();
        if (StringUtils.isBlank(resubmitStage)) {
            String reviewStage = normalizeReviewStage(task.getStage());
            if (isReviewStage(reviewStage)) {
                returnOpinions = returnOpinions(project.getProjectId(), reviewStage);
                if (!returnOpinions.isEmpty()) {
                    resubmitStage = reviewStage;
                }
            }
            if (StringUtils.isBlank(resubmitStage)) {
                task.setResubmitFlag(false);
                task.setReturnOpinions(List.of());
                return;
            }
        } else {
            returnOpinions = returnOpinions(project.getProjectId(), resubmitStage);
        }

        task.setResubmitFlag(true);
        task.setResubmitStage(resubmitStage);
        task.setResubmitStageName(resubmitStageName(resubmitStage));
        task.setCorrectionComment(project.getApprovalComment());
        task.setReturnOpinions(returnOpinions);
    }

    private List<ApprovalReviewOpinion> returnOpinions(Long projectId, String stage) {
        List<ApprovalReviewOpinion> opinions = reviewOpinionMapper.selectByProjectId(projectId, stage);
        if (opinions == null) {
            return List.of();
        }
        List<ApprovalReviewOpinion> returns = new ArrayList<>();
        for (ApprovalReviewOpinion opinion : opinions) {
            if (opinion != null && ApprovalWorkflowConstants.RESULT_RETURN.equals(opinion.getOpinionResult())) {
                returns.add(opinion);
            }
        }
        return returns;
    }

    private String resubmitStageOf(String projectStage) {
        if (STAGE_FEASIBILITY_CORRECTED.equals(projectStage)) {
            return ApprovalWorkflowConstants.STAGE_FEASIBILITY;
        }
        if (STAGE_DESIGN_CORRECTED.equals(projectStage)) {
            return ApprovalWorkflowConstants.STAGE_DESIGN;
        }
        return "";
    }

    private String resubmitStageName(String stage) {
        return ApprovalWorkflowConstants.STAGE_DESIGN.equals(stage) ? "初设补正" : "可研补正";
    }

    private boolean isReviewStage(String stage) {
        return ApprovalWorkflowConstants.STAGE_FEASIBILITY.equals(stage)
                || ApprovalWorkflowConstants.STAGE_DESIGN.equals(stage);
    }

    private String field(Object source, String... names) {
        Object value = value(source, names);
        return value == null ? "" : String.valueOf(value);
    }

    private Object value(Object source, String... names) {
        if (!(source instanceof Map)) {
            return null;
        }
        Map<?, ?> map = (Map<?, ?>) source;
        for (String name : names) {
            if (map.containsKey(name)) {
                return map.get(name);
            }
        }
        return null;
    }

    private String formatDate(Object value) {
        if (value == null) {
            return "";
        }
        if (value instanceof Date) {
            return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format((Date) value);
        }
        return String.valueOf(value);
    }

    private Long currentExpertUserId() {
        Long userId = SecurityUtils.getUserId();
        if (userId == null || userId <= 0) {
            throw new ServiceException("无法获取当前专家用户");
        }
        return userId;
    }
}
