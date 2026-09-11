package org.example.campus_chat_project.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.example.campus_chat_project.entity.ChatRecord;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ChatRecordMapper extends BaseMapper<ChatRecord> {
}
