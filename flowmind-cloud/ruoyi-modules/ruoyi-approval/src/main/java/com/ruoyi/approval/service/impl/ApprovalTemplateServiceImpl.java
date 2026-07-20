package com.ruoyi.approval.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.approval.domain.ApprovalTemplate;
import com.ruoyi.approval.mapper.ApprovalTemplateMapper;
import com.ruoyi.approval.service.IApprovalTemplateService;

/**
 * Project approval template service implementation.
 */
@Service
public class ApprovalTemplateServiceImpl implements IApprovalTemplateService
{
    @Autowired
    private ApprovalTemplateMapper templateMapper;

    @Override
    public List<ApprovalTemplate> selectTemplateList(ApprovalTemplate template)
    {
        return templateMapper.selectTemplateList(template);
    }

    @Override
    public int insertTemplate(ApprovalTemplate template)
    {
        if (template.getVersionNo() == null)
        {
            template.setVersionNo(1);
        }
        if (template.getStatus() == null || template.getStatus().isEmpty())
        {
            template.setStatus("0");
        }
        return templateMapper.insertTemplate(template);
    }
}
