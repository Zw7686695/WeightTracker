# 体重打卡 App（Android 原生）

一款记录每天体重变化、饮食打卡、BMI 趋势和每日照片的安卓应用。

## 功能

- **每日打卡**：日期、体重（kg）、早/午/晚三餐是否吃饭、备注
- **照片记录**：每天可拍一张照片（相机或相册），支持预览、替换、删除、查看大图
- **体重趋势**：体重折线图
- **BMI 趋势**：BMI 折线图（按中国成人标准分档：偏瘦 <18.5 / 正常 18.5~23.9 / 超重 24~27.9 / 肥胖 ≥28）
- **首页概览**：当前体重、较上次变化、最新 BMI 及分档、目标体重进度条
- **历史记录**：列表展示每条打卡，可编辑、删除
- **数据本地存储**：Room 数据库 + 照片存应用私有目录

## 技术栈

- Kotlin + AndroidX
- Room（本地数据库）
- MPAndroidChart（图表）
- Glide（图片加载）
- Material 3 组件

## 环境要求

- Android Studio（推荐 Hedgehog 2023.1.1 或更新版本）
- JDK 17（Android Studio 自带的 JBR 即可）
- Android SDK：compileSdk 34，minSdk 26（Android 8.0+）

## 构建步骤

1. 打开 **Android Studio**，选择 `File > Open`，选中本项目根目录 `WeightTracker` 文件夹。
2. 首次打开会进行 Gradle 同步，**需要联网**下载 Gradle 8.4 和依赖库（MPAndroidChart 从 JitPack 下载，可能稍慢，请耐心等待）。
3. 同步完成后，点击顶部工具栏的绿色 **Run ▶** 按钮，连接真机或启动模拟器即可安装运行。

### 生成 APK 安装包

- 菜单 `Build > Build Bundle(s) / APK(s) > Build APK(s)`，生成后在 `app/build/outputs/apk/debug/app-debug.apk` 找到安装包，传到手机安装即可。
- 正式签名包：`Build > Generate Signed Bundle / APK...`，按向导创建签名后生成 release 包。

### 关于 Gradle Wrapper

本项目已包含完整的 Gradle Wrapper（`gradlew` / `gradlew.bat` 脚本 + `gradle/wrapper/gradle-wrapper.jar`），Android Studio 打开后会**自动下载 Gradle 8.4**（首次需联网，稍慢）。命令行构建可直接使用：

- Windows：`gradlew.bat assembleDebug`
- macOS/Linux：`./gradlew assembleDebug`

## 常见问题

- **同步慢/失败**：首次需要从 JitPack 下载 MPAndroidChart，可尝试重试；国内网络可配置镜像代理。
- **BMI 显示"未设身高"**：进入首页 ⚙️ 设置，填写身高后自动计算。
- **照片丢失**：照片保存在应用私有目录，卸载应用会一并删除；换机前请自行备份（本版本暂未提供导出功能）。

## 项目结构

```
WeightTracker/
├── app/src/main/
│   ├── java/com/example/weighttracker/
│   │   ├── App.kt                    # Application，持有数据库/仓库单例
│   │   ├── data/                     # Room 实体、DAO、数据库、仓库、设置
│   │   ├── ui/                       # MainActivity、各 Fragment、打卡/设置/照片页
│   │   └── util/                     # BMI 计算、照片存储工具
│   └── res/                          # 布局、颜色、主题、图标等资源
├── build.gradle.kts                  # 项目级构建脚本
└── app/build.gradle.kts              # 模块级构建脚本（依赖配置）
```

## 方式二：GitHub 云端构建 APK（无需本地安装 Android Studio）

本项目已内置 GitHub Actions 工作流（`.github/workflows/build-apk.yml`），把代码推到 GitHub 后会自动在云端编译出 APK。

### 第 1 步：注册 GitHub 账号

到 https://github.com 注册并登录（免费）。

### 第 2 步：新建仓库

右上角 `+` → `New repository`，仓库名填 `WeightTracker`，选 Public 或 Private，**不要勾选** “Add a README file” 等初始化选项，点 `Create repository`。

### 第 3 步：上传代码

推荐用 Git 命令（能正确上传 `.github` 隐藏文件夹）。在解压后的项目根目录（包含 `build.gradle.kts` 的 `WeightTracker` 目录）打开终端执行：

```bash
git init
git add .
git commit -m "体重打卡 App"
git branch -M main
git remote add origin https://github.com/你的用户名/WeightTracker.git
git push -u origin main
```

> 没有装 Git 的话，先到 https://git-scm.com 下载安装；或改用 GitHub 网页版上传：`New repository` → “uploading an existing file” → 把 `WeightTracker` 目录里的全部文件（包括 `.github` 隐藏文件夹）拖进去。

### 第 4 步：等待云端构建

推送后 GitHub 会自动运行 Actions。进入仓库的 `Actions` 标签页，点击正在运行的 `Build APK` 任务查看进度（首次构建需下载依赖，约 3~8 分钟）。

### 第 5 步：下载 APK

构建成功后，在 Actions 页面该次运行的最底部会有一个 **Artifacts** 下载区，点 `weight-tracker-debug` 下载，解压得到 `app-debug.apk`，传到手机安装即可。

> 手机安装时若提示“未知来源”，需在系统设置里允许该来源安装应用。
