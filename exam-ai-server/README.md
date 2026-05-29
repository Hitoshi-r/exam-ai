# Exam AI 后端

## 启动前准备

1. MySQL 创建表：

```sql
source src/main/resources/sql/schema.sql;
```

2. 如果要使用 DeepSeek：

PowerShell：

```powershell
$env:DEEPSEEK_API_KEY="你的 DeepSeek Key"
```

3. 启动后端：

```powershell
cd E:\exam-ai\exam-ai-server
mvn spring-boot:run
```

或：

```powershell
mvn clean package
java -jar target\exam-ai-server-0.0.1-SNAPSHOT.jar
```

后端地址：http://localhost:8080
