let currentPage = 1;
const pageSize = 10;
let businessFirst = null;
let businessSecond = null;
let businessFirstName = null;
let fromIndex = false;
let currentFilter = {
    timeType: '6month',
    startTime: '',
    endTime: '',
    queryType: '',
    status: '',
    search: ''
};
let taskDataTable = null;
let selectedTaskIds = [];
let loadingToast = null;
let hasAdminPermission = false;

let refreshTimer = null;

$(document).ready(function() {
    checkAdminPermission();
    businessFirst = CryptoUtils.getUrlParam('first');
    businessSecond = CryptoUtils.getUrlParam('second');
    businessFirstName = CryptoUtils.getUrlParam('firstName');
    fromIndex = businessFirstName ? true : false;
    
    loadCategoryFilter();
    
    if (fromIndex) {
        loadSecondLevelForFilter(businessFirst, businessFirstName);
    } else {
        loadQueryTypes(businessFirst, businessSecond);
    }
    
    initDatePicker();
    initTaskTable();
    bindFilterEvents();
    
    startAutoRefresh();
    
    $('#filterBtn').click(function() {
        currentPage = 1;
        loadTaskList();
    });
    
    $('#batchStopBtn').click(function() {
        if (selectedTaskIds.length === 0) {
            Dialog.toast('请先选择要停止的任务', {type: 'warning'});
            return;
        }
        Dialog.confirm('确定要批量停止选中的 ' + selectedTaskIds.length + ' 个任务吗？', function() {
            batchStopTasks(selectedTaskIds);
        });
    });
    
    $('#batchDeleteBtn').click(function() {
        if (selectedTaskIds.length === 0) {
            Dialog.toast('请先选择要删除的任务', {type: 'warning'});
            return;
        }
        Dialog.confirm('确定要批量删除选中的 ' + selectedTaskIds.length + ' 个任务吗？', function() {
            batchDeleteTasks(selectedTaskIds);
        });
    });
    
    $('#searchInput').on('keypress', function(e) {
        if (e.which === 13) {
            currentFilter.search = $(this).val().trim();
            currentPage = 1;
            loadTaskList();
        }
    });
    
    $('#searchClearBtn').click(function() {
        $('#searchInput').val('');
        currentFilter.search = '';
        currentPage = 1;
        loadTaskList();
    });
});

function checkAdminPermission() {
    $.ajax({
        url: '/buquery/api/permission/admin/page',
        method: 'GET',
        success: function(response) {
            if (response && response.code === 200 && response.data === true) {
                hasAdminPermission = true;
            } else {
                hasAdminPermission = false;
            }
        },
        error: function(error) {
            console.error('检查权限失败:', error);
            hasAdminPermission = false;
        }
    });
}

function loadCategoryFilter() {
    $.ajax({
        url: '/buquery/api/business/firstLevel',
        method: 'GET',
        success: function(response) {
            if (response && response.code === 200 && response.data) {
                renderCategoryFilter(response.data);
            }
        },
        error: function(error) {
            console.error('加载分类列表失败:', error);
        }
    });
}

function renderCategoryFilter(categoryList) {
    let html = '<button class="fh-category-filter-btn active" data-category="">全部</button>';
    categoryList.forEach(function(item) {
        const categoryName = item.businessFirstName || item.name;
        const categoryCode = item.businessFirst || item.code;
        html += '<button class="fh-category-filter-btn" data-category="' + categoryCode + '" data-name="' + categoryName + '">' + categoryName + '</button>';
    });
    $('#categoryFilterOptions').html(html);
    
    $('#categoryFilterOptions').off('click', '.fh-category-filter-btn').on('click', '.fh-category-filter-btn', function() {
        $('.fh-category-filter-btn').removeClass('active');
        $(this).addClass('active');
        businessFirst = $(this).data('category');
        businessFirstName = $(this).data('name');
        if (businessFirst) {
            loadSecondLevelForFilter(businessFirst, businessFirstName);
        } else {
            $('#appFilterRow').hide();
            $('#queryTypeRow').hide();
            businessSecond = null;
            currentFilter.queryType = '';
            currentPage = 1;
            loadTaskList();
        }
    });
    
    if (businessFirst) {
        $('#categoryFilterOptions .fh-category-filter-btn').each(function() {
            if ($(this).data('category') === businessFirst) {
                $(this).addClass('active').siblings().removeClass('active');
            }
        });
    }
}

