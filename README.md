# 红色经典图书资源管理系统（Spring Boot + Thymeleaf）

基于 Spring Boot 3 + Spring MVC + MyBatis-Plus + MySQL + Thymeleaf + Bootstrap 的课程设计项目。当前版本已完成用户登录、图书分页条件查询与增删改查接口，并配套实现了首页、登录、馆藏检索、图书详情、图书表单，以及分类、读者、借阅、公告、系统管理和权限说明等管理端页面。三类角色（超级管理员、图书管理员、学生读者）通过服务端拦截器进行权限校验。

## 1. 技术栈

| 组件 | 版本/说明 |
|---|---|
| JDK | 17 |
| Spring Boot | 3.3.5 |
| Spring MVC | Spring Boot Starter Web |
| MyBatis-Plus | 3.5.7（`mybatis-plus-spring-boot3-starter`） |
| MySQL | 8.0，驱动 `mysql-connector-j` |
| Thymeleaf | Spring Boot Starter Thymeleaf |
| Lombok | 简化实体与 DTO |
| 密码加密 | `spring-security-crypto` 的 BCrypt |

> 项目只引入 `spring-security-crypto` 做密码校验，没有启用 Spring Security 的过滤器链，因此不会出现默认登录页或 CSRF 拦截。

## 2. 目录结构

```text
red-classic-library
├── pom.xml
├── README.md
└── src/main
    ├── java/com/example/redclassic
    │   ├── RedClassicLibraryApplication.java   # 启动类
    │   ├── common
    │   │   ├── Result.java                     # 统一返回结果
    │   │   └── PageResult.java                 # 分页结果
    │   ├── config
    │   │   ├── MybatisPlusConfig.java          # 分页插件
    │   │   ├── PasswordConfig.java             # BCrypt 编码器
    │   │   └── WebMvcConfig.java               # 登录拦截器注册
    │   ├── controller
    │   │   ├── HomeController.java             # 首页
    │   │   ├── AuthController.java             # 页面登录/退出
    │   │   ├── BookPageController.java         # 图书页面与表单
    │   │   ├── AdminController.java            # 管理看板
    │   │   ├── AdminCategoryController.java    # 分类管理
    │   │   ├── AdminReaderController.java      # 读者管理
    │   │   ├── AdminBorrowController.java      # 借阅管理
    │   │   ├── AdminAnnouncementController.java# 公告管理
    │   │   ├── SystemAdminController.java      # 系统管理（仅超管）
    │   │   ├── PermissionController.java       # 权限说明
    │   │   ├── MyBorrowController.java         # 我的借阅
    │   │   ├── AnnouncementController.java     # 前台公告
    │   │   ├── UserController.java             # 登录/退出/当前用户 API
    │   │   └── BookInfoController.java         # 图书分页与 CRUD API
    │   ├── entity
    │   │   ├── User.java                       # sys_user
    │   │   ├── BookInfo.java                   # book_info
    │   │   ├── BookCategory.java               # book_category
    │   │   ├── BookCopy.java                   # book_copy
    │   │   ├── BorrowRecord.java               # borrow_record
    │   │   ├── Announcement.java               # announcement
    │   │   └── SysConfig.java / SysLog.java / SysRole.java
    │   ├── interceptor
    │   │   └── LoginInterceptor.java           # 登录与角色拦截
    │   ├── mapper
    │   │   ├── UserMapper.java
    │   │   ├── BookInfoMapper.java
    │   │   ├── BookCategoryMapper.java
    │   │   ├── BookCopyMapper.java
    │   │   ├── BorrowRecordMapper.java
    │   │   ├── AnnouncementMapper.java
    │   │   └── SysConfigMapper.java / SysLogMapper.java / SysRoleMapper.java
    │   ├── service
    │   │   ├── UserService.java
    │   │   ├── BookInfoService.java
    │   │   ├── BookCategoryService.java
    │   │   ├── BorrowService.java
    │   │   ├── ReaderService.java
    │   │   ├── AnnouncementService.java
    │   │   ├── SystemAdminService.java
    │   │   └── impl
    │   │       ├── UserServiceImpl.java
    │   │       ├── BookInfoServiceImpl.java
    │   │       ├── BookCategoryServiceImpl.java
    │   │       ├── BorrowServiceImpl.java
    │   │       ├── ReaderServiceImpl.java
    │   │       ├── AnnouncementServiceImpl.java
    │   │       └── SystemAdminServiceImpl.java
    │   └── vo
    │       ├── LoginVO.java
    │       ├── BorrowView.java
    │       ├── ReaderView.java
    │       ├── CopyOption.java
    │       └── PermissionItem.java
    └── resources
        ├── application.yml
        ├── db/red_classic_library.sql          # 数据库初始化脚本
        ├── static
        │   ├── css/app.css                     # 红色主题与管理后台样式
        │   ├── js/app.js                       # 页面交互
        │   └── vendor/bootstrap                # 本地 Bootstrap 5.3.3
        └── templates
            ├── fragments/layout.html           # 公共布局与导航
            ├── fragments/admin.html            # 管理后台侧边栏与顶栏
            ├── fragments/book.html             # 图书卡片片段
            ├── login.html
            ├── register.html
            ├── profile.html
            ├── index.html
            ├── books/list.html
            ├── books/detail.html
            ├── books/form.html
            ├── admin/dashboard.html
            ├── admin/categories.html
            ├── admin/category-form.html
            ├── admin/readers.html
            ├── admin/borrows.html
            ├── admin/borrow-form.html
            ├── admin/announcements.html
            ├── admin/announcement-form.html
            ├── admin/system.html
            ├── admin/permissions.html
            ├── my/borrows.html
            ├── announcements.html
            └── announcement-detail.html
```

