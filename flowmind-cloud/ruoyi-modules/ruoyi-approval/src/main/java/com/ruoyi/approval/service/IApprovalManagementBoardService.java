package com.ruoyi.approval.service;

import com.ruoyi.approval.domain.vo.ApprovalManagementBoardVo;
import com.ruoyi.approval.domain.vo.ApprovalManagementStatisticsVo;

/**
 * 厅主管项目综合看板服务.
 */
public interface IApprovalManagementBoardService
{
    ApprovalManagementBoardVo getBoard();

    ApprovalManagementStatisticsVo getStatistics();
}
