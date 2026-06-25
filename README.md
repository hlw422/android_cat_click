# 🐱 猫咪点击小游戏 (Cat Click Game)

一个简单有趣的Android小游戏，点击可爱的猫咪来获得积分，连续点击还能触发彩虹和粒子特效！

## ✨ 游戏特色

- **可爱猫咪** - 屏幕中央显示可爱的猫咪形象
- **跳跃动画** - 点击猫咪触发弹性跳跃动画
- **喵叫声音效** - 每次点击播放喵叫声
- **积分系统** - 点击积累积分，combo越高加分越多
- **Combo连击** - 2秒内连续点击增加连击数
- **彩虹特效** - combo≥3时触发彩虹光环扩散效果
- **粒子特效** - combo≥5时触发粒子爆炸特效
- **全屏沉浸** - 全屏沉浸式游戏体验

## 🎮 游戏玩法

1. 启动游戏后，屏幕中央会显示一只可爱的猫咪
2. 点击猫咪会：
   - 猫咪跳跃动画
   - 播放喵叫声
   - 获得积分（基础1分 + combo加成）
3. 在2秒内连续点击可以积累combo：
   - combo≥3：触发彩虹光环特效
   - combo≥5：触发粒子爆炸特效
4. 超过2秒没有点击，combo重置为0

## 📁 项目结构

```
app/
├── src/main/
│   ├── java/com/example/anroid_all_in_one/
│   │   ├── MainActivity.java          # 主Activity，全屏沉浸模式
│   │   ├── GameFragment.java          # 游戏逻辑Fragment
│   │   ├── FirstFragment.java         # 第一个Fragment（原有）
│   │   ├── SecondFragment.java        # 第二个Fragment（原有）
│   │   └── view/
│   │       ├── ParticleView.java      # 粒子特效自定义View
│   │       └── RainbowEffectView.java # 彩虹特效自定义View
│   ├── res/
│   │   ├── drawable/
│   │   │   └── ic_cat.xml            # 猫咪矢量图
│   │   ├── layout/
│   │   │   ├── activity_main.xml     # 主Activity布局
│   │   │   ├── content_main.xml      # 内容布局
│   │   │   └── fragment_game.xml     # 游戏Fragment布局
│   │   ├── navigation/
│   │   │   └── nav_graph.xml         # 导航图（GameFragment为起始）
│   │   ├── raw/
│   │   │   └── meow.wav             # 喵叫声音频
│   │   └── values/
│   │       └── strings.xml          # 字符串资源
│   └── AndroidManifest.xml          # 应用清单
├── build.gradle                     # 应用级构建配置
└── ...
```

## 🛠️ 技术实现

### 核心组件

1. **GameFragment** - 游戏主逻辑
   - 使用`ObjectAnimator`实现猫咪跳跃动画
   - 使用`SoundPool`播放音效（低延迟）
   - 使用`Handler`管理combo超时
   - 实现积分系统和连击检测

2. **ParticleView** - 粒子特效
   - 自定义View绘制粒子
   - 使用`ValueAnimator`驱动动画
   - 模拟重力和透明度衰减
   - 随机颜色和大小

3. **RainbowEffectView** - 彩虹特效
   - 绘制彩虹色渐变光环
   - 循环扩散动画
   - 淡出效果

4. **MainActivity** - 主界面
   - 全屏沉浸模式（Android 11+适配）
   - 隐藏系统UI和工具栏

### 关键技术点

- **视图绑定 (View Binding)** - 安全地访问视图
- **导航组件 (Navigation Component)** - Fragment导航管理
- **矢量图 (VectorDrawable)** - 可缩放的猫咪图形
- **自定义View** - 实现特效绘制
- **动画系统** - ObjectAnimator和ValueAnimator
- **音频播放** - SoundPool低延迟音效

## 🚀 快速开始

### 环境要求

- Android Studio Arctic Fox 或更高版本
- Android SDK 29 (Android 10) 或更高版本
- Gradle 8.0+

### 运行步骤

1. 克隆项目
   ```bash
   git clone <repository-url>
   ```

2. 用Android Studio打开项目

3. 连接Android设备或启动模拟器

4. 点击运行按钮或使用快捷键 `Shift + F10`

### 自定义配置

#### 修改猫咪图片
替换 `app/src/main/res/drawable/ic_cat.xml` 文件，或修改 `fragment_game.xml` 中的 `ImageView` 的 `src` 属性。

#### 修改音效
替换 `app/src/main/res/raw/meow.wav` 文件，支持WAV、MP3等格式。

#### 调整游戏参数
在 `GameFragment.java` 中修改以下常量：
```java
private static final long COMBO_TIMEOUT = 2000; // combo超时时间（毫秒）
private static final int RAINBOW_COMBO_THRESHOLD = 3; // 触发彩虹特效的combo阈值
private static final int PARTICLE_COMBO_THRESHOLD = 5; // 触发粒子特效的combo阈值
```

## 🐛 已修复问题

1. **SoundPool Binder通信问题**
   - 问题：应用进入后台时因SoundPool的Binder通信被系统杀死
   - 解决：在`onPause`中完全释放SoundPool，在`onResume`中重新初始化

2. **ActionBar崩溃**
   - 问题：移除ActionBar后仍调用`setupActionBarWithNavController`
   - 解决：移除相关调用，直接使用NavController导航

3. **粒子特效位置错误**
   - 问题：`getLocationOnScreen`参数类型错误
   - 解决：修正为`int[]`类型

## 📝 更新日志

### v1.0.0 (2026-06-25)
- ✅ 初始版本发布
- ✅ 实现猫咪点击游戏核心功能
- ✅ 添加跳跃动画和音效
- ✅ 实现积分和combo系统
- ✅ 添加彩虹和粒子特效
- ✅ 修复SoundPool生命周期问题
- ✅ 修复ActionBar相关崩溃

## 🤝 贡献指南

欢迎提交Issue和Pull Request！

1. Fork项目
2. 创建功能分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 创建Pull Request

## 📄 许可证

本项目采用 MIT 许可证 - 查看 [LICENSE](LICENSE) 文件了解详情

## 🙏 致谢

- Android开发团队提供优秀的开发框架
- Material Design提供设计指导
- 所有贡献者和测试者

## 📞 联系方式

如有问题或建议，请通过以下方式联系：

- 提交Issue
- 发送邮件至：[your-email@example.com]

---

**享受游戏！** 🎮✨