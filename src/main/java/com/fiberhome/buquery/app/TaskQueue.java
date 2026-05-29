package com.fiberhome.buquery.app;

import com.fiberhome.buquery.dao.TaskParamDao;
import com.fiberhome.buquery.entity.TaskCommandEntity;
import com.fiberhome.buquery.entity.TaskParamEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.CountDownLatch;

/**
 * 任务队列管理器
 * 负责管理第三方接口请求的任务队列，提供异步任务处理能力
 * 使用阻塞队列+线程池模式，实现任务的并发处理
 * 工作流程：任务入队 -> 工作线程消费 -> 调用第三方接口 -> 处理结果
 */
@Component
public class TaskQueue {

    private static final Logger logger = LoggerFactory.getLogger(TaskQueue.class);

    @Autowired
    private ApiClient apiClient;

    @Autowired
    private ResultHandler resultHandler;

    @Autowired
    private TaskParamDao taskParamDao;

    /** 任务指令阻塞队列，用于生产者-消费者模式 */
    private BlockingQueue<TaskCommandEntity> queue = new LinkedBlockingQueue<>();
    
    /** 线程池，用于并发执行任务 */
    private ExecutorService executorService;

    /**
     * 初始化方法
     * 创建固定大小为10的线程池，并启动10个消费线程
     * 消费线程持续监听队列，有新任务时自动处理
     */
    @PostConstruct
    public void init() {
        executorService = Executors.newFixedThreadPool(10);
        
        for (int i = 0; i < 10; i++) {
            executorService.submit(new TaskWorker());
        }
        
        logger.info("任务队列初始化完成，启动10个消费线程");
    }

    /**
     * 将任务指令添加到队列
     * @param command 任务指令实体，包含操作ID、任务ID、资源编码等信息
     */
    public void add(TaskCommandEntity command) {
        try {
            queue.put(command);
            logger.info("任务指令已入队: opId={}, resourceCode={}", command.getOpId(), command.getResourceCode());
        } catch (InterruptedException e) {
            logger.error("任务入队失败: opId={}", command.getOpId(), e);
            Thread.currentThread().interrupt();
        }
    }

    /**
     * 从队列中获取任务指令（阻塞方法）
     * 如果队列为空，则等待直到有新任务
     * @return 任务指令实体
     */
    public TaskCommandEntity take() throws InterruptedException {
        return queue.take();
    }

    /**
     * 任务工作线程
     * 持续从队列中获取任务并执行
     */
    private class TaskWorker implements Runnable {

        @Override
        public void run() {
            logger.info("任务工作线程启动");
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    TaskCommandEntity command = take();
                    logger.info("从队列获取任务: opId={}, resourceCode={}", command.getOpId(), command.getResourceCode());
                    
                    executeCommand(command);
                    
                } catch (InterruptedException e) {
                    logger.warn("任务工作线程被中断");
                    Thread.currentThread().interrupt();
                    break;
                } catch (Exception e) {
                    logger.error("任务执行异常", e);
                }
            }
            logger.info("任务工作线程退出");
        }

        /**
         * 执行单个任务指令
         * 处理流程：
         * 1. 根据任务ID获取参数信息
         * 2. 查找匹配的资源参数
         * 3. 调用第三方接口获取数据
         * 4. 处理接口返回结果
         * @param command 任务指令实体
         */
        private void executeCommand(TaskCommandEntity command) {
            try {
                logger.info("开始执行任务指令: opId={}, taskId={}, resourceCode={}", 
                        command.getOpId(), command.getTaskId(), command.getResourceCode());
                
                List<TaskParamEntity> params = taskParamDao.getParamsByTaskId(command.getTaskId());
                if (params == null || params.isEmpty()) {
                    logger.error("未找到任务参数: taskId={}", command.getTaskId());
                    resultHandler.handleResult(command.getResourceCode(), "{\"error\":\"未找到任务参数\"}", 
                            command.getTaskId(), command.getOpId());
                    return;
                }

                TaskParamEntity matchedParam = findMatchingParam(params, command.getResourceCode());
                if (matchedParam == null) {
                    logger.error("未找到匹配参数: taskId={}, resourceCode={}", command.getTaskId(), command.getResourceCode());
                    resultHandler.handleResult(command.getResourceCode(), "{\"error\":\"未找到匹配参数\"}", 
                            command.getTaskId(), command.getOpId());
                    return;
                }

                String queryType = matchedParam.getQueryType();
                String queryValue = matchedParam.getQueryValue();

                String responseData = apiClient.requestData(command.getResourceCode(), queryType, queryValue);
                
                resultHandler.handleResult(command.getResourceCode(), responseData, 
                        command.getTaskId(), command.getOpId());
                
                logger.info("任务指令执行完成: opId={}", command.getOpId());
                
            } catch (Exception e) {
                logger.error("任务指令执行失败: opId={}", command.getOpId(), e);
                resultHandler.handleResult(command.getResourceCode(), "{\"error\":\"" + e.getMessage() + "\"}", 
                        command.getTaskId(), command.getOpId());
            }
        }

        /**
         * 查找与资源编码匹配的参数
         * 如果找不到匹配的参数，则返回第一个参数作为默认值
         * @param params 参数列表
         * @param resourceCode 资源编码
         * @return 匹配的参数实体，找不到则返回null
         */
        private TaskParamEntity findMatchingParam(List<TaskParamEntity> params, String resourceCode) {
            for (TaskParamEntity param : params) {
                if (resourceCode.equals(param.getResourceCode())) {
                    return param;
                }
            }
            return params.get(0);
        }
    }

    /**
     * 并行执行多个任务指令
     * 使用CountDownLatch等待所有任务完成
     * @param commands 任务指令列表
     */
    public void executeCommandsParallel(List<TaskCommandEntity> commands) {
        if (commands == null || commands.isEmpty()) {
            logger.info("没有需要执行的任务指令");
            return;
        }

        logger.info("开始并行执行 {} 个任务指令", commands.size());

        CountDownLatch latch = new CountDownLatch(commands.size());

        for (TaskCommandEntity command : commands) {
            executorService.submit(() -> {
                try {
                    new TaskWorker().executeCommand(command);
                } catch (Exception e) {
                    logger.error("并行执行任务失败: opId={}", command.getOpId(), e);
                } finally {
                    latch.countDown();
                }
            });
        }

        try {
            latch.await();
            logger.info("所有任务指令执行完成");
        } catch (InterruptedException e) {
            logger.error("等待任务完成被中断", e);
            Thread.currentThread().interrupt();
        }
    }
}
