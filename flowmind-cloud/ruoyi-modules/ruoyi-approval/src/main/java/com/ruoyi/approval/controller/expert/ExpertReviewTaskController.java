package com.ruoyi.approval.controller.expert;

import com.ruoyi.approval.domain.vo.ExpertReviewTaskVo;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Expert review task skeleton endpoints.
 *
 * The first expert round only needs an empty or mock list so page routing,
 * permissions, and layout can be verified before Flowable task integration.
 */
@RestController
@RequestMapping("/expert/review-tasks")
public class ExpertReviewTaskController extends BaseController
{
    @RequiresPermissions("DigitProj-Expert:reviewtodo:list")
    @GetMapping
    public TableDataInfo list(@RequestParam(value = "mock", required = false, defaultValue = "false") Boolean mock)
    {
        List<ExpertReviewTaskVo> list = Boolean.TRUE.equals(mock)
                ? Collections.singletonList(buildMockTask())
                : Collections.emptyList();
        return getDataTable(list);
    }

    @RequiresPermissions("DigitProj-Expert:reviewtodo:view")
    @GetMapping("/{taskId}")
    public AjaxResult getInfo(@PathVariable String taskId)
    {
        ExpertReviewTaskVo task = buildMockTask();
        task.setTaskId(taskId);
        return success(task);
    }

    private ExpertReviewTaskVo buildMockTask()
    {
        ExpertReviewTaskVo task = new ExpertReviewTaskVo();
        task.setTaskId("mock-task-001");
        task.setProjectId(1L);
        task.setProjectCode("XM202607140001");
        task.setProjectName("交通数字化基础能力建设项目");
        task.setProjectType("INFORMATION");
        task.setConstructionUnitName("信息化项目-建设单位");
        task.setStage("FEASIBILITY_REVIEW");
        task.setTaskName("专家可研评审");
        task.setStatus("SUBMITTED");
        task.setMaterialCount(2);
        task.setCreateTime("2026-07-14 18:00:00");
        task.setDueTime("2026-07-20 18:00:00");
        task.setApprovalResult("");
        task.setApprovalComment("");

        List<ExpertReviewTaskVo.MaterialVo> materials = new ArrayList<>();
        materials.add(buildMaterial("PROPOSAL", "项目建议书.pdf", "2026-07-14 18:10:00"));
        materials.add(buildMaterial("FEASIBILITY_REPORT", "可研报告.docx", "2026-07-14 18:20:00"));
        task.setMaterials(materials);
        return task;
    }

    private ExpertReviewTaskVo.MaterialVo buildMaterial(String materialType, String materialName, String uploadedTime)
    {
        ExpertReviewTaskVo.MaterialVo material = new ExpertReviewTaskVo.MaterialVo();
        material.setMaterialType(materialType);
        material.setMaterialName(materialName);
        material.setUploadedTime(uploadedTime);
        return material;
    }
}
