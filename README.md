# AzaleaUI

A beautiful Dynamic Island HUD for Minecraft - 为我的世界打造的美观动态岛风格 HUD 模组

[![Fabric](https://img.shields.io/badge/Mod%20Loader-Fabric-blue)](https://fabricmc.net/)
[![Minecraft Version](https://img.shields.io/badge/Minecraft-1.20.1-green)](https://minecraft.net/)
[![License](https://img.shields.io/badge/License-MIT-yellow)](LICENSE)

## 🌟 项目介绍

AzaleaUI 是一款基于 Fabric 模组加载器的 Minecraft 美化模组，灵感源自动态岛设计，为游戏增添丝滑流畅的拾取物品提示 HUD。模组具备图形化配置界面，支持自定义外观样式与显示位置，兼顾美观性与实用性。

## 🎯 核心功能

- **动态拾取提示**：拾取物品时显示丝滑动画，支持物品堆叠与数量合并
- **高度可定制**：通过图形化界面配置背景色、透明度、高亮色、描边色等
- **多位置支持**：支持顶部居中、左上、右上、左下、右下 5 种显示位置
- **装饰开关**：可开启/关闭Azalea主题装饰元素（花朵、叶片等）
- **智能防抖**：200ms 防抖机制，避免物品数量重复统计
- **平滑动画**：展开、收缩、弹跳等多种过渡动画，视觉体验流畅
- **自动清理**：单个物品显示 3.5 秒后自动消失，最多同时显示 6 个物品

## 📦 安装指南

### 前置依赖
确保已安装以下组件（版本需严格匹配）：
- [Fabric Loader](https://fabricmc.net/use/) ≥ 0.14.21
- [Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) (对应 1.20.1 版本)
- [Cloth Config Fabric](https://www.curseforge.com/minecraft/mc-mods/cloth-config) ≥ 11.1.118
- [Mod Menu](https://www.curseforge.com/minecraft/mc-mods/modmenu) ≥ 7.2.2
- Java ≥ 17

### 安装步骤
1. 下载 AzaleaUI 模组 Jar 文件
2. 打开 Minecraft 安装目录，进入 `mods` 文件夹
3. 将下载的 Jar 文件放入 `mods` 文件夹
4. 启动游戏，确认模组已在 Mod Menu 中启用

## ⚙️ 配置说明

### 配置入口
1. 启动游戏后，进入主菜单 → 模组 (Mods)
2. 在模组列表中找到 AzaleaUI，点击「配置 (Configure)」
3. 打开图形化配置界面，调整各项参数后自动保存

### 可配置项
| 配置项 | 说明 | 默认值 |
|--------|------|--------|
| 背景颜色 | HUD 背景基础颜色 | 深苔藓绿 (0x050805) |
| 背景不透明度 | 背景透明度（0.0-1.0） | 30% (0.3f) |
| 高亮颜色 | 物品数量文本颜色 | 粉色 (0xFF77A9) |
| 描边颜色 | HUD 边框颜色 | 浅粉色 (0xEA67A3) |
| UI 位置 | HUD 显示位置 | 左下角 (BOTTOM_LEFT) |
| 显示装饰 | 是否显示花朵/叶片装饰 | 开启 (true) |

## 🎮 使用说明
1. 配置完成后，进入游戏世界
2. 拾取物品时，HUD 会自动显示物品图标、名称与数量
3. 相同物品会自动合并数量，并触发弹跳动画提醒
4. 物品提示会在 3.5 秒后平滑消失
5. 可通过游戏设置 → 界面 → 隐藏 HUD 来临时关闭所有 HUD 元素

## 🔧 开发与构建

### 环境要求
- Java 17
- Gradle 8.8
- IntelliJ IDEA 或其他 Java 开发工具

### 构建步骤
1. 克隆本项目到本地
2. 用 IDEA 打开项目，等待依赖下载完成
3. 执行 Gradle 任务：
   - `clean`：清理构建缓存
   - `runClient`：启动 Minecraft 客户端测试
4. 构建成品 Jar 文件：执行 `build` 任务，输出文件位于 `build/libs/` 目录

### 项目结构
```
AzaleaUI/
├── build.gradle          # 构建脚本
├── gradle/
│   └── wrapper/
│       └── gradle-wrapper.properties  # Gradle 版本配置
└── src/
    └── main/
        ├── java/
        │   └── com/azalea/azaleaui/   # 源代码目录
        │       ├── config/           # 配置相关类
        │       ├── mixin/            # Mixin 注入类
        │       ├── AzaleaUIClient.java  # 客户端入口
        │       └── IslandHud.java    # 核心渲染类
        └── resources/                # 资源文件目录
            ├── assets/               # 纹理资源
            ├── fabric.mod.json       # 模组元信息
            └── azaleaui.client.mixins.json  # Mixin 配置
```

## 📋 依赖项
| 依赖名称 | 用途 | 版本要求 |
|----------|------|----------|
| Minecraft | 游戏本体 | 1.20.1 |
| Fabric Loader | 模组加载器 | ≥0.14.21 |
| Fabric API | 模组开发接口 | 对应 1.20.1 版本 |
| Cloth Config Fabric | 图形化配置界面 | 11.1.118 |
| Mod Menu | 模组菜单集成 | 7.2.2 |

## 📄 许可证
本项目采用 MIT 许可证开源，详情请查看 [LICENSE](LICENSE) 文件。

## 🤝 贡献
欢迎提交 Issue 报告 Bug 或提出功能建议，也可通过 Pull Request 参与开发。

## 📞 联系
作者：Azalea
项目地址：[https://github.com/hehea933/AzaleaUI]（替换为实际仓库地址）
