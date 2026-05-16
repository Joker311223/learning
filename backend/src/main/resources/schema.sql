DROP TABLE IF EXISTS note;

CREATE TABLE note (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    title       VARCHAR(200) NOT NULL COMMENT '标题',
    content     TEXT         NOT NULL COMMENT '内容',
    category    VARCHAR(50)  NOT NULL DEFAULT 'OTHER' COMMENT '分类',
    is_pinned   BOOLEAN      NOT NULL DEFAULT FALSE COMMENT '是否置顶',
    tags        VARCHAR(500)          COMMENT '标签（逗号分隔）',
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     INT          NOT NULL DEFAULT 0 COMMENT '逻辑删除（0=正常，1=已删除）'
);
