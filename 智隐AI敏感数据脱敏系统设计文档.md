## 文档说明

本文档为**Trae 专用可直接生成代码**标准版，已把数据库改为 **H2 内存模式（mem）**，无需本地安装 MySQL、无需额外装数据库服务，SpringBoot 项目直接内嵌 H2 内存数据库，启动即用、零环境依赖，完美适配银行科技 AI 竞赛演示。

## 一、项目基础信息

1. 项目名称：智隐 AI 敏感数据脱敏系统
2. 项目简称：智隐
3. 英文名称：IntelliMask
4. 应用场景：银行科技子公司内部数据安全、开发测试数据脱敏、业务报表脱敏、合规数据共享
5. 赛题定位：AI 智能敏感信息识别 + 多格式数据脱敏工具，易实现、演示效果强、贴合银行业务
6. 开发模式：前后端分离，Trae 全栈生成

## 二、技术栈定义（Trae 严格按此生成）

### 后端 Java

- 核心框架：SpringBoot 2.7.x
- 持久层：MyBatis-Plus
- **数据库：H2 内存数据库（mem 模式）**，不使用 MySQL
- 工具依赖：Hutool、正则引擎、SHA256 加密、文件解析工具
- 架构模式：策略模式 + 规则引擎
- 接口规范：RESTful API、统一返回体、全局异常、跨域配置

### 前端

- 框架：Vue3 + Vite
- UI：Element Plus
- 文件处理：File API、PapaParse 解析 CSV/JSON

## 三、数据库专项说明（重点更新）

1. 数据库类型：**H2 内嵌内存数据库 in-memory 模式**

2. 特点：

   - 无需本地安装任何数据库
   - 随 SpringBoot 项目启动自动创建库表
   - 项目停止后数据清空，适合竞赛演示、开发测试
   - 兼容 MySQL 语法，MyBatis-Plus 代码无需改动
   - 自带 H2 控制台，浏览器可直接查表、执行 SQL

   

3. 连接参数固定：

   - JDBC URL：`jdbc:h2:mem:bankmask;DB_CLOSE_DELAY=-1;MODE=MySQL;DATABASE_TO_UPPER=false`
   - 用户名：sa
   - 密码：空
   - H2 控制台访问地址：`http://localhost:8080/h2-console`

   

## 四、系统整体架构

1. 前端展示层：页面交互、文本 / 文件上传、规则配置、结果预览、文件下载
2. 后端服务层：敏感规则识别、脱敏策略调度、文件解析、日志记录、接口封装
3. 数据持久层：**H2 内存数据库** 存储脱敏规则、操作日志、自定义正则规则

流程：用户操作 → 调用后端 API → Java 规则引擎识别敏感字段 → 脱敏处理 → 返回结果 → 前端预览下载

## 五、功能需求清单

### 1. 敏感数据识别模块

内置银行敏感类型 + 正则：

- 国内 11 位手机号

- 15/18 位身份证号

- 16-19 位银行卡号

- 中文姓名（2-4 字）

- 邮箱地址

- 省市区地址

- 统一社会信用代码

  

  支持：自定义正则新增、启用 / 禁用、编辑删除规则

### 2. 四种脱敏算法（Java 后端实现）

1. 掩码脱敏：保留首尾、中间星号遮挡
2. 全替换脱敏：整串替换为 ****
3. 哈希脱敏：SHA256 不可逆加密
4. 随机仿真脱敏：生成同格式随机合法数据

### 3. 多格式处理

纯文本、JSON 结构化数据、CSV 业务报表文件脱敏

### 4. 核心业务功能

- 在线文本粘贴一键脱敏、前后对比
- 上传 TXT/JSON/CSV 文件批量脱敏
- 脱敏规则可视化配置、策略绑定
- 脱敏操作日志记录、分页查询、日志导出
- 脱敏后文件原格式下载

### 5. 非功能要求

- 数据后端内存处理，原始敏感数据不落地

- 千行文件处理耗时≤2 秒

- 界面商务简洁，适合竞赛现场演示

- ## 六、数据库表设计（H2 兼容 MySQL 语法，Trae 自动建表）

  ### 表 1：脱敏规则表 desensitize_rule

  | 字段          | 类型     | 说明          |
  | :------------ | :------- | :------------ |
  | id            | bigint   | 主键 ID       |
  | rule_name     | varchar  | 敏感类型名称  |
  | regex_pattern | varchar  | 正则表达式    |
  | mask_strategy | varchar  | 默认脱敏策略  |
  | is_enable     | tinyint  | 1 启用 0 禁用 |
  | sort_num      | int      | 排序序号      |
  | create_time   | datetime | 创建时间      |
  | update_time   | datetime | 更新时间      |

  ### 表 2：脱敏操作日志表 desensitize_log

  | 字段            | 类型     | 说明          |
  | :-------------- | :------- | :------------ |
  | id              | bigint   | 主键 ID       |
  | file_name       | varchar  | 上传文件名    |
  | data_type       | varchar  | text/json/csv |
  | handle_strategy | varchar  | 脱敏策略      |
  | handle_time     | datetime | 处理时间      |
  | cost_time       | int      | 耗时 ms       |
  | operator_ip     | varchar  | 操作 IP       |

  > 要求 Trae：使用 MyBatis-Plus 自动建表，无需手动执行 SQL 脚本

  ## 七、后端 Java 包结构（Trae 按此生成目录）

  ```
  com.bank.ai.mask
  ├── config       // 跨域、全局异常、Web配置、H2配置
  ├── annotation   // 自定义脱敏注解
  ├── strategy     // 脱敏策略接口+四种算法实现类
  ├── engine       // 脱敏规则引擎、正则匹配核心
  ├── controller   // 前端API控制器
  ├── service      // 业务服务层
  ├── mapper       // MyBatis-Plus映射
  ├── entity       // 数据库实体类
  ├── dto          // 入参出参DTO
  ├── util         // 文件、加密、脱敏工具类
  ```

  ## 八、核心 API 接口

  ### 1. 规则管理接口

  - GET /api/rule/list 查询所有脱敏规则
  - POST /api/rule/save 新增 / 编辑自定义规则
  - PUT /api/rule/status 修改规则启用状态
  - DELETE /api/rule/delete 删除规则

  ### 2. 数据脱敏接口

  - POST /api/mask/text 在线文本脱敏
  - POST /api/mask/file 文件上传脱敏（TXT/JSON/CSV）

  ### 3. 日志管理接口

  - GET /api/log/list 分页查询日志
  - GET /api/log/export 导出日志

  ## 九、前端页面结构

  1. 首页概览
  2. 规则配置页：规则开关、新增自定义正则、绑定脱敏策略
  3. 文本脱敏页：左右分栏，原文 / 脱敏结果实时对比
  4. 文件脱敏页：拖拽上传、选择策略、处理、下载
  5. 操作日志页：列表查询、时间筛选、日志导出

  ## 十、 application.yml 固定配置（Trae 直接生成）

  yaml

  ```
  spring:
    datasource:
      driver-class-name: org.h2.Driver
      url: jdbc:h2:mem:bankmask;DB_CLOSE_DELAY=-1;MODE=MySQL;DATABASE_TO_UPPER=false
      username: sa
      password:
    h2:
      console:
        enabled: true
        path: /h2-console
  mybatis-plus:
    configuration:
      map-underscore-to-camel-case: true
    global-config:
      db-config:
        id-type: auto
  ```

  ## 十一、pom.xml 关键依赖（Trae 引入）

  - 移除 mysql 依赖
  - 引入 H2、SpringBoot、MyBatis-Plus、Hutool、web、lombok 等常规依赖