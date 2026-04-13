package com.ruoyi.system.listener;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.system.domain.SysNotice;
import com.ruoyi.system.service.ISysNoticeService;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * 独立的消息消费中心
 */
@Component
public class FlowMessageConsumer {

    private static final Logger log = LoggerFactory.getLogger(FlowMessageConsumer.class);

    @Autowired
    private ISysNoticeService noticeService;

    // 监听指定的 Topic
    @KafkaListener(topics = "flow-task-event-topic", groupId = "ruoyi-message-group")
    public void consumeFlowTaskEvent(String message) {
        log.info("消息中心接收到工作流事件: {}", message);

        try {
            JSONObject data = JSON.parseObject(message);
            String assignee = data.getString("assignee");
            String taskName = data.getString("taskName");

            // 如果任务有明确的办理人，则创建一条站内信
            if (StringUtils.isNotEmpty(assignee)) {
                SysNotice notice = new SysNotice();
                notice.setNoticeTitle("您有新的待办任务: " + taskName);
                notice.setNoticeType("1"); // 1为通知，根据字典配置
                // 这里可以拼接前端路由，点击直接跳转审批页
                notice.setNoticeContent("流程实例已流转至您所在节点，请及时处理。任务ID: " + data.getString("taskId"));
                notice.setStatus("0"); // 正常状态
                notice.setCreateBy("System");

                // 调用若依原生的服务插入数据库
                noticeService.insertNotice(notice);

                log.info("已成功为用户 [{}] 生成待办通知", assignee);
            }
        } catch (Exception e) {
            log.error("消费工作流消息失败", e);
        }
    }
}