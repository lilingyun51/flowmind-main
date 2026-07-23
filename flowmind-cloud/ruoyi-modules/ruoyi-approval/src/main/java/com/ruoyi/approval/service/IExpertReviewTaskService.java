package com.ruoyi.approval.service;

import com.ruoyi.approval.domain.bo.ApprovalSubmitExpertOpinionBo;
import com.ruoyi.approval.domain.bo.ExpertReviewTaskQueryBo;
import com.ruoyi.approval.domain.vo.ExpertReviewTaskVo;
import com.ruoyi.common.core.web.page.TableDataInfo;

public interface IExpertReviewTaskService {
    TableDataInfo selectExpertReviewTasks(ExpertReviewTaskQueryBo queryBo);

    ExpertReviewTaskVo selectExpertReviewTaskByTaskId(String taskId);

    void submitOpinion(String taskId, ApprovalSubmitExpertOpinionBo bo);

    TableDataInfo selectExpertReviewHistory(ExpertReviewTaskQueryBo queryBo);

    ExpertReviewTaskVo selectExpertReviewHistoryByOpinionId(Long opinionId);
}
