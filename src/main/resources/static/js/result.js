let taskId = '';
let tableStates = {};
let dataTables = {};
let resourceList = [];
let targetResourceCode = null;
let loadingToast = null;

$(document).ready(function() {
    taskId = CryptoUtils.getUrlParam('taskId');
    targetResourceCode = CryptoUtils.getUrlParam('resourceCode');
    
    loadTaskDetailAndResults();
});

function loadTaskDetailAndResults() {
    if (loadingToast) {
        loadingToast.dismiss();
    }
    loadingToast = Dialog.toast('加载中...', {intent: 'loading'});
    
    $.ajax({
        url: '/buquery/api/task/detail',
        method: 'GET',
        data: { taskId: taskId },
        success: function(response) {
            if (loadingToast) {
                loadingToast.dismiss();
                loadingToast = null;
            }
            if (response && response.code === 200 && response.data) {
                const task = response.data.task;
                if (task) {
                    $('#queryType').text(task.queryTypeName || '-');
                    $('#queryValue').text(task.queryValue || '-');
                    $('#queryTime').text(formatTime(task.createTime));
                }
                
                const commands = response.data.commands || [];
                resourceList = commands.map(function(cmd) {
                    return {
                        resourceCode: cmd.resourceCode,
                        resourceName: cmd.resourceName || cmd.resourceCode,
                        opId: cmd.opId,
                        status: cmd.status,
                        resultCount: cmd.resultCount
                    };
                });
                
                renderSidebar(resourceList);
                renderSections(resourceList);
                
                if (resourceList.length > 0) {
                    initAllTables(resourceList);
                    loadAllTableData();
                }
            }
        },
        error: function(error) {
            if (loadingToast) {
                loadingToast.dismiss();
                loadingToast = null;
            }
            console.error('加载任务详情失败:', error);
        }
    });
}

function renderSidebar(resources) {
    let html = '';
    let targetIndex = 0;
    
    if (targetResourceCode) {
        resources.forEach(function(resource, index) {
            if (resource.resourceCode === targetResourceCode) {
                targetIndex = index;
            }
        });
    }
    
    resources.forEach(function(resource, index) {
        const activeClass = index === targetIndex ? ' active' : '';
        html += '<div class="fh-nav-item' + activeClass + '" data-tab="res-' + index + '">' + 
                (resource.resourceName || resource.resourceCode) + 
                ' <span class="result-count">(' + (resource.resultCount || 0) + ')</span></div>';
    });
    $('#resultSidebar').html(html);
    
    bindNavEvents();
    
    if (targetResourceCode && targetIndex > 0) {
        setTimeout(function() {
            scrollToResource(targetIndex);
        }, 300);
    }
}

function scrollToResource(index) {
    const $section = $('#res-' + index + '-section');
    if ($section.length > 0) {
        $section[0].scrollIntoView({ behavior: 'smooth', block: 'start' });
    }
}

function renderSections(resources) {
    let html = '';
    resources.forEach(function(resource, index) {
        html += '<div class="fh-result-section" id="res-' + index + '-section">';
        html += '<h3 class="fh-section-title">' + (resource.resourceName || resource.resourceCode) + '</h3>';
        html += '<div class="fh-table-wrapper">';
        html += '<table id="res-' + index + '-table" class="dataTable fh-table fh-table-striped fh-table-hover" width="100%">';
        html += '<thead><tr id="res-' + index + '-thead"></tr></thead>';
        html += '<tbody id="res-' + index + '-tbody"></tbody>';
        html += '</table>';
        html += '</div>';
        html += '<div id="res-' + index + '-pagination"></div>';
        html += '</div>';
    });
    $('#resultContent').html(html);
}

function initAllTables(resources) {
    resources.forEach(function(resource, index) {
        const tab = 'res-' + index;
        tableStates[tab] = {
            pageNo: 1,
            pageSize: 10,
            totalRows: 0,
            resourceCode: resource.resourceCode
        };
        
        const $thead = $('#' + tab + '-thead');
        $thead.append('<th>数据</th>');
        
        dataTables[tab] = $('#' + tab + '-table').DataTable({
            searching: false,
            ordering: false,
            info: false,
            paging: false,
            lengthChange: false,
            language: {
                emptyTable: '暂无数据'
            },
            columns: [
                { data: null, defaultContent: '-', className: 'text-center' }
            ],
            columnDefs: [
                {
                    targets: 0,
                    render: function(data, type, row) {
                        if (!data || Object.keys(data).length === 0) {
                            return '<div style="text-align: center; color: #909399; padding: 40px 0;">暂无数据</div>';
                        }
                        return JSON.stringify(data);
                    }
                }
            ]
        });
    });
}

function loadAllTableData() {
    Object.keys(dataTables).forEach(function(tab) {
        loadTableData(tab);
    });
}

