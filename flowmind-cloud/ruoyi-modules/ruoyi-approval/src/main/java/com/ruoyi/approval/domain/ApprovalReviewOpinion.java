package com.ruoyi.approval.domain;

import java.io.Serializable;
import java.util.Date;

public class ApprovalReviewOpinion implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long opinionId;
    private Long projectId;
    private String taskId;
    private String processInstanceId;
    private String stage;
    private Long expertUserId;
    private String expertUserName;
    private String opinionResult;
    private String opinionContent;
    private Date submittedTime;
    private String createBy;
    private Date createTime;
    private String updateBy;
    private Date updateTime;

    public Long getOpinionId() {
        return opinionId;
    }

    public void setOpinionId(Long opinionId) {
        this.opinionId = opinionId;
    }

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public String getProcessInstanceId() {
        return processInstanceId;
    }

    public void setProcessInstanceId(String processInstanceId) {
        this.processInstanceId = processInstanceId;
    }

    public String getStage() {
        return stage;
    }

    public void setStage(String stage) {
        this.stage = stage;
    }

    public Long getExpertUserId() {
        return expertUserId;
    }

    public void setExpertUserId(Long expertUserId) {
        this.expertUserId = expertUserId;
    }

    public String getExpertUserName() {
        return expertUserName;
    }

    public void setExpertUserName(String expertUserName) {
        this.expertUserName = expertUserName;
    }

    public String getOpinionResult() {
        return opinionResult;
    }

    public void setOpinionResult(String opinionResult) {
        this.opinionResult = opinionResult;
    }

    public String getOpinionContent() {
        return opinionContent;
    }

    public void setOpinionContent(String opinionContent) {
        this.opinionContent = opinionContent;
    }

    public Date getSubmittedTime() {
        return submittedTime;
    }

    public void setSubmittedTime(Date submittedTime) {
        this.submittedTime = submittedTime;
    }

    public String getCreateBy() {
        return createBy;
    }

    public void setCreateBy(String createBy) {
        this.createBy = createBy;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public String getUpdateBy() {
        return updateBy;
    }

    public void setUpdateBy(String updateBy) {
        this.updateBy = updateBy;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }
}
