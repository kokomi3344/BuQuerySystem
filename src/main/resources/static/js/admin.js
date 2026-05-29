let currentPage = 'resource';
let currentDataTables = {};
let thirdCategories = [];
let resourcePageState = {
    pageNo: 1,
    pageSize: 10,
    total: 0,
    keyword: ''
};
let resourceParamPageState = {
    pageNo: 1,
    pageSize: 10,
    total: 0,
    resourceCode: ''
};
let resourceBusinessPageState = {
    pageNo: 1,
    pageSize: 10,
    total: 0,
    resourceCode: ''
};
let businessPageState = {
    pageNo: 1,
    pageSize: 10,
    total: 0,
    keyword: ''
};
let metadataPageState = {
    pageNo: 1,
    pageSize: 10,
    total: 0,
    resourceCode: ''
};
let dictionaryPageState = {
    pageNo: 1,
    pageSize: 10,
    total: 0,
    keyword: ''
};
let taskPageState = {
    pageNo: 1,
    pageSize: 10,
    total: 0
};

let businessMap = {};
let resourceMap = {};

$(document).ready(function() {
    bindMenuEvents();
    loadPage('resource');
});

function bindMenuEvents() {
    $('.admin-tab-item').click(function() {
        const page = $(this).data('page');
        $('.admin-tab-item').removeClass('active');
        $(this).addClass('active');
        loadPage(page);
    });
}

function loadPage(page) {
    currentPage = page;
    
    switch(page) {
        case 'resource':
            loadResourcePage();
            break;
        // case 'resource-param':
        //     loadResourceParamPage();
        //     break;
        case 'resource-business':
            loadResourceBusinessPage();
            break;
        case 'business':
            loadBusinessPage();
            break;
        case 'metadata':
            loadMetadataPage();
            break;
        case 'dictionary':
            loadDictionaryPage();
            break;
        case 'task':
            loadTaskPage();
            break;
    }
}

function showModal(title, html, onConfirm, confirmText) {
    const modalHtml = `
        <div class="admin-modal-overlay" onclick="handleModalOverlayClick(event)">
            <div class="admin-modal" onclick="event.stopPropagation()" onmousedown="event.stopPropagation()">
                <div class="admin-modal-header">
                    <h3 class="admin-modal-title">${title}</h3>
                    <div style="display:flex;align-items:center;gap:8px;">
                        <span style="font-size:12px;color:#909399;">
                            <span style="color:#F56C6C;">*</span> 为必填项
                        </span>
                        <button class="admin-modal-close" onclick="hideModal()">×</button>
                    </div>
                </div>
                <div class="admin-modal-body">
                    ${html}
                </div>
                <div class="admin-modal-footer">
                    <button class="admin-btn admin-btn-outline" onclick="hideModal()">取消</button>
                    <button class="admin-btn admin-btn-primary" id="modalConfirmBtn">${confirmText || '确定'}</button>
                </div>
            </div>
        </div>
    `;
    $('#modalContainer').html(modalHtml);
    
    // 监听 modal-body 内的 mousedown 事件，手动关闭所有 select2 下拉框
    $('.admin-modal-body').on('mousedown', function(e) {
        if (!$(e.target).closest('.select2-container').length && !$(e.target).closest('.select2-dropdown').length) {
            $('.admin-modal-body select').each(function() {
                if ($(this).hasClass('select2-hidden-accessible')) {
                    $(this).select2('close');
                }
            });
        }
    });
    
    if (onConfirm) {
        $('#modalConfirmBtn').click(onConfirm);
    }
}

function handleModalOverlayClick(event) {
    console.log('handleModalOverlayClick called, event target:', event.target);
    console.log('event target class:', $(event.target).attr('class'));
    hideModal();
}

function hideModal() {
    $('#modalContainer').html('');
}

function loadResourcePage() {
    const html = `
        <div class="admin-card">
            <div class="admin-card-header">
                <span class="admin-card-title">资源列表</span>
                <button class="admin-btn admin-btn-primary" onclick="openResourceEdit()">新增资源</button>
            </div>
            <div class="admin-search-box">
                <input type="text" id="resourceKeyword" class="admin-search-input" placeholder="搜索资源名称或编码">
                <button class="admin-btn admin-btn-primary" onclick="searchResources()">搜索</button>
            </div>
            <div class="admin-table-wrapper">
                <table class="admin-table" id="resourceTable">
                    <thead>
                        <tr>
                            <th>资源编码</th>
                            <th>资源名称</th>
                            <th>接口地址</th>
                            <th>结果表名</th>
                            <th>状态</th>
                            <th>创建时间</th>
                            <th>操作</th>
                        </tr>
                    </thead>
                    <tbody></tbody>
                </table>
            </div>
            <div id="resource-pagination" class="admin-pagination"></div>
        </div>
    `;
    $('#adminContent').html(html);
    loadResourceList();
}

function loadResourceList() {
    const keyword = $('#resourceKeyword').val();
    resourcePageState.keyword = keyword;
    
    $.ajax({
        url: '/buquery/api/admin/resource/list',
        method: 'GET',
        data: { 
            keyword: keyword,
            pageNo: resourcePageState.pageNo,
            pageItems: resourcePageState.pageSize
        },
        success: function(response) {
            if (response && response.code === 200 && response.data) {
                const list = response.data.list || [];
                const total = response.data.total || 0;
                resourcePageState.total = total;
                renderResourceTable(list);
                renderResourcePagination();
            }
        },
        error: function(error) {
            console.error('加载资源列表失败:', error);
        }
    });
}

function renderResourceTable(data) {
    const tbody = $('#resourceTable tbody');
    if (!data || data.length === 0) {
        tbody.html('<tr><td colspan="7" class="admin-empty">暂无数据</td></tr>');
        return;
    }
    
    let html = '';
    data.forEach(function(item) {
        const statusSwitch = '<div class="admin-switch">' +
            '<input type="checkbox" id="status-switch-' + item.resourceCode + '" class="admin-switch-input" ' + 
            (item.status === 1 ? 'checked' : '') + 
            ' onchange="toggleResourceStatus(\'' + item.resourceCode + '\', this.checked ? 1 : 0)">' +
            '<label for="status-switch-' + item.resourceCode + '" class="admin-switch-label"></label>' +
            '</div>';
        
        html += '<tr>';
        html += '<td class="cell-ellipsis" title="' + (item.resourceCode || '') + '">' + (item.resourceCode || '') + '</td>';
        html += '<td class="cell-ellipsis" title="' + (item.resourceName || '') + '">' + (item.resourceName || '') + '</td>';
        html += '<td class="cell-ellipsis" title="' + (item.apiUrl || '') + '">' + (item.apiUrl || '') + '</td>';
        html += '<td class="cell-ellipsis" title="' + (item.resultTable || '') + '">' + (item.resultTable || '') + '</td>';
        html += '<td>' + statusSwitch + '</td>';
        html += '<td>' + formatTime(item.createTime) + '</td>';
        html += '<td class="col-actions">';
        html += '<button class="admin-btn admin-btn-sm admin-btn-default" onclick="viewResource(\'' + item.resourceCode + '\')" title="查看">查看</button> ';
        html += '<button class="admin-btn admin-btn-sm admin-btn-outline" onclick="openResourceEdit(\'' + item.resourceCode + '\')">编辑</button> ';
        html += '<button class="admin-btn admin-btn-sm admin-btn-danger" onclick="deleteResource(\'' + item.resourceCode + '\', \'' + (item.id || '') + '\')">删除</button>';
        html += '</td>';
        html += '</tr>';
    });
    tbody.html(html);
}

function searchResources() {
    resourcePageState.pageNo = 1;
    loadResourceList();
}

function renderResourcePagination() {
    const $pagination = $('#resource-pagination');
    $pagination.empty();
    
    if (resourcePageState.total === 0) {
        return;
    }
    
    const paginationId = 'pg_resource';
    $pagination.attr('id', paginationId);
    
    $('#' + paginationId).pagination({
        totalrows: resourcePageState.total,
        pagesize: resourcePageState.pageSize,
        pageno: resourcePageState.pageNo,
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
            resourcePageState.pageNo = pageno;
            resourcePageState.pageSize = pagesize;
            loadResourceList();
        }
    });
}

function showResourceModal(resourceCode) {
    let title = resourceCode ? '编辑资源' : '新增资源';
    let html = `
        <div class="admin-form-item">
            <label class="admin-form-label required">资源编码</label>
            <input type="text" id="resourceCodeInput" class="admin-form-input" placeholder="如：interface1">
        </div>
        <div class="admin-form-item">
            <label class="admin-form-label required">资源名称</label>
            <input type="text" id="resourceName" class="admin-form-input" placeholder="如：接口 1">
        </div>
        <div class="admin-form-item">
            <label class="admin-form-label required">接口地址</label>
            <input type="text" id="apiUrl" class="admin-form-input" placeholder="如：http://xxx/buquery/api/query">
        </div>
        <div class="admin-form-item">
            <label class="admin-form-label">请求方法</label>
            <select id="apiMethod" class="admin-form-select">
                <option value="POST">POST</option>
                <option value="GET">GET</option>
            </select>
        </div>
        <div class="admin-form-item">
            <label class="admin-form-label">结果表名</label>
            <input type="text" id="resultTable" class="admin-form-input" placeholder="如：result_interface1">
        </div>
        <div class="admin-form-item">
            <label class="admin-form-label">接口备注</label>
            <textarea id="apiRemark" class="admin-form-textarea" placeholder="接口说明"></textarea>
        </div>
        <div class="admin-form-item">
            <label class="admin-form-label">是否需要 Schema</label>
            <select id="needSchema" class="admin-form-select">
                <option value="1">是</option>
                <option value="0">否</option>
            </select>
        </div>
        <div class="admin-form-item">
            <label class="admin-form-label">排序</label>
            <input type="number" id="sortOrder" class="admin-form-input" value="0">
        </div>
    `;
    
    showModal(title, html, function() {
        saveResource(resourceCode);
    });
    
    if (resourceCode) {
        loadResourceDetail(resourceCode);
    }
}

function loadResourceDetail(resourceCode) {
    $.ajax({
        url: '/buquery/api/admin/resource/detail',
        method: 'GET',
        data: { resourceCode: resourceCode },
        success: function(response) {
            if (response && response.code === 200 && response.data) {
                const data = response.data;
                $('#resourceCodeInput').val(data.resourceCode);
                $('#resourceName').val(data.resourceName);
                $('#apiUrl').val(data.apiUrl);
                $('#apiMethod').val(data.apiMethod);
                $('#resultTable').val(data.resultTable);
                $('#apiRemark').val(data.apiRemark);
                $('#needSchema').val(data.needSchema != null ? data.needSchema : 1);
                $('#sortOrder').val(data.sortOrder);
            }
        }
    });
}

function saveResource(resourceCode) {
    const data = {
        resourceCode: $('#resourceCodeInput').val(),
        resourceName: $('#resourceName').val(),
        apiUrl: $('#apiUrl').val(),
        apiMethod: $('#apiMethod').val(),
        resultTable: $('#resultTable').val(),
        apiRemark: $('#apiRemark').val(),
        needSchema: parseInt($('#needSchema').val()),
        sortOrder: parseInt($('#sortOrder').val()) || 0,
        status: 1
    };
    
    const url = resourceCode ? '/buquery/api/admin/resource/update' : '/buquery/api/admin/resource/create';
    
    $.ajax({
        url: url,
        method: 'POST',
        contentType: 'application/json',
        data: JSON.stringify(data),
        success: function(response) {
            if (response && response.code === 200) {
                Dialog.toast('保存成功', {type: 'success'});
                hideModal();
                loadResourceList();
            } else {
                Dialog.toast('保存失败：' + (response.message || '未知错误'), {type: 'error'});
            }
        },
        error: function(error) {
            console.error('保存资源失败:', error);
            Dialog.toast('保存失败', {type: 'error'});
        }
    });
}

function editResource(resourceCode) {
    openResourceEdit(resourceCode);
}

function viewResource(resourceCode) {
    var encryptedParams = CryptoUtils.encryptUrlParams({ resourceCode: resourceCode, view: 'true' });
    window.open('resource-edit.html?' + encryptedParams, '_blank');
}

function openResourceEdit(resourceCode) {
    if (resourceCode) {
        var encryptedParams = CryptoUtils.encryptUrlParams({ resourceCode: resourceCode });
        window.open('resource-edit.html?' + encryptedParams, '_blank');
    } else {
        window.open('resource-edit.html', '_blank');
    }
}

function toggleResourceStatus(resourceCode, status) {
    $.ajax({
        url: '/buquery/api/admin/resource/updateStatus',
        method: 'POST',
        contentType: 'application/json',
        data: JSON.stringify({ resourceCode: resourceCode, status: status }),
        success: function(response) {
            if (response && response.code === 200) {
                Dialog.toast('状态更新成功', {type: 'success'});
                loadResourceList();
            }
        }
    });
}

