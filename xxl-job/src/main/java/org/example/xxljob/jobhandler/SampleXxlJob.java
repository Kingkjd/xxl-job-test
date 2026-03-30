package org.example.xxljob.jobhandler;

import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.handler.annotation.XxlJob;
import org.springframework.stereotype.Component;

@Component
public class SampleXxlJob {

    @XxlJob("demoJobHandler")
    public ReturnT<String> demoJobHandler(String param) throws Exception {
        System.out.println("任务开始执行，参数：" + param);
        
        for (int i = 0; i < 5; i++) {
            System.out.println("执行第 " + (i + 1) + " 次");
            Thread.sleep(1000);
        }
        
        System.out.println("任务执行完成");
        return ReturnT.SUCCESS;
    }

    @XxlJob("shardingJobHandler")
    public ReturnT<String> shardingJobHandler(String param) throws Exception {
        int shardIndex = com.xxl.job.core.context.XxlJobHelper.getShardIndex();
        int shardTotal = com.xxl.job.core.context.XxlJobHelper.getShardTotal();
        
        System.out.println("分片任务执行，当前分片：" + shardIndex + "/" + shardTotal);
        System.out.println("参数：" + param);
        
        Thread.sleep(2000);
        
        return ReturnT.SUCCESS;
    }

    @XxlJob("dataMigrationJob")
    public ReturnT<String> dataMigrationJob(String param) throws Exception {
        System.out.println("数据迁移任务开始，参数：" + param);
        
        System.out.println("正在处理数据迁移...");
        Thread.sleep(3000);
        
        System.out.println("数据迁移完成");
        return ReturnT.SUCCESS;
    }
}
