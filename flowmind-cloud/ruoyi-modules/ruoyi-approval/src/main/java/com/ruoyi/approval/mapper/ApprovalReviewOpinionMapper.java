package com.ruoyi.approval.mapper;

import com.ruoyi.approval.domain.ApprovalReviewOpinion;

public interface ApprovalReviewOpinionMapper {
    int insertReviewOpinion(ApprovalReviewOpinion opinion);

    int countByTaskId(String taskId);
}
