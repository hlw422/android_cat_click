---
name: 猫咪点击小游戏
overview: 在现有Android项目基础上创建一个猫咪点击小游戏：屏幕中间有一只猫咪，点击会跳跃、播放喵叫声并积累积分；连续点击可触发彩虹和粒子特效。
todos:
  - id: create-game-layout
    content: 创建 GameFragment 布局文件 fragment_game.xml，使用 FrameLayout 分层结构（背景层、猫咪 ImageView、ParticleView、RainbowEffectView、积分/Combo 文字）
    status: completed
  - id: create-cat-drawable
    content: 创建猫咪矢量图 drawable/ic_cat.xml，设计一个可爱风格的猫咪 VectorDrawable
    status: completed
  - id: create-audio-resource
    content: 创建 res/raw/ 目录并添加 meow.wav 喵叫声音频资源文件
    status: completed
  - id: create-particle-view
    content: 创建自定义 ParticleView.java，实现粒子爆炸特效（随机颜色、重力模拟、透明度衰减、ValueAnimator 驱动）
    status: completed
    dependencies:
      - create-game-layout
  - id: create-rainbow-view
    content: 创建自定义 RainbowEffectView.java，实现彩虹渐变光环扩散特效（彩虹色谱、渐变发光、循环动画）
    status: completed
    dependencies:
      - create-game-layout
  - id: create-game-fragment
    content: 创建 GameFragment.java，实现完整游戏逻辑：猫咪跳跃动画(ObjectAnimator)、SoundPool 喵叫声播放、积分系统、Combo 连击检测与特效触发
    status: completed
    dependencies:
      - create-game-layout
      - create-cat-drawable
      - create-audio-resource
      - create-particle-view
      - create-rainbow-view
  - id: update-nav-and-activity
    content: 更新 nav_graph.xml 添加 GameFragment 为起始目的地，修改 MainActivity.java 实现全屏沉浸模式并隐藏工具栏和 FAB
    status: completed
    dependencies:
      - create-game-fragment
---

## 产品概述

基于现有 Android 项目开发一个猫咪点击小游戏应用。

## 核心功能

- 屏幕中间显示一只猫咪图片
- 点击猫咪：猫咪执行跳跃动画（弹性回弹效果）
- 点击猫咪：发出喵叫声
- 点击猫咪：积分累加显示
- 连续点击（combo 机制）：达到 combo 3 次触发彩虹背景特效
- 连续点击（combo 机制）：达到 combo 5 次触发粒子爆炸特效
- combo 在 2 秒无点击后重置
- 全屏沉浸式游戏体验，隐藏原有工具栏和浮动按钮

## 技术方案

### 技术栈

- **语言**: Java（沿用项目现有语言）
- **UI 框架**: Android View + ViewBinding（沿用现有配置）
- **动画**: ObjectAnimator + ValueAnimator（Android 原生动画 API）
- **音频**: SoundPool（低延迟音效播放）
- **架构**: 单 Fragment + 自定义 View，利用现有 Navigation 组件

### 实现方案

#### 1. 游戏主界面（GameFragment + fragment_game.xml）

采用 FrameLayout 分层结构：

- **底层**: 背景层（纯色/渐变，彩虹特效叠加于此）
- **中层**: 猫咪 ImageView（居中显示）
- **顶层**: 粒子特效覆盖层（ParticleView，透明背景）
- **叠加层**: 积分和 combo 文字显示

#### 2. 猫咪跳跃动画

使用 `ObjectAnimator` 对猫咪 ImageView 的 `translationY` 属性进行动画：

- 先向上弹跳 120dp（200ms，加速插值器）
- 再回落原位（300ms，OvershootInterpolator 实现弹性效果）
- 动画期间禁用重复点击防止冲突

#### 3. 喵叫声播放

使用 `SoundPool` 预加载音频资源：

- 在 Fragment `onCreate` 时初始化 SoundPool 并加载 `R.raw.meow`
- 每次点击时调用 `soundPool.play()` 播放
- 在 `onDestroy` 时释放 SoundPool 资源
- **音频资源**: 创建 `res/raw/meow.wav`（使用 AudioTrack 在代码中无法直接生成，需提供一个简单的合成喵叫 WAV 文件）

#### 4. 积分与 Combo 系统

- `score` 变量记录总积分，每次点击 +1
- `comboCount` 记录连续点击次数
- `lastClickTime` 记录上次点击时间戳
- 点击逻辑：

1. 判断距上次点击是否 < 2 秒，是则 comboCount++，否则 comboCount = 1
2. score += comboCount（combo 越高加分越多）
3. 更新 lastClickTime
4. 启动 2 秒延时 Handler，超时后重置 comboCount = 0

#### 5. 彩虹特效（RainbowEffectView）

自定义 View，在 combo >= 3 时激活：

- 绘制从中心向外扩散的彩虹渐变圆环
- 使用 `LinearGradient` 配合彩虹色谱（红橙黄绿青蓝紫）
- 圆环带透明度渐变，产生发光效果
- 使用 `ValueAnimator` 驱动圆环半径从小到大循环扩散
- combo 重置后淡出消失

#### 6. 粒子特效（ParticleView）

自定义 View，在 combo >= 5 时激活：

- 从猫咪位置向四周发射 30-50 个粒子
- 每个粒子有随机角度、速度、大小、颜色
- 使用 `ValueAnimator` 每帧更新粒子位置（模拟重力下落）
- 粒子随时间衰减透明度直至消失
- 颜色从彩虹色谱中随机选取

#### 7. 全屏沉浸模式

修改 `MainActivity.onCreate()`：

- 隐藏 ActionBar（`getSupportActionBar().hide()`）
- 隐藏 FAB 按钮
- 设置系统 UI 沉浸式全屏（`WindowInsetsController`）

### 性能考量

- ParticleView 使用硬件加速 Canvas 绘制，粒子数量上限 50 个
- SoundPool 预加载避免播放延迟
- 动画使用 `setAutoCancel(true)` 避免动画堆叠
- combo 重置使用单个 Handler + removeCallbacks 防止内存泄漏

### 目录结构变更

基于现有项目，仅新增/修改以下文件：

```
app/src/main/
├── java/com/example/anroid_all_in_one/
│   ├── MainActivity.java                    # [MODIFY] 隐藏工具栏和FAB，全屏沉浸
│   ├── GameFragment.java                    # [NEW] 游戏主Fragment，包含所有游戏逻辑
│   ├── view/
│   │   ├── ParticleView.java                # [NEW] 粒子爆炸特效自定义View
│   │   └── RainbowEffectView.java           # [NEW] 彩虹光效自定义View
├── res/
│   ├── layout/
│   │   └── fragment_game.xml                # [NEW] 游戏Fragment布局（FrameLayout分层）
│   ├── drawable/
│   │   └── ic_cat.xml                       # [NEW] 猫咪矢量图（VectorDrawable）
│   ├── raw/
│   │   └── meow.wav                         # [NEW] 喵叫声音频文件
│   ├── values/
│   │   ├── strings.xml                      # [MODIFY] 添加游戏相关字符串
│   │   └── colors.xml                       # [MODIFY] 添加彩虹色和游戏配色
│   ├── navigation/
│   │   └── nav_graph.xml                    # [MODIFY] 添加GameFragment并设为起始目的地
```