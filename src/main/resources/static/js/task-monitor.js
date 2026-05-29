let taskCurrentPage = 1;
let commandCurrentPage = 1;
const pageSize = 10;
let taskDataTable = null;
let commandDataTable = null;
let refreshInterval = null;

$(document).ready(function() {
    loadResourceOptions();
    initTaskTable();
    initCommandTable();
    initTabs();
    
    $('#taskFilterBtn').click(function() {
        taskCurrentPage = 1;
        loadTaskList();
    });
    
    $('#refreshTaskBtn').click(function() {
        loadTaskList();
    });
    
    $('#commandFilterBtn').click(function() {
        commandCurrentPage = 1;
        loadCommandList();
    });
    
    $('#refreshCommandBtn').click(function() {
        loadCommandList();
    });
    
    startAutoRefresh();
});

function initTabs() {
    $('.admin-tab').click(function() {
        const tab = $(this).data('tab');
        $('.admin-tab').removeClass('active');
        $(this).addClass('active');
        $('.admin-tab-content').removeClass('active');
        $('#' + tab + 'Tab').addClass('active');
    });
}

function loadResourceOptions() {
    $.ajax({
        url: '/buquery/api/resource/list',
        method: 'GET',
        data: { pageNo: 1, pageSize: 1000 },
        success: function(response) {
            if (response && response.code === 200 && response.data) {
                const resources = response.data.list || [];
                let options = '<option value="">全部</option>';
                resources.forEach(function(resource) {
                    options += '<option value="' + resource.resourceCode + '">' + resource.resourceName + '</option>';
                });
                $('#commandResourceFilter').html(options);
            }
        }
    });
}

function initTaskTable() {
    taskDataTable = $('#taskMonitorTable').DataTable({
        searching: false,
        ordering: false,
        info: false,
        paging: false,
        lengthChange: false,
        language: {
            emptyTable: '暂无数据'
        },
        columns: [
            { data: 'id' },
            { data: 'queryContent' },
            { data: 'status' },
            { data: 'progress' },
            { data: 'createTime' },
            { data: 'id' }
        ],
        columnDefs: [
            {
                targets: 0,
                render: function(data) {
                    return data || '-';
                }
            },
            {
                targets: 1,
                render: function(data, type, row) {
                    return row.queryValue || '-';
                }
            },
            {
                targets: 2,
                render: function(data) {
                    const statusMap = {
                        'pending': '<span class="status-badge status-pending">待执行</span>',
                        'running': '<span class="status-badge status-processing">执行中</span>',
                        'completed': '<span class="status-badge status-success">已完成</span>',
                        'failed': '<span class="status-badge status-failed">失败</span>'
                    };
                    return statusMap[data] || data;
                }
            },
            {
                targets: 3,
                render: function(data, type, row) {
                    const total = row.totalCommands || 0;
                    const completed = row.completedCommands || 0;
                    const percentage = total > 0 ? Math.round((completed / total) * 100) : 0;
                    return '<div class="progress-wrapper">' +
                        '<div class="progress-bar">' +
                        '<div class="progress-fill" style="width: ' + percentage + '%"></div>' +
                        '</div>' +
                        '<span class="progress-text">' + completed + '/' + total + ' (' + percentage + '%)</span>' +
                        '</div>';
                }
            },
            {
                targets: 4,
                render: function(data) {
                    return formatTime(data);
                }
            },
            {
                targets: 5,
                render: function(data, type, row) {
                    let btns = '<div class="action-btns">';
                    if (row.status === 'running') {
                        btns += '<button class="btn btn-sm btn-warning" onclick="stopTask(\'' + data + '\')">停止</button>';
                    }
                    if (row.status === 'failed') {
                        btns += '<button class="btn btn-sm btn-primary" onclick="retryTask(\'' + data + '\')">重试</button>';
                    }
                    btns += '<button class="btn btn-sm btn-default" onclick="viewTaskDetail(\'' + data + '\')">详情</button>';
                    btns += '</div>';
                    return btns;
                }
            }
        ]
    });
    
    loadTaskList();
}

