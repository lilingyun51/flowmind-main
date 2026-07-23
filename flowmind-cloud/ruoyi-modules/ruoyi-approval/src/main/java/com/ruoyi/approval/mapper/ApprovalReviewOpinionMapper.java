package com.ruoyi.approval.mapper;

import com.ruoyi.approval.domain.ApprovalReviewOpinion;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ApprovalReviewOpinionMapper {
    int insertReviewOpinion(ApprovalReviewOpinion opinion);

    int countByTaskId(String taskId);

    List<ApprovalReviewOpinion> selectHistoryByExpertUserId(@Param("expertUserId") Long expertUserId);

    ApprovalReviewOpinion selectHistoryByOpinionIdAndExpertUserId(@Param("opinionId") Long opinionId,
                                                                  @Param("expertUserId") Long expertUserId);

    List<ApprovalReviewOpinion> selectByProjectId(@Param("projectId") Long projectId,
                                                  @Param("stage") String stage);
}
