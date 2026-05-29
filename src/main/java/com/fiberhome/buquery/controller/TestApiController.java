package com.fiberhome.buquery.controller;

import com.fiberhome.buquery.common.ApiResult;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * 测试API控制器
 * 提供模拟第三方接口返回数据的测试接口
 */
@RestController
@RequestMapping("/api/test")
public class TestApiController {

    private static final Logger logger = LoggerFactory.getLogger(TestApiController.class);

    /**
     * 测试接口5 - GET请求
     * 返回模拟的测试数据
     * 
     * @return 测试数据列表
     */
    @GetMapping("/interface5")
    public ApiResult testInterface5() {


        String queryType = "手机号";
        String queryValue = "1331246789";

        List<Map<String, Object>> dataList = generateTestData(queryType, queryValue, 1);

        Map<String, Object> result = new HashMap<>();
        result.put("total", dataList.size());
        result.put("list", dataList);

        return ApiResult.ok(result);
    }

    /**
     * 测试接口1 - POST请求
     * 根据查询类型和查询值返回模拟数据
     * 
     * @param params 请求参数，包含queryType和queryValue
     * @return 测试数据列表
     */
    @PostMapping("/interface1")
    public ApiResult testInterface1(@RequestBody Map<String, Object> params) {
        logger.info("测试接口1请求: {}", params);
        
        String queryType = MapUtils.getString(params, "queryType");
        String queryValue = MapUtils.getString(params, "queryValue");
        
        List<Map<String, Object>> dataList = generateTestData(queryType, queryValue, 1);
        
        Map<String, Object> result = new HashMap<>();
        result.put("total", dataList.size());
        result.put("list", dataList);
        
        return ApiResult.ok(result);
    }

    /**
     * 测试接口2 - POST请求
     * 根据查询类型和查询值返回模拟数据
     * 
     * @param params 请求参数，包含queryType和queryValue
     * @return 测试数据列表
     */
    @PostMapping("/interface2")
    public ApiResult testInterface2(@RequestBody Map<String, Object> params) {
        logger.info("测试接口2请求: {}", params);
        
        String queryType = MapUtils.getString(params, "queryType");
        String queryValue = MapUtils.getString(params, "queryValue");
        
        List<Map<String, Object>> dataList = generateTestData(queryType, queryValue, 2);
        
        Map<String, Object> result = new HashMap<>();
        result.put("total", dataList.size());
        result.put("records", dataList);
        
        return ApiResult.ok(result);
    }

    /**
     * 测试接口3 - POST请求
     * 根据查询类型和查询值返回模拟数据
     * 
     * @param params 请求参数，包含queryType和queryValue
     * @return 测试数据列表
     */
    @PostMapping("/interface3")
    public ApiResult testInterface3(@RequestBody Map<String, Object> params) {
        logger.info("测试接口3请求: {}", params);
        
        String queryType = MapUtils.getString(params, "queryType");
        String queryValue = MapUtils.getString(params, "queryValue");
        
        List<Map<String, Object>> dataList = generateTestData(queryType, queryValue, 3);
        
        Map<String, Object> result = new HashMap<>();
        result.put("data", dataList);
        
        return ApiResult.ok(result);
    }

    /**
     * 生成测试数据
     * 根据查询类型、查询值和接口编号生成模拟数据
     * 
     * @param queryType 查询类型
     * @param queryValue 查询值
     * @param interfaceNum 接口编号
     * @return 测试数据列表
     */
    private List<Map<String, Object>> generateTestData(String queryType, String queryValue, int interfaceNum) {
        List<Map<String, Object>> dataList = new ArrayList<>();
        
        Random random = new Random();
        int count = 10 + random.nextInt(20);
        
        String[] names = {"张三", "李四", "王五", "赵六", "钱七", "孙八", "周九", "吴十", "郑一", "冯二"};
        String[] sources = {"系统导入", "手动录入", "接口同步", "批量导入", "自动采集"};
        String[] statuses = {"正常", "异常", "待处理", "已处理", "已关闭"};
        String[] addresses = {"北京市朝阳区", "上海市浦东新区", "广州市天河区", "深圳市南山区", "杭州市西湖区"};
        
        for (int i = 0; i < count; i++) {
            Map<String, Object> data = new HashMap<>();
            
            data.put("phone", generatePhone());
            data.put("name", names[random.nextInt(names.length)]);
            data.put("idcard", generateIdcard());
            data.put("address", addresses[random.nextInt(addresses.length)] + (random.nextInt(100) + 1) + "号");
            data.put("status", statuses[random.nextInt(statuses.length)]);
            data.put("source", sources[random.nextInt(sources.length)]);
            data.put("score", random.nextInt(100));
            data.put("createTime", System.currentTimeMillis() / 1000 - random.nextInt(86400 * 30));
            data.put("updateTime", System.currentTimeMillis() / 1000);
            data.put("remark", "测试数据_" + (i + 1) + "_" + interfaceNum);
            data.put("queryType", queryType);
            data.put("queryValue", queryValue);
            data.put("interfaceNum", interfaceNum);
            
            data.put("field1", "字段1值_" + (i + 1));
            data.put("field2", "字段2值_" + (i + 1));
            data.put("field3", "字段3值_" + (i + 1));
            data.put("field4", "字段4值_" + (i + 1));
            data.put("field5", "字段5值_" + (i + 1));
            
            dataList.add(data);
        }
        
        return dataList;
    }

    /**
     * 生成随机手机号
     * 
     * @return 手机号字符串
     */
    private String generatePhone() {
        String[] prefixes = {"138", "139", "136", "137", "135", "158", "159", "188", "189"};
        Random random = new Random();
        StringBuilder phone = new StringBuilder(prefixes[random.nextInt(prefixes.length)]);
        for (int i = 0; i < 8; i++) {
            phone.append(random.nextInt(10));
        }
        return phone.toString();
    }

    /**
     * 生成随机身份证号
     * 
     * @return 身份证号字符串
     */
    private String generateIdcard() {
        StringBuilder idcard = new StringBuilder();
        Random random = new Random();
        
        String[] areaCodes = {"110101", "310101", "440101", "330101", "320101"};
        idcard.append(areaCodes[random.nextInt(areaCodes.length)]);
        
        idcard.append("19900101");
        
        for (int i = 0; i < 3; i++) {
            idcard.append(random.nextInt(10));
        }
        
        String[] lastDigits = {"0", "1", "2", "3", "4", "5", "6", "7", "8", "9", "X"};
        idcard.append(lastDigits[random.nextInt(lastDigits.length)]);
        
        return idcard.toString();
    }
}
