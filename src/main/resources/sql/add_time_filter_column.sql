-- 为 resource 表添加 time_filter 字段（是否需要时间筛选）
-- 0-否，1-是，默认 0
ALTER TABLE "public"."resource" ADD COLUMN IF NOT EXISTS "time_filter" int2 DEFAULT 0;
COMMENT ON COLUMN "public"."resource"."time_filter" IS '是否需要时间筛选：0-否，1-是';
