# Exam AI 本地运行包

这是一个可本地运行的考试 AI 学习系统。

目录说明：

```text
exam-ai-server   后端 Spring Boot
exam-ai-web      前端 Vue + Vite
python-ocr       可选 OCR 服务
release          打包后的单 jar 运行目录
config.bat       本机配置
```

## 给另一台电脑运行

1. 把整个 `exam-ai` 文件夹复制到对方电脑。
2. 确认对方已安装 JDK 17、Node.js、MySQL 8。
3. 打开 `config.bat`，修改 MySQL 用户名和密码。
4. 双击 `init-db.bat` 初始化数据库。
5. 双击 `start-dev.bat` 启动后端和前端。
6. 打开 `http://127.0.0.1:5173`。

## 可选功能

如果要使用 OCR，先安装 Python 3，然后双击：

```text
start-ocr.bat
```

如果要使用 AI 功能，在 `config.bat` 里填写：

```bat
set DEEPSEEK_API_KEY=你的 DeepSeek Key
```

## 打包成发布版

在开发电脑上双击：

```text
build-release.bat
```

脚本会把前端构建进后端，然后生成 `release` 目录。把 `release` 目录给别人后，对方只需要配置 MySQL 并双击 `start.bat`。
