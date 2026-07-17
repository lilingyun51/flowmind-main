package com.ruoyi.approval.domain.bo;

import java.io.Serializable;

public class ApprovalSubmitProjectBo implements Serializable {
    private static final long serialVersionUID = 1L;

    private String comment;

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}
