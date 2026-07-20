package com.ruoyi.approval.mapper;

import java.util.List;
import com.ruoyi.approval.domain.ApprovalTemplate;

/**
 * Project approval template mapper.
 */
public interface ApprovalTemplateMapper
{
    List<ApprovalTemplate> selectTemplateList(ApprovalTemplate template);

    int insertTemplate(ApprovalTemplate template);
}
