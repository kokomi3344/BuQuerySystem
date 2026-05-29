-- 为 resource_field_metadata 表添加 show_field_en 字段
-- 展示字段名（英文）
ALTER TABLE "public"."resource_field_metadata" ADD COLUMN IF NOT EXISTS "show_field_en" varchar(100);
COMMENT ON COLUMN "public"."resource_field_metadata"."show_field_en" IS '展示字段名（英文）';
