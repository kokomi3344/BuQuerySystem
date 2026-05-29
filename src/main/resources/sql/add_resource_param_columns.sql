-- 为 resource_param 表添加新字段
-- API 查询名字（中文名称）
ALTER TABLE "public"."resource_param" ADD COLUMN IF NOT EXISTS "api_query_type_cn" varchar(50);
COMMENT ON COLUMN "public"."resource_param"."api_query_type_cn" IS 'API 查询名字（中文名称）';

-- 是否时间筛选字段
ALTER TABLE "public"."resource_param" ADD COLUMN IF NOT EXISTS "is_time_field" int2 DEFAULT 0;
COMMENT ON COLUMN "public"."resource_param"."is_time_field" IS '是否时间筛选字段：0-否，1-是';
