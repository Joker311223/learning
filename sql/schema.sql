-- ============================================================
-- KMP 学习项目数据库 Schema
-- 数据库：kmp_learning
-- ============================================================

CREATE DATABASE IF NOT EXISTS kmp_learning
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE kmp_learning;

-- 笔记表
CREATE TABLE IF NOT EXISTS note (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    title       VARCHAR(200) NOT NULL COMMENT '标题',
    content     TEXT         NOT NULL COMMENT '内容',
    category    VARCHAR(50)  NOT NULL DEFAULT 'OTHER' COMMENT '分类（KOTLIN/COROUTINE/COMPOSE/ALGORITHM/OTHER）',
    is_pinned   TINYINT(1)   NOT NULL DEFAULT 0 COMMENT '是否置顶（0=否，1=是）',
    tags        VARCHAR(500)          COMMENT '标签（逗号分隔）',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     TINYINT(1)   NOT NULL DEFAULT 0 COMMENT '逻辑删除（0=正常，1=已删除）',
    PRIMARY KEY (id),
    INDEX idx_category (category),
    INDEX idx_is_pinned (is_pinned),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='学习笔记表';

-- 种子数据
INSERT INTO note (title, content, category, is_pinned, tags) VALUES
('高阶函数入门', '高阶函数是指接受函数作为参数或返回函数的函数。在 Kotlin 中，函数是一等公民，可以存储在变量中、作为参数传递、作为返回值返回。常见的高阶函数有 map、filter、reduce 等。', 'KOTLIN', 1, '高阶函数,Lambda,函数式编程'),
('扩展函数详解', '扩展函数允许你为已有类添加新方法，而无需继承该类或使用装饰器模式。语法：fun ClassName.methodName() { ... }。this 关键字指向接收者对象。', 'KOTLIN', 0, '扩展函数,扩展属性'),
('委托属性 by lazy', 'lazy 委托实现懒加载：val data by lazy { expensiveComputation() }。第一次访问时执行初始化，之后直接返回缓存值。默认线程安全（SYNCHRONIZED 模式）。', 'KOTLIN', 1, '委托属性,lazy,性能优化'),
('密封类与 UI 状态', '密封类（sealed class）限制了继承层次，所有子类必须在同一包内声明。配合 when 表达式可以实现穷举匹配，编译器会检查是否遗漏了某个分支。常用于 UI 状态建模：Loading/Success/Error。', 'KOTLIN', 0, '密封类,UI状态,when表达式'),
('泛型型变：协变与逆变', '协变（out）：Producer<Dog> 可以赋值给 Producer<Animal>，因为 Dog 是 Animal 的子类。逆变（in）：Consumer<Animal> 可以赋值给 Consumer<Dog>。记忆口诀：out 生产者，in 消费者。', 'KOTLIN', 0, '泛型,协变,逆变,型变'),
('数据类的 copy 函数', 'data class 自动生成 copy() 函数，用于创建修改了部分字段的新对象。例如：val updated = note.copy(isPinned = true)。这是 Kotlin 中实现不可变数据更新的标准方式。', 'KOTLIN', 0, '数据类,copy,不可变'),
('Compose 状态管理', '在 Compose 中，使用 remember { mutableStateOf() } 创建本地状态，使用 collectAsStateWithLifecycle() 收集 StateFlow。状态提升（State Hoisting）是 Compose 的核心设计原则。', 'COMPOSE', 0, 'Compose,状态管理,StateFlow'),
('协程基础', '协程是 Kotlin 的轻量级并发解决方案。launch 启动不返回结果的协程，async 启动返回 Deferred 的协程。viewModelScope 在 ViewModel 销毁时自动取消协程。', 'COROUTINE', 0, '协程,launch,async,viewModelScope');
