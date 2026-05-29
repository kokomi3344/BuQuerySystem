$(document).ready(function() {
    const businessFirst = CryptoUtils.getUrlParam('first');
    const businessSecond = CryptoUtils.getUrlParam('second');
    
    console.log('[search.js] URL 参数获取结果:', {
        businessFirst: businessFirst,
        businessSecond: businessSecond,
        currentUrl: window.location.href,
        search: window.location.search
    });
    
    let selectedBusinessId = null;
    let selectedQueryType = null;
    let currentResources = [];
    let selectedTimeType = '24h';
    let startTimeValue = '';
    let endTimeValue = '';
    
    loadThirdLevel();
    
    function loadThirdLevel() {
        if (!businessFirst || !businessSecond) {
            console.error('[search.js] 参数缺失:', { businessFirst, businessSecond });
            Dialog.toast('参数错误', {type: 'error'});
            return;
        }
        console.log('[search.js] 准备请求 /api/business/thirdList，参数:', { businessFirst, businessSecond });
        $.ajax({
            url: '/buquery/api/business/thirdList',
            method: 'GET',
            data: { businessFirst: businessFirst, businessSecond: businessSecond },
            success: function(response) {
                console.log('[search.js] /api/business/thirdList 响应:', response);
                if (response && response.code === 200 && response.data) {
                    renderQueryTypeSelect(response.data);
                    if (response.data.length > 0) {
                        selectedBusinessId = response.data[0].businessId;
                        selectedQueryType = response.data[0].businessThird;
                        loadResources(selectedBusinessId);
                    }
                }
            },
            error: function(error) {
                console.error('[search.js] 加载三级分类失败:', error);
            }
        });
    }
    
    function renderQueryTypeSelect(thirdList) {
        let options = '';
        thirdList.forEach(function(item) {
            options += '<option value="' + item.businessThird + '" data-id="' + item.businessId + '" data-name="' + item.businessThirdName + '">' + item.businessThirdName + '</option>';
        });
        $('#queryTypeSelect').html(options);
        if (thirdList.length > 0) {
            selectedBusinessId = thirdList[0].businessId;
            selectedQueryType = thirdList[0].businessThird;
            updateAppTitle(thirdList[0].businessThirdName);
        }
    }
    
    function updateAppTitle(queryTypeName) {
        $('#appTitle').text('综合查询 - ' + queryTypeName);
    }
    
    function loadResources(businessId) {
        if (!businessId) {
            $('#resourceList').html('<span class="no-resource-hint">请选择查询类型</span>');
            return;
        }
        
        $.ajax({
            url: '/buquery/api/resource/listByBusinessId',
            method: 'GET',
            data: { businessId: businessId },
            success: function(response) {
                if (response && response.code === 200 && response.data) {
                    currentResources = response.data;
                    renderResourceList(response.data);
                } else {
                    $('#resourceList').html('<span class="no-resource-hint">暂无可用资源</span>');
                }
            },
            error: function(error) {
                console.error('加载资源列表失败:', error);
                $('#resourceList').html('<span class="no-resource-hint">加载资源失败</span>');
            }
        });
    }
    
    function renderResourceList(resources) {
        if (!resources || resources.length === 0) {
            $('#resourceList').html('<span class="no-resource-hint">暂无可用资源</span>');
            updateTimeFilterVisibility([]);
            return;
        }
        
        let html = '';
        resources.forEach(function(resource) {
            html += `
                <label class="fh-resource-item" data-time-filter="${resource.timeFilter || 0}">
                    <input type="checkbox" value="${resource.resourceCode}" checked>
                    <span>${resource.resourceName || resource.resourceCode}</span>
                </label>
            `;
        });
        $('#resourceList').html(html);
        
        updateSelectAllState();
        updateTimeFilterVisibility(getCheckedTimeFilters());
    }
    
    function getCheckedTimeFilters() {
        const checkedItems = $('#resourceList .fh-resource-item:has(input:checked)');
        let hasTimeFilter = false;
        checkedItems.each(function() {
            if ($(this).data('time-filter') === 1) {
                hasTimeFilter = true;
            }
        });
        return hasTimeFilter;
    }
    
    function updateTimeFilterVisibility(hasTimeFilter) {
        if (hasTimeFilter) {
            $('.fh-time-range').show();
        } else {
            $('.fh-time-range').hide();
        }
    }
    
    function updateSelectAllState() {
        const checkboxes = $('#resourceList input[type="checkbox"]');
        const checkedCount = checkboxes.filter(':checked').length;
        $('#selectAllResources').prop('checked', checkboxes.length > 0 && checkedCount === checkboxes.length);
    }
    
    $('#queryTypeSelect').change(function() {
        const selected = $(this).find(':selected');
        selectedBusinessId = parseInt(selected.data('id'));
        selectedQueryType = $(this).val();
        updateAppTitle(selected.data('name'));
        loadResources(selectedBusinessId);
    });
    
    $('#selectAllResources').change(function() {
        $('#resourceList input[type="checkbox"]').prop('checked', $(this).prop('checked'));
        updateTimeFilterVisibility(getCheckedTimeFilters());
    });
    
    $('#resourceList').on('change', 'input[type="checkbox"]', function() {
        updateSelectAllState();
        updateTimeFilterVisibility(getCheckedTimeFilters());
    });
    
    $('.fh-time-btn').click(function() {
        $('.fh-time-btn').removeClass('active');
        $(this).addClass('active');
        selectedTimeType = $(this).data('type');
        
        if (selectedTimeType === 'custom') {
            $('.fh-custom-time').show();
        } else {
            $('.fh-custom-time').hide();
            startTimeValue = '';
            endTimeValue = '';
            $('#startTime').val('');
            $('#endTime').val('');
        }
    });
    
    laydate.render({
        elem: '#startTime',
        type: 'datetime',
        done: function(value) {
            startTimeValue = value;
        }
    });
    
    laydate.render({
        elem: '#endTime',
        type: 'datetime',
        done: function(value) {
            endTimeValue = value;
        }
    });
    
    $('#searchBtn').click(function() {
        const value = $('#searchInput').val().trim();
        if (!value) {
            Dialog.toast('请输入查询内容', {type: 'warning'});
            return;
        }
        
        const selectedResources = $('#resourceList input[type="checkbox"]:checked')
            .map(function() { return $(this).val(); }).get();
        
        if (selectedResources.length === 0) {
            Dialog.toast('请至少选择一个资源', {type: 'warning'});
            return;
        }
        
        const taskData = {
            appType: businessFirst,
            businessFirst: businessFirst,
            businessSecond: businessSecond,
            businessThird: selectedQueryType,
            queryValue: value,
            resourceCodes: selectedResources,
            timeType: selectedTimeType,
            startTime: startTimeValue,
            endTime: endTimeValue,
            createUser: 'admin'
        };
        
        $.ajax({
            url: '/buquery/api/task/create',
            method: 'POST',
            contentType: 'application/json',
            data: JSON.stringify(taskData),
            success: function(response) {
                if (response.code === 200) {
                    Dialog.toast('任务创建成功', {type: 'success'});
                    setTimeout(function() {
                        var encryptedParams = CryptoUtils.encryptUrlParams({ first: businessFirst, second: businessSecond });
                        window.open('task.html?' + encryptedParams, '_blank');
                    }, 1000);
                } else {
                    Dialog.toast('创建失败：' + (response.message || '未知错误'), {type: 'error'});
                }
            },
            error: function(error) {
                console.error('创建任务错误:', error);
                Dialog.toast('创建失败，请稍后重试', {type: 'error'});
            }
        });
    });
    
    $('#searchInput').keydown(function(e) {
        if (e.key === 'Enter') {
            $('#searchBtn').click();
        }
    });
    
    $('#taskListBtn').click(function() {
        var encryptedParams = CryptoUtils.encryptUrlParams({ first: businessFirst, second: businessSecond });
        window.open('task.html?' + encryptedParams, '_blank');
    });
    
    $('#goTaskListBtn').click(function() {
        var encryptedParams = CryptoUtils.encryptUrlParams({ first: businessFirst, second: businessSecond });
        window.open('task.html?' + encryptedParams, '_blank');
    });
    
    $('#goBatchTaskBtn').click(function() {
        var encryptedParams = CryptoUtils.encryptUrlParams({ first: businessFirst, second: businessSecond });
        window.open('batch_search.html?' + encryptedParams, '_blank');
    });
});