function loadTableData(tab) {
    const state = tableStates[tab];
    console.log('loadTableData called for tab:', tab, 'resourceCode:', state.resourceCode);
    
    const $tableWrapper = $('#' + tab + '-section .fh-table-wrapper');
    $tableWrapper.addClass('fh-loading-active');
    
    $.ajax({
        url: '/buquery/api/result/data',
        method: 'GET',
        data: {
            taskId: taskId,
            resourceCode: state.resourceCode,
            pageNo: state.pageNo,
            pageItems: state.pageSize
        },
        success: function(response) {
            $tableWrapper.removeClass('fh-loading-active');
            console.log('API response for tab', tab, ':', response);
            if (response && response.code === 200 && response.data) {
                const fields = response.data.fields || [];
                const list = response.data.list || [];
                const total = response.data.total || 0;
                
                console.log('fields:', fields.length, 'list:', list.length, 'total:', total);
                
                state.totalRows = total;
                
                if (fields.length > 0 && list.length > 0) {
                    updateTableColumns(tab, fields);
                    dataTables[tab].clear();
                    dataTables[tab].rows.add(list);
                    dataTables[tab].draw();
                } else {
                    updateTableColumns(tab, []);
                    dataTables[tab].clear();
                    dataTables[tab].draw();
                }
                
                renderPagination(tab, total);
            } else {
                console.log('No data or error response');
                updateTableColumns(tab, []);
                dataTables[tab].clear();
                dataTables[tab].draw();
                renderPagination(tab, 0);
            }
        },
        error: function(error) {
            $tableWrapper.removeClass('fh-loading-active');
            console.error('加载数据错误:', error);
            updateTableColumns(tab, []);
            dataTables[tab].clear();
            dataTables[tab].draw();
            renderPagination(tab, 0);
        }
    });
}

function updateTableColumns(tab, fields) {
    const table = dataTables[tab];
    if (!table) return;
    
    table.clear().destroy();
    
    const $thead = $('#' + tab + '-thead');
    $thead.empty();
    
    if (!fields || fields.length === 0) {
        $thead.append('<th style="text-align: center;">暂无数据</th>');
        dataTables[tab] = $('#' + tab + '-table').DataTable({
            searching: false,
            ordering: false,
            info: false,
            paging: false,
            lengthChange: false,
            language: {
                emptyTable: '暂无数据'
            },
            columns: [{ data: null, defaultContent: '' }],
            columnDefs: [
                {
                    targets: 0,
                    render: function() {
                        return '<div style="text-align: center; color: #909399; padding: 40px 0;">暂无数据</div>';
                    }
                }
            ]
        });
        return;
    }
    
    let columns = [];
    fields.forEach(function(field, index) {
        $thead.append('<th>' + (field.showFieldName || field.fieldNameCn || field.fieldNameEn) + '</th>');
        columns.push({ 
            data: function(row, type, set, meta) {
                var fieldName = field.fieldNameEn;
                var value = row[fieldName];
                if (value === undefined) {
                    value = row[fieldName.toLowerCase()];
                }
                if (value === undefined) {
                    value = row[fieldName.toUpperCase()];
                }
                return value;
            }, 
            defaultContent: '-', 
            className: 'text-left',
            width: '150px',
            render: function(data, type, row) {
                if (data === null || data === undefined) return '-';
                if (typeof data === 'number' && data > 1000000000000) {
                    return formatTime(data);
                }
                if (type === 'display') {
                    const text = String(data);
                    return '<span class="cell-ellipsis" title="' + text + '">' + text + '</span>';
                }
                return data;
            }
        });
    });
    
    dataTables[tab] = $('#' + tab + '-table').DataTable({
        searching: false,
        ordering: false,
        info: false,
        paging: false,
        lengthChange: false,
        language: {
            emptyTable: '暂无数据'
        },
        columns: columns,
        columnDefs: [
            {
                targets: '_all',
                render: function(data, type, row) {
                    if (data === null || data === undefined) return '-';
                    if (typeof data === 'number' && data > 1000000000000) {
                        return formatTime(data);
                    }
                    return data;
                }
            }
        ]
    });
}

function renderPagination(tab, totalRows) {
    const state = tableStates[tab];
    const paginationId = 'pg' + tab.replace('res-', '');
    let $pagination = $('#' + paginationId);
    
    if ($pagination.length === 0) {
        $('#' + tab + '-pagination').attr('id', paginationId);
        $pagination = $('#' + paginationId);
    }
    $pagination.empty();
    
    if (totalRows === 0) {
        return;
    }
    
    $pagination.pagination({
        totalrows: totalRows,
        pagesize: state.pageSize,
        pageno: state.pageNo,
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
            state.pageNo = pageno;
            state.pageSize = pagesize;
            loadTableData(tab);
        }
    });
}

function bindNavEvents() {
    $('.fh-nav-item').click(function() {
        const tab = $(this).data('tab');
        $('.fh-nav-item').removeClass('active');
        $(this).addClass('active');
        
        $('#' + tab + '-section')[0].scrollIntoView({ behavior: 'smooth', block: 'start' });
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
