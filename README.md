# 🎯 Kotlin 学习项目

> 一个专为学习 Kotlin 核心特性设计的 KMP 全栈项目

[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.0-7F52FF?logo=kotlin)](https://kotlinlang.org)
[![Compose Multiplatform](https://img.shields.io/badge/Compose_Multiplatform-1.6.11-4285F4)](https://www.jetbrains.com/lp/compose-multiplatform/)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.3.0-6DB33F?logo=spring)](https://spring.io/projects/spring-boot)

## 📚 学习内容

| 特性 | 文件 | 要点 |
|------|------|------|
| 🚀 高阶函数 | `higherorder/HigherOrderFunctions.kt` | map/filter/reduce、Lambda、函数引用、inline |
| 🔧 扩展函数 | `extension/Extensions.kt` | 接收者类型、扩展属性、泛型扩展 |
| 🎭 委托属性 | `delegate/DelegateProperties.kt` | lazy、observable、vetoable、自定义委托 |
| 🧬 泛型 | `generic/Generics.kt` | 泛型类/函数、协变/逆变、reified、星投影 |
| 🔒 密封类 | `sealed/UiState.kt` | sealed class/interface、when 穷举 |
| 📦 数据类 | `data/Models.kt` | copy()、解构声明、componentN |

## 🏗️ 架构

```
┌─────────────────────────────────────────┐
│           Compose Multiplatform UI       │
│  Android │    iOS    │    Desktop (JVM)  │
├─────────────────────────────────────────┤
│              共享业务逻辑                 │
│  ViewModel │ UiState │ Extensions       │
├─────────────────────────────────────────┤
│              Ktor HTTP Client            │
└──────────────────┬──────────────────────┘
                   │ REST API
┌──────────────────▼──────────────────────┐
│           Spring Boot 后端               │
│  Controller │ Service │ MyBatis Plus    │
├─────────────────────────────────────────┤
│           H2 / MySQL 数据库              │
└─────────────────────────────────────────┘
```

## 🚀 快速开始

### 启动后端

```bash
cd backend
./mvnw spring-boot:run
```

后端启动后访问：
- API：http://localhost:8080/api/notes
- H2 控制台：http://localhost:8080/h2-console（JDBC URL: `jdbc:h2:mem:kmp_learning`）

### 启动前端 Desktop

```bash
cd frontend
./gradlew :composeApp:run
```

### 构建 Android APK

```bash
cd frontend
./gradlew :composeApp:assembleDebug
```

## 📱 应用截图

应用包含 4 个页面：

- **首页**：学习主题概览卡片
- **笔记**：笔记列表，支持搜索、分类筛选、置顶、删除
- **学习**：代码示例浏览，点击查看详情
- **练习场**：交互式按钮，运行代码查看输出

## 🔌 API 文档

### 获取所有笔记
```
GET /api/notes
```

### 创建笔记
```
POST /api/notes
Content-Type: application/json

{
  "title": "高阶函数",
  "content": "函数作为一等公民...",
  "category": "KOTLIN",
  "tags": ["高阶函数", "Lambda"]
}
```

### 搜索笔记
```
GET /api/notes/search?keyword=高阶函数
```

## 🛠️ 技术栈

**前端**
- Kotlin Multiplatform 2.0.0
- Compose Multiplatform 1.6.11
- Ktor Client 2.3.12
- kotlinx.serialization + kotlinx.coroutines

**后端**
- Spring Boot 3.3.0
- MyBatis Plus 3.5.7
- H2（开发）/ MySQL（生产）
- Lombok

## 📖 学习路径

1. `data/Models.kt` → 数据类基础
2. `sealed/UiState.kt` → 密封类 + UI 状态建模
3. `extension/Extensions.kt` → 扩展函数实战
4. `higherorder/HigherOrderFunctions.kt` → 高阶函数全解
5. `delegate/DelegateProperties.kt` → 委托属性深入
6. `generic/Generics.kt` → 泛型进阶
7. `network/NoteViewModel.kt` → 综合运用

---

Made with ❤️ for learning Kotlin
