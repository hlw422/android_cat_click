# 🐱 猫咪点击小游戏 (Cat Click Game)

一个充满趣味的Android猫咪点击小游戏！点击可爱的猫咪来获得积分，连续点击触发华丽特效，还有变身彩蛋、零食掉落、疲劳系统等多种趣味机制！

## ✨ 游戏特色

### 基础玩法
- **可爱猫咪** - 屏幕中央显示可爱的猫咪形象
- **跳跃动画** - 点击猫咪触发弹性跳跃动画
- **喵叫声音效** - 每次点击播放喵叫声
- **积分系统** - 点击积累积分，combo越高加分越多
- **Combo连击** - 2秒内连续点击增加连击数

### 暴击连击系统
- **3连击** - 触发小彩虹粒子特效
- **8连击** - 全屏彩虹扩散 + 强震动反馈
- **15连击** - 巨型金色猫咪弹窗 + 双倍积分10秒

### 猫咪变身彩蛋
- 连续点击10~20次随机切换猫咪形态：
  - 🟠 普通橘猫 - 经典可爱
  - ⚫ 黑酷猫 - 戴墨镜耍帅
  - 🐱 可爱幼猫 - 大眼睛萌化
  - 🤪 搞笑爆炸头猫 - 斗鸡眼逗趣
- 切换时播放缩放变身动画

### 掉落零食道具
- 点击猫咪有15%概率掉落零食：
  - 🐟 小鱼干 - 点击额外+5分
  - 🥫 猫罐头 - 点击额外+5分
  - 🍫 猫条 - 点击额外+5分
- 点击零食触发专属闪光特效

### 疲劳机制（反差萌）
- 短时间内疯狂点击30次以上 → 猫咪变困
- 困倦状态：猫咪耷拉耳朵、闭眼、显示zzz
- 点击得分减半
- 静置3秒自动恢复活力

### 随机弹窗彩蛋
- 高连击时有20%概率弹出趣味文案：
  - "你是顶级铲屎官！"
  - "猫咪累到想睡觉啦"
  - "奖励一根猫条！"
  - "喵星人认可了你！"
  - "传说中的撸猫大师！"

### 震动反馈分层
- 普通点击：10ms轻震
- 高连击(≥8)：50ms强震
- 吃到零食：100ms超长震动
- 15连击暴击：200ms超强震动

### 排行榜本地记录
- 自动保存历史最高分
- 自动保存历史最高连击
- 游戏界面实时显示历史最高分

### 夜间模式
- 右上角切换按钮（太阳/月亮）
- 深色背景护眼
- 猫咪切换为夜光特效（绿色荧光猫）

## 🎮 游戏玩法

1. 启动游戏后，屏幕中央会显示一只可爱的猫咪
2. 点击猫咪会：
   - 猫咪跳跃动画
   - 播放喵叫声
   - 获得积分（基础1分 + combo加成）
   - 有概率掉落零食道具
3. 在2秒内连续点击可以积累combo：
   - combo≥3：触发彩虹光环特效
   - combo≥5：触发粒子爆炸特效
   - combo≥8：全屏彩虹 + 强震动
   - combo≥15：金色猫咪弹窗 + 双倍积分10秒
4. 超过2秒没有点击，combo重置为0
5. 连续点击会触发猫咪变身彩蛋
6. 疯狂点击后猫咪会变困，休息3秒恢复
7. 点击右上角按钮切换夜间模式

## 📁 项目结构

```
app/
├── src/main/
│   ├── java/com/example/anroid_all_in_one/
│   │   ├── MainActivity.java          # 主Activity，全屏沉浸模式
│   │   ├── GameFragment.java          # 游戏逻辑Fragment
│   │   ├── FirstFragment.java         # 第一个Fragment（原有）
│   │   ├── SecondFragment.java        # 第二个Fragment（原有）
│   │   ├── util/
│   │   │   ├── VibrationManager.java  # 震动反馈管理器
│   │   │   ├── FatigueManager.java    # 疲劳机制管理器
│   │   │   └── LeaderboardManager.java # 排行榜管理器
│   │   └── view/
│   │       ├── ParticleView.java      # 粒子特效自定义View
│   │       ├── RainbowEffectView.java # 彩虹特效自定义View
│   │       └── SnackItemView.java     # 零食道具自定义View
│   ├── res/
│   │   ├── drawable/
│   │   │   ├── ic_cat.xml            # 普通橘猫矢量图
│   │   │   ├── ic_cat_black.xml      # 黑酷猫矢量图（带墨镜）
│   │   │   ├── ic_cat_kitten.xml     # 可爱幼猫矢量图
│   │   │   ├── ic_cat_funny.xml      # 搞笑爆炸头猫矢量图
│   │   │   ├── ic_cat_sleepy.xml     # 困倦猫矢量图
│   │   │   ├── ic_cat_glow.xml       # 夜光猫矢量图
│   │   │   ├── ic_snack_fish.xml     # 小鱼干图标
│   │   │   ├── ic_snack_can.xml      # 猫罐头图标
│   │   │   └── ic_snack_treat.xml    # 猫条图标
│   │   ├── layout/
│   │   │   ├── activity_main.xml     # 主Activity布局
│   │   │   ├── content_main.xml      # 内容布局
│   │   │   └── fragment_game.xml     # 游戏Fragment布局
│   │   ├── navigation/
│   │   │   └── nav_graph.xml         # 导航图（GameFragment为起始）
│   │   ├── raw/
│   │   │   └── meow.wav             # 喵叫声音频
│   │   └── values/
│   │       ├── colors.xml           # 颜色资源
│   │       ├── strings.xml          # 字符串资源
│   │       └── themes.xml           # 主题（支持DayNight）
│   └── AndroidManifest.xml          # 应用清单（含VIBRATE权限）
├── build.gradle                     # 应用级构建配置
└── ...
```

