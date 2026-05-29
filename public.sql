/*
 Navicat Premium Dump SQL

 Source Server         : postgres
 Source Server Type    : PostgreSQL
 Source Server Version : 150017 (150017)
 Source Host           : localhost:5432
 Source Catalog        : postgres
 Source Schema         : public

 Target Server Type    : PostgreSQL
 Target Server Version : 150017 (150017)
 File Encoding         : 65001

 Date: 23/04/2026 15:32:51
*/


-- ----------------------------
-- Sequence structure for dictionary_id_seq
-- ----------------------------
DROP SEQUENCE IF EXISTS "public"."dictionary_id_seq";
CREATE SEQUENCE "public"."dictionary_id_seq" 
INCREMENT 1
MINVALUE  1
MAXVALUE 2147483647
START 1
CACHE 1;

-- ----------------------------
-- Sequence structure for keyword_resource_id_seq
-- ----------------------------
DROP SEQUENCE IF EXISTS "public"."keyword_resource_id_seq";
CREATE SEQUENCE "public"."keyword_resource_id_seq" 
INCREMENT 1
MINVALUE  1
MAXVALUE 2147483647
START 1
CACHE 1;

-- ----------------------------
-- Sequence structure for result_interface1_id_seq
-- ----------------------------
DROP SEQUENCE IF EXISTS "public"."result_interface1_id_seq";
CREATE SEQUENCE "public"."result_interface1_id_seq" 
INCREMENT 1
MINVALUE  1
MAXVALUE 2147483647
START 1
CACHE 1;

-- ----------------------------
-- Sequence structure for result_interface2_id_seq
-- ----------------------------
DROP SEQUENCE IF EXISTS "public"."result_interface2_id_seq";
CREATE SEQUENCE "public"."result_interface2_id_seq" 
INCREMENT 1
MINVALUE  1
MAXVALUE 2147483647
START 1
CACHE 1;

-- ----------------------------
-- Sequence structure for result_interface3_id_seq
-- ----------------------------
DROP SEQUENCE IF EXISTS "public"."result_interface3_id_seq";
CREATE SEQUENCE "public"."result_interface3_id_seq" 
INCREMENT 1
MINVALUE  1
MAXVALUE 2147483647
START 1
CACHE 1;

-- ----------------------------
-- Sequence structure for task_command_id_seq
-- ----------------------------
DROP SEQUENCE IF EXISTS "public"."task_command_id_seq";
CREATE SEQUENCE "public"."task_command_id_seq" 
INCREMENT 1
MINVALUE  1
MAXVALUE 2147483647
START 1
CACHE 1;

-- ----------------------------
-- Sequence structure for task_id_seq
-- ----------------------------
DROP SEQUENCE IF EXISTS "public"."task_id_seq";
CREATE SEQUENCE "public"."task_id_seq" 
INCREMENT 1
MINVALUE  1
MAXVALUE 2147483647
START 1
CACHE 1;

-- ----------------------------
-- Sequence structure for task_param_id_seq
-- ----------------------------
DROP SEQUENCE IF EXISTS "public"."task_param_id_seq";
CREATE SEQUENCE "public"."task_param_id_seq" 
INCREMENT 1
MINVALUE  1
MAXVALUE 2147483647
START 1
CACHE 1;

-- ----------------------------
-- Table structure for dictionary
-- ----------------------------
DROP TABLE IF EXISTS "public"."dictionary";
CREATE TABLE "public"."dictionary" (
  "id" int4 NOT NULL DEFAULT nextval('dictionary_id_seq'::regclass),
  "type" varchar(20) COLLATE "pg_catalog"."default" NOT NULL,
  "code" varchar(20) COLLATE "pg_catalog"."default" NOT NULL,
  "name" varchar(50) COLLATE "pg_catalog"."default" NOT NULL,
  "create_time" int8 NOT NULL,
  "update_time" int8 NOT NULL
)
;