function initCommandTable() {
    commandDataTable = $('#commandMonitorTable').DataTable({
        searching: false,
        ordering: false,
        info: false,
        paging: false,
        lengthChange: false,
        language: {
            emptyTable: '暂无数据'
        },
        columns: [
            { data: 'id' },
            { data: 'taskId' },
            { data: 'resourceCode' },
            { data: 'status' },
            { data: 'resultCount' },
            { data: 'executeTime' },
            { data: 'id' }
        ],
        columnDefs: [
            {
                targets: 0,
                render: function(data) {
                    return data || '-';
                }
            },
            {
                targets: 1,
                render: function(data) {
                    return data || '-';
                }
            },
            {
                targets: 2,
                render: function(data) {
                    return data || '-';
                }
            },
            {
                targets: 3,
                render: function(data) {
                    const statusMap = {
                        'pending': '<span class="status-badge status-pending">待执行</span>',
                        'running': '<span class="status-badge status-processing">执行中</span>',
                        'success': '<span class="status-badge status-success">成功</span>',
                        'failed': '<span class="status-badge status-failed">失败</span>'
                    };
                    return statusMap[data] || data;
                }
            },
            {
                targets: 4,
                render: function(data) {
                    return data !== null ? data : '-';
                }
            },
            {
                targets: 5,
                render: function(data) {
                    return formatTime(data);
                }
            },
            {
                targets: 6,
                render: function(data, type, row) {
                    let btns = '<div class="action-btns">';
                    if (row.status === 'failed') {
                        btns += '<button class="btn btn-sm btn-primary" onclick="retryCommand(\'' + data + '\')">重试</button>';
                    }
                    btns += '<button class="btn btn-sm btn-default" onclick="viewCommandDetail(\'' + data + '\')">详情</button>';
                    btns += '</div>';
                    return btns;
                }
            }
        ]
    });
    
    loadCommandList();
}

function loadTaskList() {
    const params = {
        pageNo: taskCurrentPage,
        pageSize: pageSize
    };
    
    const status = $('#taskStatusFilter').val();
    if (status) {
        params.status = status;
    }
    
    $.ajax({
        url: '/buquery/api/task/monitor/list',
        method: 'GET',
        data: params,
        success: function(response) {
            if (response && response.code === 200 && response.data) {
                const data = response.data.list || [];
                taskDataTable.clear();
                taskDataTable.rows.add(data);
                taskDataTable.draw();
                renderTaskPagination(response.data.page);
            } else {
                taskDataTable.clear();
                taskDataTable.draw();
            }
        },
        error: function(error) {
            console.error('加载任务列表失败:', error);
        }
    });
}

function loadCommandList() {
    const params = {
        pageNo: commandCurrentPage,
        pageSize: pageSize
    };
    
    const status = $('#commandStatusFilter').val();
    const resourceCode = $('#commandResourceFilter').val();
    
    if (status) {
        params.status = status;
    }
    if (resourceCode) {
        params.resourceCode = resourceCode;
    }
    
    $.ajax({
        url: '/buquery/api/command/monitor/list',
        method: 'GET',
        data: params,
        success: function(response) {
            if (response && response.code === 200 && response.data) {
                const data = response.data.list || [];
                commandDataTable.clear();
                commandDataTable.rows.add(data);
                commandDataTable.draw();
                renderCommandPagination(response.data.page);
            } else {
                commandDataTable.clear();
                commandDataTable.draw();
            }
        },
        error: function(error) {
            console.error('加载指令列表失败:', error);
        }
    });
}

function stopTask(taskId) {
    Dialog.confirm('确定要停止该任务吗？', function() {
        $.ajax({
            url: '/buquery/api/task/stop',
            method: 'POST',
            data: { taskId: taskId },
            success: function(response) {
                if (response && response.code === 200) {
                    Dialog.toast('任务已停止', { type: 'success' });
                    loadTaskList();
                } else {
                    Dialog.toast('停止失败：' + (response.msg || '未知错误'), { type: 'error' });
                }
            },
            error: function(error) {
                console.error('停止任务失败:', error);
                Dialog.toast('停止失败', { type: 'error' });
            }
        });
    }, null, { title: '停止确认' });
}

function retryTask(taskId) {
    Dialog.confirm('确定要重试该任务吗？', function() {
        $.ajax({
            url: '/buquery/api/task/retry',
            method: 'POST',
            data: { taskId: taskId },
            success: function(response) {
                if (response && response.code === 200) {
                    Dialog.toast('任务已重新执行', { type: 'success' });
                    loadTaskList();
                } else {
                    Dialog.toast('重试失败：' + (response.msg || '未知错误'), { type: 'error' });
                }
            },
            error: function(error) {
                console.error('重试任务失败:', error);
                Dialog.toast('重试失败', { type: 'error' });
            }
        });
    }, null, { title: '重试确认' });
}