function loadSecondLevelForFilter(businessFirst, businessFirstName) {
    $('#appFilterRow').show();
    $('#queryTypeRow').hide();
    
    $.ajax({
        url: '/buquery/api/business/secondLevel',
        method: 'GET',
        data: { businessFirst: businessFirst },
        success: function(response) {
            if (response && response.code === 200 && response.data) {
                renderAppFilterOptions(response.data, businessFirstName);
            }
        },
        error: function(error) {
            console.error('加载应用列表失败:', error);
        }
    });
}

function renderAppFilterOptions(secondLevelList, firstName) {
    let html = '<button class="fh-app-filter-btn active" data-second="" data-name="' + firstName + '">全部</button>';
    secondLevelList.forEach(function(item) {
        html += '<button class="fh-app-filter-btn" data-second="' + item.businessSecond + '" data-name="' + item.businessSecondName + '">' + item.businessSecondName + '</button>';
    });
    $('#appFilterOptions').html(html);
    
    $('#appFilterOptions').off('click', '.fh-app-filter-btn').on('click', '.fh-app-filter-btn', function() {
        $('.fh-app-filter-btn').removeClass('active');
        $(this).addClass('active');
        businessSecond = $(this).data('second');
        const appName = $(this).data('name');
        if (businessSecond) {
            loadQueryTypes(businessFirst, businessSecond);
            currentPage = 1;
            loadTaskList();
        } else {
            $('#queryTypeRow').hide();
            currentFilter.queryType = '';
            currentPage = 1;
            loadTaskList();
        }
    });
}

function loadQueryTypes(businessFirst, businessSecond) {
    if (!businessFirst || !businessSecond) {
        $('#queryTypeRow').hide();
        return;
    }
    
    $.ajax({
        url: '/buquery/api/business/thirdList',
        method: 'GET',
        data: { businessFirst: businessFirst, businessSecond: businessSecond },
        success: function(response) {
            if (response && response.code === 200 && response.data && response.data.length > 0) {
                renderQueryTypeOptions(response.data);
                $('#queryTypeRow').show();
            } else {
                $('#queryTypeRow').hide();
            }
        },
        error: function(error) {
            console.error('加载查询类型失败:', error);
            $('#queryTypeRow').hide();
        }
    });
}

function renderQueryTypeOptions(thirdList) {
    let html = '<button class="fh-query-type-btn active" data-type="">全部</button>';
    thirdList.forEach(function(item) {
        html += '<button class="fh-query-type-btn" data-type="' + item.businessThird + '">' + item.businessThirdName + '</button>';
    });
    $('#queryTypeOptions').html(html);
    
    $('.fh-query-type-btn').off('click').on('click', function() {
        $('.fh-query-type-btn').removeClass('active');
        $(this).addClass('active');
        currentFilter.queryType = $(this).data('type');
        currentPage = 1;
        loadTaskList();
    });
}