function deleteResource(resourceCode, resourceId) {
    Dialog.confirm('确定要删除该资源吗？', function() {
        $.ajax({
            url: '/buquery/api/admin/resource/delete',
            method: 'POST',
            contentType: 'application/json',
            data: JSON.stringify({ 
                resourceCode: resourceCode,
                id: resourceId
            }),
            success: function(response) {
                if (response && response.code === 200) {
                    Dialog.toast('删除成功', {type: 'success'});
                    loadResourceList();
                } else {
                    Dialog.toast('删除失败：' + (response.message || '未知错误'), {type: 'error'});
                }
            }
        });
    });
}

/*
function loadResourceParamPage() {
    const html = `
        <div class="admin-card">
            <div class="admin-card-header">
                <span class="admin-card-title">资源参数列表</span>
                <button class="admin-btn admin-btn-primary" onclick="showResourceParamModal()">新增参数</button>
            </div>
            <div class="admin-toolbar">
                <select id="paramResourceSelect" class="admin-form-select" style="width:200px;" onchange="loadResourceParamList()">
                    <option value="">请选择资源</option>
                </select>
            </div>
            <div class="admin-table-wrapper">
                <table class="admin-table" id="resourceParamTable">
                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>资源编码</th>
                            <th>查询类型</th>
                            <th>API 查询类型</th>
                            <th>创建时间</th>
                            <th>更新时间</th>
                            <th>操作</th>
                        </tr>
                    </thead>
                    <tbody></tbody>
                </table>
            </div>
            <div id="resource-param-pagination" class="admin-pagination"></div>
        </div>
    `;
    $('#adminContent').html(html);
    loadResourceSelect('paramResourceSelect');
}
*/

function loadResourceSelect(selectId, callback) {
    $.ajax({
        url: '/buquery/api/resource/list',
        method: 'GET',
        success: function(response) {
            if (response && response.code === 200 && response.data) {
                let options = '<option value="">请选择资源</option>';
                response.data.forEach(function(item) {
                    options += '<option value="' + item.resourceCode + '">' + item.resourceName + '</option>';
                });
                $('#' + selectId).html(options);
                if (callback) {
                    callback();
                }
            }
        }
    });
}

function loadResourceParamList() {
    const resourceCode = $('#paramResourceSelect').val();
    resourceParamPageState.resourceCode = resourceCode;
    
    $.ajax({
        url: '/buquery/api/admin/resource-param/list',
        method: 'GET',
        data: { 
            resourceCode: resourceCode,
            pageNo: resourceParamPageState.pageNo,
            pageItems: resourceParamPageState.pageSize
        },
        success: function(response) {
            if (response && response.code === 200 && response.data) {
                const list = response.data.list || [];
                const total = response.data.total || 0;
                resourceParamPageState.total = total;
                renderResourceParamTable(list);
                renderPagination(resourceParamPageState, loadResourceParamList, '#resource-param-pagination');
            }
        }
    });
}

/*
function loadResourceParamPage() {
    const html = `
        <div class="admin-card">
            <div class="admin-card-header">
                <span class="admin-card-title">资源参数列表</span>
                <button class="admin-btn admin-btn-primary" onclick="showResourceParamModal()">新增参数</button>
            </div>
            <div class="admin-toolbar">
                <select id="paramResourceSelect" class="admin-form-select" style="width:200px;" onchange="loadResourceParamList()">
                    <option value="">全部资源</option>
                </select>
                <button class="admin-btn admin-btn-primary" onclick="loadResourceParamList()">查询</button>
            </div>
            <div class="admin-table-wrapper">
                <table class="admin-table" id="resourceParamTable">
                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>资源编码</th>
                            <th>查询类型</th>
                            <th>API 查询类型</th>
                            <th>创建时间</th>
                            <th>更新时间</th>
                            <th>操作</th>
                        </tr>
                    </thead>
                    <tbody></tbody>
                </table>
            </div>
            <div id="resource-param-pagination" class="admin-pagination"></div>
        </div>
    `;
    $('#adminContent').html(html);
    loadResourceSelect('paramResourceSelect');
    loadResourceParamList();
}

function renderResourceParamTable(data) {
    const tbody = $('#resourceParamTable tbody');
    if (!data || data.length === 0) {
        tbody.html('<tr><td colspan="7" class="admin-empty">暂无数据</td></tr>');
        return;
    }
    
    let html = '';
    data.forEach(function(item) {
        html += '<tr>';
        html += '<td>' + (item.id || '') + '</td>';
        html += '<td class="cell-ellipsis" title="' + (item.resourceCode || '') + '">' + (item.resourceCode || '') + '</td>';
        html += '<td class="cell-ellipsis" title="' + (item.queryType || '') + '">' + (item.queryType || '') + '</td>';
        html += '<td class="cell-ellipsis" title="' + (item.apiQueryType || '') + '">' + (item.apiQueryType || '') + '</td>';
        html += '<td>' + formatTime(item.createTime) + '</td>';
        html += '<td>' + formatTime(item.updateTime) + '</td>';
        html += '<td class="col-actions">';
        html += '<button class="admin-btn admin-btn-sm admin-btn-outline" onclick="editResourceParam(' + item.id + ')">编辑</button> ';
        html += '<button class="admin-btn admin-btn-sm admin-btn-danger" onclick="deleteResourceParam(' + item.id + ')">删除</button>';
        html += '</td>';
        html += '</tr>';
    });
    tbody.html(html);
}

function showResourceParamModal(id) {
    let title = id ? '编辑参数' : '新增参数';
    const resourceCode = $('#paramResourceSelect').val();
    
    let html = `
        <div class="admin-form-item">
            <label class="admin-form-label required">资源</label>
            <select id="paramResourceCode" class="admin-form-select">
                <option value="">请选择资源</option>
            </select>
        </div>
        <div class="admin-form-item">
            <label class="admin-form-label required">查询类型</label>
            <input type="text" id="queryType" class="admin-form-input" placeholder="如：mobile">
        </div>
        <div class="admin-form-item">
            <label class="admin-form-label required">后台参数名</label>
            <input type="text" id="apiQueryType" class="admin-form-input" placeholder="如：sein">
        </div>
    `;
    
    showModal(title, html, function() {
        saveResourceParam(id);
    });
    
    loadResourceSelect('paramResourceCode', function() {
        if (id) {
            loadResourceParamDetail(id);
        } else if (resourceCode) {
            $('#paramResourceCode').val(resourceCode);
        }
    });
}

function loadResourceParamDetail(id) {
    $.ajax({
        url: '/buquery/api/admin/resource-param/detail',
        method: 'GET',
        data: { id: id },
        success: function(response) {
            if (response && response.code === 200 && response.data) {
                const data = response.data;
                $('#paramResourceCode').val(data.resourceCode);
                $('#queryType').val(data.queryType);
                $('#apiQueryType').val(data.apiQueryType);
            }
        }
    });
}

function saveResourceParam(id) {
    const now = Math.floor(Date.now() / 1000);
    const data = {
        resourceCode: $('#paramResourceCode').val(),
        queryType: $('#queryType').val(),
        apiQueryType: $('#apiQueryType').val(),
        createTime: now,
        updateTime: now
    };
    
    const url = id ? '/buquery/api/admin/resource-param/update' : '/buquery/api/admin/resource-param/create';
    if (id) {
        data.id = id;
    }
    
    $.ajax({
        url: url,
        method: 'POST',
        contentType: 'application/json',
        data: JSON.stringify(data),
        success: function(response) {
            if (response && response.code === 200) {
                Dialog.toast('保存成功', {type: 'success'});
                hideModal();
                loadResourceParamList();
            } else {
                Dialog.toast('保存失败：' + (response.message || '未知错误'), {type: 'error'});
            }
        },
        error: function(error) {
            console.error('保存参数失败:', error);
            Dialog.toast('保存失败', {type: 'error'});
        }
    });
}

function editResourceParam(id) {
    showResourceParamModal(id);
}

function deleteResourceParam(id) {
    Dialog.confirm('确定要删除该参数吗？', function() {
        $.ajax({
            url: '/buquery/api/admin/resource-param/delete',
            method: 'POST',
            contentType: 'application/json',
            data: JSON.stringify({ id: id }),
            success: function(response) {
                if (response && response.code === 200) {
                    Dialog.toast('删除成功', {type: 'success'});
                    loadResourceParamList();
                } else {
                    Dialog.toast('删除失败：' + (response.message || '未知错误'), {type: 'error'});
                }
            }
        });
    });
}
*/

function loadResourceBusinessPage() {
    const html = `
        <div class="admin-card">
            <div class="admin-card-header">
                <span class="admin-card-title">资源业务关系列表</span>
                <button class="admin-btn admin-btn-primary" onclick="showResourceBusinessModal()">新增关系</button>
            </div>
            <div class="admin-toolbar" style="display:flex;gap:10px;align-items:center;">
                <select id="rbResourceSelect" class="admin-form-select" style="width:200px;" onchange="loadResourceBusinessList(1)">
                    <option value="">全部</option>
                </select>
                <div style="position:relative;width:250px;">
                    <input type="text" id="rbBusinessFilterInput" class="admin-form-input" placeholder="请选择业务分类" readonly style="cursor:pointer;padding-right:30px;" onclick="toggleBusinessFilter()">
                    <span id="rbBusinessFilterClear" style="position:absolute;right:10px;top:50%;transform:translateY(-50%);color:#909399;font-size:14px;cursor:pointer;display:none;" onclick="clearBusinessFilter(event)" title="清空">✕</span>
                    <div id="rbBusinessFilterPanel" style="display:none;position:absolute;top:32px;left:0;z-index:1000;width:100%;background:#fff;border:1px solid #dcdfe6;border-radius:4px;box-shadow:0 2px 12px 0 rgba(0,0,0,0.1);padding:10px;">
                        <div style="margin-bottom:10px;">
                            <input type="text" id="rbFilterTreeSearch" placeholder="搜索业务分类..." style="width:100%;padding:5px 10px;border:1px solid #dcdfe6;border-radius:4px;">
                        </div>
                        <div style="border:1px solid #dcdfe6;border-radius:4px;padding:10px;max-height:300px;overflow-y:auto;">
                            <ul id="rbFilterTree" class="ztree"></ul>
                        </div>
                        <div style="margin-top:10px;display:flex;gap:10px;justify-content:flex-end;">
                            <button class="admin-btn admin-btn-sm" onclick="clearBusinessFilter()">清空</button>
                            <button class="admin-btn admin-btn-sm admin-btn-primary" onclick="applyBusinessFilter()">确定</button>
                        </div>
                    </div>
                </div>
            </div>
            <div class="admin-table-wrapper">
                <table class="admin-table" id="resourceBusinessTable">
                    <thead>
                        <tr>
                            <th>资源编码</th>
                            <th>资源名称</th>
                            <th>一级分类</th>
                            <th>二级分类</th>
                            <th>三级分类</th>
                            <th>创建时间</th>
                            <th>操作</th>
                        </tr>
                    </thead>
                    <tbody></tbody>
                </table>
            </div>
            <div id="resource-business-pagination" class="admin-pagination"></div>
        </div>
    `;
    $('#adminContent').html(html);
    loadResourceSelect('rbResourceSelect');
    initBusinessFilterTree();
    loadResourceBusinessList(1);
}

function loadResourceBusinessList(pageNo) {
    const resourceCode = $('#rbResourceSelect').val();
    
    if (pageNo) {
        resourceBusinessPageState.pageNo = pageNo;
    }
    $.ajax({
        url: '/buquery/api/admin/resource-business/list',
        method: 'GET',
        data: { 
            resourceCode: resourceCode || undefined,
            businessIds: rbSelectedBusinessIds.length > 0 ? rbSelectedBusinessIds.join(',') : undefined,
            pageNo: resourceBusinessPageState.pageNo,
            pageItems: resourceBusinessPageState.pageSize
        },
        success: function(response) {
            if (response && response.code === 200 && response.data) {
                const list = response.data.list || [];
                const total = response.data.total || 0;
                resourceBusinessPageState.total = total;
                renderResourceBusinessTable(list);
                renderResourceBusinessPagination();
            }
        }
    });
}

function renderResourceBusinessPagination() {
    const $pagination = $('#resource-business-pagination');
    $pagination.empty();
    
    if (resourceBusinessPageState.total === 0) {
        return;
    }
    
    const paginationId = 'pg_resource_business';
    $pagination.attr('id', paginationId);
    
    $('#' + paginationId).pagination({
        totalrows: resourceBusinessPageState.total,
        pagesize: resourceBusinessPageState.pageSize,
        pageno: resourceBusinessPageState.pageNo,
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
            resourceBusinessPageState.pageNo = pageno;
            resourceBusinessPageState.pageSize = pagesize;
            loadResourceBusinessList();
        }
    });
}

