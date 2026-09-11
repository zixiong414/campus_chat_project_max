package org.example.campus_chat_project.common;


/**
 * 系统常量
 */
public final class Constants {

    private Constants() {
    }

    /** 会话标识请求头 */
    public static final String SESSION_HEADER = "X-Session-Id";

    /** 时间格式 */
    public static final String DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm:ss";

    /** 角色：普通用户 */
    public static final String ROLE_USER = "USER";
    /** 角色：管理员 */
    public static final String ROLE_ADMIN = "ADMIN";

    /** 多轮记忆最大轮数 */
    public static final int MAX_MEMORY_TURNS = 8;

    /** 知识库文档状态：正常 */
    public static final int DOC_STATUS_NORMAL = 1;
    /** 知识库文档状态：已删除 */
    public static final int DOC_STATUS_DELETED = 0;

    /** 文件类型：txt（仅支持 txt 上传） */
    public static final String FILE_TYPE_TXT = "txt";

    /** 上传目录 */
    public static final String UPLOAD_DIR = "upload/";
}
