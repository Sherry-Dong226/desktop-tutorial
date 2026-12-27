# MAISON 私宴 · 高端餐厅数字化平台（Android）

<p align="center">
  <a href="https://sherry-dong226.github.io/desktop-tutorial/maison-v2.2.0.apk">
    <img src="docs/qr-download.png" width="300" alt="扫码下载 MAISON 私宴 APK 安装包" />
  </a>
</p>

> **交付物：可安装的 Android APK**（原生应用，非网页 / 非小程序 / 非 H5）
> - 扫码（上方二维码）→ 直接下载 APK 安装包
> - 镜像直链：https://sherry-dong226.github.io/desktop-tutorial/maison-v2.2.0.apk
> - GitHub 直链：https://github.com/Sherry-Dong226/desktop-tutorial/releases/download/v2.2.0/MAISON-v2.2.0.apk
> - Release 页：https://github.com/Sherry-Dong226/desktop-tutorial/releases/tag/v2.2.0
> - 包名 `com.maison.dining` · versionName 2.2.0 / versionCode 20 · minSdk 26（Android 8.0+）· targetSdk 34 · 已签名




> 《数智编程技术基础及应用》个人标志性成果 · 作者：董馨然 · 学号：1025007566 · 仓库：https://github.com/Sherry-Dong226/desktop-tutorial

MAISON 私宴是一个可安装的原生 Android 应用：把高端法式餐厅的「点餐、订座、会员、后厨管理」做成本地可用的闭环，并用 **AI 侍酒师** 根据人数、预算、口味与忌口，从门店在售菜单中生成一套可解释的套餐。