function renderResourceBusinessTable(data) {
    const tbody = $('#resourceBusinessTable tbody');
    if (!data || data.length === 0) {
        tbody.html('<tr><td colspan="7" class="admin-empty">暂无数据</td></tr>');
        return;
    }
    
    let html = '';
    data.forEach(function(item) {
        html += '<tr>';
        html += '<td class="cell-ellipsis" title="' + (item.resourceCode || '') + '">' + (item.resourceCode || '') + '</td>';
        html += '<td class="cell-ellipsis" title="' + (item.resourceName || '') + '">' + (item.resourceName || '') + '</td>';
        html += '<td class="cell-ellipsis" title="' + (item.businessFirstName || '') + '">' + (item.businessFirstName || '') + '</td>';
        html += '<td class="cell-ellipsis" title="' + (item.businessSecondName || '') + '">' + (item.businessSecondName || '') + '</td>';
        html += '<td class="cell-ellipsis" title="' + (item.businessThirdName || '') + '">' + (item.businessThirdName || '') + '</td>';
        html += '<td>' + formatTime(item.createTime) + '</td>';
        html += '<td class="col-actions">';
        html += '<button class="admin-btn admin-btn-sm admin-btn-danger" onclick="deleteResourceBusiness(' + item.id + ')">删除</button>';
        html += '</td>';
        html += '</tr>';
    });
    tbody.html(html);
}

function showResourceBusinessModal(id) {
    let title = id ? '编辑关系' : '新增关系';
    
    let html = `
        <div style="display:flex;flex-direction:column;gap:15px;">
            <!-- 上部：业务分类树 -->
            <div class="admin-form-item">
                <label class="admin-form-label required">业务分类</label>
                <div id="rbBusinessTreeContainer" style="border:1px solid #dcdfe6;border-radius:4px;padding:10px;max-height:300px;overflow-y:auto;">
                    <ul id="rbBusinessTree" class="ztree"></ul>
                </div>
            </div>
            
            <!-- 下部：资源列表 -->
            <div class="admin-form-item">
                <label class="admin-form-label">资源筛选</label>
                <div style="display:flex;gap:10px;align-items:center;margin-bottom:10px;">
                    <input type="text" id="rbResourceKeyword" class="admin-form-input" placeholder="请输入资源名称或编码" style="flex:1;min-width:200px;">
                    <button class="admin-btn admin-btn-primary" onclick="loadResourceBusinessTableData(1)">搜索</button>
                </div>
                <div class="fh-table-wrapper" style="max-height:400px;overflow-y:auto;">
                    <table id="rbResourceTable" class="dataTable fh-table fh-table-striped" width="100%">
                        <thead>
                            <tr>
                                <th style="width:50px;"><input type="checkbox" id="rbResourceSelectAll"></th>
                                <th style="width:180px;">资源编码</th>
                                <th style="width:180px;">资源名称</th>
                                <th>接口说明</th>
                            </tr>
                        </thead>
                        <tbody></tbody>
                    </table>
                </div>
                <div id="rbResourcePagination" class="admin-pagination" style="margin-top:10px;"></div>
            </div>
        </div>
    `;
    
    showModal(title, html, function() {
        saveResourceBusiness(id);
    });
    
    // 初始化业务树
    initBusinessTree();
    
    // 初始化资源表格
    initResourceBusinessTableEvents();
    loadResourceBusinessTableData(1);
    
    // 初始化全选事件
    setTimeout(function() {
        $('#rbResourceSelectAll').on('change', function() {
            const isChecked = $(this).prop('checked');
            $('#rbResourceTable tbody input[type="checkbox"]').prop('checked', isChecked);
        });
    }, 100);
}

const rbResourcePageState = {
    pageNo: 1,
    pageSize: 10,
    total: 0,
    keyword: '',
    selectedBusinessIds: [],
    queryTypes: []
};

let rbBusinessTreeObj = null;
let originalTreeData = null;

function initBusinessTree() {
    const setting = {
        check: {
            enable: true,
            chkStyle: "checkbox",
            radioType: "level"
        },
        data: {
            key: {
                name: "name",
                children: "children"
            }
        },
        view: {
            nameIsHTML: true,
            showLine: false,
            showIcon: false,
            dblClickExpand: false
        },
        callback: {
            onCheck: onBusinessTreeCheck,
            beforeClick: beforeTreeClick
        }
    };
    
    $.ajax({
        url: '/buquery/api/admin/business/tree',
        method: 'GET',
        success: function(response) {
            if (response && response.code === 200 && response.data) {
                originalTreeData = transformBusinessTree(response.data);
                rbBusinessTreeObj = $.fn.zTree.init($('#rbBusinessTree'), setting, originalTreeData);
                
                cacheBusinessMap(response.data);
                
                // 添加搜索功能
                addTreeSearch();
            }
        }
    });
}

function cacheBusinessMap(nodes) {
    if (!nodes || !Array.isArray(nodes)) return;
    
    nodes.forEach(function(node) {
        if (node.businessId && node.businessThird) {
            businessMap[node.businessId] = node.businessThird;
        }
        if (node.children && node.children.length > 0) {
            cacheBusinessMap(node.children);
        }
    });
}

/**
 * 添加树搜索功能
 */
function addTreeSearch() {
    const $treeContainer = $('#rbBusinessTree');
    const $existingSearch = $treeContainer.prev('.tree-search-box');
    
    if ($existingSearch.length > 0) {
        return;
    }
    
    const $searchBox = $('<div class="tree-search-box">' +
        '<input type="text" id="treeSearchInput" placeholder="搜索业务分类..." class="tree-search-input">' +
        '<button id="treeSearchBtn" class="tree-search-btn">搜索</button>' +
        '<button id="treeClearBtn" class="tree-clear-btn">清空</button>' +
        '</div>');
    
    $treeContainer.before($searchBox);
    
    $('#treeSearchBtn').on('click', function() {
        const keyword = $('#treeSearchInput').val().trim();
        searchTree(keyword);
    });
    
    $('#treeClearBtn').on('click', function() {
        $('#treeSearchInput').val('');
        searchTree('');
    });
    
    $('#treeSearchInput').on('keypress', function(e) {
        if (e.which === 13) {
            const keyword = $(this).val().trim();
            searchTree(keyword);
        }
    });
}

/**
 * 搜索树节点
 */
function searchTree(keyword) {
    if (!originalTreeData) {
        console.error('原始树数据不存在');
        return;
    }
    
    if (!keyword) {
        rbBusinessTreeObj = $.fn.zTree.init($('#rbBusinessTree'), getTreeSetting(), originalTreeData);
        return;
    }
    
    keyword = keyword.toLowerCase();
    const filteredData = filterTreeByKeyword(originalTreeData, keyword);
    rbBusinessTreeObj = $.fn.zTree.init($('#rbBusinessTree'), getTreeSetting(), filteredData);
}

/**
 * 获取树配置
 */
function getTreeSetting() {
    return {
        check: {
            enable: true,
            chkStyle: "checkbox",
            radioType: "level"
        },
        data: {
            key: {
                name: "name",
                children: "children"
            }
        },
        view: {
            nameIsHTML: true,
            showLine: false,
            showIcon: false,
            dblClickExpand: false
        },
        callback: {
            onCheck: onBusinessTreeCheck,
            beforeClick: beforeTreeClick
        }
    };
}

/**
 * 获取筛选树配置
 */
function getFilterTreeSetting() {
    return {
        check: {
            enable: true,
            chkStyle: "checkbox",
            radioType: "level"
        },
        data: {
            key: {
                name: "name",
                children: "children"
            }
        },
        view: {
            nameIsHTML: true,
            showLine: false,
            showIcon: false,
            dblClickExpand: false
        },
        callback: {
            beforeClick: function(treeId, treeNode) {
                return false;
            }
        }
    };
}

/**
 * 根据关键词过滤树节点
 */
function filterTreeByKeyword(nodes, keyword) {
    const result = [];
    
    nodes.forEach(function(node) {
        const filteredNode = filterNode(node, keyword);
        if (filteredNode) {
            result.push(filteredNode);
        }
    });
    
    return result;
}

/**
 * 过滤单个节点及其子节点
 */
function filterNode(node, keyword) {
    if (!node || !node.name) return null;
    
    const nodeName = node.name.toLowerCase();
    const isMatch = nodeName.indexOf(keyword) !== -1;
    
    let filteredChildren = [];
    if (node.children && node.children.length > 0) {
        node.children.forEach(function(child) {
            const filteredChild = filterNode(child, keyword);
            if (filteredChild) {
                filteredChildren.push(filteredChild);
            }
        });
    }
    
    if (isMatch || filteredChildren.length > 0) {
        const newNode = {
            id: node.id,
            pId: node.pId,
            name: node.name,
            businessId: node.businessId,
            businessFirst: node.businessFirst,
            businessSecond: node.businessSecond,
            businessThird: node.businessThird,
            _thirdCategories: node._thirdCategories,
            level: node.level,
            open: true
        };
        
        if (filteredChildren.length > 0) {
            newNode.children = filteredChildren;
        }
        
        return newNode;
    }
    
    return null;
}

/**
 * 禁止点击节点展开/折叠
 */
function beforeTreeClick(treeId, treeNode) {
    return false;
}

/**
 * 将后端返回的树形数据转换为 zTree 需要的格式
 * 只展示到二级分类，三级分类作为冗余数据不展示
 */
function transformBusinessTree(data) {
    const nodes = [];
    
    if (data && data.length > 0) {
        data.forEach(function(first, firstIndex) {
            const firstNode = {
                id: 'first_' + first.businessFirst,
                pId: 0,
                name: first.businessFirstName,
                businessId: first.businessId,
                businessFirst: first.businessFirst,
                level: 1,
                open: false,
                children: []
            };
            
            const secondList = first.children || [];
            secondList.forEach(function(second, secondIndex) {
                const secondNode = {
                    id: 'second_' + first.businessFirst + '_' + second.businessSecond,
                    pId: 'first_' + first.businessFirst,
                    name: second.businessSecondName,
                    businessId: second.businessId,
                    businessFirst: first.businessFirst,
                    businessSecond: second.businessSecond,
                    level: 2,
                    open: false,
                    children: []
                };
                
                // 三级分类作为冗余数据，不展示在树中，但需要保存在节点数据中
                const thirdList = second.children || [];
                thirdList.forEach(function(third, thirdIndex) {
                    // 将三级分类信息存储在父节点的 children 数组中，但不创建 zTree 节点
                    if (!secondNode._thirdCategories) {
                        secondNode._thirdCategories = [];
                    }
                    secondNode._thirdCategories.push({
                        businessThird: third.businessThird,
                        businessThirdName: third.businessThirdName,
                        businessId: third.businessId
                    });
                });
                
                firstNode.children.push(secondNode);
            });
            
            nodes.push(firstNode);
        });
    }
    
    return nodes;
}

function onBusinessTreeCheck(event, treeId, treeNode) {
    // 一级节点勾选时，级联勾选其下所有子节点
    if (treeNode.level === 0) {
        // 只需要级联操作，不需要额外处理
    }
    // 二级节点勾选时，自动取消所有一级节点的勾选（避免重复收集三级分类）
    else if (treeNode.level === 1) {
        const checkedNodes = rbBusinessTreeObj.getCheckedNodes(true);
        checkedNodes.forEach(function(node) {
            if (node.level === 0 && node !== treeNode) {
                rbBusinessTreeObj.checkNode(node, false, false);
            }
        });
    }
    
    // 提取所有选中节点下的 business_third
    const queryTypes = extractSelectedBusinessThirds();
    
    // 保存选中的业务分类和查询类型
    const selectedBusinessIds = getSelectedBusinessIds();
    rbResourcePageState.selectedBusinessIds = selectedBusinessIds;
    rbResourcePageState.queryTypes = queryTypes;
    
    // 刷新资源列表
    loadResourceBusinessTableData(1);
}

/**
 * 提取所有选中节点下的 business_third
 */
function extractSelectedBusinessThirds() {
    const queryTypes = new Set();
    
    if (!rbBusinessTreeObj) return [];
    
    const checkedNodes = rbBusinessTreeObj.getCheckedNodes(true);
    
    checkedNodes.forEach(function(node) {
        if (node.level === 1) {
            if (node._thirdCategories && node._thirdCategories.length > 0) {
                node._thirdCategories.forEach(function(third) {
                    if (third.businessThird) {
                        queryTypes.add(third.businessThird);
                    }
                });
            }
        } else if (node.level === 0 && node.children) {
            node.children.forEach(function(secondNode) {
                if (secondNode._thirdCategories && secondNode._thirdCategories.length > 0) {
                    secondNode._thirdCategories.forEach(function(third) {
                        if (third.businessThird) {
                            queryTypes.add(third.businessThird);
                        }
                    });
                }
            });
        }
    });
    
    return Array.from(queryTypes);
}

