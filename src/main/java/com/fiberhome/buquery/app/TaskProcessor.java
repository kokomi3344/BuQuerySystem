package com.fiberhome.buquery.app;

import com.fiberhome.buquery.dao.TaskCommandDao;
import com.fiberhome.buquery.dao.TaskDao;
import com.fiberhome.buquery.dao.TaskParamDao;
import com.fiberhome.buquery.entity.TaskCommandEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 任务处理器
 * 系统核心调度组件，负责定时轮询待执行的任务指令
 * 将待执行的任务指令从数据库取出并放入任务队列，由队列工作线程执行
 * 使用Spring @Scheduled注解实现定时调度
 */
@Component
public class TaskProcessor {

    private static final Logger logger = LoggerFactory.getLogger(TaskProcessor.class);

    @Autowired
    private TaskDao taskDao;

    @Autowired
    private TaskParamDao taskParamDao;

    @Autowired
    private TaskCommandDao taskCommandDao;

    @Autowired
    private TaskQueue taskQueue;

    /**
     * 定时轮询待执行的任务指令
     * 每50秒执行一次（fixedDelay = 50000毫秒）
     * 处理流程：
     * 1. 查询所有状态为pending的任务指令
     * 2. 更新指令的开始时间
     * 3. 将指令放入任务队列等待执行
     */
    @Scheduled(fixedDelay = 50000)
    public void processTasks() {
        try {
            logger.info("开始轮询待执行任务指令...");
            
            // 1. 查询待执行的指令（status='pending'）
            List<TaskCommandEntity> pendingCommands = taskCommandDao.getPendingCommands();
            
            if (pendingCommands == null || pendingCommands.isEmpty()) {
                logger.info("没有待执行的任务指令");
                return;
            }
            
            logger.info("获取到 {} 条待执行任务指令", pendingCommands.size());
            
            // 2. 将指令放入队列
            for (TaskCommandEntity command : pendingCommands) {
                // 更新指令状态为 running
                long now = System.currentTimeMillis() / 1000;
                taskCommandDao.updateCommandStartTime(command.getOpId(), now);
                
                // 放入队列等待执行
                taskQueue.add(command);
                
                logger.info("任务指令已入队: opId={}, taskId={}, resourceCode={}", 
                        command.getOpId(), command.getTaskId(), command.getResourceCode());
            }
            
            logger.info("本轮轮询完成，共处理 {} 条指令", pendingCommands.size());
            
        } catch (Exception e) {
            logger.error("任务轮询处理异常", e);
        }
    }
}