-- ----------------------------
-- Table structure for keyword_resource
-- ----------------------------
DROP TABLE IF EXISTS "public"."keyword_resource";
CREATE TABLE "public"."keyword_resource" (
  "id" int4 NOT NULL DEFAULT nextval('keyword_resource_id_seq'::regclass),
  "keyword" varchar(50) COLLATE "pg_catalog"."default" NOT NULL,
  "resource_code" varchar(50) COLLATE "pg_catalog"."default" NOT NULL,
  "resource_name" varchar(100) COLLATE "pg_catalog"."default" NOT NULL,
  "create_time" int8 NOT NULL,
  "update_time" int8 NOT NULL
)
;

-- ----------------------------
-- Table structure for result_interface1
-- ----------------------------
DROP TABLE IF EXISTS "public"."result_interface1";
CREATE TABLE "public"."result_interface1" (
  "id" int4 NOT NULL DEFAULT nextval('result_interface1_id_seq'::regclass),
  "task_id" int4 NOT NULL,
  "op_id" varchar(50) COLLATE "pg_catalog"."default" NOT NULL,
  "interface_id" varchar(50) COLLATE "pg_catalog"."default" NOT NULL,
  "data_type" varchar(20) COLLATE "pg_catalog"."default" NOT NULL,
  "field1" varchar(255) COLLATE "pg_catalog"."default",
  "field2" varchar(255) COLLATE "pg_catalog"."default",
  "field3" varchar(255) COLLATE "pg_catalog"."default",
  "field4" varchar(255) COLLATE "pg_catalog"."default",
  "field5" varchar(255) COLLATE "pg_catalog"."default",
  "create_time" int8 NOT NULL
)
;

-- ----------------------------
-- Table structure for result_interface2
-- ----------------------------
DROP TABLE IF EXISTS "public"."result_interface2";
CREATE TABLE "public"."result_interface2" (
  "id" int4 NOT NULL DEFAULT nextval('result_interface2_id_seq'::regclass),
  "task_id" int4 NOT NULL,
  "op_id" varchar(50) COLLATE "pg_catalog"."default" NOT NULL,
  "interface_id" varchar(50) COLLATE "pg_catalog"."default" NOT NULL,
  "data_type" varchar(20) COLLATE "pg_catalog"."default" NOT NULL,
  "field1" varchar(255) COLLATE "pg_catalog"."default",
  "field2" varchar(255) COLLATE "pg_catalog"."default",
  "field3" varchar(255) COLLATE "pg_catalog"."default",
  "field4" varchar(255) COLLATE "pg_catalog"."default",
  "field5" varchar(255) COLLATE "pg_catalog"."default",
  "create_time" int8 NOT NULL
)
;

-- ----------------------------
-- Table structure for result_interface3
-- ----------------------------
DROP TABLE IF EXISTS "public"."result_interface3";
CREATE TABLE "public"."result_interface3" (
  "id" int4 NOT NULL DEFAULT nextval('result_interface3_id_seq'::regclass),
  "task_id" int4 NOT NULL,
  "op_id" varchar(50) COLLATE "pg_catalog"."default" NOT NULL,
  "interface_id" varchar(50) COLLATE "pg_catalog"."default" NOT NULL,
  "data_type" varchar(20) COLLATE "pg_catalog"."default" NOT NULL,
  "field1" varchar(255) COLLATE "pg_catalog"."default",
  "field2" varchar(255) COLLATE "pg_catalog"."default",
  "field3" varchar(255) COLLATE "pg_catalog"."default",
  "field4" varchar(255) COLLATE "pg_catalog"."default",
  "field5" varchar(255) COLLATE "pg_catalog"."default",
  "create_time" int8 NOT NULL
)
;

