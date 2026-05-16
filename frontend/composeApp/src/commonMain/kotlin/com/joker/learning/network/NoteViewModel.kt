package com.joker.learning.network

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.joker.learning.data.Note
import com.joker.learning.data.NoteCategory
import com.joker.learning.extension.search
import com.joker.learning.extension.sortedWithPinned
import com.joker.learning.sealed.NoteAction
import com.joker.learning.sealed.UiState
import com.joker.learning.sealed.onError
import com.joker.learning.sealed.onSuccess
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// ============================================================
// ViewModel：结合密封类 UiState + 高阶函数 + 扩展函数
// ============================================================

data class NoteUiState(
    val notesState: UiState<List<Note>> = UiState.Idle,
    val searchQuery: String = "",
    val selectedCategory: NoteCategory? = null,
    val isCreating: Boolean = false,
    val snackbarMessage: String? = null
) {
    // 计算属性：过滤后的笔记列表（演示扩展函数的使用）
    val filteredNotes: List<Note>
        get() {
            val notes = (notesState as? UiState.Success)?.data ?: return emptyList()
            return notes
                .search(searchQuery)
                .let { list ->
                    if (selectedCategory != null) list.filter { it.category == selectedCategory }
                    else list
                }
                .sortedWithPinned()
        }
}

class NoteViewModel(
    private val api: NoteApi = NoteApi()
) : ViewModel() {

    private val _uiState = MutableStateFlow(NoteUiState())
    val uiState: StateFlow<NoteUiState> = _uiState.asStateFlow()

    init {
        loadNotes()
    }

    /** 统一的 Action 处理入口（演示密封类 when 穷举） */
    fun handleAction(action: NoteAction) {
        when (action) {
            is NoteAction.Create -> createNote(action.title, action.content, action.category)
            is NoteAction.Update -> updateNote(action.id, action.title, action.content)
            is NoteAction.Delete -> deleteNote(action.id)
            is NoteAction.TogglePin -> togglePin(action.id)
            is NoteAction.AddTag -> addTag(action.id, action.tag)
            is NoteAction.Refresh -> loadNotes()
        }
    }

    fun loadNotes() {
        viewModelScope.launch {
            _uiState.update { it.copy(notesState = UiState.Loading) }
            try {
                val notes = api.getAllNotes()
                val newState = if (notes.isEmpty()) UiState.Empty("还没有笔记，快来添加第一条吧！")
                               else UiState.Success(notes)
                _uiState.update { it.copy(notesState = newState) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(notesState = UiState.Error("加载失败：${e.message}", e))
                }
            }
        }
    }

    fun createNote(title: String, content: String, categoryStr: String) {
        val category = NoteCategory.entries.find { it.name == categoryStr } ?: NoteCategory.OTHER
        viewModelScope.launch {
            try {
                val request = CreateNoteRequest(title, content, category)
                api.createNote(request)
                loadNotes()
                showSnackbar("笔记创建成功！")
            } catch (e: Exception) {
                showSnackbar("创建失败：${e.message}")
            }
        }
    }

    fun updateNote(id: Long, title: String, content: String) {
        viewModelScope.launch {
            try {
                api.updateNote(id, UpdateNoteRequest(title = title, content = content))
                loadNotes()
                showSnackbar("笔记更新成功！")
            } catch (e: Exception) {
                showSnackbar("更新失败：${e.message}")
            }
        }
    }

    fun deleteNote(id: Long) {
        viewModelScope.launch {
            try {
                api.deleteNote(id)
                // 演示：直接从本地状态移除，无需重新请求（乐观更新）
                _uiState.update { state ->
                    val currentNotes = (state.notesState as? UiState.Success)?.data ?: return@update state
                    val updated = currentNotes.filter { it.id != id }
                    state.copy(
                        notesState = if (updated.isEmpty()) UiState.Empty() else UiState.Success(updated)
                    )
                }
                showSnackbar("笔记已删除")
            } catch (e: Exception) {
                showSnackbar("删除失败：${e.message}")
            }
        }
    }

    fun togglePin(id: Long) {
        viewModelScope.launch {
            try {
                api.togglePin(id)
                // 乐观更新：直接修改本地状态
                _uiState.update { state ->
                    val currentNotes = (state.notesState as? UiState.Success)?.data ?: return@update state
                    val updated = currentNotes.map { note ->
                        if (note.id == id) note.copy(isPinned = !note.isPinned) else note
                    }
                    state.copy(notesState = UiState.Success(updated))
                }
            } catch (e: Exception) {
                showSnackbar("操作失败：${e.message}")
            }
        }
    }

    fun addTag(id: Long, tag: String) {
        _uiState.update { state ->
            val currentNotes = (state.notesState as? UiState.Success)?.data ?: return@update state
            val updated = currentNotes.map { note ->
                if (note.id == id) note.addTag(tag) else note  // 演示 data class copy()
            }
            state.copy(notesState = UiState.Success(updated))
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun selectCategory(category: NoteCategory?) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun showSnackbar(message: String) {
        _uiState.update { it.copy(snackbarMessage = message) }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    // 演示：使用扩展函数 onSuccess / onError 链式处理状态
    fun logCurrentState() {
        uiState.value.notesState
            .onSuccess { notes -> println("✅ 当前有 ${notes.size} 条笔记") }
            .onError { msg, _ -> println("❌ 错误：$msg") }
    }
}
