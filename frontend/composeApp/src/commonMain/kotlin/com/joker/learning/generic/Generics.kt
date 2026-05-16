package com.joker.learning.generic

// ============================================================
// 🧬 泛型 (Generics)
// 学习要点：
//   1. 泛型类与泛型函数
//   2. 型变：协变 (out) / 逆变 (in)
//   3. 类型上界 (where T : ...)
//   4. reified 类型参数（内联函数）
//   5. 星投影 (*)
//   6. 泛型约束
// ============================================================

// ---- 1. 泛型类 ----

/**
 * 泛型栈（Stack）
 * 演示泛型类的基本用法
 */
class Stack<T> {
    private val elements = mutableListOf<T>()

    fun push(item: T) = elements.add(item)
    fun pop(): T = elements.removeLast()
    fun peek(): T = elements.last()
    fun isEmpty(): Boolean = elements.isEmpty()
    val size: Int get() = elements.size

    override fun toString(): String = "Stack$elements"
}

/**
 * 泛型 Pair（演示多个类型参数）
 */
data class Triple<A, B, C>(val first: A, val second: B, val third: C) {
    fun toList(): List<Any?> = listOf(first, second, third)
}

/**
 * 泛型结果类（演示泛型 + 密封类结合）
 */
sealed class Result<out T, out E> {
    data class Ok<T>(val value: T) : Result<T, Nothing>()
    data class Err<E>(val error: E) : Result<Nothing, E>()

    val isOk: Boolean get() = this is Ok
    val isErr: Boolean get() = this is Err

    fun getOrNull(): T? = (this as? Ok)?.value
    fun errorOrNull(): E? = (this as? Err)?.error
}

// ---- 2. 泛型函数 ----

/**
 * 泛型函数：交换两个变量的值
 */
fun <T> swap(pair: Pair<T, T>): Pair<T, T> = pair.second to pair.first

/**
 * 泛型函数：安全地执行操作，捕获异常
 */
fun <T> runCatching(block: () -> T): Result<T, Exception> = try {
    Result.Ok(block())
} catch (e: Exception) {
    Result.Err(e)
}

/**
 * 泛型函数：将列表转换为树形结构
 */
fun <T, K> List<T>.toTree(
    idSelector: (T) -> K,
    parentSelector: (T) -> K?,
    rootParentId: K? = null
): List<TreeNode<T>> {
    val nodeMap = associateBy(idSelector) { TreeNode(it) }
    val roots = mutableListOf<TreeNode<T>>()

    forEach { item ->
        val node = nodeMap[idSelector(item)]!!
        val parentId = parentSelector(item)
        if (parentId == rootParentId) {
            roots.add(node)
        } else {
            nodeMap[parentId]?.children?.add(node)
        }
    }
    return roots
}

data class TreeNode<T>(val data: T, val children: MutableList<TreeNode<T>> = mutableListOf())

// ---- 3. 型变（Variance）----

/**
 * 协变（out）：Producer，只能生产 T，不能消费
 * 如果 B 是 A 的子类，则 Producer<B> 是 Producer<A> 的子类
 */
interface Producer<out T> {
    fun produce(): T
}

/**
 * 逆变（in）：Consumer，只能消费 T，不能生产
 * 如果 B 是 A 的子类，则 Consumer<A> 是 Consumer<B> 的子类
 */
interface Consumer<in T> {
    fun consume(item: T)
}

/**
 * 不变（默认）：既能生产也能消费
 */
interface Container<T> {
    fun get(): T
    fun set(item: T)
}

// 型变实际示例
open class Animal(val name: String)
class Dog(name: String) : Animal(name)
class Cat(name: String) : Animal(name)

class AnimalProducer : Producer<Animal> {
    override fun produce(): Animal = Animal("动物")
}

class DogProducer : Producer<Dog> {
    override fun produce(): Dog = Dog("旺财")
}

class AnimalConsumer : Consumer<Animal> {
    override fun consume(item: Animal) = println("消费动物：${item.name}")
}

// 协变：DogProducer 可以赋值给 Producer<Animal>
fun feedAnimals(producer: Producer<Animal>) {
    val animal = producer.produce()
    println("喂食：${animal.name}")
}

// 逆变：AnimalConsumer 可以赋值给 Consumer<Dog>
fun processDog(consumer: Consumer<Dog>, dog: Dog) {
    consumer.consume(dog)
}

// ---- 4. 类型上界 ----

/**
 * 单个上界：T 必须是 Comparable<T> 的子类
 */
fun <T : Comparable<T>> max(a: T, b: T): T = if (a > b) a else b

fun <T : Comparable<T>> List<T>.clamp(min: T, max: T): List<T> =
    map { it.coerceIn(min, max) }

/**
 * 多个上界（使用 where）：T 必须同时满足多个约束
 */
fun <T> printIfSerializable(value: T) where T : Any, T : Comparable<T> {
    println("值：$value，比较结果：${value.compareTo(value)}")
}

/**
 * 泛型约束：只接受数字类型
 */
fun <T : Number> sum(list: List<T>): Double =
    list.sumOf { it.toDouble() }

// ---- 5. reified 类型参数 ----

/**
 * reified：在 inline 函数中保留类型信息
 * 普通泛型在运行时会被类型擦除，reified 可以避免这个问题
 */
inline fun <reified T> List<*>.filterIsInstance(): List<T> =
    filterIsInstance(T::class)

inline fun <reified T> Any?.isInstanceOf(): Boolean = this is T

inline fun <reified T> createInstance(): T? = try {
    T::class.java.getDeclaredConstructor().newInstance()
} catch (e: Exception) {
    null
}

/**
 * 使用 reified 实现类型安全的 JSON 解析（模拟）
 */
inline fun <reified T> parseJson(json: String): T? {
    println("解析 JSON 为 ${T::class.simpleName}: $json")
    return null // 实际项目中使用 kotlinx.serialization
}

// ---- 6. 星投影 ----

/**
 * 星投影：当不关心具体类型时使用
 */
fun printListInfo(list: List<*>) {
    println("列表大小：${list.size}，第一个元素：${list.firstOrNull()}")
}

fun <T> copyWhenNotNull(from: List<T?>, to: MutableList<T>) {
    from.filterNotNull().forEach { to.add(it) }
}

// ---- 泛型工具类 ----

/**
 * 泛型缓存（演示泛型 + 委托）
 */
class GenericCache<K, V>(private val maxSize: Int = 100) {
    private val cache = LinkedHashMap<K, V>(maxSize, 0.75f, true)

    fun put(key: K, value: V) {
        if (cache.size >= maxSize) {
            cache.remove(cache.keys.first())
        }
        cache[key] = value
    }

    fun get(key: K): V? = cache[key]

    fun getOrPut(key: K, defaultValue: () -> V): V =
        cache.getOrPut(key, defaultValue)

    fun remove(key: K): V? = cache.remove(key)
    fun clear() = cache.clear()
    val size: Int get() = cache.size
}

/**
 * 泛型事件总线（演示泛型 + 高阶函数结合）
 */
class EventBus<T> {
    private val listeners = mutableListOf<(T) -> Unit>()

    fun subscribe(listener: (T) -> Unit) {
        listeners.add(listener)
    }

    fun unsubscribe(listener: (T) -> Unit) {
        listeners.remove(listener)
    }

    fun emit(event: T) {
        listeners.forEach { it(event) }
    }
}