- 技术栈：Kotlin 2.0 · Jetpack Compose · Room(SQLite) · OkHttp · Navigation Compose
- 数据：全部保存在本机 Room 数据库（11 张表），关闭应用不丢失
- AI：OpenAI 兼容接口（默认 DeepSeek `deepseek-chat`），返回结构化 JSON；失败可重试并自动记录日志；推荐时只从「在售且未沽清」的菜里挑
- 安装包：[GitHub Releases v2.2.0](https://github.com/Sherry-Dong226/desktop-tutorial/releases/tag/v2.2.0)（[直链下载](https://github.com/Sherry-Dong226/desktop-tutorial/releases/download/v2.2.0/MAISON-v2.2.0.apk)）

## 功能模块

| 模块 | 主要功能 |
| --- | --- |
| 账号 | 手机号 + 密码登录 / 注册新账号（手机号唯一、密码至少 6 位）/ 退出登录 / 修改密码；密码用随机盐 + SHA-256 只存本机；**每个账号的订单、积分、优惠券、订座、购物车互相独立**，后厨看板仍看全店 |
| 点餐与订单 | 分类浏览 / 搜索、**菜品详情（大图 + 3–4 行介绍）与星级评分**、菜品实拍图（40 张本地图，覆盖 40 道菜）、购物车增删改、备注、堂食或外带、下单、订单列表与详情、订单状态流转、取消与删除、**完成订单评价（星级 + 标签 + 文字）** |
| AI 侍酒师 | 填写用餐条件 → 调用大模型 → 结构化套餐（含每道菜推荐理由与配饮）→ 一键加入购物车 → 下单；支持多轮「再调一版」；**可直接向侍酒师自由提问**（菜品、酒水、搭配、忌口、上菜顺序，带上下文）；调用日志可查 |
| 订座 | 3 家门店、日期 / 时段 / 人数 / 备注；**按大桌 / 中桌 / 小桌实时显示剩余桌位**（满位自动禁用），提交后本地保存，可标记到店或取消 |
| 会员 | 当前登录账号的积分、累计消费、等级（Maison / Signature / L'Étoile）与升级进度，资料可编辑；**积分兑换优惠券**，结算时抵扣；「修改密码」「退出登录」 |
| 后厨管理 | **今日营业总额、今日销量、每道菜今日售出份数**； 菜品新增 / 编辑 / 删除 / 上下架 / 设为招牌、**今日沽清（售罄拦截）**、**顾客评分**、**近 7 天营业额趋势图**，改动立即反映到菜单；**需店长密码验证** |
| 店长视角 | 后厨管理与 **AI 经营简报**只对经营者开放：**每次进入都要输入店长密码**，离开后厨自动上锁；简报为结构化输出（结论 + 趋势解读 + 3 条数据发现 + 3 条建议动作），并配**近 7 天营业额折线图**与**今日销量 Top5 条形图** |
| 订单 | **小票分享**：写入剪贴板 + 有接收方时打开系统分享面板 |
| 设置 | AI 接口地址、API Key、模型名；连接测试；清空 AI 记录；重置示例数据 |

## 本地数据（Room，11 张表）

`dishes`、`cart_items`、`orders`、`order_items`、`reservations`、`members`、`reviews`、`dish_ratings`、`coupons`、`ai_logs`、`settings`

数据库版本 5 起累计提供 `MIGRATION_1_2` / `MIGRATION_2_3` / `MIGRATION_3_4` / `MIGRATION_4_5`：依次新增 `dishes.soldOut` 与 `reviews`、`dishes.detail` 与 `dish_ratings`、`orders.discount`/`orders.couponId` 与 `coupons`、**本机多账号字段**（`members.passwordHash`/`passwordSalt`、`orders`/`reservations`/`coupons` 的 `memberId`、购物车改为 `memberId + dishId` 联合主键），老版本覆盖安装不会丢数据；原账号的数据完整保留，并自动补上默认密码 `123456`。

首次启动先写入 40 道示例菜（含 `assets/images/dishes` 下的 40 张菜品实拍图）与 1 个示例账号（手机号 `13800008866` / 密码 `123456`）；首次打开会先进入登录页，可登录示例账号或直接注册新账号，之后所有数据都从数据库读写。

## AI 流程

1. 用户在「AI 侍酒师」填写人数、人均预算、场合、口味、忌口；
2. 应用从 Room 读取**在售菜单**，把菜单 id 与偏好一起发给模型，要求只返回 JSON；
3. 模型返回 `{title, summary, courses[{dishId, reason}], wineId, pairing, tips}`；
4. 应用校验 `dishId` 必须存在，价格由本地菜单计算（不信任模型给出的价格）；
5. 解析失败会自动补一次纠正提示；网络 / 鉴权失败给出明确提示并可重试；
6. 每次调用（成功或失败）写入 `ai_logs`，记录模型、耗时与错误。

## 构建

要求：JDK 17+、Android SDK Platform 34、Build Tools 34.0.0。

```bash
# 1. 配置 SDK 路径
echo "sdk.dir=/path/to/Android/Sdk" > local.properties

# 2. 调试包
./gradlew assembleDebug

# 3. 签名 Release 包（可选）
#    在项目根目录创建 keystore.properties 并放入自己的签名文件
./gradlew assembleRelease
```

`keystore.properties` 与 `*.jks` 已在 `.gitignore` 中，不会提交到仓库。

## 配置 AI

进入「我的 → 设置与关于 → AI 服务」：

- Base URL：`https://api.deepseek.com/v1`
- 模型：`deepseek-chat`
- API Key：填写你自己的 DeepSeek Key（只保存在本机 `settings` 表）

也可以使用任意 OpenAI 兼容服务（通义千问、Kimi、硅基流动等）。

### 无 Key 联调

仓库附带一个本地模拟服务：

```bash
python3 tools/mock_ai_server.py 8901
```

模拟器里把 Base URL 填 `http://10.0.2.2:8901/v1`，真机填写电脑的局域网 IP。

模拟服务会读取应用发来的在售菜单，按人数/预算/口味/忌口随机搭配，所以每次生成结果不同；它仅用于联调，正式演示建议填真实 DeepSeek Key。

## 目录结构

```
app/src/main/java/com/maison/dining/
├── data/            # Room 实体、DAO、数据库、仓库、AI 客户端、种子数据
├── ui/              # 导航、通用组件、各业务页面
│   ├── screens/     # 首页 / 菜单 / 购物车 / 订单 / AI / 订座 / 会员 / 后厨 / 设置
│   ├── theme/       # 深黑 + 暖金设计系统
│   └── vm/          # AI 侍酒师状态机
└── util/            # 系统通知
docs/                # 作品说明文档、AI 使用说明、演示视频（成片 + 脚本）
tools/               # 本地模拟 AI 服务
```

## 文档

- [作品说明文档](docs/作品说明文档.md)
- [AI 使用说明](docs/AI使用说明.md)
- [演示视频](docs/MAISON私宴-项目演示.mp4)（3 分 34 秒，544×960，含本人配音，已烧录讲解字幕）
- [演示视频脚本 / 讲解稿](docs/演示视频脚本.md)

## 发布到 GitHub

仓库已初始化并包含三轮迭代提交（v1.0.0 / v1.1.0 / v1.2.0），当前托管在 `https://github.com/Sherry-Dong226/desktop-tutorial`。如需推送到别的仓库：

```bash
# 1. 在 GitHub 网页新建空仓库（不要勾选 README）
# 2. 关联远程并推送
git remote add origin https://github.com/Sherry-Dong226/desktop-tutorial.git
git branch -M main
git push -u origin main
```

> `keystore.properties`、`*.jks`、`local.properties` 已在 `.gitignore` 中，签名文件不会上传。
> 如需把安装包同时放到 GitHub Release：进入仓库 → Releases → Draft a new release → 上传 `release/MAISON-私宴-v2.2.0.apk`。

## 版本

- v1.0.0：点餐、订单、订座、会员、后厨管理、AI 侍酒师、设置
- v1.1.0：AI 多轮调整、菜单搜索与空状态、数据看板
- v1.2.0：异常处理与体验打磨、菜品实拍配图（16 张图覆盖 18 道菜）与老库图片迁移、签名安装包与文档
- v2.2.0：新增**本机多账号**：手机号 + 密码登录 / 注册新账号 / 退出登录 / 修改密码；每个账号的订单、积分、优惠券、订座、购物车独立（`MIGRATION_4_5`，老数据归原账号）；后厨看板仍看全店
- v2.1.0：AI 经营简报改为**结构化输出 + 图表**：近 7 天营业额折线图、今日销量 Top5 条形图，模型给出「一句话结论 / 趋势解读 / 3 条数据发现 / 3 条建议动作」，数据引用具体数字
- v2.0.1：收紧店长权限——**每次进入后厨都要输密码**（此前解锁后本次运行内不再询问），离开后厨自动上锁
- v2.0.0：后厨看板新增**今日营业总额 / 今日销量**，每道菜显示**今日售出份数**；AI 侍酒师新增**自由提问**（菜品、酒水、搭配、忌口都能问，带上下文）；订座页按**大/中/小桌显示剩余桌位**，满位自动禁用
- v1.9.3：下架「菲力配黑松露汁」（配图始终不对），菜单 41 → **40 道**；「法式 75」「无酒精莫吉托」换成暗场酒吧实拍（酒杯为主体）；`menu_rev` 升到 6，老库启动时强制同步最新配图
- v1.9.2：「菲力配黑松露汁」换成真正的牛排摆盘图（原先复用了通用法式摆盘图）
- v1.9.1：再下架「餐后迷你甜点」，菜单 42 → **41 道**（甜品 5 款）；焦糖布丁换成暗场点烛的精致摆盘图（画面里不再占满）
- v1.9.0：下架 6 道菜（香草黄油焗蜗牛、油封鸭腿、蒜香黄油大虾、蟹肉焗烤、香草烤什锦菌、法式蔬菜挞），菜单 48 → **42 道**；价格再下调约 10%（**¥28–¥658**）
- v1.8.1：惠灵顿牛排、焗蜗牛、烩饭、烤鸡、红酒炖鸡、大虾、羊肚菌烩鸡、蟹肉焗烤、炖菜、烤菌菇、蔬菜塔等配图**统一换成「暗场摆盘」风格**（维基共享资源 + 轻度暗角调色），与黄油浸龙虾、香煎鸭胸一致
- v1.8.0：菜品价格整体下调约 25%（¥38–¥738，人均 150–300 元区间），`seedIfEmpty` 加一次性 `menu_rev` 价格同步；所有菜品图按主体占比统一重新构图（不再有大有小）；惠灵顿牛排换成切面酥皮实拍
- v1.7.1：菜品图整体调亮（不再压暗）；烟熏三文鱼塔 / 菠菜乳清饺子 / 南瓜玉棋 / 香草烤什锦菌 四张配图换成更贴合菜品的图；**详情页菜品图改为 1:1 完整显示**（此前宽容器裁掉了上下）
- v1.7.0：主菜再加 **8 道全素菜**（普罗旺斯炖菜、蔬菜千层、菠菜乳清饺子、南瓜玉棋、烤花椰菜排、土豆千层、香草烤什锦菌、法式蔬菜挞），菜单共 **48 道**（前菜 6 / 主菜 25 / 牛排 5 / 甜品 6 / 饮品 6）；`松露土豆泥` 换成摆盘更精致的图片
- v1.6.0：菜单从 18 道扩充到 **40 道**（新增 14 道 + 8 道主菜：前菜 6 / 主菜 17 / 牛排 5 / 甜品 6 / 饮品 6），新增 22 张菜品图（统一按现有风格做暗调处理，来源见 `docs/素材来源.md`），老库启动时按 id 自动补齐新菜
- v1.5.0：店长身份验证（后厨/AI 经营简报仅经营者可见）、AI 经营简报、订单小票分享
- v1.4.0：菜品详情（大图 + 3–4 行详细介绍）与每道菜的星级评分、积分兑换优惠券（3 档模板）与结算抵扣；Room 升到版本 4 并提供 `MIGRATION_3_4`
- v1.3.0：今日沽清（售罄拦截）、完成订单评价（星级 + 快捷标签 + 文字）、后厨顾客评分、近 7 天营业额趋势图；Room 升级到版本 2 并提供 `MIGRATION_1_2`（`release/MAISON-私宴-v1.3.0.apk`）

> 本项目为董馨然（学号 1025007566）个人独立完成的课程标志性成果，UI 与业务逻辑均按 MAISON 品牌规范实现，未搬运他人项目。