## 🛠️ 技术实现

### 核心组件

1. **GameFragment** - 游戏主逻辑
   - 使用`ObjectAnimator`实现猫咪跳跃动画
   - 使用`SoundPool`播放音效（低延迟）
   - 使用`Handler`管理combo超时和双倍积分计时
   - 实现积分系统、连击检测、变身系统、零食掉落

2. **ParticleView** - 粒子特效
   - 自定义View绘制粒子
   - 使用`ValueAnimator`驱动动画
   - 模拟重力和透明度衰减
   - 随机颜色和大小

3. **RainbowEffectView** - 彩虹特效
   - 绘制彩虹色渐变光环
   - 循环扩散动画
   - 淡出效果

4. **SnackItemView** - 零食道具
   - 掉落动画（加速下落）
   - 点击闪光特效
   - 自动消失机制

5. **VibrationManager** - 震动管理
   - 分层震动反馈
   - 兼容Android S+新API

6. **FatigueManager** - 疲劳机制
   - 追踪连续点击频率
   - 自动恢复机制

7. **LeaderboardManager** - 排行榜
   - SharedPreferences本地存储
   - 最高分和最高连击记录

### 关键技术点

- **视图绑定 (View Binding)** - 安全地访问视图
- **导航组件 (Navigation Component)** - Fragment导航管理
- **矢量图 (VectorDrawable)** - 可缩放的猫咪图形
- **自定义View** - 实现特效绘制
- **动画系统** - ObjectAnimator和ValueAnimator
- **音频播放** - SoundPool低延迟音效
- **DayNight主题** - 夜间模式支持
- **震动API** - Vibrator/VibratorManager

## 🚀 快速开始

### 环境要求

- Android Studio Arctic Fox 或更高版本
- Android SDK 29 (Android 10) 或更高版本
- Gradle 8.0+

### 运行步骤

1. 克隆项目
   ```bash
   git clone https://github.com/hlw422/android_cat_click.git
   ```

2. 用Android Studio打开项目

3. 连接Android设备或启动模拟器

4. 点击运行按钮或使用快捷键 `Shift + F10`

### 自定义配置

#### 修改猫咪图片
替换 `app/src/main/res/drawable/` 目录下的猫咪矢量图文件。

#### 修改音效
替换 `app/src/main/res/raw/meow.wav` 文件，支持WAV、MP3等格式。

#### 调整游戏参数
在 `GameFragment.java` 中修改以下常量：
```java
private static final long COMBO_TIMEOUT = 2000; // combo超时时间（毫秒）
private static final int RAINBOW_COMBO_THRESHOLD = 3; // 触发彩虹特效的combo阈值
private static final int PARTICLE_COMBO_THRESHOLD = 5; // 触发粒子特效的combo阈值
private static final int FULLSCREEN_RAINBOW_THRESHOLD = 8; // 全屏彩虹阈值
private static final int GOLDEN_CAT_THRESHOLD = 15; // 金色猫咪阈值
private static final float SNACK_DROP_CHANCE = 0.15f; // 零食掉落概率
private static final int TRANSFORM_MIN_CLICKS = 10; // 变身最小点击数
private static final int TRANSFORM_MAX_CLICKS = 20; // 变身最大点击数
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

### v2.0.0 (2026-06-25)
- ✅ 新增暴击连击系统（3/8/15连击特效）
- ✅ 新增猫咪变身彩蛋（4种形态随机切换）
- ✅ 新增掉落零食道具（小鱼干、罐头、猫条）
- ✅ 新增疲劳机制（反差萌系统）
- ✅ 新增随机弹窗彩蛋（趣味文案）
- ✅ 新增震动反馈分层（轻震/强震/超长震动）
- ✅ 新增排行榜本地记录（最高分/最高连击）
- ✅ 新增夜间模式（深色背景 + 夜光猫）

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

- GitHub: https://github.com/hlw422/android_cat_click

---

**享受游戏！** 🎮✨