-- ----------------------------
-- Table structure for task
-- ----------------------------
DROP TABLE IF EXISTS "public"."task";
CREATE TABLE "public"."task" (
  "id" int4 NOT NULL DEFAULT nextval('task_id_seq'::regclass),
  "app_type" varchar(20) COLLATE "pg_catalog"."default" NOT NULL,
  "task_name" varchar(100) COLLATE "pg_catalog"."default" NOT NULL,
  "create_user" varchar(50) COLLATE "pg_catalog"."default" NOT NULL,
  "create_time" int8 NOT NULL,
  "status" varchar(20) COLLATE "pg_catalog"."default" NOT NULL DEFAULT 'pending'::character varying,
  "total_result_count" int4 DEFAULT 0,
  "remark" text COLLATE "pg_catalog"."default"
)
;

-- ----------------------------
-- Table structure for task_command
-- ----------------------------
DROP TABLE IF EXISTS "public"."task_command";
CREATE TABLE "public"."task_command" (
  "id" int4 NOT NULL DEFAULT nextval('task_command_id_seq'::regclass),
  "op_id" varchar(50) COLLATE "pg_catalog"."default" NOT NULL,
  "task_id" int4 NOT NULL,
  "param_id" int4,
  "query_type" varchar(20) COLLATE "pg_catalog"."default" NOT NULL,
  "query_value" varchar(255) COLLATE "pg_catalog"."default" NOT NULL,
  "status" varchar(20) COLLATE "pg_catalog"."default" NOT NULL DEFAULT 'pending'::character varying,
  "result_count" int4 DEFAULT 0,
  "dispatch_time" int8,
  "complete_time" int8,
  "create_time" int8 NOT NULL,
  "error_msg" text COLLATE "pg_catalog"."default"
)
;

-- ----------------------------
-- Table structure for task_param
-- ----------------------------
DROP TABLE IF EXISTS "public"."task_param";
CREATE TABLE "public"."task_param" (
  "id" int4 NOT NULL DEFAULT nextval('task_param_id_seq'::regclass),
  "task_id" int4 NOT NULL,
  "query_type" varchar(20) COLLATE "pg_catalog"."default" NOT NULL,
  "query_value" varchar(255) COLLATE "pg_catalog"."default" NOT NULL,
  "start_time" int8,
  "end_time" int8,
  "create_time" int8 NOT NULL,
  "resource_code" varchar(255) COLLATE "pg_catalog"."default"
)
;

-- ----------------------------
-- Alter sequences owned by
-- ----------------------------
ALTER SEQUENCE "public"."dictionary_id_seq"
OWNED BY "public"."dictionary"."id";
SELECT setval('"public"."dictionary_id_seq"', 52, true);

-- ----------------------------
-- Alter sequences owned by
-- ----------------------------
ALTER SEQUENCE "public"."keyword_resource_id_seq"
OWNED BY "public"."keyword_resource"."id";
SELECT setval('"public"."keyword_resource_id_seq"', 33, true);

-- ----------------------------
-- Alter sequences owned by
-- ----------------------------
ALTER SEQUENCE "public"."result_interface1_id_seq"
OWNED BY "public"."result_interface1"."id";
SELECT setval('"public"."result_interface1_id_seq"', 38, true);

-- ----------------------------
-- Alter sequences owned by
-- ----------------------------
ALTER SEQUENCE "public"."result_interface2_id_seq"
OWNED BY "public"."result_interface2"."id";
SELECT setval('"public"."result_interface2_id_seq"', 38, true);

-- ----------------------------
-- Alter sequences owned by
-- ----------------------------
ALTER SEQUENCE "public"."result_interface3_id_seq"
OWNED BY "public"."result_interface3"."id";
SELECT setval('"public"."result_interface3_id_seq"', 38, true);

-- ----------------------------
-- Alter sequences owned by
-- ----------------------------
ALTER SEQUENCE "public"."task_command_id_seq"
OWNED BY "public"."task_command"."id";
SELECT setval('"public"."task_command_id_seq"', 47, true);

-- ----------------------------
-- Alter sequences owned by
-- ----------------------------
ALTER SEQUENCE "public"."task_id_seq"
OWNED BY "public"."task"."id";
SELECT setval('"public"."task_id_seq"', 44, true);

