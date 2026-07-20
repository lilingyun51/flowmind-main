package com.ruoyi.approval.domain.bo;

import java.io.Serializable;

public class ApprovalCorrectionBo implements Serializable {
    private static final long serialVersionUID = 1L;

    private String taskId;
    private String stage;
    private String comment;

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

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}
