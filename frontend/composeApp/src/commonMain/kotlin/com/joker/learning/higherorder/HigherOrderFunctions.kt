package com.joker.learning.higherorder

import com.joker.learning.data.Note
import com.joker.learning.data.NoteCategory

// ============================================================
// 🚀 高阶函数 (Higher-Order Functions)
// 学习要点：
//   1. 函数作为参数传递
//   2. 函数作为返回值
//   3. Lambda 表达式
//   4. 函数引用 (::)
//   5. inline 函数优化
//   6. 标准库高阶函数：map / filter / reduce / fold / flatMap
// ============================================================

// ---- 基础高阶函数 ----

/**
 * 接受函数作为参数的高阶函数
 * 演示：函数类型 (T) -> R
 */
fun <T, R> transform(value: T, transformer: (T) -> R): R = transformer(value)

/**
 * 接受多个函数参数
 * 演示：函数组合
 */
fun <T> applyAll(value: T, vararg operations: (T) -> T): T =
    operations.fold(value) { acc, op -> op(acc) }

/**
 * 返回函数的高阶函数（函数工厂）
 * 演示：闭包捕获外部变量
 */
fun multiplier(factor: Int): (Int) -> Int = { it * factor }

fun adder(addend: Int): (Int) -> Int = { it + addend }

/**
 * 函数组合：将两个函数组合成一个
 * f(g(x)) 的实现
 */
fun <A, B, C> compose(f: (B) -> C, g: (A) -> B): (A) -> C = { f(g(it)) }

/**
 * 柯里化（Currying）：将多参数函数转换为单参数函数链
 */
fun <A, B, C> curry(f: (A, B) -> C): (A) -> (B) -> C = { a -> { b -> f(a, b) } }

// ---- inline 函数 ----

/**
 * inline 函数：避免 Lambda 对象创建的开销
 * 演示：内联函数的性能优化
 */
inline fun <T> measureTime(block: () -> T): Pair<T, Long> {
    val start = currentTimeMillis()
    val result = block()
    val elapsed = currentTimeMillis() - start
    return result to elapsed
}

expect fun currentTimeMillis(): Long

/**
 * 带条件的 inline 执行
 */
inline fun <T> T.runIf(condition: Boolean, block: T.() -> T): T =
    if (condition) block() else this

/**
 * 重试机制（演示高阶函数 + 控制流）
 */
inline fun <T> retry(times: Int, block: () -> T): Result<T> {
    var lastException: Throwable? = null
    repeat(times) {
        try {
            return Result.success(block())
        } catch (e: Throwable) {
            lastException = e
        }
    }
    return Result.failure(lastException ?: Exception("重试 $times 次后失败"))
}

// ---- 标准库高阶函数演示 ----

/**
 * 演示 map / filter / reduce / fold / flatMap 的实际使用
 */
object CollectionHigherOrder {

    /** map：将每个元素转换为新类型 */
    fun extractTitles(notes: List<Note>): List<String> =
        notes.map { it.title }

    /** filter：筛选满足条件的元素 */
    fun filterPinned(notes: List<Note>): List<Note> =
        notes.filter { it.isPinned }

    /** filterNot：筛选不满足条件的元素 */
    fun filterUnpinned(notes: List<Note>): List<Note> =
        notes.filterNot { it.isPinned }

    /** reduce：将列表归约为单个值（无初始值） */
    fun totalContentLength(notes: List<Note>): Int =
        if (notes.isEmpty()) 0
        else notes.map { it.content.length }.reduce { acc, len -> acc + len }

    /** fold：将列表归约为单个值（有初始值） */
    fun buildSummary(notes: List<Note>): String =
        notes.fold("笔记列表：\n") { acc, note ->
            acc + "- ${note.title}\n"
        }

    /** flatMap：将嵌套列表展平 */
    fun allTags(notes: List<Note>): List<String> =
        notes.flatMap { it.tags }

    /** groupBy：按条件分组 */
    fun groupByCategory(notes: List<Note>): Map<NoteCategory, List<Note>> =
        notes.groupBy { it.category }

    /** partition：将列表分成两部分 */
    fun partitionByPin(notes: List<Note>): Pair<List<Note>, List<Note>> =
        notes.partition { it.isPinned }

    /** any / all / none：判断条件 */
    fun hasKotlinNotes(notes: List<Note>): Boolean =
        notes.any { it.category == NoteCategory.KOTLIN }

    fun allHaveTags(notes: List<Note>): Boolean =
        notes.all { it.tags.isNotEmpty() }

    fun noneDeleted(notes: List<Note>): Boolean =
        notes.none { it.deleted == 1 }

    /** sortedBy / sortedWith：排序 */
    fun sortByTitle(notes: List<Note>): List<Note> =
        notes.sortedBy { it.title }

    fun sortByPinThenTitle(notes: List<Note>): List<Note> =
        notes.sortedWith(compareByDescending<Note> { it.isPinned }.thenBy { it.title })

    /** associate：转换为 Map */
    fun toIdMap(notes: List<Note>): Map<Long, Note> =
        notes.associateBy { it.id }

    /** zip：将两个列表合并 */
    fun zipWithIndex(notes: List<Note>): List<Pair<Int, Note>> =
        notes.indices.zip(notes)

    /** windowed：滑动窗口 */
    fun slidingWindow(notes: List<Note>, size: Int): List<List<Note>> =
        notes.windowed(size, partialWindows = true)

    /** chunked：分块 */
    fun chunked(notes: List<Note>, chunkSize: Int): List<List<Note>> =
        notes.chunked(chunkSize)
}

// ---- 函数引用演示 ----

object FunctionReference {
    fun isLongNote(note: Note): Boolean = note.content.length > 100
    fun noteTitle(note: Note): String = note.title

    /** 使用函数引用代替 Lambda */
    fun filterLongNotes(notes: List<Note>): List<Note> =
        notes.filter(::isLongNote)  // 等价于 notes.filter { isLongNote(it) }

    fun extractTitles(notes: List<Note>): List<String> =
        notes.map(::noteTitle)  // 等价于 notes.map { noteTitle(it) }

    /** 成员函数引用 */
    fun filterPinned(notes: List<Note>): List<Note> =
        notes.filter(Note::isPinned)  // 属性引用
}

// ---- 实用高阶函数工具 ----

/**
 * 防抖函数（演示高阶函数 + 状态）
 * 在实际项目中用于搜索框输入防抖
 */
class Debouncer(private val delayMs: Long = 300L) {
    private var lastCallTime = 0L

    fun debounce(action: () -> Unit) {
        val now = currentTimeMillis()
        if (now - lastCallTime >= delayMs) {
            lastCallTime = now
            action()
        }
    }
}

/**
 * 管道操作符模拟（演示函数链式调用）
 */
infix fun <T, R> T.pipe(f: (T) -> R): R = f(this)

// 使用示例：
// val result = "hello" pipe String::uppercase pipe { it.reversed() }
