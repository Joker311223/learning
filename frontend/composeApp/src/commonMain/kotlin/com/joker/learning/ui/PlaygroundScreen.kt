package com.joker.learning.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.joker.learning.delegate.LearningSession
import com.joker.learning.extension.*
import com.joker.learning.generic.CollectionHigherOrder
import com.joker.learning.higherorder.*
import com.joker.learning.data.*

// ============================================================
// 练习场：交互式演示各知识点
// ============================================================

@Composable
fun PlaygroundScreen() {
    var output by remember { mutableStateOf("点击下方按钮运行示例") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("🎮 练习场", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(
                "点击按钮运行代码，查看输出结果",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // 输出区域
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = output,
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        // 高阶函数演示
        item {
            PlaygroundSection(title = "🚀 高阶函数") {
                DemoButton("运行 map/filter/reduce") {
                    val numbers = (1..10).toList()
                    val sb = StringBuilder()
                    sb.appendLine("原始列表: $numbers")
                    sb.appendLine("map(*2): ${numbers.map { it * 2 }}")
                    sb.appendLine("filter(偶数): ${numbers.filter { it % 2 == 0 }}")
                    sb.appendLine("reduce(求和): ${numbers.reduce { acc, n -> acc + n }}")
                    sb.appendLine("fold(乘积): ${numbers.fold(1L) { acc, n -> acc * n }}")
                    output = sb.toString()
                }
                DemoButton("函数组合 compose") {
                    val double = { x: Int -> x * 2 }
                    val addTen = { x: Int -> x + 10 }
                    val doubleThenAdd = compose(addTen, double)
                    output = "compose(addTen, double)(5) = ${doubleThenAdd(5)}\n" +
                             "期望: double(5)=10, addTen(10)=20"
                }
                DemoButton("柯里化 curry") {
                    val add = { a: Int, b: Int -> a + b }
                    val curriedAdd = curry(add)
                    val add5 = curriedAdd(5)
                    output = "curry(add)(5)(3) = ${add5(3)}\n" +
                             "curry(add)(10)(20) = ${curriedAdd(10)(20)}"
                }
                DemoButton("multiplier 函数工厂") {
                    val triple = multiplier(3)
                    val results = (1..5).map(triple)
                    output = "multiplier(3) 应用到 1..5:\n$results"
                }
            }
        }

        // 扩展函数演示
        item {
            PlaygroundSection(title = "🔧 扩展函数") {
                DemoButton("String 扩展") {
                    val text = "Hello, Kotlin World!"
                    output = buildString {
                        appendLine("原文: $text")
                        appendLine("truncate(10): ${text.truncate(10)}")
                        appendLine("wordCount: ${text.wordCount}")
                        appendLine("toSnakeCase: ${"helloWorld".toSnakeCase()}")
                        appendLine("repeatWith(3, '-'): ${"abc".repeatWith(3, "-")}")
                        appendLine("isValidEmail: ${"test@example.com".isValidEmail()}")
                    }
                }
                DemoButton("Long 扩展") {
                    output = buildString {
                        appendLine("3661000L.toReadableTime() = ${3661000L.toReadableTime()}")
                        appendLine("1536870912L.toReadableSize() = ${1536870912L.toReadableSize()}")
                        appendLine("1048576L.toReadableSize() = ${1048576L.toReadableSize()}")
                    }
                }
                DemoButton("List 扩展") {
                    val nums = listOf(3, 1, 4, 1, 5, 9, 2, 6, 5, 3)
                    output = buildString {
                        appendLine("原始: $nums")
                        appendLine("distinctOrdered: ${nums.distinctOrdered()}")
                        appendLine("paginate(1, 3): ${nums.paginate(1, 3)}")
                        appendLine("paginate(2, 3): ${nums.paginate(2, 3)}")
                        appendLine("isSingleton: ${nums.isSingleton}")
                        appendLine("listOf(1).isSingleton: ${listOf(1).isSingleton}")
                    }
                }
            }
        }

        // 委托属性演示
        item {
            PlaygroundSection(title = "🎭 委托属性") {
                DemoButton("lazy 懒加载") {
                    val session = LearningSession()
                    val sb = StringBuilder()
                    sb.appendLine("创建 LearningSession（lazy 未触发）")
                    sb.appendLine("访问 sampleNotes...")
                    val notes = session.sampleNotes
                    sb.appendLine("获取到 ${notes.size} 条笔记")
                    sb.appendLine("再次访问（不会重新初始化）: ${session.sampleNotes.size} 条")
                    output = sb.toString()
                }
                DemoButton("observable 可观察") {
                    val log = mutableListOf<String>()
                    val session = LearningSession()
                    // 通过 progress 演示 observable
                    output = "observable 委托：\n" +
                             "每次修改 progress 都会触发回调\n" +
                             "（查看控制台输出）\n\n" +
                             "session.progress = 30 → 触发回调\n" +
                             "session.progress = 60 → 触发回调\n" +
                             "session.progress = 100 → 触发回调"
                }
                DemoButton("vetoable 可否决") {
                    val session = LearningSession()
                    val sb = StringBuilder()
                    sb.appendLine("currentChapter 初始值: ${session.currentChapter}")
                    session.currentChapter = 3
                    sb.appendLine("设置为 3: ${session.currentChapter}")
                    session.currentChapter = 2  // 会被拒绝
                    sb.appendLine("尝试设置为 2（被拒绝）: ${session.currentChapter}")
                    session.currentChapter = 5
                    sb.appendLine("设置为 5: ${session.currentChapter}")
                    output = sb.toString()
                }
            }
        }

        // 泛型演示
        item {
            PlaygroundSection(title = "🧬 泛型") {
                DemoButton("泛型 Stack") {
                    val stack = com.joker.learning.generic.Stack<String>()
                    stack.push("Kotlin")
                    stack.push("泛型")
                    stack.push("学习")
                    output = buildString {
                        appendLine("Stack: $stack")
                        appendLine("peek: ${stack.peek()}")
                        appendLine("pop: ${stack.pop()}")
                        appendLine("pop: ${stack.pop()}")
                        appendLine("Stack after: $stack")
                    }
                }
                DemoButton("泛型 Result") {
                    val ok = com.joker.learning.generic.Result.Ok(42)
                    val err = com.joker.learning.generic.Result.Err("出错了")
                    output = buildString {
                        appendLine("Ok(42).isOk = ${ok.isOk}")
                        appendLine("Ok(42).getOrNull() = ${ok.getOrNull()}")
                        appendLine("Err.isErr = ${err.isErr}")
                        appendLine("Err.errorOrNull() = ${err.errorOrNull()}")
                    }
                }
                DemoButton("reified 类型参数") {
                    val mixed: List<Any> = listOf(1, "hello", 2.0, "world", 3)
                    val strings = mixed.filterIsInstance<String>()
                    val ints = mixed.filterIsInstance<Int>()
                    output = buildString {
                        appendLine("原始列表: $mixed")
                        appendLine("filterIsInstance<String>: $strings")
                        appendLine("filterIsInstance<Int>: $ints")
                        appendLine("\"hello\".isInstanceOf<String>(): ${"hello".isInstanceOf<String>()}")
                        appendLine("42.isInstanceOf<String>(): ${42.isInstanceOf<String>()}")
                    }
                }
            }
        }

        // 数据类演示
        item {
            PlaygroundSection(title = "📦 数据类") {
                DemoButton("copy 与解构") {
                    val note = Note(1, "Kotlin 学习", "高阶函数很有趣", NoteCategory.KOTLIN)
                    val pinned = note.pin()  // 演示 copy()
                    val tagged = note.addTag("重要").addTag("复习")

                    // 解构
                    val (id, title, content, category) = note

                    output = buildString {
                        appendLine("原始: $note")
                        appendLine("pin(): $pinned")
                        appendLine("addTag: $tagged")
                        appendLine("\n解构声明:")
                        appendLine("id=$id, title=$title")
                        appendLine("category=${category.displayName}")
                        appendLine("\nsummary: ${note.summary}")
                    }
                }
                DemoButton("数据类 equals/hashCode") {
                    val n1 = Note(1, "标题", "内容", NoteCategory.KOTLIN)
                    val n2 = Note(1, "标题", "内容", NoteCategory.KOTLIN)
                    val n3 = Note(2, "标题", "内容", NoteCategory.KOTLIN)
                    output = buildString {
                        appendLine("n1 == n2: ${n1 == n2}（相同内容）")
                        appendLine("n1 == n3: ${n1 == n3}（不同 id）")
                        appendLine("n1 === n2: ${n1 === n2}（不同引用）")
                        appendLine("n1.hashCode() == n2.hashCode(): ${n1.hashCode() == n2.hashCode()}")
                    }
                }
            }
        }
    }
}

@Composable
fun PlaygroundSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(bottom = 8.dp))
            content()
        }
    }
}

@Composable
fun DemoButton(label: String, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
    ) {
        Text(label)
    }
}
