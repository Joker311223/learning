package com.joker.learning.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ============================================================
// 首页：展示学习主题概览
// ============================================================

data class LearningTopic(
    val emoji: String,
    val title: String,
    val description: String,
    val keyPoints: List<String>
)

val learningTopics = listOf(
    LearningTopic(
        emoji = "🚀",
        title = "高阶函数",
        description = "函数作为一等公民，可以作为参数传递或作为返回值",
        keyPoints = listOf("map / filter / reduce", "Lambda 表达式", "函数引用 ::", "inline 优化")
    ),
    LearningTopic(
        emoji = "🔧",
        title = "扩展函数",
        description = "为已有类添加新方法，无需继承或修改原始类",
        keyPoints = listOf("接收者类型", "扩展属性", "可空类型扩展", "泛型扩展")
    ),
    LearningTopic(
        emoji = "🎭",
        title = "委托属性",
        description = "使用 by 关键字将属性的 get/set 委托给其他对象",
        keyPoints = listOf("lazy 懒加载", "observable 可观察", "vetoable 可否决", "自定义委托")
    ),
    LearningTopic(
        emoji = "🧬",
        title = "泛型",
        description = "类型参数化，提高代码复用性和类型安全",
        keyPoints = listOf("泛型类/函数", "协变 out / 逆变 in", "reified 类型", "星投影 *")
    ),
    LearningTopic(
        emoji = "🔒",
        title = "密封类",
        description = "限制继承层次，配合 when 实现穷举匹配",
        keyPoints = listOf("sealed class", "sealed interface", "when 穷举", "UI 状态建模")
    ),
    LearningTopic(
        emoji = "📦",
        title = "数据类",
        description = "自动生成 equals/hashCode/toString/copy 的特殊类",
        keyPoints = listOf("copy() 不可变更新", "解构声明", "componentN 函数", "data object")
    )
)

@Composable
fun HomeScreen() {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(bottom = 8.dp)) {
                Text(
                    text = "Kotlin 学习之旅",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "掌握 Kotlin 核心特性，成为更好的开发者",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        items(learningTopics) { topic ->
            TopicCard(topic)
        }
    }
}

@Composable
fun TopicCard(topic: LearningTopic) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(text = topic.emoji, fontSize = 24.sp)
                Text(
                    text = topic.title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = topic.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            topic.keyPoints.forEach { point ->
                Text(
                    text = "• $point",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