function bindFilterEvents() {
    $('.fh-time-btn').click(function() {
        $('.fh-time-btn').removeClass('active');
        $(this).addClass('active');
        currentFilter.timeType = $(this).data('type');
        
        if (currentFilter.timeType === 'custom') {
            $('.fh-custom-time-row').show();
        } else {
            $('.fh-custom-time-row').hide();
            currentFilter.startTime = '';
            currentFilter.endTime = '';
            $('#startTime').val('');
            $('#endTime').val('');
            currentPage = 1;
            loadTaskList();
        }
    });
    
    $('.fh-status-btn').click(function() {
        $('.fh-status-btn').removeClass('active');
        $(this).addClass('active');
        currentFilter.status = $(this).data('status');
        currentPage = 1;
        loadTaskList();
    });
    
    $(document).on('click', '.fh-app-filter-btn', function() {
        $('.fh-app-filter-btn').removeClass('active');
        $(this).addClass('active');
        businessSecond = $(this).data('second');
        const appName = $(this).data('name');
        if (businessSecond) {
            loadQueryTypes(businessFirst, businessSecond);
        } else {
            $('#queryTypeRow').hide();
            currentFilter.queryType = '';
            currentPage = 1;
            loadTaskList();
        }
    });
    
    $('#selectAll').change(function() {
        const checked = $(this).prop('checked');
        $('.task-checkbox').prop('checked', checked);
        updateSelectedTaskIds();
    });
}

function initDatePicker() {
    laydate.render({
        elem: '#startTime',
        type: 'datetime',
        format: 'yyyy-MM-dd HH:mm:ss',
        done: function(value) {
            currentFilter.startTime = value;
            currentPage = 1;
            loadTaskList();
        }
    });
    
    laydate.render({
        elem: '#endTime',
        type: 'datetime',
        format: 'yyyy-MM-dd HH:mm:ss',
        done: function(value) {
            currentFilter.endTime = value;
            currentPage = 1;
            loadTaskList();
        }
    });
}

