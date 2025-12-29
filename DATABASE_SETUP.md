# 数据库设置指南

## 数据库信息

根据配置文件 `application-dev.yml`，数据库配置如下：

- **数据库名称**：`sgm`
- **数据库地址**：`localhost`（本地）
- **端口号**：`3306`（MySQL 默认端口）
- **用户名**：`root`（默认，可根据实际情况修改）
- **密码**：`root`（默认，**请根据实际情况修改**）

## 步骤一：创建数据库

### 方法一：使用 MySQL 命令行（推荐）

1. **打开命令行/终端**，登录 MySQL：
```bash
mysql -u root -p
```
输入你的 MySQL root 密码。

2. **创建数据库**：
```sql
CREATE DATABASE sgm CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

3. **退出 MySQL**：
```sql
exit;
```

### 方法二：使用 MySQL Workbench 或其他图形化工具

1. 打开 MySQL Workbench（或其他数据库管理工具）
2. 连接到你的 MySQL 服务器（localhost:3306）
3. 执行以下 SQL：
```sql
CREATE DATABASE sgm CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

## 步骤二：执行建表脚本

### 方法一：使用命令行（推荐）

在项目根目录下执行：

**Windows (PowerShell/CMD):**
```bash
cd C:\Users\hz\Desktop\学生成绩管理系统的后端开发\backend
mysql -u root -p sgm < sql\schema.sql
```

**Windows (Git Bash):**
```bash
cd /c/Users/hz/Desktop/学生成绩管理系统的后端开发/backend
mysql -u root -p sgm < sql/schema.sql
```

**Linux/Mac:**
```bash
cd /path/to/backend
mysql -u root -p sgm < sql/schema.sql
```

### 方法二：使用 MySQL Workbench

1. 打开 MySQL Workbench
2. 连接到 MySQL 服务器
3. 选择 `sgm` 数据库（点击左侧数据库列表中的 `sgm`）
4. 打开 `File` -> `Open SQL Script`
5. 选择文件：`backend/sql/schema.sql`
6. 点击执行按钮（⚡ 图标）或按 `Ctrl+Shift+Enter`

### 方法三：复制粘贴 SQL 内容

1. 打开 `backend/sql/schema.sql` 文件
2. 复制全部内容
3. 在 MySQL Workbench 中粘贴
4. 选择 `sgm` 数据库
5. 执行 SQL

## 步骤三：执行初始化数据脚本

### 方法一：使用命令行

```bash
mysql -u root -p sgm < sql\init_data.sql
```

### 方法二：使用 MySQL Workbench

1. 打开 `backend/sql/init_data.sql` 文件
2. 复制全部内容
3. 在 MySQL Workbench 中粘贴并执行

## 步骤四：验证数据库

执行以下 SQL 检查表是否创建成功：

```sql
USE sgm;
SHOW TABLES;
```

应该看到以下表：
- users
- roles
- permissions
- user_roles
- role_permissions
- courses
- teaching_classes
- class_students
- grades
- operation_logs
- login_logs

检查初始化数据：

```sql
SELECT * FROM roles;
SELECT * FROM users WHERE username = 'admin';
```

应该能看到：
- 3 个角色：ADMIN、TEACHER、STUDENT
- 1 个管理员用户：admin

## 步骤五：修改配置文件

如果您的 MySQL 配置与默认不同，请修改 `backend/src/main/resources/application-dev.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/sgm?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false
    username: root        # 修改为你的 MySQL 用户名
    password: root        # 修改为你的 MySQL 密码
```

## 常见问题

### 1. 找不到 mysql 命令

**Windows:**
- 需要将 MySQL 的 bin 目录添加到系统 PATH 环境变量
- 或者使用完整路径，例如：`C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe`

**Linux/Mac:**
- 安装 MySQL 客户端：`sudo apt-get install mysql-client`（Ubuntu/Debian）
- 或使用 `sudo yum install mysql`（CentOS/RHEL）

### 2. 端口不是 3306

如果您的 MySQL 端口不是 3306，需要：
1. 修改 `application-dev.yml` 中的 URL：`jdbc:mysql://localhost:你的端口/sgm`
2. 命令行连接时指定端口：`mysql -u root -p -P 你的端口`

### 3. 忘记 MySQL root 密码

**Windows:**
1. 停止 MySQL 服务
2. 以管理员身份运行 CMD
3. 使用 `--skip-grant-tables` 启动 MySQL
4. 重置密码

**Linux:**
```bash
sudo systemctl stop mysql
sudo mysqld_safe --skip-grant-tables &
mysql -u root
# 然后重置密码
```

### 4. 字符编码问题

确保数据库使用 `utf8mb4` 字符集：
```sql
ALTER DATABASE sgm CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

## 快速检查清单

- [ ] MySQL 服务已启动
- [ ] 已创建 `sgm` 数据库
- [ ] 已执行 `schema.sql` 建表脚本
- [ ] 已执行 `init_data.sql` 初始化数据脚本
- [ ] 已修改 `application-dev.yml` 中的数据库连接信息
- [ ] 可以查询到 roles 和 users 表的数据

## 下一步

数据库设置完成后，可以启动后端项目：

```bash
cd backend
mvn spring-boot:run
```

访问 Swagger UI：http://localhost:8080/swagger-ui.html

使用默认账号登录：
- 用户名：`admin`
- 密码：`admin123`

