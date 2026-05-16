package com.joker.learning.controller;

import com.joker.learning.model.Note;
import com.joker.learning.model.dto.CreateNoteRequest;
import com.joker.learning.model.dto.UpdateNoteRequest;
import com.joker.learning.service.NoteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notes")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class NoteController {

    private final NoteService noteService;

    @GetMapping
    public Map<String, Object> getAllNotes() {
        return success(noteService.getAllNotes());
    }

    @GetMapping("/{id}")
    public Map<String, Object> getNoteById(@PathVariable Long id) {
        Note note = noteService.getNoteById(id);
        return note != null ? success(note) : error(404, "笔记不存在");
    }

    @PostMapping
    public Map<String, Object> createNote(@Valid @RequestBody CreateNoteRequest request) {
        return success(noteService.createNote(request));
    }

    @PutMapping("/{id}")
    public Map<String, Object> updateNote(@PathVariable Long id,
                                          @RequestBody UpdateNoteRequest request) {
        Note note = noteService.updateNote(id, request);
        return note != null ? success(note) : error(404, "笔记不存在");
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> deleteNote(@PathVariable Long id) {
        return success(noteService.deleteNote(id));
    }

    @PostMapping("/{id}/toggle-pin")
    public Map<String, Object> togglePin(@PathVariable Long id) {
        Note note = noteService.togglePin(id);
        return note != null ? success(note) : error(404, "笔记不存在");
    }

    @GetMapping("/search")
    public Map<String, Object> searchNotes(@RequestParam String keyword) {
        return success(noteService.searchNotes(keyword));
    }

    private Map<String, Object> success(Object data) {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", data);
        return result;
    }

    private Map<String, Object> error(int code, String message) {
        Map<String, Object> result = new HashMap<>();
        result.put("code", code);
        result.put("message", message);
        result.put("data", null);
        return result;
    }
}