function initTaskTable() {
    taskDataTable = $('#taskTable').DataTable({
        searching: false,
        ordering: false,
        info: false,
        paging: false,
        lengthChange: false,
        language: {
            emptyTable: '暂无数据'
        },
        columns: [
            { data: 'taskId', orderable: false, className: 'col-checkbox' },
            { data: 'queryTypeName', className: 'col-query-type' },
            { data: 'queryValue', className: 'col-query-value' },
            { data: 'createUser', className: 'col-create-user' },
            { data: 'createTime', className: 'col-create-time' },
            { data: 'startTimeStr', className: 'col-start-time' },
            { data: 'endTimeStr', className: 'col-end-time' },
            { data: 'remark', className: 'col-remark' },
            { data: 'resources', className: 'col-resources' },
            { data: 'totalResultCount', className: 'col-result' },
            { data: 'taskId', className: 'col-actions' }
        ],
        columnDefs: [
            {
                targets: 0,
                width: '5%',
                render: function(data, type, row) {
                    return '<input type="checkbox" class="task-checkbox" data-id="' + row.taskId + '">';
                }
            },
            {
                targets: 1,
                width: '10%',
                render: function(data, type, row) {
                    const text = row.queryTypeName || '-';
                    if (type === 'display') {
                        return '<span class="cell-ellipsis" title="' + text + '">' + text + '</span>';
                    }
                    return text;
                }
            },
            {
                targets: 2,
                width: '20%',
                render: function(data, type, row) {
                    const text = row.queryValue || '-';
                    let html = '<span class="cell-ellipsis" title="' + text + '">' + text + '</span>';
                    if (row.paramStartTimeStr && row.paramEndTimeStr) {
                        let timeRange = row.paramStartTimeStr + '~' + row.paramEndTimeStr;
                        html += '<br><span class="query-time-range" title="' + timeRange + '">' + timeRange + '</span>';
                    }
                    return html;
                }
            },
            {
                targets: 3,
                width: '10%',
                render: function(data, type, row) {
                    return row.createUser || '';
                }
            },
            {
                targets: 4,
                width: '10%',
                render: function(data, type, row) {
                    const createTime = row.createTime || '-';
                    if (type === 'display') {
                        return '<span class="cell-ellipsis" title="' + createTime + '">' + createTime + '</span>';
                    }
                    return createTime;
                }
            },
            {
                targets: 5,
                width: '10%',
                render: function(data, type, row) {
                    const startTimeStr = row.startTimeStr || '-';
                    if (type === 'display') {
                        return '<span class="cell-ellipsis" title="' + startTimeStr + '">' + startTimeStr + '</span>';
                    }
                    return startTimeStr;
                }
            },
            {
                targets: 6,
                width: '10%',
                render: function(data, type, row) {
                    const endTimeStr = row.endTimeStr || '-';
                    if (type === 'display') {
                        return '<span class="cell-ellipsis" title="' + endTimeStr + '">' + endTimeStr + '</span>';
                    }
                    return endTimeStr;
                }
            },
            {
                targets: 7,
                width: '15%',
                render: function(data, type, row) {
                    const remark = row.remark || '';
                    const totalCount = row.totalCount || 0;
                    const successCount = row.successCount || 0;
                    const failCount = row.failCount || 0;
                    if (type === 'display') {
                        let html = '';
                        if (totalCount > 0) {
                            let parts = [];
                            if (successCount > 0) {
                                parts.push('<span style="color:#67C23A;">' + successCount + '/' + totalCount + ' 成功</span>');
                            }
                            if (failCount > 0) {
                                parts.push('<span style="color:#F56C6C;">' + failCount + '/' + totalCount + ' 失败</span>');
                            }
                            if (parts.length > 0) {
                                html += '<div style="line-height:1.5;">' + parts.join('<br>') + '</div>';
                            }
                        }
                        if (remark) {
                            if (html) html += '<br>';
                            html += '<span class="cell-ellipsis" title="' + remark + '" style="display:block;overflow:hidden;text-overflow:ellipsis;white-space:nowrap;">' + remark + '</span>';
                        }
                        return html;
                    }
                    return remark;
                }
            },
            {
                targets: 8,
                width: '25%',
                render: function(data, type, row) {
                    return buildResourceHtml(row.resources || [], row.taskId);
                }
            },
            {
                targets: 9,
                width: '7%',
                render: function(data, type, row) {
                    const count = row.totalResultCount || 0;
                    if (count === 0) {
                        return '<span class="result-count-disabled">' + count + '</span>';
                    }
                    return '<a href="javascript:void(0)" onclick="viewResult(' + row.taskId + ')" class="result-count-link">' + count + '</a>';
                }
            },
            {
                targets: 10,
                width: '10%',
                render: function(data, type, row) {
                    let btns = '';
                    const hasResult = row.totalResultCount && row.totalResultCount > 0;
                    if (hasResult) {
                        btns += '<a href="javascript:void(0)" onclick="downloadExcel(' + row.taskId + ')" class="download-btn" title="下载结果"><svg viewBox="0 0 24 24" width="18" height="18" fill="currentColor"><path d="M19 9h-4V3H9v6H5l7 7 7-7zM5 18v2h14v-2H5z"/></svg></a> ';
                    } else {
                        btns += '<span class="download-btn-disabled" title="无结果数据"><svg viewBox="0 0 24 24" width="18" height="18" fill="currentColor"><path d="M19 9h-4V3H9v6H5l7 7 7-7zM5 18v2h14v-2H5z"/></svg></span> ';
                    }
                    if (row.status === 'running' || row.status === 'pending') {
                        btns += '<a href="javascript:void(0)" onclick="stopTask(' + row.taskId + ')" class="stop-btn" title="停止"><svg viewBox="0 0 24 24" width="18" height="18" fill="currentColor"><path d="M6 6h12v12H6z"/></svg></a> ';
                    }
                    if (hasAdminPermission) {
                        btns += '<a href="javascript:void(0)" onclick="deleteTask(' + row.taskId + ')" class="delete-btn" title="删除"><svg viewBox="0 0 24 24" width="18" height="18" fill="currentColor"><path d="M6 19c0 1.1.9 2 2 2h8c1.1 0 2-.9 2-2V7H6v12zM19 4h-3.5l-1-1h-5l-1 1H5v2h14V4z"/></svg></a>';
                    }
                    return btns;
                }
            }
        ],
        drawCallback: function() {
            $('#taskTable tbody tr').each(function() {
                const $row = $(this);
                const taskId = $row.find('.task-checkbox').data('id');
                $row.attr('data-task-id', taskId);
            });
        }
    });
    
    $('#taskTable').on('change', '.task-checkbox', function() {
        updateSelectedTaskIds();
    });
    
    loadTaskList();
}