-- ----------------------------
-- Alter sequences owned by
-- ----------------------------
ALTER SEQUENCE "public"."task_param_id_seq"
OWNED BY "public"."task_param"."id";
SELECT setval('"public"."task_param_id_seq"', 46, true);

-- ----------------------------
-- Uniques structure for table dictionary
-- ----------------------------
ALTER TABLE "public"."dictionary" ADD CONSTRAINT "dictionary_type_code_key" UNIQUE ("type", "code");

-- ----------------------------
-- Primary Key structure for table dictionary
-- ----------------------------
ALTER TABLE "public"."dictionary" ADD CONSTRAINT "dictionary_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Indexes structure for table keyword_resource
-- ----------------------------
CREATE INDEX "idx_keyword_resource_keyword" ON "public"."keyword_resource" USING btree (
  "keyword" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST
);

-- ----------------------------
-- Uniques structure for table keyword_resource
-- ----------------------------
ALTER TABLE "public"."keyword_resource" ADD CONSTRAINT "keyword_resource_keyword_resource_code_key" UNIQUE ("keyword", "resource_code");

-- ----------------------------
-- Primary Key structure for table keyword_resource
-- ----------------------------
ALTER TABLE "public"."keyword_resource" ADD CONSTRAINT "keyword_resource_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Indexes structure for table result_interface1
-- ----------------------------
CREATE INDEX "idx_result_data_type" ON "public"."result_interface1" USING btree (
  "data_type" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST
);
CREATE INDEX "idx_result_op_id" ON "public"."result_interface1" USING btree (
  "op_id" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST
);
CREATE INDEX "idx_result_task_id" ON "public"."result_interface1" USING btree (
  "task_id" "pg_catalog"."int4_ops" ASC NULLS LAST
);

-- ----------------------------
-- Primary Key structure for table result_interface1
-- ----------------------------
ALTER TABLE "public"."result_interface1" ADD CONSTRAINT "result_interface1_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table result_interface2
-- ----------------------------
ALTER TABLE "public"."result_interface2" ADD CONSTRAINT "result_interface2_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table result_interface3
-- ----------------------------
ALTER TABLE "public"."result_interface3" ADD CONSTRAINT "result_interface3_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Indexes structure for table task
-- ----------------------------
CREATE INDEX "idx_task_app_type" ON "public"."task" USING btree (
  "app_type" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST
);
CREATE INDEX "idx_task_create_time" ON "public"."task" USING btree (
  "create_time" "pg_catalog"."int8_ops" ASC NULLS LAST
);
CREATE INDEX "idx_task_status" ON "public"."task" USING btree (
  "status" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST
);

-- ----------------------------
-- Primary Key structure for table task
-- ----------------------------
ALTER TABLE "public"."task" ADD CONSTRAINT "task_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Indexes structure for table task_command
-- ----------------------------
CREATE INDEX "idx_task_command_op_id" ON "public"."task_command" USING btree (
  "op_id" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST
);
CREATE INDEX "idx_task_command_status" ON "public"."task_command" USING btree (
  "status" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST
);
CREATE INDEX "idx_task_command_task_id" ON "public"."task_command" USING btree (
  "task_id" "pg_catalog"."int4_ops" ASC NULLS LAST
);

-- ----------------------------
-- Primary Key structure for table task_command
-- ----------------------------
ALTER TABLE "public"."task_command" ADD CONSTRAINT "task_command_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Indexes structure for table task_param
-- ----------------------------
CREATE INDEX "idx_task_param_task_id" ON "public"."task_param" USING btree (
  "task_id" "pg_catalog"."int4_ops" ASC NULLS LAST
);

-- ----------------------------
-- Primary Key structure for table task_param
-- ----------------------------
ALTER TABLE "public"."task_param" ADD CONSTRAINT "task_param_pkey" PRIMARY KEY ("id");