function getSelectedBusinessIds() {
    const selectedBusinessIds = new Set();
    if (rbBusinessTreeObj) {
        const checkedNodes = rbBusinessTreeObj.getCheckedNodes(true);
        checkedNodes.forEach(function(node) {
            // 一级节点：获取其下所有二级节点的三级分类的 businessId
            if (node.level === 0 && node.children) {
                node.children.forEach(function(secondNode) {
                    if (secondNode._thirdCategories && secondNode._thirdCategories.length > 0) {
                        secondNode._thirdCategories.forEach(function(third) {
                            if (third.businessId) {
                                selectedBusinessIds.add(third.businessId);
                            }
                        });
                    }
                });
            }
            // 二级节点：获取自己的三级分类的 businessId
            else if (node.level === 1) {
                if (node._thirdCategories && node._thirdCategories.length > 0) {
                    node._thirdCategories.forEach(function(third) {
                        if (third.businessId) {
                            selectedBusinessIds.add(third.businessId);
                        }
                    });
                }
            }
        });
    }
    return Array.from(selectedBusinessIds);
}

// 业务分类筛选相关变量
let rbFilterTreeObj = null;
let rbFilterOriginalTreeData = null;
let rbSelectedBusinessIds = [];
let rbSelectedBusinessNames = [];

/**
 * 初始化业务分类筛选树
 */
function initBusinessFilterTree() {
    const setting = getFilterTreeSetting();
    
    $.ajax({
        url: '/buquery/api/admin/business/tree',
        method: 'GET',
        success: function(response) {
            if (response && response.code === 200 && response.data) {
                rbFilterOriginalTreeData = transformBusinessTree(response.data);
                rbFilterTreeObj = $.fn.zTree.init($('#rbFilterTree'), setting, rbFilterOriginalTreeData);
                
                // 添加搜索功能
                $('#rbFilterTreeSearch').on('keypress', function(e) {
                    if (e.which === 13) {
                        const keyword = $(this).val().trim();
                        filterBusinessTree(keyword);
                    }
                });
                
                // 点击页面其他区域关闭筛选面板
                $(document).on('click', function(event) {
                    const $target = $(event.target);
                    if (!$target.closest('#rbBusinessFilterPanel').length && 
                        !$target.closest('#rbBusinessFilterInput').length) {
                        $('#rbBusinessFilterPanel').hide();
                    }
                });
            }
        }
    });
}

/**
 * 筛选业务分类树
 */
function filterBusinessTree(keyword) {
    if (!rbFilterOriginalTreeData) {
        return;
    }
    
    if (!keyword) {
        rbFilterTreeObj = $.fn.zTree.init($('#rbFilterTree'), getFilterTreeSetting(), rbFilterOriginalTreeData);
        return;
    }
    
    keyword = keyword.toLowerCase();
    const filteredData = filterTreeByKeyword(rbFilterOriginalTreeData, keyword);
    rbFilterTreeObj = $.fn.zTree.init($('#rbFilterTree'), getFilterTreeSetting(), filteredData);
}

/**
 * 切换筛选面板显示/隐藏
 */
function toggleBusinessFilter() {
    const panel = $('#rbBusinessFilterPanel');
    const isHidden = panel.is(':hidden');
    
    // 关闭其他可能打开的面板
    $('.admin-modal-overlay, .fh-modal-overlay').click();
    
    if (isHidden) {
        panel.show();
        // 自动聚焦到搜索输入框
        setTimeout(function() {
            $('#rbFilterTreeSearch').focus();
        }, 100);
    } else {
        panel.hide();
    }
}

/**
 * 应用业务分类筛选
 */
function applyBusinessFilter() {
    if (!rbFilterTreeObj) {
        return;
    }
    
    const checkedNodes = rbFilterTreeObj.getCheckedNodes(true);
    rbSelectedBusinessIds = [];
    rbSelectedBusinessNames = [];
    const queryTypes = new Set();
    
    checkedNodes.forEach(function(node) {
        if (node.level === 1) {

            rbSelectedBusinessNames.push(node.name);
            
            if (node._thirdCategories && node._thirdCategories.length > 0) {
                node._thirdCategories.forEach(function(third) {
                    if (third.businessThird) {
                        queryTypes.add(third.businessThird);
                        rbSelectedBusinessIds.push(third.businessId);
                    }
                });
            }
        } /*else if (node.level === 0 && node.children) {
            rbSelectedBusinessNames.push(node.name);
            
            node.children.forEach(function(secondNode) {
                rbSelectedBusinessIds.push(secondNode.businessId);
                
                if (secondNode._thirdCategories && secondNode._thirdCategories.length > 0) {
                    secondNode._thirdCategories.forEach(function(third) {
                        if (third.businessThird) {
                            queryTypes.add(third.businessThird);
                        }
                    });
                }
            });
        }*/
    });
    
    rbResourcePageState.selectedBusinessIds = rbSelectedBusinessIds;
    rbResourcePageState.queryTypes = Array.from(queryTypes);
    
    updateFilterText();
    loadResourceBusinessList(1);
    $('#rbBusinessFilterPanel').hide();
}

/**
 * 清空业务分类筛选
 */
function clearBusinessFilter(event) {
    if (event) {
        event.stopPropagation();
    }
    
    rbSelectedBusinessIds = [];
    rbSelectedBusinessNames = [];
    
    // 清空树选择
    if (rbFilterTreeObj) {
        rbFilterTreeObj.checkAllNodes(false);
    }
    
    // 重置搜索框
    $('#rbFilterTreeSearch').val('');
    
    // 恢复原始树
    if (rbFilterOriginalTreeData) {
        rbFilterTreeObj = $.fn.zTree.init($('#rbFilterTree'), getTreeSetting(), rbFilterOriginalTreeData);
    }
    
    updateFilterText();
    loadResourceBusinessList(1);
    $('#rbBusinessFilterPanel').hide();
}

/**
 * 更新筛选提示文本
 */
function updateFilterText() {
    if (rbSelectedBusinessIds.length === 0) {
        $('#rbBusinessFilterClear').hide();
        $('#rbBusinessFilterInput').attr('placeholder', '请选择业务分类');
    } else {
        const countText = rbSelectedBusinessNames.join(', ');
        $('#rbBusinessFilterClear').show();
        $('#rbBusinessFilterInput').attr('placeholder', countText);
    }
}

function initResourceBusinessTableEvents() {
    $('#rbResourceKeyword').on('keypress', function(e) {
        if (e.which === 13) {
            loadResourceBusinessTableData(1);
        }
    });
}

function loadResourceBusinessTableData(pageNo) {
    if (pageNo) {
        rbResourcePageState.pageNo = pageNo;
    }
    
    const keyword = $('#rbResourceKeyword').val().trim();
    rbResourcePageState.keyword = keyword;
    
    const selectedBusinessIds = getSelectedBusinessIds();
    rbResourcePageState.selectedBusinessIds = selectedBusinessIds;
    
    // 重新提取选中的 queryTypes，确保是最新的
    const queryTypes = extractSelectedBusinessThirds();
    rbResourcePageState.queryTypes = queryTypes;
    
    $.ajax({
        url: '/buquery/api/admin/resource-business/resource-list',
        method: 'GET',
        data: { 
            keyword: keyword || undefined,
            queryType: queryTypes.length > 0 ? JSON.stringify(queryTypes) : undefined,
            businessIds: selectedBusinessIds.length > 0 ? selectedBusinessIds.join(',') : undefined,
            pageNo: rbResourcePageState.pageNo,
            pageItems: rbResourcePageState.pageSize
        },
        success: function(response) {
            if (response && response.code === 200 && response.data) {
                const list = response.data.list || [];
                const total = response.data.total || 0;
                rbResourcePageState.total = total;
                
                list.forEach(function(item) {
                    resourceMap[item.resourceCode] = item.queryTypes || [];
                });
                
                let html = '';
                if (!list || list.length === 0) {
                    html = '<tr><td colspan="4" class="admin-empty">暂无数据</td></tr>';
                } else {
                    list.forEach(function(item) {
                        const checked = item.isLinked ? ' checked' : '';
                        html += '<tr>';
                        html += '<td><input type="checkbox" class="rb-resource-checkbox" value="' + item.resourceCode + '"' + checked + '></td>';
                        html += '<td class="rb-cell-ellipsis" title="' + (item.resourceCode || '') + '">' + (item.resourceCode || '') + '</td>';
                        html += '<td class="rb-cell-ellipsis" title="' + (item.resourceName || '') + '">' + (item.resourceName || '') + '</td>';
                        html += '<td class="rb-cell-ellipsis" title="' + (item.apiRemark || '') + '">' + (item.apiRemark || '') + '</td>';
                        html += '</tr>';
                    });
                }
                $('#rbResourceTable tbody').html(html);
                
                renderRBResourcePagination();
            }
        }
    });
}

function renderRBResourcePagination() {
    const $pagination = $('#rbResourcePagination');
    $pagination.empty();
    
    if (rbResourcePageState.total === 0) {
        return;
    }
    
    const paginationId = 'pg_rb_resource';
    $pagination.attr('id', paginationId);
    
    $('#' + paginationId).pagination({
        totalrows: rbResourcePageState.total,
        pagesize: rbResourcePageState.pageSize,
        pageno: rbResourcePageState.pageNo,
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
            rbResourcePageState.pageNo = pageno;
            rbResourcePageState.pageSize = pagesize;
            loadResourceBusinessTableData();
        }
    });
}

function saveResourceBusiness(id) {
    const selectedResourceCodes = [];
    $('.rb-resource-checkbox:checked').each(function() {
        selectedResourceCodes.push($(this).val());
    });
    
    const selectedBusinessIds = getSelectedBusinessIds();
    
    const matchedPairs = [];
    selectedBusinessIds.forEach(function(businessId) {
        const businessThird = businessMap[businessId];
        if (!businessThird) return;
        
        selectedResourceCodes.forEach(function(resourceCode) {
            const resourceQueryTypes = resourceMap[resourceCode] || [];
            if (resourceQueryTypes.includes(businessThird)) {
                matchedPairs.push({
                    resourceCode: resourceCode,
                    businessId: businessId
                });
            }
        });
    });
    
    if (matchedPairs.length === 0) {
        Dialog.toast('没有匹配的资源-业务关系（资源的 queryTypes 需包含业务的 businessThird）', {type: 'warning'});
        return;
    }
    
    const data = {
        pairs: matchedPairs
    };
    
    const url = id ? '/buquery/api/admin/resource-business/update' : '/buquery/api/admin/resource-business/create';
    if (id) {
        data.id = id;
    }
    
    $.ajax({
        url: url,
        method: 'POST',
        contentType: 'application/json',
        data: JSON.stringify(data),
        success: function(response) {
            if (response && response.code === 200) {
                Dialog.toast('保存成功', {type: 'success'});
                hideModal();
                loadResourceBusinessList();
            } else {
                Dialog.toast('保存失败：' + (response.message || '未知错误'), {type: 'error'});
            }
        },
        error: function(error) {
            console.error('保存关系失败:', error);
            Dialog.toast('保存失败', {type: 'error'});
        }
    });
}

function editResourceBusiness(id) {
    showResourceBusinessModal(id);
}

function deleteResourceBusiness(id) {
    Dialog.confirm('确定要删除该关系吗？', function() {
        $.ajax({
            url: '/buquery/api/admin/resource-business/delete',
            method: 'POST',
            contentType: 'application/json',
            data: JSON.stringify({ id: id }),
            success: function(response) {
                if (response && response.code === 200) {
                    Dialog.toast('删除成功', {type: 'success'});
                    loadResourceBusinessList();
                } else {
                    Dialog.toast('删除失败：' + (response.message || '未知错误'), {type: 'error'});
                }
            }
        });
    });
}

function loadBusinessPage() {
    const html = `
        <div class="admin-card">
            <div class="admin-card-header">
                <span class="admin-card-title">业务分类列表</span>
                <button class="admin-btn admin-btn-primary" onclick="showBusinessModal()">新增业务</button>
            </div>
            <div class="admin-toolbar">
                <input type="text" id="businessKeyword" class="admin-form-input" placeholder="请输入业务名称" style="width:200px;" onkeypress="if(event.which===13)loadBusinessList()">
                <button class="admin-btn admin-btn-primary" onclick="loadBusinessList()">查询</button>
            </div>
            <div class="admin-table-wrapper" style="overflow-x:auto;">
                <table class="admin-table" id="businessTable" style="min-width:1800px;">
                    <thead>
                        <tr>
                            <th>一级分类编码</th>
                            <th>一级分类名称</th>
                            <th>一级分类描述</th>
                            <th>一级分类图标</th>
                            <th>二级分类编码</th>
                            <th>二级分类名称</th>
                            <th>二级分类描述</th>
                            <th>二级分类图标</th>
                            <th>三级分类编码</th>
                            <th>三级分类名称</th>
                            <th>三级分类描述</th>
                            <th>创建时间</th>
                            <th>更新时间</th>
                            <th>操作</th>
                        </tr>
                    </thead>
                    <tbody></tbody>
                </table>
            </div>
            <div id="business-pagination" class="admin-pagination"></div>
        </div>
    `;
    $('#adminContent').html(html);
    loadBusinessList();
}

// 业务管理分页状态
const businessListPageState = {
    keyword: '',
    pageNo: 1,
    pageSize: 10,
    total: 0
};

