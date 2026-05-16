package com.joker.learning.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.joker.learning.model.Note;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface NoteMapper extends BaseMapper<Note> {
}