function updateSelectedTaskIds() {
    selectedTaskIds = [];
    $('.task-checkbox:checked').each(function() {
        selectedTaskIds.push(parseInt($(this).data('id')));
    });
    
    const totalCheckboxes = $('.task-checkbox').length;
    const checkedCount = selectedTaskIds.length;
    $('#selectAll').prop('checked', totalCheckboxes > 0 && checkedCount === totalCheckboxes);
    
    $('#batchStopBtn').prop('disabled', selectedTaskIds.length === 0);
    $('#batchDeleteBtn').prop('disabled', selectedTaskIds.length === 0);
}

function loadTaskList() {
    const params = {
        pageNo: currentPage,
        pageItems: pageSize
    };
    
    if (businessSecond) params.appType = businessSecond;
    if (currentFilter.queryType) params.queryType = currentFilter.queryType;
    if (currentFilter.status) params.status = currentFilter.status;
    if (currentFilter.search) params.search = currentFilter.search;
    
    const timeRange = calculateTimeRange(currentFilter.timeType, currentFilter.startTime, currentFilter.endTime);
    if (timeRange.startTime) params.startTime = timeRange.startTime;
    if (timeRange.endTime) params.endTime = timeRange.endTime;
    
    if (loadingToast) {
        loadingToast.dismiss();
    }
    loadingToast = Dialog.toast('加载中...', {intent: 'loading'});
    
    $.ajax({
        url: '/buquery/api/task/list',
        method: 'GET',
        data: params,
        success: function(response) {
            if (loadingToast) {
                loadingToast.dismiss();
                loadingToast = null;
            }
            if (response && response.code === 200 && response.data) {
                const data = response.data.list || [];
                const page = response.data.page || { totalRows: 0 };
                
                taskDataTable.clear();
                taskDataTable.rows.add(data);
                taskDataTable.draw();
                
                renderPagination(page);
                updateSelectedTaskIds();
            } else {
                taskDataTable.clear();
                taskDataTable.draw();
                renderPagination({ totalRows: 0 });
            }
        },
        error: function(error) {
            if (loadingToast) {
                loadingToast.dismiss();
                loadingToast = null;
            }
            console.error('加载任务列表失败:', error);
            taskDataTable.clear();
            taskDataTable.draw();
            renderPagination({ totalRows: 0 });
        }
    });
}

function calculateTimeRange(timeType, customStartTime, customEndTime) {
    const now = new Date();
    let startTime = null;
    let endTime = Math.floor(now.getTime() / 1000);
    
    if (timeType === 'custom') {
        if (customStartTime) {
            startTime = Math.floor(new Date(customStartTime).getTime() / 1000);
        }
        if (customEndTime) {
            endTime = Math.floor(new Date(customEndTime).getTime() / 1000);
        }
    } else {
        const timeMap = {
            '24h': 24 * 60 * 60,
            '48h': 48 * 60 * 60,
            'week': 7 * 24 * 60 * 60,
            'month': 30 * 24 * 60 * 60,
            '3month': 90 * 24 * 60 * 60,
            '6month': 180 * 24 * 60 * 60,
            'year': 365 * 24 * 60 * 60
        };
        
        if (timeMap[timeType]) {
            startTime = endTime - timeMap[timeType];
        }
    }
    
    return { startTime: startTime, endTime: endTime };
}

