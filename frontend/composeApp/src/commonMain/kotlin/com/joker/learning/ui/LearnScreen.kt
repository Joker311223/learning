package com.joker.learning.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.joker.learning.data.CodeExample

// ============================================================
// 学习页：展示代码示例
// ============================================================

val codeExamples = listOf(
    CodeExample(
        title = "高阶函数 - map/filter",
        code = """
val numbers = listOf(1, 2, 3, 4, 5)

// map：转换每个元素
val doubled = numbers.map { it * 2 }
// [2, 4, 6, 8, 10]

// filter：筛选满足条件的元素
val evens = numbers.filter { it % 2 == 0 }
// [2, 4]

// 链式调用
val result = numbers
    .filter { it > 2 }
    .map { it * it }
// [9, 16, 25]
        """.trimIndent(),
        explanation = "map 将每个元素转换为新值，filter 筛选满足条件的元素。两者都接受 Lambda 作为参数，这就是高阶函数的体现。",
        output = "[2, 4, 6, 8, 10]\n[2, 4]\n[9, 16, 25]"
    ),
    CodeExample(
        title = "扩展函数",
        code = """
// 为 String 添加扩展函数
fun String.truncate(max: Int): String =
    if (length <= max) this
    else take(max) + "..."

// 为 List 添加扩展属性
val <T> List<T>.isSingleton: Boolean
    get() = size == 1

// 使用
"Hello, World!".truncate(5)  // "Hello..."
listOf(1).isSingleton         // true
        """.trimIndent(),
        explanation = "扩展函数让你可以为任何类添加新方法，无需继承。this 指向接收者对象。",
        output = "Hello...\ntrue"
    ),
    CodeExample(
        title = "委托属性 - lazy",
        code = """
class Config {
    // 第一次访问时才初始化
    val heavyData: List<String> by lazy {
        println("初始化中...")
        (1..1000).map { "item_${'$'}it" }
    }
}

val config = Config()
// 此时 heavyData 还未初始化
println(config.heavyData.size)  // 触发初始化
println(config.heavyData.size)  // 直接返回缓存
        """.trimIndent(),
        explanation = "lazy 委托实现懒加载：只在第一次访问时执行初始化代码，之后直接返回缓存值。",
        output = "初始化中...\n1000\n1000"
    ),
    CodeExample(
        title = "委托属性 - observable",
        code = """
import kotlin.properties.Delegates

class User {
    var name: String by Delegates.observable("未设置") {
        prop, old, new ->
        println("${'$'}{prop.name}: ${'$'}old → ${'$'}new")
    }
}

val user = User()
user.name = "Alice"  // 触发回调
user.name = "Bob"    // 触发回调
        """.trimIndent(),
        explanation = "observable 委托在每次属性值变化时触发回调，非常适合实现响应式 UI 更新。",
        output = "name: 未设置 → Alice\nname: Alice → Bob"
    ),
    CodeExample(
        title = "密封类 - UI 状态",
        code = """
sealed class UiState<out T> {
    data object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val msg: String) : UiState<Nothing>()
}

// when 穷举（无需 else）
fun render(state: UiState<List<String>>) = when (state) {
    is UiState.Loading -> showSpinner()
    is UiState.Success -> showList(state.data)
    is UiState.Error   -> showError(state.msg)
}
        """.trimIndent(),
        explanation = "密封类限制了继承层次，when 表达式可以穷举所有子类，编译器会检查是否遗漏了某个分支。",
        output = "编译器强制处理所有状态，不会遗漏"
    ),
    CodeExample(
        title = "泛型 - 协变与逆变",
        code = """
// 协变 out：只能生产 T
interface Producer<out T> {
    fun produce(): T
}

// 逆变 in：只能消费 T
interface Consumer<in T> {
    fun consume(item: T)
}

// Dog 是 Animal 的子类
// Producer<Dog> 可以赋值给 Producer<Animal>（协变）
val dogProducer: Producer<Dog> = DogProducer()
val animalProducer: Producer<Animal> = dogProducer  // ✅

// Consumer<Animal> 可以赋值给 Consumer<Dog>（逆变）
val animalConsumer: Consumer<Animal> = AnimalConsumer()
val dogConsumer: Consumer<Dog> = animalConsumer  // ✅
        """.trimIndent(),
        explanation = "协变(out)表示只读，子类型关系与泛型参数相同；逆变(in)表示只写，子类型关系相反。",
        output = "类型安全的泛型型变"
    ),
    CodeExample(
        title = "数据类 - copy 与解构",
        code = """
data class Note(
    val id: Long,
    val title: String,
    val isPinned: Boolean = false
)

val note = Note(1, "Kotlin 学习")

// copy：不可变更新
val pinned = note.copy(isPinned = true)

// 解构声明
val (id, title, isPinned) = note
println("${'$'}id: ${'$'}title (${'$'}isPinned)")

// 在 for 循环中解构
val notes = listOf(note, pinned)
for ((_, t, p) in notes) {
    println("${'$'}t: ${'$'}{if (p) "置顶" else "普通"}")
}
        """.trimIndent(),
        explanation = "data class 自动生成 copy()、componentN() 等函数。copy() 用于创建修改了部分字段的新对象，解构声明让代码更简洁。",
        output = "1: Kotlin 学习 (false)\nKotlin 学习: 普通\nKotlin 学习: 置顶"
    )
)

@Composable
fun LearnScreen() {
    var selectedExample by remember { mutableStateOf<CodeExample?>(null) }

    if (selectedExample != null) {
        CodeDetailScreen(
            example = selectedExample!!,
            onBack = { selectedExample = null }
        )
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Text(
                    text = "代码示例",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
            items(codeExamples) { example ->
                ExampleCard(example) { selectedExample = it }
            }
        }
    }
}

@Composable
fun ExampleCard(example: CodeExample, onClick: (CodeExample) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = { onClick(example) }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = example.title, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = example.explanation,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2
            )
        }
    }
}

@Composable
fun CodeDetailScreen(example: CodeExample, onBack: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Button(onClick = onBack) { Text("← 返回") }
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = example.title, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = example.explanation, style = MaterialTheme.typography.bodyMedium)
        Spacer(modifier = Modifier.height(12.dp))

        // 代码块
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Text(
                text = example.code,
                modifier = Modifier.padding(12.dp),
                fontFamily = FontFamily.Monospace,
                style = MaterialTheme.typography.bodySmall
            )
        }

        if (example.output.isNotBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text("输出：", fontWeight = FontWeight.SemiBold)
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                )
            ) {
                Text(
                    text = example.output,
                    modifier = Modifier.padding(12.dp),
                    fontFamily = FontFamily.Monospace,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