function loadBusinessList(pageNo) {
    const keyword = $('#businessKeyword').val();
    businessListPageState.keyword = keyword;
    if (pageNo) {
        businessListPageState.pageNo = pageNo;
    }
    
    $.ajax({
        url: '/buquery/api/admin/business/list',
        method: 'GET',
        data: { 
            keyword: keyword,
            pageNo: businessListPageState.pageNo,
            pageItems: businessListPageState.pageSize
        },
        success: function(response) {
            if (response && response.code === 200 && response.data) {
                const list = response.data.list || [];
                const total = response.data.total || 0;
                businessListPageState.total = total;
                renderBusinessListTable(list);
                renderBusinessListPagination();
            }
        }
    });
}

function renderBusinessListPagination() {
    const $pagination = $('#business-pagination');
    $pagination.empty();
    
    if (businessListPageState.total === 0) {
        return;
    }
    
    const paginationId = 'pg_business';
    $pagination.attr('id', paginationId);
    
    $('#' + paginationId).pagination({
        totalrows: businessListPageState.total,
        pagesize: businessListPageState.pageSize,
        pageno: businessListPageState.pageNo,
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
            businessListPageState.pageNo = pageno;
            businessListPageState.pageSize = pagesize;
            loadBusinessList();
        }
    });
}