function buildResourceHtml(resources, taskId) {
    if (!resources || resources.length === 0) {
        return '<span class="no-resource">-</span>';
    }
    
    const displayCount = 1;
    const displayResources = resources.slice(0, displayCount);
    const totalCount = resources.length;
    
    let html = '<div class="resource-list-inline">';
    
    displayResources.forEach(function(resource) {
        const statusIcon = getResourceStatusIcon(resource.status);
        html += '<span class="resource-item-inline">' + (resource.resourceName || resource.resourceCode) + statusIcon + '</span>';
    });
    
    if (totalCount > displayCount) {
        html += '<span class="resource-more-btn" onclick="toggleResourceExpand(' + taskId + ', this, event)">更多(' + totalCount + ')</span>';
    }
    
    html += '</div>';
    return html;
}

function getResourceStatusIcon(status) {
    const iconMap = {
        'success': '<span class="resource-icon success">✓</span>',
        '成功': '<span class="resource-icon success">✓</span>',
        'failed': '<span class="resource-icon failed">✗</span>',
        '失败': '<span class="resource-icon failed">✗</span>',
        'pending': '<span class="resource-icon pending"><svg viewBox="0 0 24 24" width="14" height="14" fill="currentColor"><path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm0 18c-4.42 0-8-3.58-8-8s3.58-8 8-8 8 3.58 8 8-3.58 8-8 8z"/><circle cx="12" cy="12" r="5" fill="currentColor"/></svg></span>',
        'running': '<span class="resource-icon running"><svg viewBox="0 0 24 24" width="14" height="14" fill="currentColor"><path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"/></svg></span>',
        'stopped': '<span class="resource-icon stopped"><svg viewBox="0 0 24 24" width="14" height="14" fill="currentColor"><path d="M6 6h12v12H6z"/></svg></span>'
    };
    return iconMap[status] || '<span class="resource-icon pending">◯</span>';
}

