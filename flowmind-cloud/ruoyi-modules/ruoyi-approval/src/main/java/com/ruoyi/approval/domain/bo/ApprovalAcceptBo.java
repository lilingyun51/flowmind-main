package com.ruoyi.approval.domain.bo;

import java.io.Serializable;

public class ApprovalAcceptBo implements Serializable {
    private static final long serialVersionUID = 1L;

    private String taskId;
    private String acceptResult;
    private String comment;

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public String getAcceptResult() {
        return acceptResult;
    }

    public void setAcceptResult(String acceptResult) {
        this.acceptResult = acceptResult;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}