function retryCommand(commandId) {
    Dialog.confirm('确定要重试该指令吗？', function() {
        $.ajax({
            url: '/buquery/api/command/retry',
            method: 'POST',
            data: { commandId: commandId },
            success: function(response) {
                if (response && response.code === 200) {
                    Dialog.toast('指令已重新执行', { type: 'success' });
                    loadCommandList();
                } else {
                    Dialog.toast('重试失败：' + (response.msg || '未知错误'), { type: 'error' });
                }
            },
            error: function(error) {
                console.error('重试指令失败:', error);
                Dialog.toast('重试失败', { type: 'error' });
            }
        });
    }, null, { title: '重试确认' });
}

function viewTaskDetail(taskId) {
    var encryptedParams = CryptoUtils.encryptUrlParams({ taskId: taskId });
    window.open('result.html?' + encryptedParams, '_blank');
}

function viewCommandDetail(commandId) {
    Dialog.open({
        title: '指令详情',
        content: '<div class="detail-container"><div class="loading">加载中...</div></div>',
        width: 600,
        modal: true,
        onShow: function() {
            $.ajax({
                url: '/buquery/api/command/detail',
                method: 'GET',
                data: { commandId: commandId },
                success: function(response) {
                    if (response && response.code === 200 && response.data) {
                        const detail = response.data;
                        let html = '<div class="detail-container">' +
                            '<div class="detail-row"><span class="detail-label">指令ID：</span><span>' + (detail.id || '-') + '</span></div>' +
                            '<div class="detail-row"><span class="detail-label">任务ID：</span><span>' + (detail.taskId || '-') + '</span></div>' +
                            '<div class="detail-row"><span class="detail-label">资源编码：</span><span>' + (detail.resourceCode || '-') + '</span></div>' +
                            '<div class="detail-row"><span class="detail-label">状态：</span><span>' + getStatusText(detail.status) + '</span></div>' +
                            '<div class="detail-row"><span class="detail-label">结果数量：</span><span>' + (detail.resultCount || 0) + '</span></div>' +
                            '<div class="detail-row"><span class="detail-label">执行时间：</span><span>' + formatTime(detail.executeTime) + '</span></div>' +
                            '<div class="detail-row"><span class="detail-label">错误信息：</span><span>' + (detail.errorMessage || '-') + '</span></div>' +
                            '</div>';
                        Dialog.get().content(html);
                    }
                }
            });
        }
    });
}

function getStatusText(status) {
    const statusMap = {
        'pending': '待执行',
        'running': '执行中',
        'success': '成功',
        'failed': '失败'
    };
    return statusMap[status] || status;
}

function startAutoRefresh() {
    refreshInterval = setInterval(function() {
        if ($('.admin-tab.active').data('tab') === 'task') {
            loadTaskList();
        } else {
            loadCommandList();
        }
    }, 30000);
}

function renderTaskPagination(page) {
    const $pagination = $('#task-monitor-pagination');
    $pagination.empty();
    
    if (!page || page.totalRows === 0) {
        return;
    }
    
    $pagination.pagination({
        totalrows: page.totalRows,
        pagesize: pageSize,
        pageno: taskCurrentPage,
        pageinfo: '共 #{totalrows} 条记录',
        firstlabel: '首页',
        prevlabel: '上一页',
        nextlabel: '下一页',
        lastlabel: '尾页',
        jumpable: true,
        showpagenos: true,
        mode: 'modern',
        callback: function(pageno) {
            taskCurrentPage = pageno;
            loadTaskList();
        }
    });
}

function renderCommandPagination(page) {
    const $pagination = $('#command-monitor-pagination');
    $pagination.empty();
    
    if (!page || page.totalRows === 0) {
        return;
    }
    
    $pagination.pagination({
        totalrows: page.totalRows,
        pagesize: pageSize,
        pageno: commandCurrentPage,
        pageinfo: '共 #{totalrows} 条记录',
        firstlabel: '首页',
        prevlabel: '上一页',
        nextlabel: '下一页',
        lastlabel: '尾页',
        jumpable: true,
        showpagenos: true,
        mode: 'modern',
        callback: function(pageno) {
            commandCurrentPage = pageno;
            loadCommandList();
        }
    });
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

$(window).on('beforeunload', function() {
    if (refreshInterval) {
        clearInterval(refreshInterval);
    }
});