function toggleResourceExpand(taskId, btn, event) {
    event.stopPropagation();
    const $row = $('#taskTable tbody tr[data-task-id="' + taskId + '"]');
    const $expandRows = $row.nextUntil(':not(.resource-expand-row)');
    
    if ($expandRows.length > 0) {
        $expandRows.toggle();
        if ($expandRows.first().is(':visible')) {
            $(btn).text('收起');
        } else {
            const totalCount = $row.data('total-count');
            $(btn).text('更多(' + totalCount + ')');
        }
        return;
    }
    
    const rowData = taskDataTable.row($row).data();
    if (!rowData || !rowData.resources) return;
    
    const totalCount = rowData.resources.length;
    $row.data('total-count', totalCount);
    $(btn).text('收起');
    
    let insertAfter = $row;
    rowData.resources.forEach(function(resource) {
        const statusText = getStatusText(resource.status);
        const statusClass = getStatusClass(resource.status);
        const resourceCode = resource.resourceCode;
        const resultCount = resource.resultCount || 0;
        const resultCountHtml = resultCount > 0 
            ? '<a href="javascript:void(0)" onclick="viewResourceResult(' + taskId + ', \'' + resourceCode + '\', event)" class="result-count-link">' + resultCount + '</a>'
            : '<span class="result-count-disabled">' + resultCount + '</span>';
        const startTimeText = resource.startTime ? formatTime(resource.startTime) : '-';
        const completeTimeText = resource.completeTime ? formatTime(resource.completeTime) : '-';
        const errorMsgText = stripHtml(resource.mergedErrorMsg) || '';
        let countInfo = '';
        let countInfoText = '';
        if (resource.totalCount != null && resource.totalCount > 0) {
            let parts = [];
            let textParts = [];
            if ((resource.successCount || 0) > 0) {
                parts.push('<span style="color:#67C23A;">' + (resource.successCount || 0) + '/' + resource.totalCount + ' 成功</span>');
                textParts.push((resource.successCount || 0) + '/' + resource.totalCount + ' 成功');
            }
            if ((resource.failCount || 0) > 0) {
                parts.push('<span style="color:#F56C6C;">' + (resource.failCount || 0) + '/' + resource.totalCount + ' 失败</span>');
                textParts.push((resource.failCount || 0) + '/' + resource.totalCount + ' 失败');
            }
            if (parts.length > 0) {
                countInfo = '<span style="margin-left:8px;">' + parts.join('  ') + '</span>';
                countInfoText = textParts.join('  ');
            }
        }
        let failReasonHtml = '';
        if (errorMsgText) {
            failReasonHtml = '<span style="color: #909399; margin-right: 4px;">失败原因：</span>' + errorMsgText;
        }
        let titleText = '';
        if (countInfoText || errorMsgText) {
            titleText = (countInfoText ? countInfoText : '') + (errorMsgText ? (countInfoText ? ' ' : '') + '失败原因：' + errorMsgText : '');
        }
        
        const expandHtml = '<tr class="resource-expand-row">' +
            '<td></td>' +
            '<td style="font-size: 13px; color: #303133; overflow: hidden; text-overflow: ellipsis; white-space: nowrap;">' + (resource.resourceName || resource.resourceCode) + '</td>' +
            '<td><span class="status-badge ' + statusClass + '">' + statusText + '</span></td>' +
            '<td td colspan="2" style="font-size: 13px; color: #606266;"><span style="color: #909399; margin-right: 4px;">开始时间：</span>' + startTimeText + '</td>' +
            '<td td colspan="2" style="font-size: 13px; color: #606266;"><span style="color: #909399; margin-right: 4px;">结束时间：</span>' + completeTimeText + '</td>' +
            '<td td colspan="3" style="font-size: 13px; color: #606266; max-width: 200px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap;" title="' + titleText + '"><span style="color: #909399; margin-right: 4px;">统计信息：</span>' + countInfo + ' ' + failReasonHtml + '</td>' +
            '<td style="text-align: center;">' + resultCountHtml + '</td>' +
            '</tr>';
        insertAfter = $(expandHtml).insertAfter(insertAfter);
    });
}

function viewResourceResult(taskId, resourceCode, event) {
    event.stopPropagation();
    var encryptedParams = CryptoUtils.encryptUrlParams({ taskId: taskId, resourceCode: resourceCode });
    window.open('result.html?' + encryptedParams, '_blank');
}

function getStatusText(status) {
    const statusMap = {
        'pending': '待执行',
        'running': '执行中',
        'success': '成功',
        'failed': '失败',
        'stopped': '已停止',
        '成功': '成功',
        '失败': '失败'
    };
    return statusMap[status] || status;
}

function getStatusClass(status) {
    const classMap = {
        'pending': 'status-pending',
        'running': 'status-processing',
        'success': 'status-completed',
        'failed': 'status-failed',
        'stopped': 'status-stopped',
        '成功': 'status-completed',
        '失败': 'status-failed'
    };
    return classMap[status] || '';
}

function viewResult(taskId) {
    var encryptedParams = CryptoUtils.encryptUrlParams({ taskId: taskId });
    window.open('result.html?' + encryptedParams, '_blank');
}

function stopTask(taskId) {
    Dialog.confirm('确定要停止该任务吗？', function() {
        $.ajax({
            url: '/buquery/api/task/stop',
            method: 'POST',
            contentType: 'application/json',
            data: JSON.stringify({ taskId: taskId }),
            success: function(response) {
                if (response && response.code === 200) {
                    Dialog.toast('任务已停止', {type: 'success'});
                    loadTaskList();
                } else {
                    Dialog.toast('停止失败：' + (response.message || '未知错误'), {type: 'error'});
                }
            },
            error: function(error) {
                console.error('停止任务失败:', error);
                Dialog.toast('停止失败', {type: 'error'});
            }
        });
    });
}

