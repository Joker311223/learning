package com.joker.learning.data

import kotlinx.serialization.Serializable

// ============================================================
// 📦 数据类 (Data Class)
// 学习要点：
//   1. 自动生成 equals / hashCode / toString / copy
//   2. componentN 函数支持解构声明
//   3. copy() 用于不可变更新
// ============================================================

/**
 * 学习笔记数据类
 * - 演示 data class 的基本用法
 * - 演示 copy() 不可变更新
 * - 演示解构声明
 */
@Serializable
data class Note(
    val id: Long = 0,
    val title: String,
    val content: String,
    val category: NoteCategory,
    val isPinned: Boolean = false,
    val tags: List<String> = emptyList(),
    val createdAt: String = "",
    val updatedAt: String = "",
    val deleted: Int = 0
) {
    // 计算属性：内容摘要（前50字）
    val summary: String get() = if (content.length > 50) content.take(50) + "..." else content

    // 演示 copy() 的使用
    fun pin() = copy(isPinned = true)
    fun unpin() = copy(isPinned = false)
    fun addTag(tag: String) = copy(tags = tags + tag)
}

/**
 * 密封类枚举：笔记分类
 * 演示 enum class 与 @Serializable
 */
@Serializable
enum class NoteCategory(val displayName: String, val emoji: String) {
    KOTLIN("Kotlin 基础", "🎯"),
    COROUTINE("协程", "⚡"),
    COMPOSE("Compose UI", "🎨"),
    ALGORITHM("算法", "🧮"),
    OTHER("其他", "📝")
}

/**
 * 用户数据类
 * 演示嵌套数据类与解构
 */
@Serializable
data class User(
    val id: Long = 0,
    val name: String,
    val email: String,
    val level: UserLevel = UserLevel.BEGINNER,
    val stats: LearningStats = LearningStats()
)

@Serializable
data class LearningStats(
    val totalNotes: Int = 0,
    val completedTopics: Int = 0,
    val streakDays: Int = 0
) {
    // 演示数据类中的计算属性
    val progressPercent: Float
        get() = if (totalNotes == 0) 0f else (completedTopics.toFloat() / totalNotes * 100)
}

@Serializable
enum class UserLevel(val displayName: String) {
    BEGINNER("初学者"),
    INTERMEDIATE("进阶"),
    ADVANCED("高级"),
    EXPERT("专家")
}

/**
 * 学习主题数据类
 * 演示泛型数据类
 */
@Serializable
data class Topic<T>(
    val id: Long = 0,
    val name: String,
    val description: String,
    val examples: List<T> = emptyList(),
    val isCompleted: Boolean = false
)

/**
 * 代码示例数据类
 */
@Serializable
data class CodeExample(
    val title: String,
    val code: String,
    val explanation: String,
    val output: String = ""
)

// ============================================================
// 解构声明演示（在 UI 层使用）
// val (title, content, category) = note
// ============================================================
