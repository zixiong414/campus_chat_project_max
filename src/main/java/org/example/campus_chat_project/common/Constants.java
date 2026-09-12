package org.example.campus_chat_project.common;

/**
 * 系统常量
 */
public final class Constants {

    private Constants() {
    }

    /** 时间格式 */
    public static final String DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm:ss";

    /** 角色：普通用户 */
    public static final String ROLE_USER = "USER";
    /** 角色：管理员 */
    public static final String ROLE_ADMIN = "ADMIN";

    /** 多轮记忆最大消息条数（1轮 = User + AI = 2条，16条 = 8轮） */
    public static final int MAX_MEMORY_MESSAGES = 16;

    /** 知识库文档状态：正常 */
    public static final int DOC_STATUS_NORMAL = 1;
    /** 知识库文档状态：已删除 */
    public static final int DOC_STATUS_DELETED = 0;

    /** 文件类型：txt（仅支持 txt 上传） */
    public static final String FILE_TYPE_TXT = "txt";

    /** 上传目录（绝对路径，避免工作目录不同） */
    public static final String UPLOAD_DIR = System.getProperty("user.dir") + "/upload/";

    /** 初始知识库文件名（启动时自动灌入） */
    public static final String INIT_KNOWLEDGE_FILE = "campus.txt";
}