function deleteTask(taskId) {
    Dialog.confirm('确定要删除该任务吗？', function() {
        $.ajax({
            url: '/buquery/api/task/delete',
            method: 'POST',
            contentType: 'application/json',
            data: JSON.stringify({ taskId: taskId }),
            success: function(response) {
                if (response && response.code === 200) {
                    Dialog.toast('任务已删除', {type: 'success'});
                    loadTaskList();
                } else {
                    Dialog.toast('删除失败：' + (response.message || '未知错误'), {type: 'error'});
                }
            },
            error: function(error) {
                console.error('删除任务失败:', error);
                Dialog.toast('删除失败', {type: 'error'});
            }
        });
    });
}

function batchStopTasks(taskIds) {
    $.ajax({
        url: '/buquery/api/task/batchStop',
        method: 'POST',
        contentType: 'application/json',
        data: JSON.stringify({ taskIds: taskIds }),
        success: function(response) {
            if (response && response.code === 200) {
                Dialog.toast('批量停止成功', {type: 'success'});
                selectedTaskIds = [];
                loadTaskList();
            } else {
                Dialog.toast('批量停止失败：' + (response.message || '未知错误'), {type: 'error'});
            }
        },
        error: function(error) {
            console.error('批量停止失败:', error);
            Dialog.toast('批量停止失败', {type: 'error'});
        }
    });
}

function batchDeleteTasks(taskIds) {
    $.ajax({
        url: '/buquery/api/task/batchDelete',
        method: 'POST',
        contentType: 'application/json',
        data: JSON.stringify({ taskIds: taskIds }),
        success: function(response) {
            if (response && response.code === 200) {
                Dialog.toast('批量删除成功', {type: 'success'});
                selectedTaskIds = [];
                loadTaskList();
            } else {
                Dialog.toast('批量删除失败：' + (response.message || '未知错误'), {type: 'error'});
            }
        },
        error: function(error) {
            console.error('批量删除失败:', error);
            Dialog.toast('批量删除失败', {type: 'error'});
        }
    });
}

function renderPagination(page) {
    const $pagination = $('#task-pagination');
    $pagination.empty();
    
    if (!page || page.totalRows === 0) {
        return;
    }
    
    const paginationId = 'pgTask';
    $pagination.attr('id', paginationId);
    
    $('#' + paginationId).pagination({
        totalrows: page.totalRows,
        pagesize: pageSize,
        pageno: currentPage,
        pageinfo: '共 #{totalrows} 条记录，当前显示第 #{from} - #{to} 条',
        firstlabel: '首页',
        prevlabel: '上一页',
        nextlabel: '下一页',
        lastlabel: '尾页',
        resizer: { values: [10, 20, 50, 100], label: ' #{size} 条/页' },
        jumpable: true,
        jumpformat: '#{pageno} / #{totalpages} 页',
        showpagenos: true,
        mode: 'modern',
        callback: function(pageno, pagesize) {
            currentPage = pageno;
            loadTaskList();
        }
    });
}

function stripHtml(html) {
    if (!html) return '';
    const tmp = document.createElement('div');
    tmp.innerHTML = html;
    return tmp.textContent || tmp.innerText || '';
}

function formatTime(timestamp) {
    if (!timestamp) return '-';
    const date = new Date(timestamp * 1000);
    return date.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit',
        second: '2-digit'
    });
}

function startAutoRefresh() {
    if (refreshTimer) {
        clearInterval(refreshTimer);
    }
    refreshTimer = setInterval(function() {
        loadTaskList();
    }, 30000);
}

function stopAutoRefresh() {
    if (refreshTimer) {
        clearInterval(refreshTimer);
        refreshTimer = null;
    }
}

function downloadExcel(taskId) {
    var encryptedParams = CryptoUtils.encryptUrlParams({ taskId: taskId });
    window.open('/buquery/api/export/excel?' + encryptedParams, '_blank');
}