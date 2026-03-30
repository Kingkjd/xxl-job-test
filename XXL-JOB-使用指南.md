# XXL-Job 执行器使用指南

## 已创建的任务处理器

### 1. SampleXxlJob - 示例任务
位置：`jobhandler.SampleXxlJob`

**任务列表：**
- `demoJobHandler` - 基础演示任务
  - 功能：简单的定时任务示例
  - 参数：任意字符串
  - 执行频率：每秒打印一次日志，共 5 次

- `shardingJobHandler` - 分片广播任务
  - 功能：演示分片广播模式
  - 参数：任意字符串
  - 特点：支持分片处理，适合大数据量场景

- `glueJobHandler` - GLUE 模式任务
  - 功能：支持在调度中心在线编辑代码
  - 参数：任意字符串

### 2. DataMigrationJobHandler - 数据迁移任务
位置：`jobhandler.DataMigrationJobHandler`

**任务列表：**
- `dataMigrationJob` - 数据迁移任务
  - 功能：批量数据处理和迁移
  - 参数：配置参数（如批次大小等）
  - 特点：
    - 支持超时检测
    - 分批处理
    - 详细的进度日志
    - 错误处理机制

- `dataSyncJob` - 数据同步任务
  - 功能：数据同步处理
  - 参数：同步配置
  - 特点：支持分片处理

### 3. HttpJobHandler - HTTP 调用任务
位置：`jobhandler.HttpJobHandler`

**任务列表：**
- `httpCallJob` - HTTP 调用任务
  - 功能：模拟 HTTP 请求调用
  - 参数：请求参数
  - 特点：错误处理和日志记录

- `reportJob` - 报表生成任务
  - 功能：生成报表并发送通知
  - 参数：报表配置
  - 特点：多步骤处理，包含执行耗时统计

## 配置说明

### application.yml 配置
```yaml
xxl:
  job:
    admin:
      addresses: http://127.0.0.1:8080/xxl-job-admin  # 调度中心地址
      accessToken: default_token                      # 访问令牌
    executor:
      appname: data-migration-executor                # 执行器名称
      port: 9999                                      # 执行器端口
      logpath: D:/applogs/xxl-job/jobhandler          # 日志路径 (Windows)
      logretentiondays: 30                            # 日志保留天数
```

## 在 XXL-Job 调度中心配置步骤

### 1. 登录调度中心
访问：http://127.0.0.1:8080/xxl-job-admin

### 2. 创建执行器
- 进入"执行器管理"页面
- 点击"新增执行器"
- 配置信息：
  - AppName: `data-migration-executor`
  - 名称：数据迁移执行器
  - 注册方式：自动注册
  - 机器地址：留空（自动注册）

### 3. 创建任务
- 进入"任务管理"页面
- 点击"新增任务"
- 配置示例：

**基础任务配置：**
```
执行器：数据迁移执行器
JobHandler：demoJobHandler
运行模式：BEAN
触发 CRON：0/5 * * * * ? (每 5 秒执行一次)
```

**分片任务配置：**
```
执行器：数据迁移执行器
JobHandler：shardingJobHandler
运行模式：BEAN
触发 CRON：0 0/1 * * * ? (每分钟执行一次)
分片参数：0/2 或 2/2 等
```

**数据迁移任务配置：**
```
执行器：数据迁移执行器
JobHandler：dataMigrationJob
运行模式：BEAN
触发 CRON：0 0 2 * * ? (每天凌晨 2 点执行)
任务参数：batchSize=100
```

## 运行项目

### 方式一：使用 Maven
```bash
mvn spring-boot:run
```

### 方式二：使用 IDE
直接运行 `Demo1Application.java` 的 main 方法

### 方式三：打包运行
```bash
mvn clean package
java -jar target/demo1-0.0.1-SNAPSHOT.jar
```

## 验证执行器启动

启动成功后，控制台会显示：
```
xxl-job executor start success.
executor appname: data-migration-executor
address: http://ip:9999/
```

## 日志查看

日志文件位置：`D:/applogs/xxl-job/jobhandler/`

日志文件命名规则：
- `xxl_job_executor.log` - 执行器日志
- `xxl_job_jobhandler.log` - 任务处理日志

## 最佳实践

1. **任务命名规范**
   - 使用有意义的名称，如 `dataMigrationJob`
   - 避免使用中文命名

2. **日志记录**
   - 使用 `XxlJobHelper.log()` 记录关键信息
   - 记录任务开始、结束、进度
   - 记录异常信息

3. **超时处理**
   - 使用 `XxlJobHelper.jobIsTimeout()` 检测超时
   - 合理设置任务超时时间

4. **分片处理**
   - 大数据量场景使用分片广播
   - 通过 `XxlJobHelper.getShardIndex()` 和 `getShardTotal()` 获取分片信息

5. **错误处理**
   - 捕获异常并返回 `ReturnT.FAIL`
   - 记录详细的错误信息
   - 支持失败重试

## 常见问题

### Q1: 执行器无法注册到调度中心？
- 检查调度中心地址是否正确
- 检查端口是否被占用
- 检查网络连通性

### Q2: 任务执行失败？
- 查看执行器日志
- 检查 JobHandler 名称是否匹配
- 确认任务参数格式

### Q3: 分片任务不生效？
- 确认调度中心配置了分片参数
- 确认运行模式为 BEAN
- 检查分片逻辑是否正确

## 扩展开发

创建新的任务处理器：
```java
@Component
public class CustomJobHandler {
    
    @XxlJob("customJob")
    public ReturnT<String> customJob(String param) throws Exception {
        XxlJobHelper.log("任务开始，参数：{}", param);
        
        // 业务逻辑
        
        return ReturnT.SUCCESS;
    }
}
```

## 技术支持

如有问题，请参考：
- XXL-Job 官方文档：https://www.xuxueli.com/xxl-job/
- 查看项目日志
- 联系开发团队
