-- dxhdab.file_chunk definition

-- Drop table

-- DROP TABLE dxhdab.file_chunk;

CREATE TABLE dxhdab.file_chunk (
                                   id varchar(32) NOT NULL,
                                   identifier varchar(255) NULL, -- 文件唯一标识
                                   real_path varchar(700) NULL, -- 分片真实的存储路径
                                   chunk_number int4 NULL, -- 分片编号
                                   expiration_time timestamp DEFAULT pg_systimestamp() NULL, -- 过期时间
                                   create_user varchar(32) NULL, -- 创建人
                                   create_time timestamp DEFAULT pg_systimestamp() NULL, -- 创建时间
                                   CONSTRAINT file_chunk_identifier_chunk_number_create_user_key UNIQUE (identifier, chunk_number, create_user),
                                   CONSTRAINT file_chunk_pkey PRIMARY KEY (id)
)
    WITH (
        orientation=row,
        compression=no,
        fillfactor=80
        );
COMMENT ON TABLE dxhdab.file_chunk IS '文件分片信息表';

-- Column comments

COMMENT ON COLUMN dxhdab.file_chunk.identifier IS '文件唯一标识';
COMMENT ON COLUMN dxhdab.file_chunk.real_path IS '分片真实的存储路径';
COMMENT ON COLUMN dxhdab.file_chunk.chunk_number IS '分片编号';
COMMENT ON COLUMN dxhdab.file_chunk.expiration_time IS '过期时间';
COMMENT ON COLUMN dxhdab.file_chunk.create_user IS '创建人';
COMMENT ON COLUMN dxhdab.file_chunk.create_time IS '创建时间';








-- dxhdab.file_info definition

-- Drop table

-- DROP TABLE dxhdab.file_info;

CREATE TABLE dxhdab.file_info (
                                  file_id varchar(32) NOT NULL, -- 文件id
                                  file_transfer_name varchar(255) NULL, -- 转存文件名称
                                  real_path varchar(700) NULL, -- 文件物理路径
                                  file_size varchar(255) NULL, -- 文件实际大小
                                  file_size_desc varchar(255) NULL, -- 文件大小展示字符
                                  file_source_name varchar(255) NULL, -- 文件源名称
                                  file_preview_content_type varchar(255) NULL, -- 文件预览的响应头Content-Type的值
                                  identifier varchar(255) NULL, -- 文件唯一标识
                                  create_user_id varchar(30) NULL, -- 创建人
                                  create_user_name varchar(30) NULL, -- 创建人
                                  create_time timestamp DEFAULT pg_systimestamp() NULL, -- 创建时间
                                  delete_flag int4 DEFAULT 0 NULL, -- 删除标志
                                  CONSTRAINT file_info_pkey PRIMARY KEY (file_id)
)
    WITH (
        orientation=row,
        compression=no,
        fillfactor=80
        );
CREATE INDEX file_info_identifier_idx ON dxhdab.file_info USING btree (identifier) TABLESPACE pg_default;
COMMENT ON TABLE dxhdab.file_info IS '物理文件信息表';

-- Column comments

COMMENT ON COLUMN dxhdab.file_info.file_id IS '文件id';
COMMENT ON COLUMN dxhdab.file_info.file_transfer_name IS '转存文件名称';
COMMENT ON COLUMN dxhdab.file_info.real_path IS '文件物理路径';
COMMENT ON COLUMN dxhdab.file_info.file_size IS '文件实际大小';
COMMENT ON COLUMN dxhdab.file_info.file_size_desc IS '文件大小展示字符';
COMMENT ON COLUMN dxhdab.file_info.file_source_name IS '文件源名称';
COMMENT ON COLUMN dxhdab.file_info.file_preview_content_type IS '文件预览的响应头Content-Type的值';
COMMENT ON COLUMN dxhdab.file_info.identifier IS '文件唯一标识';
COMMENT ON COLUMN dxhdab.file_info.create_user_id IS '创建人';
COMMENT ON COLUMN dxhdab.file_info.create_user_name IS '创建人';
COMMENT ON COLUMN dxhdab.file_info.create_time IS '创建时间';
COMMENT ON COLUMN dxhdab.file_info.delete_flag IS '删除标志';