## 3. 数据库初始化

1. 启动 MySQL 8.0。
2. 执行脚本：

```bash
mysql -u root -p < src/main/resources/db/red_classic_library.sql
```

脚本会创建 `red_classic_library` 数据库、18 张表及测试数据。脚本开头包含 `DROP TABLE IF EXISTS`，重复执行会清空同名表，请勿在已有正式数据的环境直接运行。

测试账号（密码均为 `123456`）：

| 账号 | 角色 |
|---|---|
| `admin` | 超级管理员 |
| `librarian01` | 图书管理员 |
| `student01` | 学生读者 |

## 4. 修改数据库连接

`src/main/resources/application.yml` 默认连接 `localhost:3306/red_classic_library`，账号 `root/123456`。推荐通过环境变量覆盖：

```bash
# Windows PowerShell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="你的密码"

# Linux / macOS
export DB_USERNAME=root
export DB_PASSWORD=你的密码
```

也可以直接修改 `application.yml` 中的 `spring.datasource.username` 和 `password`。

## 5. 启动项目

```bash
mvn spring-boot:run
```

或先打包再运行：

```bash
mvn clean package -DskipTests
java -jar target/red-classic-library-1.0.0.jar
```

启动后访问：

- Thymeleaf 首页：<http://localhost:8080/>
- 登录接口：`POST http://localhost:8080/api/user/login`

## 6. 接口说明

### 6.1 统一返回结构

所有接口返回 `Result`：

```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {}
}
```

常见状态码：200 成功、400 参数错误、401 未登录、403 账号禁用、404 资源不存在、500 系统异常。

### 6.2 用户登录

```http
POST /api/user/login
Content-Type: application/json

{
  "username": "admin",
  "password": "123456"
}
```

成功响应：

```json
{
  "code": 200,
  "msg": "登录成功",
  "data": {
    "userId": 1,
    "username": "admin",
    "realName": "系统管理员",
    "userType": 1,
    "userTypeName": "超级管理员",
    "readerNo": null
  }
}
```

登录成功后用户信息写入 `HttpSession`，默认 30 分钟无操作失效。使用 curl 测试时可用 `-c cookie.txt` 保存会话、`-b cookie.txt` 携带会话：

```bash
curl -c cookie.txt -H "Content-Type: application/json" \
  -d "{\"username\":\"admin\",\"password\":\"123456\"}" \
  http://localhost:8080/api/user/login
```

### 6.3 当前用户与退出

```http
GET  /api/user/me
POST /api/user/logout
```

### 6.4 图书分页条件查询

```http
GET /api/books/page?pageNum=1&pageSize=10&title=红&author=杨&isRedClassic=1
```

