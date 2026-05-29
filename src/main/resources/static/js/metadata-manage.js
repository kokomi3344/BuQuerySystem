let currentPage = 1;
const pageSize = 10;
let metadataDataTable = null;
let currentResourceCode = '';

$(document).ready(function() {
    loadResourceOptions();
    initMetadataTable();
    
    $('#filterBtn').click(function() {
        currentPage = 1;
        currentResourceCode = $('#resourceCodeFilter').val();
        loadMetadataList();
    });
});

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
                $('#resourceCodeFilter').html(options);
            }
        }
    });
}

function initMetadataTable() {
    metadataDataTable = $('#metadataTable').DataTable({
        searching: false,
        ordering: false,
        info: false,
        paging: false,
        lengthChange: false,
        language: {
            emptyTable: '暂无数据'
        },
        columns: [
            { data: 'resourceCode' },
            { data: 'fieldNameEn' },
            { data: 'fieldNameCn' },
            { data: 'showFieldName' },
            { data: 'isDisplay' },
            { data: 'displayOrder' },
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
                    return data || '-';
                }
            },
            {
                targets: 4,
                render: function(data) {
                    if (data === 1) {
                        return '<span class="status-badge status-active">展示</span>';
                    } else {
                        return '<span class="status-badge status-inactive">隐藏</span>';
                    }
                }
            },
            {
                targets: 5,
                render: function(data) {
                    return data !== null ? data : '-';
                }
            },
            {
                targets: 6,
                render: function(data, type, row) {
                    return '<div class="action-btns">' +
                        '<button class="btn btn-sm btn-primary" onclick="openMetadataDialog(\'' + data + '\')">编辑</button>' +
                        '</div>';
                }
            }
        ]
    });
    
    loadMetadataList();
}

function loadMetadataList() {
    const params = {
        pageNo: currentPage,
        pageSize: pageSize
    };
    
    if (currentResourceCode) {
        params.resourceCode = currentResourceCode;
    }
    
    $.ajax({
        url: '/buquery/api/metadata/list',
        method: 'GET',
        data: params,
        success: function(response) {
            if (response && response.code === 200 && response.data) {
                const data = response.data.list || [];
                metadataDataTable.clear();
                metadataDataTable.rows.add(data);
                metadataDataTable.draw();
                renderPagination(response.data.page);
            } else {
                metadataDataTable.clear();
                metadataDataTable.draw();
            }
        },
        error: function(error) {
            console.error('加载字段元数据列表失败:', error);
            Dialog.toast('加载字段元数据列表失败', { type: 'error' });
        }
    });
}

function openMetadataDialog(metadataId) {
    let metadata = {};
    
    const dialogContent = '<div class="form-container">' +
        '<div class="form-group">' +
        '<label class="form-label">资源编码</label>' +
        '<input type="text" id="metaResourceCode" class="form-input" readonly>' +
        '</div>' +
        '<div class="form-group">' +
        '<label class="form-label">英文字段名</label>' +
        '<input type="text" id="metaFieldNameEn" class="form-input" readonly>' +
        '</div>' +
        '<div class="form-group">' +
        '<label class="form-label">中文字段名</label>' +
        '<input type="text" id="metaFieldNameCn" class="form-input" placeholder="请输入中文字段名">' +
        '</div>' +
        '<div class="form-group">' +
        '<label class="form-label">展示字段名 <span class="required">*</span></label>' +
        '<input type="text" id="metaShowFieldName" class="form-input" placeholder="请输入展示字段名">' +
        '</div>' +
        '<div class="form-group">' +
        '<label class="form-label">是否展示</label>' +
        '<select id="metaIsDisplay" class="form-select">' +
        '<option value="1">展示</option>' +
        '<option value="0">隐藏</option>' +
        '</select>' +
        '</div>' +
        '<div class="form-group">' +
        '<label class="form-label">展示顺序</label>' +
        '<input type="number" id="metaDisplayOrder" class="form-input" placeholder="请输入展示顺序">' +
        '</div>' +
        '</div>';
    
    Dialog.open({
        title: '编辑字段元数据',
        content: dialogContent,
        width: 500,
        modal: true,
        button: [
            {
                label: '取消',
                intent: 'default'
            },
            {
                label: '保存',
                intent: 'primary',
                click: function() {
                    saveMetadata(metadataId);
                    return false;
                }
            }
        ],
        onShow: function() {
            $.ajax({
                url: '/buquery/api/metadata/list',
                method: 'GET',
                data: { id: metadataId },
                success: function(response) {
                    if (response && response.code === 200 && response.data && response.data.list && response.data.list.length > 0) {
                        metadata = response.data.list[0];
                        $('#metaResourceCode').val(metadata.resourceCode);
                        $('#metaFieldNameEn').val(metadata.fieldNameEn);
                        $('#metaFieldNameCn').val(metadata.fieldNameCn);
                        $('#metaShowFieldName').val(metadata.showFieldName);
                        $('#metaIsDisplay').val(metadata.isDisplay);
                        $('#metaDisplayOrder').val(metadata.displayOrder);
                    }
                }
            });
        }
    });
}

function saveMetadata(metadataId) {
    const showFieldName = $('#metaShowFieldName').val().trim();
    const fieldNameCn = $('#metaFieldNameCn').val().trim();
    const isDisplay = parseInt($('#metaIsDisplay').val());
    const displayOrder = $('#metaDisplayOrder').val() ? parseInt($('#metaDisplayOrder').val()) : 0;
    
    if (!showFieldName) {
        Dialog.toast('请输入展示字段名', { type: 'warning' });
        return;
    }
    
    const data = {
        id: metadataId,
        fieldNameCn: fieldNameCn,
        showFieldName: showFieldName,
        isDisplay: isDisplay,
        displayOrder: displayOrder
    };
    
    $.ajax({
        url: '/buquery/api/metadata/update',
        method: 'POST',
        contentType: 'application/json',
        data: JSON.stringify(data),
        success: function(response) {
            if (response && response.code === 200) {
                Dialog.toast('保存成功', { type: 'success' });
                Dialog.get().close();
                loadMetadataList();
            } else {
                Dialog.toast('保存失败：' + (response.msg || '未知错误'), { type: 'error' });
            }
        },
        error: function(error) {
            console.error('保存字段元数据失败:', error);
            Dialog.toast('保存失败', { type: 'error' });
        }
    });
}

function renderPagination(page) {
    const $pagination = $('#metadata-pagination');
    $pagination.empty();
    
    if (!page || page.totalRows === 0) {
        return;
    }
    
    $pagination.pagination({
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
            loadMetadataList();
        }
    });
}
