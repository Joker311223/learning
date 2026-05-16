package com.joker.learning.delegate

import kotlin.properties.Delegates
import kotlin.properties.ReadOnlyProperty
import kotlin.properties.ReadWriteProperty
import kotlin.reflect.KProperty

// ============================================================
// 🎭 委托属性 (Delegated Properties)
// 学习要点：
//   1. lazy：懒加载委托
//   2. observable：可观察委托
//   3. vetoable：可否决委托
//   4. 自定义委托（实现 ReadOnlyProperty / ReadWriteProperty）
//   5. 委托给 Map
//   6. by 关键字
// ============================================================

// ---- 1. lazy 懒加载委托 ----

class ExpensiveResource {
    /**
     * lazy：第一次访问时才初始化，之后缓存结果
     * 默认线程安全（LazyThreadSafetyMode.SYNCHRONIZED）
     */
    val heavyData: List<String> by lazy {
        println("🔄 正在初始化 heavyData（只执行一次）...")
        // 模拟耗时操作
        (1..1000).map { "item_$it" }
    }

    /**
     * lazy 的不同线程安全模式
     */
    val singleThreadData: String by lazy(LazyThreadSafetyMode.NONE) {
        "单线程懒加载（无锁，性能更好）"
    }

    val publishedData: String by lazy(LazyThreadSafetyMode.PUBLICATION) {
        "允许多线程初始化，但只有第一个结果被使用"
    }
}

// ---- 2. observable 可观察委托 ----

class UserProfile {
    /**
     * observable：每次属性值变化时触发回调
     * 参数：(property, oldValue, newValue)
     */
    var name: String by Delegates.observable("未设置") { prop, old, new ->
        println("📝 ${prop.name} 从 '$old' 变更为 '$new'")
        onNameChanged(old, new)
    }

    var score: Int by Delegates.observable(0) { _, old, new ->
        println("🏆 分数变化：$old → $new（${if (new > old) "+" else ""}${new - old}）")
    }

    private fun onNameChanged(old: String, new: String) {
        // 可以在这里触发 UI 更新、网络请求等
    }
}

// ---- 3. vetoable 可否决委托 ----

class ValidatedForm {
    /**
     * vetoable：在属性赋值前进行验证，返回 false 则拒绝赋值
     */
    var age: Int by Delegates.vetoable(0) { _, _, new ->
        val isValid = new in 0..150
        if (!isValid) println("❌ 年龄 $new 无效，拒绝赋值")
        isValid
    }

    var email: String by Delegates.vetoable("") { _, _, new ->
        val isValid = new.isEmpty() || new.contains("@")
        if (!isValid) println("❌ 邮箱格式无效：$new")
        isValid
    }

    var username: String by Delegates.vetoable("") { _, _, new ->
        val isValid = new.length in 3..20
        if (!isValid) println("❌ 用户名长度必须在 3-20 之间")
        isValid
    }
}

// ---- 4. 自定义委托 ----

/**
 * 自定义只读委托：带缓存的计算属性
 * 实现 ReadOnlyProperty<R, T>
 */
class CachedProperty<T>(private val compute: () -> T) : ReadOnlyProperty<Any?, T> {
    private var cached: T? = null
    private var isCached = false

    override fun getValue(thisRef: Any?, property: KProperty<*>): T {
        if (!isCached) {
            cached = compute()
            isCached = true
            println("💾 ${property.name} 已缓存")
        }
        return cached!!
    }

    fun invalidate() {
        cached = null
        isCached = false
        println("🗑️ 缓存已清除")
    }
}

fun <T> cached(compute: () -> T) = CachedProperty(compute)

/**
 * 自定义读写委托：带日志的属性
 * 实现 ReadWriteProperty<R, T>
 */
class LoggedProperty<T>(
    private var value: T,
    private val name: String
) : ReadWriteProperty<Any?, T> {

    override fun getValue(thisRef: Any?, property: KProperty<*>): T {
        println("📖 读取 ${name}: $value")
        return value
    }

    override fun setValue(thisRef: Any?, property: KProperty<*>, value: T) {
        println("✏️ 写入 ${name}: ${this.value} → $value")
        this.value = value
    }
}

fun <T> logged(initialValue: T, name: String = "") =
    LoggedProperty(initialValue, name)

/**
 * 自定义委托：非空属性（类似 lateinit 但支持任意类型）
 */
class NotNullDelegate<T : Any> : ReadWriteProperty<Any?, T> {
    private var value: T? = null

    override fun getValue(thisRef: Any?, property: KProperty<*>): T =
        value ?: throw IllegalStateException("属性 '${property.name}' 尚未初始化")

    override fun setValue(thisRef: Any?, property: KProperty<*>, value: T) {
        this.value = value
    }
}

fun <T : Any> notNull() = NotNullDelegate<T>()

/**
 * 自定义委托：带范围限制的 Int 属性
 */
class RangedInt(
    private var value: Int,
    private val min: Int,
    private val max: Int
) : ReadWriteProperty<Any?, Int> {

    override fun getValue(thisRef: Any?, property: KProperty<*>): Int = value

    override fun setValue(thisRef: Any?, property: KProperty<*>, value: Int) {
        this.value = value.coerceIn(min, max)
        if (value != this.value) {
            println("⚠️ ${property.name} 超出范围 [$min, $max]，已截断为 ${this.value}")
        }
    }
}

fun rangedInt(initial: Int, min: Int, max: Int) = RangedInt(initial, min, max)

// ---- 5. 委托给 Map ----

/**
 * 委托给 Map：从 Map 中读取属性值
 * 常用于 JSON 解析、配置读取
 */
class AppConfig(private val config: Map<String, Any?>) {
    val appName: String by config
    val version: String by config
    val debugMode: Boolean by config
    val maxRetries: Int by config
}

class MutableConfig(private val config: MutableMap<String, Any?>) {
    var theme: String by config
    var language: String by config
    var fontSize: Int by config
}

// ---- 使用示例类 ----

class LearningSession {
    // lazy：笔记列表懒加载
    val sampleNotes by lazy {
        println("📚 加载示例笔记...")
        listOf(
            "高阶函数" to "函数作为参数或返回值",
            "扩展函数" to "为已有类添加新方法",
            "委托属性" to "by 关键字实现属性委托",
            "泛型" to "类型参数化，提高代码复用性",
            "密封类" to "限制继承层次的类"
        )
    }

    // observable：当前学习进度
    var progress: Int by Delegates.observable(0) { _, old, new ->
        println("📊 学习进度：$old% → $new%")
    }

    // vetoable：当前章节（不能后退）
    var currentChapter: Int by Delegates.vetoable(1) { _, old, new ->
        (new >= old).also { if (!it) println("❌ 不能回到之前的章节") }
    }

    // 自定义委托
    var sessionName: String by logged("未命名会话", "sessionName")
    var score: Int by rangedInt(0, 0, 100)
    var userId: Long by notNull()
}