function renderBusinessListTable(data) {
    const tbody = $('#businessTable tbody');
    if (!data || data.length === 0) {
        tbody.html('<tr><td colspan="14" class="admin-empty">暂无数据</td></tr>');
        return;
    }
    
    let html = '';
    data.forEach(function(item) {
        html += '<tr>';
        html += '<td>' + (item.businessFirst || '') + '</td>';
        html += '<td>' + (item.businessFirstName || '') + '</td>';
        html += '<td>' + (item.businessFirstDescription || '') + '</td>';
        html += '<td>' + (item.businessFirstImage ? '<img src="' + item.businessFirstImage + '" style="width:40px;height:40px;object-fit:contain;border-radius:4px;cursor:pointer;" onclick="previewImage(\'' + item.businessFirstImage.replace(/'/g, "\\'") + '\')" title="点击查看大图">' : '') + '</td>';
        html += '<td>' + (item.businessSecond || '') + '</td>';
        html += '<td>' + (item.businessSecondName || '') + '</td>';
        html += '<td>' + (item.businessSecondDescription || '') + '</td>';
        html += '<td>' + (item.businessSecondImage ? '<img src="' + item.businessSecondImage + '" style="width:40px;height:40px;object-fit:contain;border-radius:4px;cursor:pointer;" onclick="previewImage(\'' + item.businessSecondImage.replace(/'/g, "\\'") + '\')" title="点击查看大图">' : '') + '</td>';
        html += '<td>' + (item.businessThird || '') + '</td>';
        html += '<td>' + (item.businessThirdName || '') + '</td>';
        html += '<td>' + (item.businessThirdDescription || '') + '</td>';
        html += '<td>' + formatTime(item.createTime) + '</td>';
        html += '<td>' + formatTime(item.updateTime) + '</td>';
        html += '<td class="col-actions">';
        html += '<button class="admin-btn admin-btn-sm admin-btn-outline" onclick="editBusiness(' + item.businessId + ')">编辑</button> ';
        html += '<button class="admin-btn admin-btn-sm admin-btn-danger" onclick="deleteBusiness(' + item.businessId + ')">删除</button>';
        html += '</td>';
        html += '</tr>';
    });
    tbody.html(html);
}

function previewImage(imageSrc) {
    const previewHtml = `
        <div class="admin-modal-overlay" onclick="closeImagePreview(event)">
            <div class="admin-image-preview" onclick="event.stopPropagation()">
                <button class="admin-image-preview-close" onclick="closeImagePreview()">×</button>
                <img src="${imageSrc}" style="max-width:90vw;max-height:90vh;object-fit:contain;">
            </div>
        </div>
    `;
    $('#imagePreviewContainer').html(previewHtml);
}

function previewCurrentImage(imageId) {
    const imageSrc = $('#' + imageId).attr('src');
    if (imageSrc) {
        previewImage(imageSrc);
    }
}

function closeImagePreview(event) {
    if (event && event.target !== event.currentTarget) {
        return;
    }
    $('#imagePreviewContainer').html('');
}

function showBusinessModal(businessId, businessFirst, businessSecond, businessThird) {
    let title = '新增业务分类';
    let isEdit = false;
    if (businessId) {
        title = '编辑业务分类';
        isEdit = true;
    } else if (businessThird) {
        title = '添加三级分类';
    } else if (businessSecond) {
        title = '添加二级分类';
    }
    
    if (isEdit) {
        // 编辑模式下，thirdCategories 会在 loadBusinessDetail 中设置
        thirdCategories = [];
    } else {
        thirdCategories = [{
            businessThird: businessThird || '',
            businessThirdName: '',
            businessThirdDescription: ''
        }];
    }
    
    let html = `
        <div class="admin-form-row">
            <div class="admin-form-col-3" style="position:relative;" id="businessFirstContainer">
                <label class="admin-form-label required">一级分类编码</label>
                <select id="businessFirst" class="admin-form-select" placeholder="如：app_query" style="width:100%;">
                    <option value="">请选择或输入</option>
                </select>
            </div>
            <div class="admin-form-col-3">
                <label class="admin-form-label required">一级分类名称</label>
                <input type="text" id="businessFirstName" class="admin-form-input" placeholder="如：应用综合查询">
            </div>
            <div class="admin-form-col-3">
                <label class="admin-form-label">一级分类描述</label>
                <input type="text" id="businessFirstDescription" class="admin-form-input" placeholder="如：应用综合查询相关功能">
            </div>
            <div class="admin-form-col-3">
                <label class="admin-form-label">一级分类图标</label>
                <div style="display:flex;align-items:center;gap:8px;">
                    <input type="file" id="businessFirstImageUpload" class="admin-form-input" accept="image/*" onchange="handleImageUpload('businessFirstImage', this)" style="flex:1;min-width:0;">
                    <input type="hidden" id="businessFirstImage" value="">
                    <img id="businessFirstImagePreview" src="" style="width:32px;height:32px;object-fit:contain;border-radius:4px;display:none;cursor:pointer;flex-shrink:0;" onclick="previewCurrentImage('businessFirstImagePreview')" title="点击查看大图">
                </div>
            </div>
        </div>
        <div class="admin-form-row">
            <div class="admin-form-col-3" style="position:relative;" id="businessSecondContainer">
                <label class="admin-form-label" style="display:flex;align-items:center;gap:6px;">
                    <span>二级分类编码</span>
                    <span style="color:#f56c6c;">*</span>
                    <div style="display:flex;margin-left:80px;">
                        <input type="checkbox" id="businessSecondBatchBool" style="width:14px;height:14px;cursor:pointer;margin-right:3px;">
                        <span style="font-size:13px;color:#606266;cursor:pointer;font-weight:normal;">批量</span>
                    </div>
                </label>
                <select id="businessSecond" class="admin-form-select" placeholder="如：dy" style="width:100%;margin-top:8px;">
                    <option value="">请选择或输入</option>
                </select>
            </div>
            <div class="admin-form-col-3">
                <label class="admin-form-label required">二级分类名称</label>
                <input type="text" id="businessSecondName" class="admin-form-input" placeholder="如：调用">
            </div>
            <div class="admin-form-col-3">
                <label class="admin-form-label">二级分类描述</label>
                <input type="text" id="businessSecondDescription" class="admin-form-input" placeholder="如：接口调用相关功能">
            </div>
            <div class="admin-form-col-3">
                <label class="admin-form-label">二级分类图标</label>
                <div style="display:flex;align-items:center;gap:8px;">
                    <input type="file" id="businessSecondImageUpload" class="admin-form-input" accept="image/*" onchange="handleImageUpload('businessSecondImage', this)" style="flex:1;min-width:0;">
                    <input type="hidden" id="businessSecondImage" value="">
                    <img id="businessSecondImagePreview" src="" style="width:32px;height:32px;object-fit:contain;border-radius:4px;display:none;cursor:pointer;flex-shrink:0;" onclick="previewCurrentImage('businessSecondImagePreview')" title="点击查看大图">
                </div>
            </div>
        </div>
        <div id="thirdCategoriesContainer"></div>
    `;
    
    showModal(title, html, function() {
        if (isEdit) {
            saveBusinessEdit(businessId);
        } else {
            saveBusiness();
        }
    });
    
    renderThirdCategories(thirdCategories, isEdit);
    
    // 初始化 select2 下拉搜索
    setTimeout(function() {
        $('#businessFirst').select2({
            width: '100%',
            placeholder: '请选择或输入',
            allowClear: true,
            language: 'zh-CN',
            tags: true,
            tokenSeparators: [',', ' '],
            createTag: function(params) {
                var term = $.trim(params.term);
                if (term === '') {
                    return null;
                }
                return {
                    id: term,
                    text: term,
                    newOption: true
                };
            }
        }).on('change', function() {
            const selectedOption = $(this).find('option:selected');
            const name = selectedOption.data('name') || '';
            const description = selectedOption.data('description') || '';
            const image = selectedOption.data('image') || '';
            $('#businessFirstName').val(name);
            $('#businessFirstDescription').val(description);
            if (image) {
                $('#businessFirstImage').val(image);
                $('#businessFirstImagePreview').attr('src', image).show();
            } else {
                $('#businessFirstImage').val('');
                $('#businessFirstImagePreview').attr('src', '').hide();
            }
            
            // 一级分类改变时，重新加载二级分类列表，并清空二级、三级分类
            const businessFirst = $(this).val();
            if (businessFirst) {
                loadBusinessSecondList(businessFirst);
            } else {
                loadBusinessSecondList();
            }
            $('#businessSecond').val('').trigger('change');
            
            // 清空三级分类
            thirdCategories = [{
                businessThird: '',
                businessThirdName: '',
                businessThirdDescription: ''
            }];
            renderThirdCategories(thirdCategories, false);
        });
        
        $('#businessSecond').select2({
            width: '100%',
            placeholder: '请选择或输入',
            allowClear: true,
            language: 'zh-CN',
            tags: true,
            tokenSeparators: [',', ' '],
            createTag: function(params) {
                var term = $.trim(params.term);
                if (term === '') {
                    return null;
                }
                return {
                    id: term,
                    text: term,
                    newOption: true
                };
            }
        }).on('change', function() {
            const selectedOption = $(this).find('option:selected');
            const name = selectedOption.data('name') || '';
            const description = selectedOption.data('description') || '';
            const image = selectedOption.data('image') || '';
            const batchBool = selectedOption.data('batch') || 0;
            $('#businessSecondName').val(name);
            $('#businessSecondDescription').val(description);
            if (image) {
                $('#businessSecondImage').val(image);
                $('#businessSecondImagePreview').attr('src', image).show();
            } else {
                $('#businessSecondImage').val('');
                $('#businessSecondImagePreview').attr('src', '').hide();
            }
            $('#businessSecondBatchBool').prop('checked', batchBool == 1);
            
            // 二级分类改变时，清空三级分类并重新加载
            const businessFirst = $('#businessFirst').val();
            if (businessFirst) {
                loadThirdCategoriesByFirstAndSecond();
            }
            
            // 清空三级分类
            thirdCategories = [{
                businessThird: '',
                businessThirdName: '',
                businessThirdDescription: ''
            }];
            renderThirdCategories(thirdCategories, false);
        });
        
        if (!businessId && !businessFirst) {
            loadBusinessFirstList();
            if (!businessSecond) {
                loadBusinessSecondList();
            }
        }
    }, 100);
    
    if (businessId) {
        loadBusinessDetail(businessId);
    }
}

function loadBusinessDetail(businessId) {
    // 先加载一级分类列表
    loadBusinessFirstList();
    
    $.ajax({
        url: '/buquery/api/admin/business/detail',
        method: 'GET',
        data: { businessId: businessId },
        success: function(response) {
            if (response && response.code === 200 && response.data) {
                const data = response.data;
                
                // 加载二级分类列表（根据一级分类编码）
                loadBusinessSecondList(data.businessFirst);
                
                // 延迟设置值，确保下拉列表已经加载完成
                setTimeout(function() {
                    // 设置一级分类的值和描述、图片
                    $('#businessFirst').val(data.businessFirst);
                    $('#businessFirstName').val(data.businessFirstName);
                    $('#businessFirstDescription').val(data.businessFirstDescription);
                    if (data.businessFirstImage) {
                        $('#businessFirstImage').val(data.businessFirstImage);
                        $('#businessFirstImagePreview').attr('src', data.businessFirstImage).show();
                    } else {
                        $('#businessFirstImage').val('');
                        $('#businessFirstImagePreview').attr('src', '').hide();
                    }
                    $('#businessFirst').trigger('change');
                    
                    // 设置二级分类的值和描述、图片
                    $('#businessSecond').val(data.businessSecond);
                    $('#businessSecondName').val(data.businessSecondName);
                    $('#businessSecondDescription').val(data.businessSecondDescription);
                    if (data.businessSecondImage) {
                        $('#businessSecondImage').val(data.businessSecondImage);
                        $('#businessSecondImagePreview').attr('src', data.businessSecondImage).show();
                    } else {
                        $('#businessSecondImage').val('');
                        $('#businessSecondImagePreview').attr('src', '').hide();
                    }
                    $('#businessSecondBatchBool').prop('checked', data.businessSecondBatchBool == 1);
                    $('#businessSecond').trigger('change');
                    
                    // 设置三级分类数据并重新渲染
                    if (data.businessThird) {
                        thirdCategories = [{
                            businessThird: data.businessThird,
                            businessThirdName: data.businessThirdName || '',
                            businessThirdDescription: data.businessThirdDescription || ''
                        }];
                        renderThirdCategories(thirdCategories, true);
                    }
                }, 100);
            }
        }
    });
}

function renderThirdCategories(thirdCategories, isEdit) {
    let html = '';
    thirdCategories.forEach(function(item, index) {
        html += `
            <div class="admin-form-row" data-third-index="${index}">
                <div class="admin-form-col-3" style="position:relative;" id="businessThirdContainer_${index}">
                    <label class="admin-form-label required">三级分类编码</label>
                    <select id="businessThird_${index}" class="admin-form-select" style="width:100%;">
                        <option value="">请选择</option>
                    </select>
                </div>
                <div class="admin-form-col-3">
                    <label class="admin-form-label required">三级分类名称</label>
                    <input type="text" id="businessThirdName_${index}" class="admin-form-input" placeholder="如：手机号" value="${item.businessThirdName || ''}">
                </div>
                <div class="admin-form-col-3">
                    <label class="admin-form-label">三级分类描述</label>
                    <input type="text" id="businessThirdDescription_${index}" class="admin-form-input" placeholder="如：手机号查询相关功能" value="${item.businessThirdDescription || ''}">
                </div>
                <div class="admin-form-col-3" style="display:flex;align-items:center;padding-bottom:8px;">
                    ${!isEdit ? `<button class="admin-btn admin-btn-icon admin-btn-round-sm" onclick="addThirdCategory(${index})" title="添加" style="margin-right:8px;margin-top:30px;">+</button>` : ''}
                    ${!isEdit && thirdCategories.length > 1 ? `<button class="admin-btn admin-btn-icon admin-btn-round-sm admin-btn-danger" onclick="removeThirdCategory(${index})" title="删除" style="margin-top:30px;">-</button>` : ''}
                </div>
            </div>
        `;
    });
    $('#thirdCategoriesContainer').html(html);
    
    // 初始化所有三级分类的 select2
    thirdCategories.forEach(function(item, index) {
        initBusinessThirdSelect2(index, item.businessThird, item.businessThirdName);
    });
}

function initBusinessThirdSelect2(index, selectedValue, selectedName) {
    const selectElement = $('#businessThird_' + index);
    
    // 如果已经初始化过，先销毁
    if (selectElement.hasClass('select2-hidden-accessible')) {
        selectElement.select2('destroy');
    }
    
    // 加载三级分类列表
    loadBusinessThirdList(index, function() {
        // 设置选中值
        if (selectedValue) {
            selectElement.val(selectedValue);
        }
        
        // 初始化 select2
        selectElement.select2({
            width: '100%',
            placeholder: '请选择',
            allowClear: true,
            language: 'zh-CN',
            tags: true,
            tokenSeparators: [',', ' '],
            createTag: function(params) {
                var term = $.trim(params.term);
                if (term === '') {
                    return null;
                }
                return {
                    id: term,
                    text: term,
                    newOption: true
                };
            }
        }).on('change', function() {
            const selectedOption = $(this).find('option:selected');
            const name = selectedOption.data('name') || '';
            if (name) {
                $('#businessThirdName_' + index).val(name);
            }
            updateThirdCategoryDisabledState();
        });
        
        // 如果有选中的名称，手动设置输入框
        if (selectedName) {
            $('#businessThirdName_' + index).val(selectedName);
        }
        
        updateThirdCategoryDisabledState();
    });
}

function addThirdCategory(index) {
    // 先保存当前所有行的数据到 thirdCategories 数组
    thirdCategories.forEach(function(item, i) {
        const selectElement = $('#businessThird_' + i);
        const nameElement = $('#businessThirdName_' + i);
        const descElement = $('#businessThirdDescription_' + i);
        
        if (selectElement.length) {
            item.businessThird = selectElement.val() || '';
        }
        if (nameElement.length) {
            item.businessThirdName = nameElement.val() || '';
        }
        if (descElement.length) {
            item.businessThirdDescription = descElement.val() || '';
        }
    });
    
    const newCategory = {
        businessThird: '',
        businessThirdName: '',
        businessThirdDescription: ''
    };
    
    if (index !== undefined && index >= 0) {
        thirdCategories.splice(index + 1, 0, newCategory);
    } else {
        thirdCategories.push(newCategory);
    }
    renderThirdCategories(thirdCategories);
}

function loadThirdCategoriesByFirstAndSecond() {
    const businessFirst = $('#businessFirst').val();
    const businessSecond = $('#businessSecond').val();
    
    if (!businessFirst || !businessSecond) {
        return;
    }
    
    // 如果已有三级分类数据且用户已填写内容，先询问用户
    const hasUserInput = thirdCategories.some(function(item) {
        return item.businessThird || item.businessThirdName || item.businessThirdDescription;
    });
    
    if (hasUserInput) {
        if (!confirm('加载三级分类将覆盖当前已填写的内容，确定继续吗？')) {
            return;
        }
    }
    
    $.ajax({
        url: '/buquery/api/admin/business/thirdLevel',
        method: 'GET',
        data: { 
            businessFirst: businessFirst,
            businessSecond: businessSecond 
        },
        success: function(response) {
            if (response && response.code === 200 && response.data) {
                // 清空并填充新的三级分类
                thirdCategories = [];
                response.data.forEach(function(item) {
                    thirdCategories.push({
                        businessThird: item.businessThird,
                        businessThirdName: item.businessThirdName,
                        businessThirdDescription: item.businessThirdDescription
                    });
                });
                
                // 如果没有数据，添加一个空行
                if (thirdCategories.length === 0) {
                    thirdCategories.push({
                        businessThird: '',
                        businessThirdName: '',
                        businessThirdDescription: ''
                    });
                }
                
                renderThirdCategories(thirdCategories, false);
            }
        },
        error: function(error) {
            console.error('加载三级分类失败:', error);
        }
    });
}

function removeThirdCategory(index) {
    if (thirdCategories.length > 1) {
        thirdCategories.splice(index, 1);
        renderThirdCategories(thirdCategories);
    } else {
        Dialog.toast('至少保留一行三级分类', {type: 'warning', timeout: 1000});
    }
}

function loadBusinessFirstList() {
    $.ajax({
        url: '/buquery/api/admin/business/firstLevel/unique',
        method: 'GET',
        success: function(response) {
            if (response && response.code === 200 && response.data) {
                const dataList = response.data;
                const select = $('#businessFirst');
                select.empty();
                select.append('<option value="">请选择或输入</option>');
                dataList.forEach(function(item) {
                    select.append('<option value="' + item.businessFirst + '" data-name="' + (item.businessFirstName || '') + '" data-description="' + (item.businessFirstDescription || '') + '" data-image="' + (item.businessFirstImage || '') + '">' + item.businessFirst + ' - ' + (item.businessFirstName || '') + '</option>');
                });
            }
        }
    });
}

function loadBusinessSecondList(businessFirst) {
    $.ajax({
        url: '/buquery/api/admin/business/secondLevel',
        method: 'GET',
        data: businessFirst ? { businessFirst: businessFirst } : {},
        success: function(response) {
            if (response && response.code === 200 && response.data) {
                const dataList = response.data;
                const select = $('#businessSecond');
                select.empty();
                select.append('<option value="">请选择或输入</option>');
                dataList.forEach(function(item) {
                    select.append('<option value="' + item.businessSecond + '" data-name="' + (item.businessSecondName || '') + '" data-description="' + (item.businessSecondDescription || '') + '" data-image="' + (item.businessSecondImage || '') + '" data-batch="' + (item.businessSecondBatchBool || 0) + '">' + item.businessSecond + ' - ' + (item.businessSecondName || '') + '</option>');
                });
            }
        }
    });
}

function updateThirdCategoryDisabledState() {
    const selectedValues = [];
    thirdCategories.forEach(function(item, index) {
        const val = $('#businessThird_' + index).val();
        if (val) {
            selectedValues.push({ index: index, value: val });
        }
    });
    
    thirdCategories.forEach(function(item, index) {
        const select = $('#businessThird_' + index);
        select.find('option').each(function() {
            const optionVal = $(this).val();
            if (!optionVal) return;
            
            const isSelectedByOther = selectedValues.some(function(sv) {
                return sv.index !== index && sv.value === optionVal;
            });
            
            $(this).prop('disabled', isSelectedByOther);
        });
    });
}

function loadBusinessThirdList(index, callback) {
    $.ajax({
        url: '/buquery/api/dictionary/list',
        method: 'GET',
        data: { type: 'query_type' },
        success: function(response) {
            if (response && response.code === 200 && response.data) {
                const dataList = response.data;
                const select = $('#businessThird_' + index);
                select.empty();
                select.append('<option value="">请选择</option>');
                dataList.forEach(function(item) {
                    select.append('<option value="' + item.code + '" data-name="' + (item.name || '') + '">' + item.code + ' - ' + (item.name || '') + '</option>');
                });
                if (callback) {
                    callback();
                }
            }
        }
    });
}

function handleImageUpload(hiddenFieldId, fileInput) {
    const file = fileInput.files[0];
    if (!file) return;
    
    const reader = new FileReader();
    reader.onload = function(e) {
        const base64Data = e.target.result;
        $('#' + hiddenFieldId).val(base64Data);
        
        const previewId = hiddenFieldId + 'Preview';
        $('#' + previewId).attr('src', base64Data).show();
    };
    reader.readAsDataURL(file);
}

function saveBusiness() {
    const businessFirst = $('#businessFirst').val().trim();
    const businessFirstName = $('#businessFirstName').val().trim();
    const businessSecond = $('#businessSecond').val().trim();
    const businessSecondName = $('#businessSecondName').val().trim();
    
    if (!businessFirst) {
        Dialog.toast('请输入一级分类编码', {type: 'error'});
        return;
    }
    if (!businessFirstName) {
        Dialog.toast('请输入一级分类名称', {type: 'error'});
        return;
    }
    if (!businessSecond) {
        Dialog.toast('请输入二级分类编码', {type: 'error'});
        return;
    }
    if (!businessSecondName) {
        Dialog.toast('请输入二级分类名称', {type: 'error'});
        return;
    }
    if (!thirdCategories || thirdCategories.length === 0) {
        Dialog.toast('至少添加一个三级分类', {type: 'error'});
        return;
    }
    
    // 校验所有三级分类的必填项
    let hasError = false;
    thirdCategories.forEach(function(category, index) {
        const businessThirdElement = $('#businessThird_' + index);
        const businessThirdNameElement = $('#businessThirdName_' + index);
        
        const businessThird = (businessThirdElement.val() || '').trim();
        const businessThirdName = (businessThirdNameElement.val() || '').trim();
        
        if (!businessThird) {
            hasError = true;
            return; // 相当于 break
        }
        if (!businessThirdName) {
            hasError = true;
            return;
        }
    });
    
    if (hasError) {
        Dialog.toast('请填写完整的三级分类信息（编码和名称不能为空）', {type: 'error'});
        return;
    }
    
    // 收集所有三级分类数据
    const businessList = [];
    
    thirdCategories.forEach(function(category, index) {
        const businessThirdElement = $('#businessThird_' + index);
        const businessThirdNameElement = $('#businessThirdName_' + index);
        const businessThirdDescElement = $('#businessThirdDescription_' + index);
        
        const businessThird = (businessThirdElement.val() || '').trim();
        const businessThirdName = (businessThirdNameElement.val() || '').trim();
        const businessThirdDescription = (businessThirdDescElement.val() || '').trim();
        
        businessList.push({
            businessFirst: businessFirst,
            businessFirstName: businessFirstName,
            businessFirstDescription: $('#businessFirstDescription').val(),
            businessFirstImage: $('#businessFirstImage').val(),
            businessSecond: businessSecond,
            businessSecondName: businessSecondName,
            businessSecondDescription: $('#businessSecondDescription').val(),
            businessSecondImage: $('#businessSecondImage').val(),
            businessSecondBatchBool: $('#businessSecondBatchBool').prop('checked') ? 1 : 0,
            businessThird: businessThird,
            businessThirdName: businessThirdName,
            businessThirdDescription: businessThirdDescription
        });
    });
    
    // 批量提交
    $.ajax({
        url: '/buquery/api/admin/business/create',
        method: 'POST',
        contentType: 'application/json',
        data: JSON.stringify({ list: businessList }),
        success: function(response) {
            if (response && response.code === 200) {
                Dialog.toast('保存成功', {type: 'success'});
                hideModal();
                loadBusinessPage();
            } else {
                Dialog.toast('保存失败：' + (response.message || '未知错误'), {type: 'error'});
            }
        },
        error: function(error) {
            console.error('保存失败:', error);
            Dialog.toast('保存失败', {type: 'error'});
        }
    });
}

function saveBusinessEdit(businessId) {
    const businessFirst = $('#businessFirst').val().trim();
    const businessFirstName = $('#businessFirstName').val().trim();
    const businessSecond = $('#businessSecond').val().trim();
    const businessSecondName = $('#businessSecondName').val().trim();
    
    // 获取三级分类数据（编辑模式下只取第一行）
    const businessThird = $('#businessThird_0').val() ? $('#businessThird_0').val().trim() : '';
    const businessThirdName = $('#businessThirdName_0').val() ? $('#businessThirdName_0').val().trim() : '';
    const businessThirdDescription = $('#businessThirdDescription_0').val() || '';
    
    if (!businessFirst) {
        Dialog.toast('请输入一级分类编码', {type: 'error'});
        return;
    }
    if (!businessFirstName) {
        Dialog.toast('请输入一级分类名称', {type: 'error'});
        return;
    }
    if (!businessSecond) {
        Dialog.toast('请输入二级分类编码', {type: 'error'});
        return;
    }
    if (!businessSecondName) {
        Dialog.toast('请输入二级分类名称', {type: 'error'});
        return;
    }
    if (!businessThird) {
        Dialog.toast('请输入三级分类编码', {type: 'error'});
        return;
    }
    if (!businessThirdName) {
        Dialog.toast('请输入三级分类名称', {type: 'error'});
        return;
    }
    
    const data = {
        businessId: businessId,
        businessFirst: businessFirst,
        businessFirstName: businessFirstName,
        businessFirstDescription: $('#businessFirstDescription').val(),
        businessFirstImage: $('#businessFirstImage').val(),
        businessSecond: businessSecond,
        businessSecondName: businessSecondName,
        businessSecondDescription: $('#businessSecondDescription').val(),
        businessSecondImage: $('#businessSecondImage').val(),
        businessSecondBatchBool: $('#businessSecondBatchBool').prop('checked') ? 1 : 0,
        businessThird: businessThird,
        businessThirdName: businessThirdName,
        businessThirdDescription: businessThirdDescription
    };
    
    $.ajax({
        url: '/buquery/api/admin/business/update',
        method: 'POST',
        contentType: 'application/json',
        data: JSON.stringify(data),
        success: function(response) {
            if (response && response.code === 200) {
                Dialog.toast('保存成功', {type: 'success'});
                hideModal();
                loadBusinessPage();
            } else {
                Dialog.toast('保存失败：' + (response.message || '未知错误'), {type: 'error'});
            }
        },
        error: function(error) {
            console.error('保存业务分类失败:', error);
            Dialog.toast('保存失败', {type: 'error'});
        }
    });
}

function editBusiness(businessId) {
    showBusinessModal(businessId, null, null, null);
}

function deleteBusiness(businessId) {
    Dialog.confirm('确定要删除该业务分类吗？', function() {
        $.ajax({
            url: '/buquery/api/admin/business/delete',
            method: 'POST',
            contentType: 'application/json',
            data: JSON.stringify({ businessId: businessId }),
            success: function(response) {
                if (response && response.code === 200) {
                    Dialog.toast('删除成功', {type: 'success'});
                    loadBusinessTree();
                } else {
                    Dialog.toast('删除失败：' + (response.message || '未知错误'), {type: 'error'});
                }
            }
        });
    });
}

function loadMetadataPage() {
    const html = `
        <div class="admin-card">
            <div class="admin-card-header">
                <span class="admin-card-title">字段元数据管理</span>
                <button class="admin-btn admin-btn-primary" onclick="showMetadataModal()" id="addMetadataBtn">新增字段</button>
            </div>
            <div class="admin-toolbar">
                <select id="metadataResourceSelect" class="admin-form-select" style="width:200px;" onchange="loadMetadataList(1)">
                    <option value="">全部资源</option>
                </select>
            </div>
            <div class="admin-table-wrapper">
                <table class="admin-table" id="metadataTable">
                    <thead>
                        <tr>
                            <th>资源编码</th>
                            <th>字段名 (英文)</th>
                            <th>字段名 (中文)</th>
                            <th>展示名称</th>
                            <th>格式化函数</th>
                            <th>是否展示</th>
                            <th>排序</th>
                            <th>创建时间</th>
                            <th>更新时间</th>
                            <th>操作</th>
                        </tr>
                    </thead>
                    <tbody></tbody>
                </table>
            </div>
            <div id="metadata-pagination" class="admin-pagination"></div>
        </div>
    `;
    $('#adminContent').html(html);
    loadResourceSelect('metadataResourceSelect');
    loadMetadataList(1);
}

function loadMetadataList(pageNo) {
    const resourceCode = $('#metadataResourceSelect').val();
    
    if (pageNo) {
        metadataPageState.pageNo = pageNo;
    }
    
    $.ajax({
        url: '/buquery/api/admin/metadata/list',
        method: 'GET',
        data: { 
            resourceCode: resourceCode || undefined,
            pageNo: metadataPageState.pageNo,
            pageItems: metadataPageState.pageSize
        },
        success: function(response) {
            if (response && response.code === 200 && response.data) {
                const list = response.data.list || [];
                const total = response.data.total || 0;
                metadataPageState.total = total;
                renderMetadataTable(list);
                renderMetadataPagination();
            }
        }
    });
}

function renderMetadataPagination() {
    const $pagination = $('#metadata-pagination');
    $pagination.empty();
    
    if (metadataPageState.total === 0) {
        return;
    }
    
    const paginationId = 'pg_metadata';
    $pagination.attr('id', paginationId);
    
    $('#' + paginationId).pagination({
        totalrows: metadataPageState.total,
        pagesize: metadataPageState.pageSize,
        pageno: metadataPageState.pageNo,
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
            metadataPageState.pageNo = pageno;
            metadataPageState.pageSize = pagesize;
            loadMetadataList();
        }
    });
}

function renderMetadataTable(data) {
    const tbody = $('#metadataTable tbody');
    if (!data || data.length === 0) {
        tbody.html('<tr><td colspan="10" class="admin-empty">暂无数据</td></tr>');
        return;
    }
    
    let html = '';
    data.forEach(function(item) {
        const displayTag = item.isDisplay === 1 
            ? '<span class="admin-tag admin-tag-success">是</span>'
            : '<span class="admin-tag admin-tag-info">否</span>';
        html += '<tr>';
        html += '<td class="cell-ellipsis" title="' + (item.resourceCode || '') + '">' + (item.resourceCode || '') + '</td>';
        html += '<td class="cell-ellipsis" title="' + (item.fieldNameEn || '') + '">' + (item.fieldNameEn || '') + '</td>';
        html += '<td class="cell-ellipsis" title="' + (item.fieldNameCn || '') + '">' + (item.fieldNameCn || '') + '</td>';
        html += '<td class="cell-ellipsis" title="' + (item.showFieldName || '') + '">' + (item.showFieldName || '') + '</td>';
        html += '<td>' + (item.fieldFormatFunction || '') + '</td>';
        html += '<td>' + displayTag + '</td>';
        html += '<td>' + (item.displayOrder || 0) + '</td>';
        html += '<td>' + formatTime(item.createTime) + '</td>';
        html += '<td>' + formatTime(item.updateTime) + '</td>';
        html += '<td class="col-actions">';
        html += '<button class="admin-btn admin-btn-sm admin-btn-outline" onclick="editMetadata(' + item.id + ')">编辑</button> ';
        html += '<button class="admin-btn admin-btn-sm admin-btn-danger" onclick="deleteMetadataByFieldNameCn(\'' + (item.fieldNameCn || '').replace(/'/g, "\\'") + '\')">删除</button>';
        html += '</td>';
        html += '</tr>';
    });
    tbody.html(html);
}

function showMetadataModal(id) {
    let title = id ? '编辑字段' : '新增字段';
    const resourceCode = $('#metadataResourceSelect').val();
    
    let html = `
        <div style="display:grid;grid-template-columns:1fr 1fr;gap:15px;">
            <div class="admin-form-item">
                <label class="admin-form-label required">资源</label>
                <input type="text" id="metadataResourceCodeDisplay" class="admin-form-input" readonly style="background:#f5f5f5;">
                <select id="metadataResourceCode" class="admin-form-select">
                    <option value="">请选择资源</option>
                </select>
            </div>
            <div class="admin-form-item">
                <label class="admin-form-label required">字段名 (英文)</label>
                <input type="text" id="fieldNameEn" class="admin-form-input" placeholder="如：user_id">
            </div>
            <div class="admin-form-item">
                <label class="admin-form-label required">字段名 (中文)</label>
                <input type="text" id="fieldNameCn" class="admin-form-input" placeholder="如：用户 ID">
            </div>
            <div class="admin-form-item">
                <label class="admin-form-label required">展示名称</label>
                <input type="text" id="showFieldName" class="admin-form-input" placeholder="如：用户 ID">
            </div>
            <div class="admin-form-item">
                <label class="admin-form-label required">格式化函数</label>
                <select id="fieldFormatFunction" class="admin-form-select">
                    <option value="">请选择</option>
                </select>
            </div>
            <div class="admin-form-item">
                <label class="admin-form-label required">是否展示</label>
                <select id="isDisplay" class="admin-form-select">
                    <option value="1">是</option>
                    <option value="0">否</option>
                </select>
            </div>
            <div class="admin-form-item">
                <label class="admin-form-label required">排序</label>
                <input type="number" id="displayOrder" class="admin-form-input" value="0">
            </div>
        </div>
    `;
    
    showModal(title, html, function() {
        saveMetadata(id);
    });
    
    if (id) {
        $('#metadataResourceCode').hide();
        $('#metadataResourceCodeDisplay').show();
        loadFormatFunctionSelect(function() {
            loadMetadataDetail(id);
        });
    } else {
        $('#metadataResourceCode').show();
        $('#metadataResourceCodeDisplay').hide();
        loadResourceSelect('metadataResourceCode');
        loadFormatFunctionSelect();
    }
}

function loadFormatFunctionSelect(callback) {
    $.ajax({
        url: '/buquery/api/dictionary/list',
        method: 'GET',
        data: { type: 'format_function' },
        success: function(response) {
            if (response && response.code === 200 && response.data) {
                const list = response.data;
                let options = '<option value="">请选择</option>';
                list.forEach(function(item) {
                    options += '<option value="' + item.code + '">' + item.name + '</option>';
                });
                $('#fieldFormatFunction').html(options);
                if (callback) {
                    callback();
                }
            }
        }
    });
}

function loadMetadataDetail(id) {
    $.ajax({
        url: '/buquery/api/admin/metadata/detail',
        method: 'GET',
        data: { id: id },
        success: function(response) {
            if (response && response.code === 200 && response.data) {
                const data = response.data;
                $('#metadataResourceCode').val(data.resourceCode);
                $('#metadataResourceCodeDisplay').val(data.resourceName || data.resourceCode);
                $('#fieldNameEn').val(data.fieldNameEn);
                $('#fieldNameCn').val(data.fieldNameCn);
                $('#showFieldName').val(data.showFieldName);
                $('#fieldFormatFunction').val(data.fieldFormatFunction || '');
                $('#isDisplay').val(data.isDisplay);
                $('#displayOrder').val(data.displayOrder);
            }
        }
    });
}

function saveMetadata(id) {
    const data = {
        resourceCode: $('#metadataResourceCode').val(),
        fieldNameEn: $('#fieldNameEn').val(),
        fieldNameCn: $('#fieldNameCn').val(),
        showFieldName: $('#showFieldName').val(),
        fieldFormatFunction: $('#fieldFormatFunction').val(),
        isDisplay: parseInt($('#isDisplay').val()),
        displayOrder: parseInt($('#displayOrder').val()) || 0
    };
    
    const url = id ? '/buquery/api/admin/metadata/update' : '/buquery/api/admin/metadata/create';
    if (id) {
        data.id = id;
    }
    
    $.ajax({
        url: url,
        method: 'POST',
        contentType: 'application/json',
        data: JSON.stringify(data),
        success: function(response) {
            if (response && response.code === 200) {
                Dialog.toast('保存成功', {type: 'success'});
                hideModal();
                loadMetadataList();
            } else {
                Dialog.toast('保存失败：' + (response.message || '未知错误'), {type: 'error'});
            }
        },
        error: function(error) {
            console.error('保存元数据失败:', error);
            Dialog.toast('保存失败', {type: 'error'});
        }
    });
}

function editMetadata(id) {
    showMetadataModal(id);
}

function deleteMetadataByFieldNameCn(fieldNameCn) {
    Dialog.confirm('确定要删除字段名为"' + fieldNameCn + '"的所有元数据吗？', function() {
        $.ajax({
            url: '/buquery/api/admin/metadata/deleteByFieldNameCn',
            method: 'POST',
            contentType: 'application/json',
            data: JSON.stringify({ fieldNameCn: fieldNameCn }),
            success: function(response) {
                if (response && response.code === 200) {
                    Dialog.toast('删除成功', {type: 'success'});
                    loadMetadataList();
                } else {
                    Dialog.toast('删除失败：' + (response.message || '未知错误'), {type: 'error'});
                }
            },
            error: function(error) {
                console.error('删除失败:', error);
                Dialog.toast('删除失败', {type: 'error'});
            }
        });
    });
}

function deleteMetadata(id) {
    Dialog.confirm('确定要删除该字段元数据吗？', function() {
        $.ajax({
            url: '/buquery/api/admin/metadata/delete',
            method: 'POST',
            contentType: 'application/json',
            data: JSON.stringify({ id: id }),
            success: function(response) {
                if (response && response.code === 200) {
                    Dialog.toast('删除成功', {type: 'success'});
                    loadMetadataList();
                } else {
                    Dialog.toast('删除失败：' + (response.message || '未知错误'), {type: 'error'});
                }
            }
        });
    });
}

function loadDictionaryPage() {
    const html = `
        <div class="admin-card">
            <div class="admin-card-header">
                <span class="admin-card-title">字典列表</span>
                <button class="admin-btn admin-btn-primary" onclick="showDictionaryModal()">新增字典</button>
            </div>
            <div class="admin-toolbar">
                <input type="text" id="dictKeyword" class="admin-form-input" placeholder="关键词" style="width:200px;" onkeypress="if(event.which===13)loadDictionaryList()">
                <button class="admin-btn admin-btn-primary" onclick="loadDictionaryList()">查询</button>
            </div>
            <div class="admin-table-wrapper">
                <table class="admin-table" id="dictionaryTable">
                    <thead>
                        <tr>
                            <th>字典类型</th>
                            <th>编码</th>
                            <th>名称</th>
                            <th>排序</th>
                            <th>创建时间</th>
                            <th>更新时间</th>
                            <th>操作</th>
                        </tr>
                    </thead>
                    <tbody></tbody>
                </table>
            </div>
            <div id="dictionary-pagination" class="admin-pagination"></div>
        </div>
    `;
    $('#adminContent').html(html);
    loadDictionaryList();
}

function loadDictionaryList(pageNo) {
    const keyword = $('#dictKeyword').val();
    dictionaryPageState.keyword = keyword;
    if (pageNo) {
        dictionaryPageState.pageNo = pageNo;
    }
    
    $.ajax({
        url: '/buquery/api/admin/dictionary/list',
        method: 'GET',
        data: { 
            keyword: keyword,
            pageNo: dictionaryPageState.pageNo,
            pageItems: dictionaryPageState.pageSize
        },
        success: function(response) {
            if (response && response.code === 200 && response.data) {
                const list = response.data.list || [];
                const total = response.data.total || 0;
                dictionaryPageState.total = total;
                renderDictionaryTable(list);
                renderDictionaryPagination();
            }
        }
    });
}

function renderDictionaryPagination() {
    const $pagination = $('#dictionary-pagination');
    $pagination.empty();
    
    if (dictionaryPageState.total === 0) {
        return;
    }
    
    const paginationId = 'pg_dictionary';
    $pagination.attr('id', paginationId);
    
    $('#' + paginationId).pagination({
        totalrows: dictionaryPageState.total,
        pagesize: dictionaryPageState.pageSize,
        pageno: dictionaryPageState.pageNo,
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
            dictionaryPageState.pageNo = pageno;
            dictionaryPageState.pageSize = pagesize;
            loadDictionaryList();
        }
    });
}

function renderDictionaryTable(data) {
    const tbody = $('#dictionaryTable tbody');
    if (!data || data.length === 0) {
        tbody.html('<tr><td colspan="7" class="admin-empty">暂无数据</td></tr>');
        return;
    }
    
    let html = '';
    data.forEach(function(item) {
        html += '<tr>';
        html += '<td class="cell-ellipsis" title="' + (item.type || '') + '">' + (item.type || '') + '</td>';
        html += '<td class="cell-ellipsis" title="' + (item.code || '') + '">' + (item.code || '') + '</td>';
        html += '<td class="cell-ellipsis" title="' + (item.name || '') + '">' + (item.name || '') + '</td>';
        html += '<td>' + (item.sortOrder != null ? item.sortOrder : '') + '</td>';
        html += '<td>' + formatTime(item.createTime) + '</td>';
        html += '<td>' + formatTime(item.updateTime) + '</td>';
        html += '<td class="col-actions">';
        html += '<button class="admin-btn admin-btn-sm admin-btn-outline" onclick="editDictionary(' + item.id + ')">编辑</button> ';
        html += '<button class="admin-btn admin-btn-sm admin-btn-danger" onclick="deleteDictionary(' + item.id + ')">删除</button>';
        html += '</td>';
        html += '</tr>';
    });
    tbody.html(html);
}

function showDictionaryModal(id) {
    let title = id ? '编辑字典' : '新增字典';
    const formId = 'dict_' + (id || 'new') + '_' + Date.now();
    
    let html = `
        <div class="admin-form-item">
            <label class="admin-form-label required">字典类型</label>
            <input type="text" id="${formId}_type" class="admin-form-input" placeholder="如：status">
        </div>
        <div class="admin-form-item">
            <label class="admin-form-label required">编码</label>
            <input type="text" id="${formId}_code" class="admin-form-input" placeholder="如：success">
        </div>
        <div class="admin-form-item">
            <label class="admin-form-label required">名称</label>
            <input type="text" id="${formId}_name" class="admin-form-input" placeholder="如：成功">
        </div>
    `;
    
    showModal(title, html, function() {
        saveDictionary(id, formId);
    });
    
    if (id) {
        loadDictionaryDetail(id, formId);
    }
}

function loadDictionaryDetail(id, formId) {
    $.ajax({
        url: '/buquery/api/admin/dictionary/detail',
        method: 'GET',
        data: { id: id },
        success: function(response) {
            if (response && response.code === 200 && response.data) {
                const data = response.data;
                $('#' + formId + '_type').val(data.type);
                $('#' + formId + '_code').val(data.code);
                $('#' + formId + '_name').val(data.name);
            }
        }
    });
}

function saveDictionary(id, formId) {
    const data = {
        type: $('#' + formId + '_type').val(),
        code: $('#' + formId + '_code').val(),
        name: $('#' + formId + '_name').val()
    };
    
    const url = id ? '/buquery/api/admin/dictionary/update' : '/buquery/api/admin/dictionary/create';
    if (id) {
        data.id = id;
    }
    
    $.ajax({
        url: url,
        method: 'POST',
        contentType: 'application/json',
        data: JSON.stringify(data),
        success: function(response) {
            if (response && response.code === 200) {
                Dialog.toast('保存成功', {type: 'success'});
                hideModal();
                loadDictionaryList();
            } else {
                Dialog.toast('保存失败：' + (response.message || '未知错误'), {type: 'error'});
            }
        },
        error: function(error) {
            console.error('保存字典失败:', error);
            Dialog.toast('保存失败', {type: 'error'});
        }
    });
}

function editDictionary(id) {
    showDictionaryModal(id);
}

function deleteDictionary(id) {
    Dialog.confirm('确定要删除该字典吗？', function() {
        $.ajax({
            url: '/buquery/api/admin/dictionary/delete',
            method: 'POST',
            contentType: 'application/json',
            data: JSON.stringify({ id: id }),
            success: function(response) {
                if (response && response.code === 200) {
                    Dialog.toast('删除成功', {type: 'success'});
                    loadDictionaryList();
                } else {
                    Dialog.toast('删除失败：' + (response.message || '未知错误'), {type: 'error'});
                }
            }
        });
    });
}

function loadTaskPage() {
    const html = `
        <div class="admin-card" style="padding:0;overflow:hidden;">
            <iframe src="task.html" frameborder="0" width="100%" height="800px" style="border:none;display:block;"></iframe>
        </div>
    `;
    $('#adminContent').html(html);
}

/*function loadTaskList(pageNo) {
    if (pageNo) {
        taskPageState.pageNo = pageNo;
    }
    
    $.ajax({
        url: '/buquery/api/admin/task/list',
        method: 'GET',
        data: { 
            pageNo: taskPageState.pageNo,
            pageItems: taskPageState.pageSize
        },
        success: function(response) {
            if (response && response.code === 200 && response.data) {
                const list = response.data.list || [];
                const page = response.data.page || {};
                const total = page.totalRows || list.length;
                taskPageState.total = total;
                renderTaskTable(list);
                renderTaskPagination();
            }
        }
    });
}

function renderTaskPagination() {
    const $pagination = $('#task-pagination');
    $pagination.empty();
    
    if (taskPageState.total === 0) {
        return;
    }
    
    const paginationId = 'pg_task';
    $pagination.attr('id', paginationId);
    
    $('#' + paginationId).pagination({
        totalrows: taskPageState.total,
        pagesize: taskPageState.pageSize,
        pageno: taskPageState.pageNo,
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
            taskPageState.pageNo = pageno;
            taskPageState.pageSize = pagesize;
            loadTaskList();
        }
    });
}

function renderTaskTable(data) {
    const tbody = $('#taskTable tbody');
    if (!data || data.length === 0) {
        tbody.html('<tr><td colspan="14" class="admin-empty">暂无数据</td></tr>');
        return;
    }
    
    let html = '';
    data.forEach(function(item) {
        const statusTag = item.status === 'completed' 
            ? '<span class="admin-tag admin-tag-success">已完成</span>'
            : item.status === 'running'
            ? '<span class="admin-tag admin-tag-warning">执行中</span>'
            : item.status === 'failed'
            ? '<span class="admin-tag admin-tag-danger">失败</span>'
            : '<span class="admin-tag admin-tag-info">待执行</span>';
        html += '<tr>';
        html += '<td>' + (item.id || '') + '</td>';
        html += '<td class="cell-ellipsis" title="' + (item.taskId || '') + '">' + (item.taskId || '') + '</td>';
        html += '<td class="cell-ellipsis" title="' + (item.taskName || '') + '">' + (item.taskName || '') + '</td>';
        html += '<td class="cell-ellipsis" title="' + (item.appTypeName || '') + '">' + (item.appTypeName || '') + '</td>';
        html += '<td class="cell-ellipsis" title="' + (item.businessFirstName || '') + '">' + (item.businessFirstName || '') + '</td>';
        html += '<td class="cell-ellipsis" title="' + (item.businessSecondName || '') + '">' + (item.businessSecondName || '') + '</td>';
        html += '<td class="cell-ellipsis" title="' + (item.queryTypeName || '') + '">' + (item.queryTypeName || '') + '</td>';
        html += '<td class="cell-ellipsis" title="' + (item.queryValue || '') + '">' + (item.queryValue || '') + '</td>';
        html += '<td>' + statusTag + '</td>';
        html += '<td>' + (item.totalResultCount || 0) + '</td>';
        html += '<td class="cell-ellipsis" title="' + (item.createUser || '') + '">' + (item.createUser || '') + '</td>';
        html += '<td>' + formatTime(item.createTime) + '</td>';
        html += '<td>' + formatTime(item.completeTime) + '</td>';
        html += '<td class="cell-ellipsis" title="' + (item.remark || '') + '">' + (item.remark || '') + '</td>';
        html += '</tr>';
    });
    tbody.html(html);
}*/

function formatTime(timestamp) {
    if (!timestamp) return '-';
    const date = new Date(timestamp * 1000);
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    const hours = String(date.getHours()).padStart(2, '0');
    const minutes = String(date.getMinutes()).padStart(2, '0');
    const seconds = String(date.getSeconds()).padStart(2, '0');
    return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`;
}

function renderPagination(state, loadFunction, elementId) {
    const $pagination = $(elementId);
    $pagination.empty();
    
    if (state.total === 0) {
        return;
    }
    
    // 生成唯一的 pagination ID
    const paginationId = 'pg' + elementId.replace('#', '').replace('-', '_');
    $pagination.attr('id', paginationId);
    
    $('#' + paginationId).pagination({
        totalrows: state.total,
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
            loadFunction();
        }
    });
}

/**
 * 通用分页初始化函数
 * @param {string} elementId - 分页容器 ID
 * @param {number} total - 总记录数
 * @param {number} pageSize - 每页数量
 * @param {number} pageNo - 当前页码
 * @param {function} loadFunction - 加载数据的函数
 */
function initPagination(elementId, total, pageSize, pageNo, loadFunction) {
    const $pagination = $('#' + elementId);
    $pagination.empty();
    
    if (total === 0) {
        return;
    }
    
    const paginationId = 'pg_' + elementId.replace(/-/g, '_');
    $pagination.attr('id', paginationId);
    
    $('#' + paginationId).pagination({
        totalrows: total,
        pagesize: pageSize,
        pageno: pageNo,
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
            loadFunction(pageno);
        }
    });
}
