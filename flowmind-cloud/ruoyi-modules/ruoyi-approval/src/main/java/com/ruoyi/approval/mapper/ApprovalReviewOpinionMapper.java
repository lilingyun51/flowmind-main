package com.ruoyi.approval.mapper;

import com.ruoyi.approval.domain.ApprovalReviewOpinion;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ApprovalReviewOpinionMapper {
    int insertReviewOpinion(ApprovalReviewOpinion opinion);

    int countByTaskId(String taskId);

    List<ApprovalReviewOpinion> selectByProjectId(@Param("projectId") Long projectId,
                                                  @Param("stage") String stage);
}
