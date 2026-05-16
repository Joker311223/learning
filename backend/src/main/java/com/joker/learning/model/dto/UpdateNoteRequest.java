package com.joker.learning.model.dto;

import lombok.Data;

import java.util.List;

@Data
public class UpdateNoteRequest {
    private String title;
    private String content;
    private String category;
    private List<String> tags;
}
