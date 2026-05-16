package com.joker.learning.extension

import com.joker.learning.data.Note
import com.joker.learning.data.NoteCategory

// ============================================================
// 🔧 扩展函数 (Extension Functions)
// 学习要点：
//   1. 为已有类添加新方法，无需继承
//   2. 扩展属性
//   3. 扩展函数的接收者类型
//   4. 可空类型的扩展函数
//   5. 泛型扩展函数
// ============================================================

// ---- String 扩展 ----

/** 将字符串截断到指定长度，超出部分用省略号代替 */
fun String.truncate(maxLength: Int, ellipsis: String = "..."): String =
    if (length <= maxLength) this else take(maxLength - ellipsis.length) + ellipsis

/** 判断字符串是否是有效的邮箱格式 */
fun String.isValidEmail(): Boolean =
    matches(Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"))

/** 将驼峰命名转换为下划线命名 */
fun String.toSnakeCase(): String =
    replace(Regex("([A-Z])")) { "_${it.value.lowercase()}" }.trimStart('_')

/** 首字母大写 */
fun String.capitalize(): String =
    if (isEmpty()) this else this[0].uppercaseChar() + substring(1)

/** 重复字符串 N 次（演示扩展函数替代 Java 写法） */
fun String.repeatWith(times: Int, separator: String = ""): String =
    (1..times).joinToString(separator) { this }

/** 可空 String 的安全扩展：为空时返回默认值 */
fun String?.orDefault(default: String = ""): String = this ?: default

// ---- Int / Long 扩展 ----

/** 将毫秒时间戳格式化为可读字符串 */
fun Long.toReadableTime(): String {
    val seconds = this / 1000
    val minutes = seconds / 60
    val hours = minutes / 60
    return when {
        hours > 0 -> "${hours}小时${minutes % 60}分钟"
        minutes > 0 -> "${minutes}分钟${seconds % 60}秒"
        else -> "${seconds}秒"
    }
}

/** 将字节数格式化为可读大小 */
fun Long.toReadableSize(): String = when {
    this >= 1_073_741_824 -> "%.1f GB".format(this / 1_073_741_824.0)
    this >= 1_048_576 -> "%.1f MB".format(this / 1_048_576.0)
    this >= 1_024 -> "%.1f KB".format(this / 1_024.0)
    else -> "$this B"
}

/** 判断 Int 是否在某个范围内（演示扩展函数的语义化） */
fun Int.isBetween(min: Int, max: Int): Boolean = this in min..max

// ---- List 扩展 ----

/** 安全获取列表元素，越界返回 null */
fun <T> List<T>.getOrNullSafe(index: Int): T? =
    if (index in indices) this[index] else null

/** 将列表分组并统计每组数量 */
fun <T, K> List<T>.countBy(keySelector: (T) -> K): Map<K, Int> =
    groupBy(keySelector).mapValues { it.value.size }

/** 列表去重并保持顺序 */
fun <T> List<T>.distinctOrdered(): List<T> = buildList {
    val seen = mutableSetOf<T>()
    for (item in this@distinctOrdered) {
        if (seen.add(item)) add(item)
    }
}

/** 将列表转换为分页结果 */
fun <T> List<T>.paginate(page: Int, pageSize: Int): List<T> {
    val fromIndex = (page - 1) * pageSize
    val toIndex = minOf(fromIndex + pageSize, size)
    return if (fromIndex >= size) emptyList() else subList(fromIndex, toIndex)
}

// ---- Note 扩展（领域对象扩展） ----

/** 判断笔记是否包含关键词（标题或内容） */
fun Note.containsKeyword(keyword: String): Boolean =
    title.contains(keyword, ignoreCase = true) ||
    content.contains(keyword, ignoreCase = true) ||
    tags.any { it.contains(keyword, ignoreCase = true) }

/** 获取笔记的显示标签（分类 emoji + 名称） */
val Note.displayCategory: String
    get() = "${category.emoji} ${category.displayName}"

/** 将笔记列表按分类分组 */
fun List<Note>.groupByCategory(): Map<NoteCategory, List<Note>> =
    groupBy { it.category }

/** 搜索笔记 */
fun List<Note>.search(query: String): List<Note> =
    if (query.isBlank()) this
    else filter { it.containsKeyword(query) }

/** 置顶笔记排在前面 */
fun List<Note>.sortedWithPinned(): List<Note> =
    sortedWith(compareByDescending<Note> { it.isPinned }.thenByDescending { it.updatedAt })

// ---- 扩展属性示例 ----

/** List 的扩展属性：判断是否只有一个元素 */
val <T> List<T>.isSingleton: Boolean
    get() = size == 1

/** String 的扩展属性：单词数量 */
val String.wordCount: Int
    get() = if (isBlank()) 0 else trim().split(Regex("\\s+")).size

// ---- 泛型扩展函数 ----

/**
 * 对任意对象执行操作并返回自身（类似 also，演示泛型扩展）
 */
fun <T> T.applyIf(condition: Boolean, block: T.() -> T): T =
    if (condition) block() else this

/**
 * 将对象包装到列表中
 */
fun <T> T.wrapInList(): List<T> = listOf(this)

/**
 * 安全转换：尝试将对象转换为指定类型，失败返回 null
 */
inline fun <reified T> Any?.safeCast(): T? = this as? T
