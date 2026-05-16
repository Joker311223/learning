# Kotlin 学习项目 (kotlin-learning)

## 项目简介

这是一个专为学习 Kotlin 核心特性设计的 KMP（Kotlin Multiplatform）全栈项目，覆盖以下知识点：

- **高阶函数**：map/filter/reduce、Lambda、函数引用、inline
- **扩展函数**：接收者类型、扩展属性、泛型扩展
- **委托属性**：lazy、observable、vetoable、自定义委托
- **泛型**：泛型类/函数、协变(out)/逆变(in)、reified、星投影
- **密封类**：sealed class/interface、when 穷举、UI 状态建模
- **数据类**：copy()、解构声明、componentN

## 项目结构

```
kotlin-learning/
├── frontend/          # Compose Multiplatform 前端（Android + iOS + Desktop）
│   └── composeApp/src/commonMain/kotlin/com/joker/learning/
│       ├── data/          # 数据类（Models.kt）
│       ├── sealed/        # 密封类（UiState.kt）
│       ├── extension/     # 扩展函数（Extensions.kt）
│       ├── higherorder/   # 高阶函数（HigherOrderFunctions.kt）
│       ├── delegate/      # 委托属性（DelegateProperties.kt）
│       ├── generic/       # 泛型（Generics.kt）
│       ├── network/       # 网络层（NoteApi.kt + NoteViewModel.kt）
│       └── ui/            # UI 层（各 Screen）
├── backend/           # Spring Boot 后端（Java + MyBatis Plus）
├── sql/               # 数据库 Schema
└── docs/              # 文档站（GitHub Pages）
```

## 技术栈

### 前端
- **Kotlin Multiplatform** 2.0.0
- **Compose Multiplatform** 1.6.11
- **Ktor Client** 2.3.12（HTTP 请求）
- **kotlinx.serialization** 1.7.0
- **kotlinx.coroutines** 1.8.1
- **Lifecycle ViewModel** + **Navigation Compose**

### 后端
- **Spring Boot** 3.3.0
- **MyBatis Plus** 3.5.7
- **H2**（开发）/ **MySQL**（生产）
- **Lombok**

## 快速启动

### 后端
```bash
cd backend
./mvnw spring-boot:run
# 访问 http://localhost:8080
# H2 控制台：http://localhost:8080/h2-console
```

### 前端 Desktop
```bash
cd frontend
./gradlew :composeApp:run
```

### 前端 Android
```bash
cd frontend
./gradlew :composeApp:installDebug
```

## 学习路径建议

1. 先看 `data/Models.kt` 理解数据类
2. 看 `sealed/UiState.kt` 理解密封类
3. 看 `extension/Extensions.kt` 理解扩展函数
4. 看 `higherorder/HigherOrderFunctions.kt` 理解高阶函数
5. 看 `delegate/DelegateProperties.kt` 理解委托属性
6. 看 `generic/Generics.kt` 理解泛型
7. 看 `network/NoteViewModel.kt` 看这些特性如何在实际项目中组合使用
8. 运行 App，在「练习场」页面交互式体验各知识点

## API 接口

| 方法   | 路径                        | 说明         |
|--------|----------------------------|--------------|
| GET    | /api/notes                 | 获取所有笔记 |
| GET    | /api/notes/{id}            | 获取单条笔记 |
| POST   | /api/notes                 | 创建笔记     |
| PUT    | /api/notes/{id}            | 更新笔记     |
| DELETE | /api/notes/{id}            | 删除笔记     |
| POST   | /api/notes/{id}/toggle-pin | 切换置顶     |
| GET    | /api/notes/search?keyword= | 搜索笔记     |

## 代码规范

- 所有共享代码放在 `commonMain`
- 平台特定代码放在对应的 `androidMain` / `iosMain` / `desktopMain`
- 使用 `expect/actual` 处理平台差异
- ViewModel 使用 `StateFlow` + 密封类 `UiState` 管理状态
- 网络请求统一通过 `NoteApi` 发起
