package com.ruoyi.approval.service.impl;

import com.ruoyi.approval.domain.ApprovalNotice;
import com.ruoyi.approval.mapper.ApprovalNoticeMapper;
import com.ruoyi.approval.service.IConstructionNoticeService;
import com.ruoyi.common.core.exception.ServiceException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ConstructionNoticeServiceImpl implements IConstructionNoticeService {
    private final ApprovalNoticeMapper noticeMapper;

    public ConstructionNoticeServiceImpl(ApprovalNoticeMapper noticeMapper) {
        this.noticeMapper = noticeMapper;
    }

    @Override
    public List<ApprovalNotice> selectConstructionNotices(ApprovalNotice notice, Long userId) {
        ApprovalNotice query = notice == null ? new ApprovalNotice() : notice;
        query.setReceiverUserId(userId);
        return noticeMapper.selectConstructionNotices(query);
    }

    @Override
    public int markNoticeRead(Long noticeId, Long userId, String username) {
        if (noticeId == null) {
            throw new ServiceException("Notice id is required");
        }
        return noticeMapper.updateNoticeReadStatus(noticeId, userId, username);
    }
}
