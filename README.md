# Web 自动化测试框架 (Java + Cucumber + JUnit + Allure)

## 📌 项目概述
本项目是一个基于 **Java、Maven、Selenium、Cucumber、JUnit、Allure** 的企业级 Web 自动化测试框架。  
框架特点：  
- 支持 **跨浏览器运行**（Chrome/Firefox/Edge/Safari）  
- 多环境配置（dev/qa/prod）  
- 数据驱动（CSV/JSON/Excel/数据库）  
- 日志系统（Log4j2）  
- 截图与验证码识别  
- CI/CD 集成（Jenkins, GitHub Actions）  
- 可视化报告（Allure）  

## 🛠️ 技术栈
- **语言**: Java  
- **构建工具**: Maven  
- **测试框架**: Cucumber + JUnit  
- **自动化工具**: Selenium WebDriver + WebDriverManager  
- **报告工具**: Allure  
- **日志**: Log4j2  
- **数据源**: CSV, JSON, Excel, 数据库  

## 📂 项目结构
```
project-root
│── pom.xml                    # Maven 配置文件
│── README.md                  # 项目说明文档
│── config-dev.properties      # 开发环境配置
│── config-qa.properties       # 测试环境配置
│── config-prod.properties     # 生产环境配置
│── driver                     # 本地浏览器驱动（备用）
│   ├── chromedriver.exe
│   └── geckodriver.exe
│── data                       # 测试数据
│   ├── testdata.csv
│   ├── users.json
│   └── testdata.xlsx
│── src
│   ├── main
│   │   └── java
│   │       ├── pages          # Page Object 类
│   │       │   ├── BasePage.java
│   │       │   ├── LoginPage.java
│   │       │   ├── HomePage.java
│   │       │   └── ...
│   │       └── utils          # 工具类
│   │           ├── ScreenshotUtil.java
│   │           ├── WaitUtil.java
│   │           ├── ConfigReader.java
│   │           ├── CaptchaUtil.java
│   │           ├── DataProviderUtil.java
│   │           └── LoggerUtil.java
│   │
│   └── test
│       ├── java
│       │   ├── stepDefinitions # Step 定义
│       │   │   ├── LoginSteps.java
│       │   │   ├── RegistrationSteps.java
│       │   │   └── ...
│       │   ├── runners        # Cucumber Runner
│       │   │   ├── TestRunner.java
│       │   │   └── ParallelTestRunner.java
│       │   ├── hooks          # Before/After Hooks
│       │   │   └── Hooks.java
│       │
│       └── resources
│           ├── features       # Feature 文件
│           │   ├── login.feature
│           │   ├── registration.feature
│           │   └── ...
│           └── log4j2.xml     # 日志配置
```

## 🚀 使用方法
### 1. 克隆项目
```bash
git clone <repo-url>
cd web-auto-framework
```

### 2. 切换环境
```bash
# 开发环境
mvn clean test -Denv=dev

# 测试环境
mvn clean test -Denv=qa

# 生产环境
mvn clean test -Denv=prod
```

### 3. 运行测试
```bash
# 运行所有测试
mvn clean test

# 运行特定标签的测试
mvn clean test -Dcucumber.filter.tags="@smoke"

# 并行运行测试
mvn clean test -Dtest=ParallelTestRunner
```

### 4. 生成并查看报告
```bash
# 生成 Allure 报告
mvn allure:report

# 启动 Allure 报告服务器
mvn allure:serve
```

## 📊 报告展示
- 失败截图  
- 数据驱动测试结果  
- 日志记录  
- 验证码识别  

## ⚙️ CI/CD 集成
### Jenkins 集成
项目包含 `Jenkinsfile`，可以直接在 Jenkins 中使用。主要功能：
- 并行执行测试
- 生成 Allure 报告
- 归档测试结果

### GitHub Actions 集成
项目包含 `.github/workflows/maven.yml`，可以在 GitHub Actions 中自动运行测试。

## 🔧 配置说明
### 浏览器配置
在配置文件中设置浏览器类型：
```properties
browser.type=chrome  # chrome, firefox, edge, safari
browser.headless=false
```

### 截图配置
在配置文件中设置截图策略：
```properties
screenshot.on.failure=true
screenshot.on.step=false
```

## 📝 注意事项
- 确保 Java 和 Maven 已正确安装并配置
- 首次运行时，WebDriverManager 会自动下载浏览器驱动
- 如果 WebDriverManager 下载失败，会使用 `driver` 目录中的本地驱动

## 👨‍💻 贡献
欢迎提交 Issue 和 Pull Request 来完善框架功能。