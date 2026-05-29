// 指标快照模块
let currentPage = 1;
const pageSize = 10;
let currentFilter = {};

$(document).ready(function() {
    // 页面加载时确保自定义时间筛选框是隐藏的
    $('.custom-time').hide();
    
    loadModules();
    loadGroups();
    loadSnapshots();
    
    // 绑定筛选事件
    $('#searchBtn').click(function() {
        currentPage = 1;
        currentFilter = {
            moduleCode: $('#moduleButtons .filter-btn.active').data('module'),
            instanceGroupId: $('#groupButtons .filter-btn.active').data('group'),
            status: $('[data-status].active').data('status'),
            timeRange: $('[data-time].active').data('time'),
            startDate: $('#startDate').val(),
            endDate: $('#endDate').val(),
            instanceName: $('#instanceNameInput').val()
        };
        loadSnapshots();
    });
    
    // 绑定时间范围筛选按钮事件
    $('[data-time]').click(function() {
        $('[data-time]').removeClass('active');
        $(this).addClass('active');
        
        // 显示/隐藏自定义时间输入
        if ($(this).data('time') === 'custom') {
            $('.custom-time').show();
        } else {
            $('.custom-time').hide();
            // 重置自定义时间值
            $('#startDate').val('');
            $('#endDate').val('');
        }
    });
    
    // 绑定模块筛选按钮事件
    $('[data-module]').click(function() {
        $('[data-module]').removeClass('active');
        $(this).addClass('active');
    });
    
    // 绑定实例分组筛选按钮事件
    $('[data-group]').click(function() {
        $('[data-group]').removeClass('active');
        $(this).addClass('active');
    });
    
    // 绑定状态筛选按钮事件
    $('[data-status]').click(function() {
        $('[data-status]').removeClass('active');
        $(this).addClass('active');
    });
    
    // 绑定分页事件
    $('#prevPage').click(function() {
        if (currentPage > 1) {
            currentPage--;
            loadSnapshots();
        }
    });
    
    $('#nextPage').click(function() {
        currentPage++;
        loadSnapshots();
    });
    
    // 30秒自动刷新
    setInterval(function() {
        loadSnapshots();
    }, 30000);
});

// 加载模块列表
function loadModules() {
    apiRequest('/module/list?limit=100')
        .then(function(response) {
            if (response && response.data) {
                const modules = response.data.list || response.data;
                const $container = $('#moduleButtons');
                $container.empty();
                modules.forEach(function(module) {
                    $container.append(`<button class="filter-btn" data-module="${module.moduleCode}">${module.moduleName}</button>`);
                });
                
                // 绑定模块筛选按钮事件
                $('#moduleButtons .filter-btn').click(function() {
                    $('#moduleButtons .filter-btn').removeClass('active');
                    $(this).addClass('active');
                });
            }
        })
        .catch(function(error) {
            console.error('加载模块列表失败:', error);
        });
}

// 加载实例分组列表
function loadGroups() {
    apiRequest('/instance/group/list')
        .then(function(response) {
            if (response && response.data) {
                const groups = response.data.list || response.data;
                const $container = $('#groupButtons');
                $container.empty();
                groups.forEach(function(group) {
                    $container.append(`<button class="filter-btn" data-group="${group.groupId}">${group.groupName}</button>`);
                });
                
                // 绑定实例分组筛选按钮事件
                $('#groupButtons .filter-btn').click(function() {
                    $('#groupButtons .filter-btn').removeClass('active');
                    $(this).addClass('active');
                });
            }
        })
        .catch(function(error) {
            console.error('加载分组列表失败:', error);
        });
}

// 加载指标快照列表
function loadSnapshots() {
    showLoading($('#snapshotTableBody'));
    
    const params = {
        pageNo: currentPage,
        pageItems: pageSize
    };
    
    if (currentFilter.moduleCode) params.moduleCode = currentFilter.moduleCode;
    if (currentFilter.instanceGroupId) params.instanceGroupId = currentFilter.instanceGroupId;
    if (currentFilter.status) params.status = currentFilter.status;
    if (currentFilter.timeRange) params.timeRange = currentFilter.timeRange;
    if (currentFilter.startDate) params.startDate = currentFilter.startDate;
    if (currentFilter.endDate) params.endDate = currentFilter.endDate;
    if (currentFilter.instanceName) params.instanceName = currentFilter.instanceName;
    
    apiRequest('/metric-snapshot/list?' + $.param(params))
        .then(function(response) {
            if (response && response.data) {
                // 更新总数显示
                $('#totalCount').text(response.data.totalRows || 0);
                renderSnapshots(response.data.list || response.data);
                updatePagination(response.data);
            }
        })
        .catch(function(error) {
            showError($('#snapshotTableBody'), '加载指标快照失败');
        });
}

// 渲染指标快照列表
function renderSnapshots(snapshots) {
    const $tbody = $('#snapshotTableBody');
    
    if (!snapshots || snapshots.length === 0) {
        $tbody.html('<tr><td colspan="7" class="empty-data">暂无数据</td></tr>');
        return;
    }
    
    let html = '';
    snapshots.forEach(function(snapshot) {
        const statusClass = getStatusClass(snapshot.status);
        const statusText = getStatusText(snapshot.status);
        
        html += `
            <tr>
                <td>${snapshot.instanceId || '-'}</td>
                <td>${snapshot.moduleName || '-'}</td>
                <td>${snapshot.groupName || '-'}</td>
                <td>${snapshot.instanceName || '-'}</td>
                <td><span class="status-badge ${statusClass}">${statusText}</span></td>
                <td>${formatTime(snapshot.lastPushTime)}</td>
                <td>
                    <div class="metrics-container">
                        ${snapshot.metrics || '-'}
                    </div>
                </td>
            </tr>
        `;
    });
    
    $tbody.html(html);
}

// 更新分页信息
function updatePagination(pagination) {
    const total = pagination.totalRows || 0;
    const offset = pagination.pageNo > 1 ? (pagination.pageNo - 1) * pagination.pageItems : 0;
    
    $('#paginationInfo').text(`共 ${total} 条记录，当前显示第 ${offset + 1} - ${Math.min(offset + pagination.pageItems, total)} 条`);
    $('#currentPageInfo').text(`第 ${currentPage} / ${Math.ceil(total / pagination.pageItems)} 页`);
    
    $('#prevPage').prop('disabled', currentPage <= 1);
    $('#nextPage').prop('disabled', total && (currentPage * pagination.pageItems) >= total);
}

// 获取状态样式类
function getStatusClass(status) {
    const statusMap = {
        'normal': 'status-normal',
        'warning': 'status-warning',
        'error': 'status-error',
        'offline': 'status-offline'
    };
    return statusMap[status] || '';
}

// 获取状态文本
function getStatusText(status) {
    const statusMap = {
        'normal': '正常',
        'warning': '警告',
        'error': '严重',
        'offline': '离线'
    };
    return statusMap[status] || status;
}

// 查看详情
function viewDetail(instanceCode) {
    window.location.href = `metric-snapshot-detail.html?instanceCode=${instanceCode}`;
}