参数：

| 参数 | 类型 | 必填 | 说明 |
|---|---|---|---|
| pageNum | long | 否 | 页码，默认 1 |
| pageSize | long | 否 | 每页条数，默认 10，最大 100 |
| title | string | 否 | 书名关键字，模糊匹配 |
| author | string | 否 | 作者关键字，模糊匹配 |
| categoryId | long | 否 | 分类 ID，精确匹配 |
| isRedClassic | int | 否 | 1 红色经典，0 非红色经典 |

响应中的 `data`：

```json
{
  "records": [],
  "total": 0,
  "pageNum": 1,
  "pageSize": 10,
  "pages": 0
}
```

### 6.5 图书详情、新增、修改、删除

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/books/{bookId}` | 查询详情 |
| POST | `/api/books` | 新增 |
| PUT | `/api/books/{bookId}` | 修改 |
| DELETE | `/api/books/{bookId}` | 删除 |

新增请求示例：

```json
{
  "isbn": "9787500601593",
  "title": "红岩",
  "author": "罗广斌、杨益言",
  "publisher": "中国青年出版社",
  "publishDate": "2009-01-01",
  "categoryId": 1,
  "price": 36.00,
  "totalCopies": 5,
  "availableCopies": 5,
  "isRedClassic": 1,
  "redTheme": "革命历史",
  "summary": "以重庆解放前夕地下斗争为背景，塑造江姐、许云峰等革命者形象。",
  "location": "三楼A区-01-01",
  "status": 1
}
```

修改接口采用整体更新语义：请求中未传的字段保留数据库原值，因此可以只提交需要修改的字段。

## 7. 页面与交互

### 7.1 页面路由

| 路由 | 说明 | 访问角色 |
|---|---|---|
| `/` | 首页：红色主题 Banner、馆藏统计、红色经典推荐 | 所有人 |
| `/login` | 登录页，演示账号可一键填充 | 未登录 |
| `/register` | 读者注册：账号、密码、借阅证号、院系与联系方式 | 未登录 |
| `/profile` | 个人资料：修改联系方式、查看信用分、修改密码 | 登录用户 |
| `/books` | 馆藏检索：书名/作者/分类/红色经典/每页条数筛选 | 所有人 |
| `/books/{bookId}` | 图书详情：馆藏、主题、简介、借阅状态 | 所有人 |
| `/books/new` | 新增图书 | 超级管理员、图书管理员 |
| `/books/{bookId}/edit` | 编辑图书 | 超级管理员、图书管理员 |
| `/admin/dashboard` | 管理看板：馆藏统计、红色经典占比、最近入库 | 超级管理员、图书管理员 |
| `/admin/categories` | 分类管理：新增、编辑、停用、删除 | 超级管理员、图书管理员 |
| `/admin/readers` | 读者管理：查询、启停、重置密码 | 超级管理员、图书管理员 |
| `/admin/borrows` | 借阅管理：办理借阅、归还、续借、逾期筛选 | 超级管理员、图书管理员 |
| `/admin/reservations` | 预约管理：队列排序、到书通知、完成预约、取消 | 超级管理员、图书管理员 |
| `/admin/fines` | 罚金管理：逾期罚金查询、登记缴纳、减免 | 超级管理员、图书管理员 |
| `/admin/announcements` | 公告管理：发布、编辑、上下线、删除 | 超级管理员、图书管理员 |
| `/admin/system` | 系统管理：后台账号、角色、参数、日志 | 仅超级管理员 |
| `/admin/permissions` | 权限说明：角色卡与功能权限矩阵 | 超级管理员、图书管理员 |
| `/announcements` | 前台公告列表与正文 | 所有人 |
| `/my/borrows` | 我的借阅：当前借阅、历史记录、逾期状态 | 学生读者（登录用户） |
| `/my/reservations` | 我的预约：排队进度、到书保留时间、取消预约 | 学生读者（登录用户） |
| `/my/fines` | 我的罚金：逾期金额、缴纳状态、备注 | 学生读者（登录用户） |

权限拦截规则：

- `/my/**` 与 `/profile`：登录即可访问，学生查看本人借阅与个人资料。
- `/admin/system`：仅 `userType == 1` 的超级管理员；图书管理员访问时跳转管理看板并提示“仅超管开放”。
- 其他 `/admin/**` 与图书维护路径：`userType <= 2`；学生跳转 `/books?forbidden=1` 并提示只有浏览权限。
- 前台 `/`、`/books`、`/announcements` 允许匿名访问；新增、编辑、删除图书需要管理员或馆员。

`/books/new`、`/books/*/edit`、`/books/*/delete`、`/books/save`、`/books/*/update` 以及 `/admin/**` 由 `LoginInterceptor` 统一拦截：未登录跳转 `/login?redirect=原地址`，学生读者跳转 `/books?forbidden=1`。

### 7.2 前端实现要点

- **读者注册**：`/register` 只创建学生读者，`userType`、`status`、`creditScore` 由服务端赋值；账号与借阅证号做唯一性校验，注册成功后写入 `sys_user` 与 `sys_user_role`，并自动登录。
- **个人资料**：`/profile` 从 Session 读取当前用户，只允许修改姓名、性别、学院、专业、班级、手机号和邮箱；用户名、借阅证号、角色和信用分只读。
- **修改密码**：先校验原密码，新密码长度 6-32 位且不能与原密码相同，写入新的 BCrypt 摘要；修改后当前会话保持有效。
- **公共布局**：`fragments/layout.html` 提供 `head`、`navbar`、`footer`、`flash`、`scripts` 五个片段，所有页面通过 `th:replace` 复用，导航栏根据 `session.LOGIN_USER.userType` 显示“管理看板”。
- **管理后台布局**：`fragments/admin.html` 提供固定侧边栏、顶栏和面包屑；侧边栏按“工作台—馆藏管理—流通服务—内容运营—权限与系统”分组，系统管理入口只对超级管理员渲染。
- **红色视觉**：`static/css/app.css` 使用暗红、米白、金色搭配，标题使用楷体/宋体组合；Bootstrap 5.3.3 已本地化到 `static/vendor/bootstrap`，断网也能正常显示。
- **图书卡片**：`fragments/book.html` 在没有封面时用书名首字生成红色封面，有 `coverUrl` 时加载网络图片，加载失败自动回退为首字封面。
- **检索与分页**：列表页保留筛选条件，分页条显示当前页附近 5 个页码；空结果给出“调整筛选条件”的引导。
- **表单校验**：新增/编辑共用 `books/form.html`，服务端校验错误按字段回填，ISBN 重复、可借数大于馆藏等业务异常在表单顶部提示。
- **预约排队**：无可借副本时，检索列表直接显示“可预约”和“预约”按钮，学生无需进入详情页即可排队；已预约显示“已预约”。图书详情页同样提供预约入口；`reservation.queue_no` 保证先到先得，管理员按队首顺序通知到书，完成预约时自动生成借阅记录并扣减可借数。
- **罚金闭环**：归还逾期图书时按自然日差 × `fine.per.day` 自动生成罚金；管理员可登记缴纳或减免，学生可在“我的罚金”查看。
- **权限一致性**：前端菜单隐藏只是第一层，真正的权限由 `LoginInterceptor` 在服务端二次校验；权限说明页把三类角色的职责和功能矩阵集中展示，便于答辩说明。
- **交互脚本**：`static/js/app.js` 负责删除二次确认、密码显示切换、演示账号一键填充、提示信息 4 秒自动关闭。

### 7.3 页面截图

截图位于 `docs/screenshots`：

| 页面 | 文件 |
|---|---|
| 首页 | `docs/screenshots/01-首页.png` |
| 登录页 | `docs/screenshots/02-登录页.png` |
| 馆藏检索 | `docs/screenshots/03-馆藏检索.png` |
| 图书详情 | `docs/screenshots/04-图书详情.png` |
| 新增图书 | `docs/screenshots/05-新增图书.png` |
| 管理看板 | `docs/screenshots/06-管理看板.png` |
| 移动端首页 | `docs/screenshots/07-移动端首页.png` |
| 分类管理 | `docs/screenshots/08-分类管理.png` |
| 借阅管理 | `docs/screenshots/09-借阅管理.png` |
| 系统管理 | `docs/screenshots/10-系统管理.png` |
| 权限说明 | `docs/screenshots/11-权限说明.png` |
| 公告管理 | `docs/screenshots/12-公告管理.png` |
| 我的借阅 | `docs/screenshots/13-我的借阅.png` |
| 移动端管理看板 | `docs/screenshots/14-移动端管理看板.png` |
| 移动端管理菜单 | `docs/screenshots/15-移动端管理菜单.png` |
| 预约管理 | `docs/screenshots/16-预约管理.png` |
| 罚金管理 | `docs/screenshots/17-罚金管理.png` |
| 我的预约 | `docs/screenshots/18-我的预约.png` |
| 我的罚金 | `docs/screenshots/19-我的罚金.png` |
| 图书详情·预约 | `docs/screenshots/20-图书详情预约.png` |
| 读者注册 | `docs/screenshots/21-读者注册.png` |
| 个人资料 | `docs/screenshots/22-个人资料.png` |
| 检索页预约入口 | `docs/screenshots/23-检索页预约入口.png` |

## 8. 关键实现说明

- **分层结构**：Controller 只做参数接收和结果封装，Service 负责业务校验与默认值，Mapper 继承 `BaseMapper` 完成单表持久化。
- **分页**：`MybatisPlusConfig` 注册 `PaginationInnerInterceptor`，否则 `selectPage` 不会自动拼接 `LIMIT`。
- **模糊查询**：`BookInfoServiceImpl.page` 使用 `LambdaQueryWrapper.like`，仅当书名/作者参数有值时才拼接条件。
- **登录校验**：`UserServiceImpl.login` 按用户名查询用户，使用 BCrypt 的 `matches` 校验密码；用户名不存在和密码错误统一返回同一提示，避免账号枚举。
- **统一异常**：Service 抛 `BusinessException`，`GlobalExceptionHandler` 转换为 `Result`，Controller 不需要重复写 try-catch。
- **参数校验**：`@Valid` 配合 Jakarta Validation 注解，校验失败由全局异常处理器返回 400。

## 9. 后续可扩展方向

1. 把 Session 登录替换为 JWT，便于前后端分离部署。
2. 扩展预约排队、罚金缴纳、损坏赔偿等流通子流程，并与 `book_copy` 的副本状态联动。
3. 增加操作日志切面，记录管理员对图书的增删改行为。
4. 将页面表单接入 CSRF Token，并补充并发压力测试与浏览器端自动化测试。
5. 增加图书封面上传与图片压缩，替代当前的网络封面地址。

## 10. 安全加固与测试

### 10.1 API 鉴权

`ApiAuthInterceptor` 对 `/api/**` 做统一校验：

- `POST /api/user/login` 公开；
- `GET /api/books/page`、`GET /api/books/{id}` 公开；
- 其他接口必须登录，`/api/books` 的写操作仅超级管理员和图书管理员可调用；
- 未登录返回 HTTP 401，角色不足返回 HTTP 403，响应体统一为 `Result` JSON，不重定向到登录页。

### 10.2 会话、约束与并发

- 登录和注册成功后调用 `HttpServletRequest.changeSessionId()`，避免会话固定攻击；
- `reservation(book_id, queue_no)`、`fine(borrow_id, fine_type)` 已建立唯一约束；
- 预约分配排队号前使用 `SELECT ... FOR UPDATE` 锁定书目行，队列号取历史最大值加一；
- `ReservationScheduler` 每小时清理过期预约；
- 罚金生成捕获唯一键冲突并返回已有记录，保证重复归还不重复计费。

### 10.3 测试

```bash
mvn test
```

当前包含 5 个测试类、9 个测试方法，覆盖登录失败、重复 ISBN、超借、重复预约、罚金幂等、API 匿名/越权访问和 Session 更换。

### 10.4 接口文档

启动后访问：

- Swagger UI：`http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON：`http://localhost:8080/v3/api-docs`

### 10.5 已知边界

页面表单暂未接入 CSRF Token，课程设计阶段通过 SameSite Cookie 和会话校验降低风险；生产部署应结合 Spring Security 开启 CSRF 防护、HTTPS 和更细粒度的方法级鉴权。