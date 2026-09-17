# 每日打卡

简约扁平的 Android 每日打卡应用。打开即可使用，**无账号、无云同步、数据只存在本机**。

每天有多件必做事项（读书、蚂蚁森林收能量、力扣刷题等）时容易漏掉其中几项。本应用把这些任务列成清单，一眼看到今天还剩哪几件没打。

界面与交互参考应用市场中的《自律打卡》（杭州茶沐网络科技有限公司），第一版只保留习惯清单、日历回看和数据追踪，不做番茄钟、桌面组件、锁机和社区。

仓库地址：<https://gitee.com/xiao-kesong/check-in>

## 功能

- **今日**：当日应打任务、完成进度、一键打卡 / 取消；可添加、编辑、删除、上移下移
- **日历**：按月查看完成情况；近 30 天内可补卡
- **统计**：本周 / 本月完成率、连续完美天数、任务排行；点进任务可看热力月历
- **提醒**：每项任务可设本地提醒，到点若尚未打卡会发通知；开机后自动重新调度
- **模板**：新建时可选用「读书」「蚂蚁森林收能量」「力扣每日算法」「运动」「喝水」「早睡」

第一版不做：番茄钟 / 倒计时、桌面 Widget、应用锁、多清单分组、账号与云同步、广告。

## 技术栈

| 项 | 说明 |
|---|---|
| 语言 / UI | Kotlin + Jetpack Compose + Material 3 |
| 存储 | Room（纯本地） |
| 最低系统 | Android 7.0（API 24） |
| 包名 | `com.example.checkin` |

## 在 Android Studio 中运行

1. 用 Android Studio 打开本仓库根目录
2. 等待 Gradle 同步完成
3. 顶部运行配置选择 `app`，再选择模拟器或真机
4. 点击 Run

命令行安装 debug 包：

```bat
gradlew.bat :app:assembleDebug
```

产物路径：`app/build/outputs/apk/debug/app-debug.apk`

正式安装包请在 Android Studio 使用 **Build → Generate Signed App Bundle or APK**，选择 APK / release。签名密钥保存在本地 `keystore/`，**不要提交到 Git**。

## 替换图标

资源名已固定，用同名 PNG 覆盖即可，无需改业务代码。同一个资源名不能同时存在 `.xml` 和 `.png`，导入 PNG 前请先删除对应 XML。

目录：`app/src/main/res/drawable/`

| 文件名 | 用途 | 说明 |
|---|---|---|
| `ic_habit_book` | 读书 | 建议白色单色剪影、透明底，界面会染成白色叠在彩色圆底上 |
| `ic_habit_forest` | 蚂蚁森林 | 同上 |
| `ic_habit_code` | 力扣算法 | 同上 |
| `ic_habit_sport` | 运动 | 同上 |
| `ic_habit_water` | 喝水 | 同上 |
| `ic_habit_sleep` | 早睡 | 同上 |
| `ic_habit_custom` | 自定义默认 | 同上 |
| `illust_empty_today` | 今日空状态 | 可全彩，约 360×240 |
| `illust_empty_stats` | 统计空状态 | 可全彩 |
| `ic_notification_small` | 通知小图标 | 必须白图透明底，约 24×24 |

应用桌面图标：在 Android Studio 对 `app` 右键 → **New → Image Asset** → Launcher Icons，按向导生成即可。

## 项目结构

```
app/src/main/java/com/example/checkin
  data/          Room 实体、Dao、仓库
  domain/        打卡计算、图标与模板
  reminder/      本地闹钟与通知
  ui/home        今日
  ui/calendar    日历与补卡
  ui/stats       统计总览
  ui/habit       新建 / 编辑 / 详情热力
  ui/theme       简约绿色主题
```

## 许可证

仅供个人使用与学习，未指定开源许可证。

## 实机演示

![Image](http://gitee.com/xiao-kesong/check-in/Demonstration image/今日.jpg)

![Image](http://gitee.com/xiao-kesong/check-in/Demonstration image/日历.jpg)

![Image](http://gitee.com/xiao-kesong/check-in/Demonstration image/统计.jpg)

![Image](http://gitee.com/xiao-kesong/check-in/Demonstration image/添加打卡.jpg)