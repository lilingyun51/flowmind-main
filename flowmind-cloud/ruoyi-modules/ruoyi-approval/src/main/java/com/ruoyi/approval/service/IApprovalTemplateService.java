package com.ruoyi.approval.service;

import java.util.List;
import com.ruoyi.approval.domain.ApprovalTemplate;

/**
 * Project approval template service.
 */
public interface IApprovalTemplateService
{
    List<ApprovalTemplate> selectTemplateList(ApprovalTemplate template);

    int insertTemplate(ApprovalTemplate template);
}
