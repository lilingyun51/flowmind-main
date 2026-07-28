package com.ruoyi.approval.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.approval.domain.ApprovalProjectMaterial;
import com.ruoyi.approval.domain.ApprovalReviewOpinion;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 厅主管办理待办时查看的项目详情.
 */
public class ManagementProjectDetailVo {
    private Long projectId;
    private String projectCode;
    private String projectName;
    private String projectType;
    private String constructionUnitName;
    private String applicantUserName;
    private String status;
    private String stage;
    private String approvalResult;
    private String approvalComment;
    private String remark;
    private Boolean resubmitFlag = Boolean.FALSE;
    private String resubmitStage;
    private String resubmitStageName;
    private String correctionComment;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    private List<ApprovalProjectMaterial> materials = new ArrayList<>();
    private List<ApprovalReviewOpinion> returnOpinions = new ArrayList<>();

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public String getProjectCode() {
        return projectCode;
    }

    public void setProjectCode(String projectCode) {
        this.projectCode = projectCode;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getProjectType() {
        return projectType;
    }

    public void setProjectType(String projectType) {
        this.projectType = projectType;
    }

    public String getConstructionUnitName() {
        return constructionUnitName;
    }

    public void setConstructionUnitName(String constructionUnitName) {
        this.constructionUnitName = constructionUnitName;
    }

    public String getApplicantUserName() {
        return applicantUserName;
    }

    public void setApplicantUserName(String applicantUserName) {
        this.applicantUserName = applicantUserName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getStage() {
        return stage;
    }

    public void setStage(String stage) {
        this.stage = stage;
    }

    public String getApprovalResult() {
        return approvalResult;
    }

    public void setApprovalResult(String approvalResult) {
        this.approvalResult = approvalResult;
    }

    public String getApprovalComment() {
        return approvalComment;
    }

    public void setApprovalComment(String approvalComment) {
        this.approvalComment = approvalComment;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public Boolean getResubmitFlag() {
        return resubmitFlag;
    }

    public void setResubmitFlag(Boolean resubmitFlag) {
        this.resubmitFlag = Boolean.TRUE.equals(resubmitFlag);
    }

    public String getResubmitStage() {
        return resubmitStage;
    }

    public void setResubmitStage(String resubmitStage) {
        this.resubmitStage = resubmitStage;
    }

    public String getResubmitStageName() {
        return resubmitStageName;
    }

    public void setResubmitStageName(String resubmitStageName) {
        this.resubmitStageName = resubmitStageName;
    }

    public String getCorrectionComment() {
        return correctionComment;
    }

    public void setCorrectionComment(String correctionComment) {
        this.correctionComment = correctionComment;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public List<ApprovalProjectMaterial> getMaterials() {
        return materials;
    }

    public void setMaterials(List<ApprovalProjectMaterial> materials) {
        this.materials = materials == null ? new ArrayList<>() : materials;
    }

    public List<ApprovalReviewOpinion> getReturnOpinions() {
        return returnOpinions;
    }

    public void setReturnOpinions(List<ApprovalReviewOpinion> returnOpinions) {
        this.returnOpinions = returnOpinions == null ? new ArrayList<>() : returnOpinions;
    }
}
