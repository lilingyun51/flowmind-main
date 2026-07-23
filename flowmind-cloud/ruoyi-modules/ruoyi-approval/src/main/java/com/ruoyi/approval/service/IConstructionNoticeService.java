package com.ruoyi.approval.service;

import com.ruoyi.approval.domain.ApprovalNotice;

import java.util.List;

public interface IConstructionNoticeService {
    List<ApprovalNotice> selectConstructionNotices(ApprovalNotice notice, Long userId);

    int markNoticeRead(Long noticeId, Long userId, String username);
}
