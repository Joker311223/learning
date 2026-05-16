package com.joker.learning.network

import com.joker.learning.data.Note
import com.joker.learning.data.NoteCategory
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// ============================================================
// 网络层：Ktor HTTP Client
// ============================================================

@Serializable
data class ApiResponse<T>(
    val code: Int = 200,
    val message: String = "success",
    val data: T? = null
)

@Serializable
data class CreateNoteRequest(
    val title: String,
    val content: String,
    val category: NoteCategory,
    val tags: List<String> = emptyList()
)

@Serializable
data class UpdateNoteRequest(
    val title: String? = null,
    val content: String? = null,
    val category: NoteCategory? = null,
    val tags: List<String>? = null
)

class NoteApi(private val baseUrl: String = "http://localhost:8080") {

    private val client = HttpClient {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
                prettyPrint = false
            })
        }
    }

    suspend fun getAllNotes(): List<Note> =
        client.get("$baseUrl/api/notes").body<ApiResponse<List<Note>>>().data ?: emptyList()

    suspend fun getNoteById(id: Long): Note? =
        client.get("$baseUrl/api/notes/$id").body<ApiResponse<Note>>().data

    suspend fun createNote(request: CreateNoteRequest): Note? =
        client.post("$baseUrl/api/notes") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body<ApiResponse<Note>>().data

    suspend fun updateNote(id: Long, request: UpdateNoteRequest): Note? =
        client.put("$baseUrl/api/notes/$id") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body<ApiResponse<Note>>().data

    suspend fun deleteNote(id: Long): Boolean =
        client.delete("$baseUrl/api/notes/$id")
            .body<ApiResponse<Boolean>>().data ?: false

    suspend fun togglePin(id: Long): Note? =
        client.post("$baseUrl/api/notes/$id/toggle-pin")
            .body<ApiResponse<Note>>().data

    suspend fun searchNotes(keyword: String): List<Note> =
        client.get("$baseUrl/api/notes/search") {
            parameter("keyword", keyword)
        }.body<ApiResponse<List<Note>>>().data ?: emptyList()
}
