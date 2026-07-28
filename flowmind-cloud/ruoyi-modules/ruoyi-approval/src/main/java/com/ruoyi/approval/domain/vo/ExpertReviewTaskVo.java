package com.ruoyi.approval.domain.vo;

import com.ruoyi.approval.domain.ApprovalReviewOpinion;

import java.util.ArrayList;
import java.util.List;

/**
 * Expert review task view object.
 */
public class ExpertReviewTaskVo
{
    private String taskId;
    private String taskDefKey;
    private String processInstanceId;
    private Long projectId;
    private String projectCode;
    private String projectName;
    private String projectType;
    private String constructionUnitName;
    private String stage;
    private String taskName;
    private String status;
    private Integer materialCount;
    private String createTime;
    private String dueTime;
    private String approvalResult;
    private String approvalComment;
    private Long opinionId;
    private String opinionResult;
    private String opinionContent;
    private String expertUserName;
    private String submittedTime;
    private Boolean resubmitFlag = Boolean.FALSE;
    private String resubmitStage;
    private String resubmitStageName;
    private String correctionComment;
    private List<ApprovalReviewOpinion> returnOpinions = new ArrayList<>();
    private List<MaterialVo> materials;

    public String getTaskId()
    {
        return taskId;
    }

    public void setTaskId(String taskId)
    {
        this.taskId = taskId;
    }

    public String getTaskDefKey()
    {
        return taskDefKey;
    }

    public void setTaskDefKey(String taskDefKey)
    {
        this.taskDefKey = taskDefKey;
    }

    public String getProcessInstanceId()
    {
        return processInstanceId;
    }

    public void setProcessInstanceId(String processInstanceId)
    {
        this.processInstanceId = processInstanceId;
    }

    public Long getProjectId()
    {
        return projectId;
    }

    public void setProjectId(Long projectId)
    {
        this.projectId = projectId;
    }

    public String getProjectCode()
    {
        return projectCode;
    }

    public void setProjectCode(String projectCode)
    {
        this.projectCode = projectCode;
    }

    public String getProjectName()
    {
        return projectName;
    }

    public void setProjectName(String projectName)
    {
        this.projectName = projectName;
    }

    public String getProjectType()
    {
        return projectType;
    }

    public void setProjectType(String projectType)
    {
        this.projectType = projectType;
    }

    public String getConstructionUnitName()
    {
        return constructionUnitName;
    }

    public void setConstructionUnitName(String constructionUnitName)
    {
        this.constructionUnitName = constructionUnitName;
    }

    public String getStage()
    {
        return stage;
    }

    public void setStage(String stage)
    {
        this.stage = stage;
    }

    public String getTaskName()
    {
        return taskName;
    }

    public void setTaskName(String taskName)
    {
        this.taskName = taskName;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public Integer getMaterialCount()
    {
        return materialCount;
    }

    public void setMaterialCount(Integer materialCount)
    {
        this.materialCount = materialCount;
    }

    public String getCreateTime()
    {
        return createTime;
    }

    public void setCreateTime(String createTime)
    {
        this.createTime = createTime;
    }

    public String getDueTime()
    {
        return dueTime;
    }

    public void setDueTime(String dueTime)
    {
        this.dueTime = dueTime;
    }

    public String getApprovalResult()
    {
        return approvalResult;
    }

    public void setApprovalResult(String approvalResult)
    {
        this.approvalResult = approvalResult;
    }

    public String getApprovalComment()
    {
        return approvalComment;
    }

    public void setApprovalComment(String approvalComment)
    {
        this.approvalComment = approvalComment;
    }

    public Long getOpinionId()
    {
        return opinionId;
    }

    public void setOpinionId(Long opinionId)
    {
        this.opinionId = opinionId;
    }

    public String getOpinionResult()
    {
        return opinionResult;
    }

    public void setOpinionResult(String opinionResult)
    {
        this.opinionResult = opinionResult;
    }

    public String getOpinionContent()
    {
        return opinionContent;
    }

    public void setOpinionContent(String opinionContent)
    {
        this.opinionContent = opinionContent;
    }

    public String getExpertUserName()
    {
        return expertUserName;
    }

    public void setExpertUserName(String expertUserName)
    {
        this.expertUserName = expertUserName;
    }

    public String getSubmittedTime()
    {
        return submittedTime;
    }

    public void setSubmittedTime(String submittedTime)
    {
        this.submittedTime = submittedTime;
    }

    public Boolean getResubmitFlag()
    {
        return resubmitFlag;
    }

    public void setResubmitFlag(Boolean resubmitFlag)
    {
        this.resubmitFlag = Boolean.TRUE.equals(resubmitFlag);
    }

    public String getResubmitStage()
    {
        return resubmitStage;
    }

    public void setResubmitStage(String resubmitStage)
    {
        this.resubmitStage = resubmitStage;
    }

    public String getResubmitStageName()
    {
        return resubmitStageName;
    }

    public void setResubmitStageName(String resubmitStageName)
    {
        this.resubmitStageName = resubmitStageName;
    }

    public String getCorrectionComment()
    {
        return correctionComment;
    }

    public void setCorrectionComment(String correctionComment)
    {
        this.correctionComment = correctionComment;
    }

    public List<ApprovalReviewOpinion> getReturnOpinions()
    {
        return returnOpinions;
    }

    public void setReturnOpinions(List<ApprovalReviewOpinion> returnOpinions)
    {
        this.returnOpinions = returnOpinions == null ? new ArrayList<>() : returnOpinions;
    }

    public List<MaterialVo> getMaterials()
    {
        return materials;
    }

    public void setMaterials(List<MaterialVo> materials)
    {
        this.materials = materials;
    }

    public static class MaterialVo
    {
        private Long materialId;
        private String materialType;
        private String materialName;
        private String fileName;
        private String fileUrl;
        private String uploadedTime;

        public Long getMaterialId()
        {
            return materialId;
        }

        public void setMaterialId(Long materialId)
        {
            this.materialId = materialId;
        }

        public String getMaterialType()
        {
            return materialType;
        }

        public void setMaterialType(String materialType)
        {
            this.materialType = materialType;
        }

        public String getMaterialName()
        {
            return materialName;
        }

        public void setMaterialName(String materialName)
        {
            this.materialName = materialName;
        }

        public String getFileName()
        {
            return fileName;
        }

        public void setFileName(String fileName)
        {
            this.fileName = fileName;
        }

        public String getFileUrl()
        {
            return fileUrl;
        }

        public void setFileUrl(String fileUrl)
        {
            this.fileUrl = fileUrl;
        }

        public String getUploadedTime()
        {
            return uploadedTime;
        }

        public void setUploadedTime(String uploadedTime)
        {
            this.uploadedTime = uploadedTime;
        }
    }
}
