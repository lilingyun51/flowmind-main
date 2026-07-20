package com.ruoyi.approval.domain;

import com.ruoyi.common.core.web.domain.BaseEntity;
import com.ruoyi.common.core.xss.Xss;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Project approval template.
 */
public class ApprovalTemplate extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private Long templateId;

    private String templateName;

    private String templateType;

    private String templateContent;

    private Integer versionNo;

    private String status;

    private String delFlag;

    public Long getTemplateId()
    {
        return templateId;
    }

    public void setTemplateId(Long templateId)
    {
        this.templateId = templateId;
    }

    @Xss(message = "模板名称不能包含脚本字符")
    @NotBlank(message = "模板名称不能为空")
    @Size(max = 200, message = "模板名称不能超过200个字符")
    public String getTemplateName()
    {
        return templateName;
    }

    public void setTemplateName(String templateName)
    {
        this.templateName = templateName;
    }

    @NotBlank(message = "模板类型不能为空")
    @Size(max = 64, message = "模板类型不能超过64个字符")
    public String getTemplateType()
    {
        return templateType;
    }

    public void setTemplateType(String templateType)
    {
        this.templateType = templateType;
    }

    public String getTemplateContent()
    {
        return templateContent;
    }

    public void setTemplateContent(String templateContent)
    {
        this.templateContent = templateContent;
    }

    public Integer getVersionNo()
    {
        return versionNo;
    }

    public void setVersionNo(Integer versionNo)
    {
        this.versionNo = versionNo;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public String getDelFlag()
    {
        return delFlag;
    }

    public void setDelFlag(String delFlag)
    {
        this.delFlag = delFlag;
    }
}
