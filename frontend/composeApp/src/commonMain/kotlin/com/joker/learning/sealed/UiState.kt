package com.joker.learning.sealed

// ============================================================
// 🔒 密封类 (Sealed Class)
// 学习要点：
//   1. 密封类限制继承层次，所有子类必须在同一包内
//   2. when 表达式可以穷举所有子类，无需 else
//   3. 密封类 vs 枚举：子类可以携带不同类型的数据
//   4. 密封接口（Kotlin 1.5+）
// ============================================================

/**
 * UI 状态密封类
 * 泛型参数 T 表示成功时的数据类型
 *
 * 使用场景：网络请求、数据加载的状态管理
 */
sealed class UiState<out T> {
    /** 初始状态，尚未开始加载 */
    data object Idle : UiState<Nothing>()

    /** 加载中 */
    data object Loading : UiState<Nothing>()

    /** 加载成功，携带数据 */
    data class Success<T>(val data: T) : UiState<T>()

    /** 加载失败，携带错误信息 */
    data class Error(
        val message: String,
        val cause: Throwable? = null,
        val code: Int = -1
    ) : UiState<Nothing>()

    /** 空数据状态 */
    data class Empty(val hint: String = "暂无数据") : UiState<Nothing>()
}

// ============================================================
// 密封类的扩展函数（结合扩展函数知识点）
// ============================================================

/** 判断是否正在加载 */
val <T> UiState<T>.isLoading: Boolean
    get() = this is UiState.Loading

/** 判断是否成功 */
val <T> UiState<T>.isSuccess: Boolean
    get() = this is UiState.Success

/** 安全获取成功数据，失败返回 null */
fun <T> UiState<T>.getOrNull(): T? = when (this) {
    is UiState.Success -> data
    else -> null
}

/** 获取数据或默认值 */
fun <T> UiState<T>.getOrDefault(default: T): T = when (this) {
    is UiState.Success -> data
    else -> default
}

/** 对成功状态执行转换（类似 map） */
fun <T, R> UiState<T>.map(transform: (T) -> R): UiState<R> = when (this) {
    is UiState.Idle -> UiState.Idle
    is UiState.Loading -> UiState.Loading
    is UiState.Success -> UiState.Success(transform(data))
    is UiState.Error -> UiState.Error(message, cause, code)
    is UiState.Empty -> UiState.Empty(hint)
}

/** 仅在成功时执行副作用 */
inline fun <T> UiState<T>.onSuccess(action: (T) -> Unit): UiState<T> {
    if (this is UiState.Success) action(data)
    return this
}

/** 仅在失败时执行副作用 */
inline fun <T> UiState<T>.onError(action: (String, Throwable?) -> Unit): UiState<T> {
    if (this is UiState.Error) action(message, cause)
    return this
}

// ============================================================
// 密封接口示例
// ============================================================

/**
 * 导航事件密封接口
 * 演示密封接口（Kotlin 1.5+）
 */
sealed interface NavigationEvent {
    data class NavigateTo(val route: String) : NavigationEvent
    data object NavigateBack : NavigationEvent
    data class ShowSnackbar(val message: String) : NavigationEvent
    data class OpenUrl(val url: String) : NavigationEvent
}

/**
 * 用户操作密封类
 * 演示密封类作为事件总线
 */
sealed class NoteAction {
    data class Create(val title: String, val content: String, val category: String) : NoteAction()
    data class Update(val id: Long, val title: String, val content: String) : NoteAction()
    data class Delete(val id: Long) : NoteAction()
    data class TogglePin(val id: Long) : NoteAction()
    data class AddTag(val id: Long, val tag: String) : NoteAction()
    data object Refresh : NoteAction()
}

// ============================================================
// when 表达式穷举演示
// ============================================================

/**
 * 将 UiState 转换为用户友好的描述文字
 * 演示 when 对密封类的穷举（无需 else）
 */
fun <T> UiState<T>.toDisplayText(): String = when (this) {
    is UiState.Idle -> "等待操作..."
    is UiState.Loading -> "加载中，请稍候..."
    is UiState.Success -> "加载成功"
    is UiState.Error -> "加载失败：$message"
    is UiState.Empty -> hint
}
