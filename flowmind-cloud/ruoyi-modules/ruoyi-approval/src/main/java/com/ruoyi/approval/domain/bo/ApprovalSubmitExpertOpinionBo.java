package com.ruoyi.approval.domain.bo;

import java.io.Serializable;

public class ApprovalSubmitExpertOpinionBo implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long projectId;
    private String taskId;
    private String stage;
    private String opinionResult;
    private String opinionContent;
    private String result;
    private String opinion;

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

    public String getStage() {
        return stage;
    }

    public void setStage(String stage) {
        this.stage = stage;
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

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public String getOpinion() {
        return opinion;
    }

    public void setOpinion(String opinion) {
        this.opinion = opinion;
    }
}
