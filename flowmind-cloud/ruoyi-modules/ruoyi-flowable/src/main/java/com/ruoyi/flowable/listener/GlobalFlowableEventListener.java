package com.ruoyi.flowable.listener;

import com.alibaba.fastjson2.JSON;
import org.flowable.common.engine.api.delegate.event.FlowableEngineEventType;
import org.flowable.common.engine.api.delegate.event.FlowableEntityEvent;
import org.flowable.common.engine.api.delegate.event.FlowableEvent;
import org.flowable.common.engine.api.delegate.event.FlowableEventListener;
import org.flowable.task.api.Task; // 【修复点1】改用标准的公共接口 Task
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 全局工作流事件观察者
 */
@Component
public class GlobalFlowableEventListener implements FlowableEventListener {

    private static final Logger log = LoggerFactory.getLogger(GlobalFlowableEventListener.class);

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    // 定义统一的 Kafka Topic
    private static final String FLOW_TOPIC = "flow-task-event-topic";

    @Override
    public void onEvent(FlowableEvent event) {
        // 我们只观察 "任务创建" 事件
        if (event.getType() == FlowableEngineEventType.TASK_CREATED) {

            // 【修复点2】使用正确的 FlowableEntityEvent 转型，并获取 Task 接口对象
            FlowableEntityEvent entityEvent = (FlowableEntityEvent) event;
            Task task = (Task) entityEvent.getEntity();

            log.info("观察到新任务产生: {}", task.getName());

            // 提取关键信息
            Map<String, Object> messageData = new HashMap<>();
            messageData.put("taskId", task.getId());
            messageData.put("taskName", task.getName());
            messageData.put("assignee", task.getAssignee()); // 任务办理人
            messageData.put("processInstanceId", task.getProcessInstanceId());
            messageData.put("createTime", task.getCreateTime());
c
            // 将对象转为 JSON 字符串发送到 Kafka
            String messageJson = JSON.toJSONString(messageData);
            kafkaTemplate.send(FLOW_TOPIC, messageJson);
        }
    }

    @Override
    public boolean isFailOnException() {
        return false;
    }

    @Override
    public boolean isFireOnTransactionLifecycleEvent() {
        return false;
    }

    @Override
    public String getOnTransaction() {
        return null; // 返回 null 表示不依赖特定事务阶段，默认在事件发生时立即触发
    }
}