
# 当前程序版本号
VERSION=2.5

# release-notes:

### 更新日志
-------------------------------------------------------------------------------------------
fh-ui@2.5.1----------------------2023-05-19
    1. 地区多选的选择按钮改为下拉箭头的样式
    2. 修复自动补全网络异常时事件绑定问题
    3. 完善上传组件单张图像上传示例
    4. gulp新增脚本aidicon 读取字体图标库文件名称
    5. 修复tooltip关闭后点击两次才能显示问题
    6. 锚点anchor组件新增功能样例
    7. 导航栏navbar小尺寸、最小尺寸右侧高度不一致
    8. 当页面和弹窗有滚动条且级联选择在弹窗底部时，下拉框底部遮挡

fh-ui@2.5.0 bootstrap4.3.1升级---------------------2023-01-18
    1.根据bootstrap4.3.1版本，在bootstrap3.3.7的代码上对各个组件进行XSS漏洞修复，修复组件如下：
        tooltip组件 title、data-container、data-viewport、新增内置清理工具;
        popover组件 title、content;
        collapse组件 data-target、data-parent;
        scrollspy组件 data-target;
        tabs组件 href;
        modal组件 data-toggle ;
        alert组件 data-target ;    
        carousel组件 data-target、href;  
        dropdown组件 data-target; 
        affix组件 data-target;
    2.自动补全组件isMatcherEmptyStr开启时，鼠标获取焦点时关键词不为空就展示全部数据的问题
    3.datatables组件升级到1.13.4
	4.jquery-validate验证组件升级到1.19.5
	5.plupload组件升级到2.3.9
    6.修复弹窗在iframe和主页面同时打开，在关闭主页面弹窗时，主页面弹窗蒙版关不掉的问题

fh-ui@2.4.2----------------------2022-12-01
    1. 修复地区多选只有一级菜单时回填不显示问题
    2. 日历组件新增配置项固定下拉框位置
    3. 分页组件新增配置项设置显示长度选项
    4. 修复日历组件range为true,showBottom为false时，done回调触发两次的问题
    5. 皮肤清新版升级2.0

fh-ui@2.4.1----------------------2022-08-22
    1. 修复输入框事件监听问题	
    2. 修复级联组件getAllChoosedData方法多选时输出错误问题
    3. 修复弹窗组件存在滚动条时错位问题
    4. 水印组件新增指定位置换行功能
    5. 级联组件新增对外方法getCascaderValue

fh-ui@2.4.0----------------------2022-07-07
    1. 新增前端工具包，文档地址http://frontend.njsecnet.com:8080/fh-ui/todoc/dist/index.html

fh-ui@2.4.0----------------------2022-05-07
    1. 优化时间轴折叠样式一层数据时竖线不显示问题

fh-ui@2.4.0----------------------2022-04-28
    1. 修复级联多选全选问题

fh-ui@2.4.0----------------------2022-03-29
    1. 修复地区多选市区不能删除问题
    2. 地区多选显示框中地区删除中提交事件改为关闭事件
    3. 修复折叠时间轴图标问题
   
fh-ui@2.4.0 jquery3.6升级---------------------2022-3-14
    jquery.js文件替换
    1.src\bootstrap-extend\lib\jquery  v1.12.4--->v3.6.0
    2.doc\plugins\dialog\js v1.8.3--->v3.6.0
    3.doc\plugins\photoswiper  v1.12.4--->v3.6.0
    4.doc\plugins\datatables\media\js v1.12.4--->v3.6.0
    5.doc\plugins\laydate\res.layui.com\layui\dist\lay\modules v1.12.0--->v3.6.0

    jquery.min.js文件替换
    1.src\bootstrap-extend\lib\jquery   v1.12.4--->v3.6.0
    2.doc\js\lib   v1.11.1--->v3.6.0
    3.doc\plugins\video\api\scripts  v1.8.3--->v3.6.0
    4.doc\plugins\datatables\assets\jquery\1.10.2 v1.10.2--->v3.6.0
    5.doc\plugins\mCustomScrollbar\mCustomScrollbar_api_files v1.11.1--->v3.6.0
    6.doc\plugins\mCustomScrollbar\jQuery custom scrollbar demo_files    v1.11.0--->v3.6.0


    升级后问题修复：
    1.demo页面下拉选择框无法选择，控制台报错：$self.parents(...).size is not a function
    解决：oasisl.js------.size()改成.length( size() v1.8- )

    2.andSelf()【v1.8-】替换为addBack()


---------------------------------------------------------------------------------------------------------

    jquery.min.js文件内容替换(文件名未修改)
    1.doc\plugins\ztree\api\apiCss  v1.6.2--->v3.6.0
    2.doc\plugins\arttemplate\test\js  v1.7.2--->v3.6.0
    3.doc\guide\interaction-guide\resources\scripts    v1.7.1--->v3.6.0
    4.doc\guide\visual-guide\resources\scripts    v1.7.1--->v3.6.0
    5.doc\guide\visual-guide-cool\resources\scripts    v1.7.1--->v3.6.0
    6.doc\guide\visual-guide-dark\resources\scripts    v1.7.1--->v3.6.0
    7.doc\plugins\swiper\swiper3x\templets\default\js    v1.10.1--->v3.6.0
    8.doc\plugins\swiper\swiper4x\templets\default\js    v1.10.1--->v3.6.0

