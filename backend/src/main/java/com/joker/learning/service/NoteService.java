package com.joker.learning.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.joker.learning.mapper.NoteMapper;
import com.joker.learning.model.Note;
import com.joker.learning.model.dto.CreateNoteRequest;
import com.joker.learning.model.dto.UpdateNoteRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NoteService {

    private final NoteMapper noteMapper;

    public List<Note> getAllNotes() {
        List<Note> notes = noteMapper.selectList(
            new LambdaQueryWrapper<Note>().orderByDesc(Note::getIsPinned, Note::getUpdatedAt)
        );
        notes.forEach(this::fillTagList);
        return notes;
    }

    public Note getNoteById(Long id) {
        Note note = noteMapper.selectById(id);
        if (note != null) fillTagList(note);
        return note;
    }

    public Note createNote(CreateNoteRequest request) {
        Note note = new Note();
        note.setTitle(request.getTitle());
        note.setContent(request.getContent());
        note.setCategory(request.getCategory());
        note.setIsPinned(false);
        if (request.getTags() != null) {
            note.setTags(String.join(",", request.getTags()));
        }
        noteMapper.insert(note);
        fillTagList(note);
        return note;
    }

    public Note updateNote(Long id, UpdateNoteRequest request) {
        Note note = noteMapper.selectById(id);
        if (note == null) return null;

        if (StringUtils.hasText(request.getTitle())) note.setTitle(request.getTitle());
        if (StringUtils.hasText(request.getContent())) note.setContent(request.getContent());
        if (StringUtils.hasText(request.getCategory())) note.setCategory(request.getCategory());
        if (request.getTags() != null) note.setTags(String.join(",", request.getTags()));

        noteMapper.updateById(note);
        fillTagList(note);
        return note;
    }

    public boolean deleteNote(Long id) {
        return noteMapper.deleteById(id) > 0;
    }

    public Note togglePin(Long id) {
        Note note = noteMapper.selectById(id);
        if (note == null) return null;
        note.setIsPinned(!Boolean.TRUE.equals(note.getIsPinned()));
        noteMapper.updateById(note);
        fillTagList(note);
        return note;
    }

    public List<Note> searchNotes(String keyword) {
        List<Note> notes = noteMapper.selectList(
            new LambdaQueryWrapper<Note>()
                .like(Note::getTitle, keyword)
                .or()
                .like(Note::getContent, keyword)
                .orderByDesc(Note::getIsPinned, Note::getUpdatedAt)
        );
        notes.forEach(this::fillTagList);
        return notes;
    }

    private void fillTagList(Note note) {
        if (StringUtils.hasText(note.getTags())) {
            note.setTagList(Arrays.asList(note.getTags().split(",")));
        } else {
            note.setTagList(List.of());
        }
    }
}
