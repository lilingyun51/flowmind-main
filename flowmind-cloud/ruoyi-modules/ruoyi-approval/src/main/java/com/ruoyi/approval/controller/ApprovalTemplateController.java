package com.ruoyi.approval.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.approval.domain.ApprovalTemplate;
import com.ruoyi.approval.service.IApprovalTemplateService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.common.security.utils.SecurityUtils;

/**
 * Management-side template configuration.
 */
@RestController
@RequestMapping("/templates")
public class ApprovalTemplateController extends BaseController
{
    @Autowired
    private IApprovalTemplateService templateService;

    @RequiresPermissions("DigitProj-Management:template:list")
    @GetMapping
    public TableDataInfo list(ApprovalTemplate template)
    {
        startPage();
        List<ApprovalTemplate> list = templateService.selectTemplateList(template);
        return getDataTable(list);
    }

    @RequiresPermissions("DigitProj-Management:template:add")
    @PostMapping
    public AjaxResult add(@Validated @RequestBody ApprovalTemplate template)
    {
        template.setCreateBy(SecurityUtils.getUsername());
        return toAjax(templateService.insertTemplate(template));
    }
}