----------------------------------------------------------------------------------------------------------
<!--fh-ui@2.3.2----------------------2021-02-03
    1. 级联选择器支持选择一级，且支持返回所有数据
    2. 级联选择器BUG修复
    3. 下拉组件BUG修复
    4. 日历组件BUG修复
    5. 上传组件样式BUG修复
    6. 导航条优化
    7. 页面UI优化-->
fh-ui@2.3.1----------------------2020-12-13
    1. 新增炫酷版主题版本
    2. 修复地区多选占位提示BUG 
    3. 修复表格多选选不中的BUG
    4. 修复表格列固定点击未列会选中当前行的BUG
    5. 修复分页组件在只有一页数据的时候页码消失的BUG
    6. 优化页面UI

fh-ui@2.3.0----------------------2020-09-15
    1. 修复datatables表头复选框列为固定列或者内容可滚动时，全选与取消全选功能失效的问题
    2. 修复照片查看组件在某些情况大图显示不正常或错位问题 
    3. 修复左侧导航文档显示样式问题
    4. 修复树组件清新版本与暗黑版风格错乱问题
    5. 修复按钮size示例大小一样的问题
    6. 优化datatables全选适用场景，新增两个示例
    7. 更新FH-ICON图标库
    8. 新增智能表单组件
    
fh-ui@2.2.0------------------------2019-12-20
    1. 体系化设计原则，辐射与传播设计思想
        1) 状态可见原则
        2) 环境贴切原则 
        3) 用户可控原则 
        4) 一致性原则
        5) 防错原则
        6) 易取原则
        7) 灵活高效原则
        8) 简洁、美观原则
        9) 容错原则
        10) 帮助和文档原则
    2. 双色主题版本，保证设计风格延续与统一
        1) 清新版
        2) 暗黑版
    3. 精炼元素与组件，考究使用组合与场景
        1) 新增元素：头像、统计数值、水印
        2) 新增组件：抽屉、分类筛选、自定义筛选
        3) 新增类型样式：鼠标右击、非全选复选框、带分组下拉菜单、异形开关、情景标签、小型分页等
        4) 新增交互样式：徽标独立使用、复合按钮组、多态按钮、日期快捷选择、倒序时间轴、幻灯片异形处理、左侧导航触发、多场景新手引导、表格单元格编辑、非模态弹窗
        5) 优化所有元素与组件的交互及UI设计

fh-ui@2.1.1----------------------2019-08-21
    1. 修复cascader 级联选择器无法动态设置选中值的问题
    2. 修复watermark 水印无法使用requirejs方式加载的问题
    3. 修复dialog弹窗组件中无法使用pagin 分页组件问题
    4. 优化照片查看组件,支持不同dom结果正常使用
    5. 优化watermark水印；新增水印总体模式配置项
    6. 修复validate 验证组件无法使用requirejs方式加载的问题
    7. 修复layDate 日历组件范围选择时报错无提示问题
    8. 修复select2 选择元素id为字符错误的问题  
    9. 修复datatables表格无法使用requirejs方式加载的问题  

fh-ui@2.1.0----------------------2019-05-21  
    1. 优化watermark水印默认展示样式   
    2. 优化rate评分组件样式  
    3. 优化photoswiper图片查看器样式  

fh-ui@2.1.0----------------------2019-01-28   
    1. 优化pagination分页组件样式  
    2. 修复iframe下弹窗使用错位的问题   
    3. 修复级联选择器在ie下使用名称事件失效的问题  
    4. 优化datatables表格默认数据为空时的提示信息  

fh-ui@2.1.0----------------------2018-09-19  
    1. 遵循交互视觉v2.0规范，形成新的配色方案，优化补充相关组件及文档  
    2. 优化searchbox搜索框样式     
    3. watermark水印组件支持zIndex层级配置 
    4. 优化pagination分页样式  
    5. 汉堡包NavDrawer导航文档调整  
    6. photoSwiper修复图片链接错误下展示问题  

fh-ui@2.0.1----------------------2018-06-27   
	1. 更新aidicon图标库视觉规范，调整默认大小尺寸  
    2. 解决文档示例中示例展示不完全的问题  
    3. 添加watermark水印组件  
    4. 解决ie9兼容问题  
    5. 新增音频(videojs)、照片查看(photoswiper)、音频可视化(wavesurfer)等组件。  
    6. 修复datatables无法排序的问题。  
    7. photoSwiper插件修改默认一屏展示  
    8. 修复dialog组件最小化图标hover状态有误的bug  
    9. 将video插件版本由7.0.2更换为6.11.0  
    10. 修复photoSwiper组件切到第一页链接不对的bug  
    11. 修复photoSwiper组件图片过长时，全屏展示不全的bug  
    12. 更新template包至3.0.3版本  
    13. 修改datatables的dom和lengthMenu的默认设置（无需再手动设置）  
    14. photoSwiper小屏幕下展示bug解决  
    15. photoSwiper增加分组功能 
   

fh-ui@2.0.0----------------------2018-04-26  
	1. 遵循交互视觉规范v1.9，形成新的配色方案，引入新的图标库，优化补充相关组件及文档

fh-ui@1.0.0----------------------2018-03-26  
	1. fh-ui的第一个版本，基于bootstrap二次开发的第一版烽火定制版前端组件库，其中主要整合了常用第三方组件，并参考blueprint配色方案形成新的皮肤；提供UI组件、component组件、矢量字体图标库等常用组件元素

RELEASE_BEGIN_2018 