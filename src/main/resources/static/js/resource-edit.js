let currentResourceCode = null;
let metadataList = [];
let paramList = [];
let fieldFormatDict = [];
let formatFunctionDict = [];
let queryTypeDict = [];

$(document).ready(function() {
    loadDictionaries();
    
    const resourceCode = CryptoUtils.getUrlParam('resourceCode');
    const viewMode = CryptoUtils.getUrlParam('view');
    
    if (resourceCode) {
        currentResourceCode = resourceCode;
        if (viewMode === 'true') {
            $('#pageTitle').text('查看资源');
            loadResourceDetail();
            enableViewMode();
        } else {
            $('#pageTitle').text('编辑资源');
            loadResourceDetail();
            $('#resourceCodeInput').prop('readonly', true);
        }
    } else {
        paramList.push({
            queryType: '',
            apiQueryType: '',
            apiQueryTypeCn: '',
            isTimeField: 0
        });
        renderParamTable();
    }
    
    $('#resourceCodeInput, #resourceName, #apiUrl, #resultTable').on('input', function() {
        clearErrorIcons();
    });
});

function enableViewMode() {
    $('.admin-container').addClass('view-mode');
    $('input[type="checkbox"]').prop('disabled', true);
    $('select').prop('disabled', true);
    $('input:not([type="checkbox"])').prop('readonly', true);
    
    // 禁用资源参数管理的新增和删除按钮
    $('#addParamRowBtn, #updateMetadataBtn').prop('disabled', true).css('pointer-events', 'none');
}

function loadDictionaries() {
    $.ajax({
        url: '/buquery/api/dictionary/list',
        method: 'GET',
        data: { type: 'field_format' },
        async: false,
        success: function(response) {
            if (response && response.code === 200 && response.data) {
                fieldFormatDict = response.data;
            }
        }
    });
    
    $.ajax({
        url: '/buquery/api/dictionary/list',
        method: 'GET',
        data: { type: 'format_function' },
        async: false,
        success: function(response) {
            if (response && response.code === 200 && response.data) {
                formatFunctionDict = response.data;
            }
        }
    });
    
    $.ajax({
        url: '/buquery/api/dictionary/list',
        method: 'GET',
        data: { type: 'query_type' },
        async: false,
        success: function(response) {
            if (response && response.code === 200 && response.data) {
                queryTypeDict = response.data;
            }
        }
    });
}

function backToResourceList() {
    var encryptedParams = CryptoUtils.encryptUrlParams({ page: 'resource' });
    window.location.href = 'admin.html?' + encryptedParams;
}

function loadResourceDetail() {
    if (!currentResourceCode) return;
    
    $.ajax({
        url: '/buquery/api/admin/resource/detail',
        method: 'GET',
        data: { resourceCode: currentResourceCode },
        success: function(response) {
            if (response && response.code === 200 && response.data) {
                const data = response.data;
                $('#resourceCodeInput').val(data.resourceCode);
                $('#resourceName').val(data.resourceName);
                $('#apiUrl').val(data.apiUrl);
                $('#apiMethod').val(data.apiMethod || 'POST');
                $('#resultTable').val(data.resultTable);
                $('#apiRemark').val(data.apiRemark || '');
                $('#needSchema').prop('checked', data.needSchema == 1);
                $('#needTimeFilter').prop('checked', data.needTimeFilter == 1);
                $('#sortOrder').val(data.sortOrder != null ? data.sortOrder : 0);
                
                loadParams();
                loadMetadata();
            }
        }
    });
}

function loadParams() {
    if (!currentResourceCode) {
        renderParamTable();
        return;
    }
    
    $.ajax({
        url: '/buquery/api/admin/resource-param/list',
        method: 'GET',
        data: { resourceCode: currentResourceCode, pageNo: 1, pageItems: 100 },
        success: function(response) {
            if (response && response.code === 200 && response.data) {
                paramList = response.data.list || [];
                renderParamTable();
            }
        }
    });
}

function renderParamTable() {
    const tbody = $('#paramTable tbody');
    if (!paramList || paramList.length === 0) {
        tbody.html('<tr><td colspan="6" class="admin-empty"></td></tr>');
        return;
    }
    
    const isViewMode = CryptoUtils.getUrlParam('view') === 'true';
    
    let html = '';
    paramList.forEach(function(item, index) {
        let queryTypeOptions = '<option value="">请选择</option>';
        queryTypeDict.forEach(function(d) {
            queryTypeOptions += '<option value="' + d.code + '" ' + (item.queryType === d.code ? 'selected' : '') + '>' + d.name + '</option>';
        });
        
        const isTimeFieldSwitch = '<div class="admin-switch">'
            + '<input type="checkbox" id="isTimeField_' + index + '" class="admin-switch-input" ' + (item.isTimeField === 1 ? 'checked' : '') + ' onchange="updateParamField(' + index + ', \'isTimeField\', this.checked ? 1 : 0)">'
            + '<label for="isTimeField_' + index + '" class="admin-switch-label"></label>'
            + '</div>';
        
        html += '<tr>';
        html += '<td style="display:none;">' + (item.id || index) + '</td>';
        html += '<td><select class="admin-form-select admin-form-select-sm" onchange="updateParamField(' + index + ', \'queryType\', this.value)">' + queryTypeOptions + '</select></td>';
        html += '<td><input type="text" class="admin-form-input admin-form-input-sm" value="' + (item.apiQueryType || '') + '" onchange="updateParamField(' + index + ', \'apiQueryType\', this.value)"></td>';
        html += '<td><input type="text" class="admin-form-input admin-form-input-sm" value="' + (item.apiQueryTypeCn || '') + '" onchange="updateParamField(' + index + ', \'apiQueryTypeCn\', this.value)"></td>';
        html += '<td>' + isTimeFieldSwitch + '</td>';
        html += '<td class="col-actions">';
        if (!isViewMode) {
            html += '<button class="admin-btn admin-btn-icon admin-btn-round-sm" onclick="addParamRow(' + index + ')" title="添加" style="margin-right:10px;">+</button>';
            html += '<button class="admin-btn admin-btn-icon admin-btn-round-sm admin-btn-danger" onclick="deleteParamRow(' + index + ')" title="删除">-</button>';
        } else {
            html += '<button class="admin-btn admin-btn-icon admin-btn-round-sm" disabled title="添加" style="margin-right:10px;pointer-events:none;">+</button>';
            html += '<button class="admin-btn admin-btn-icon admin-btn-round-sm admin-btn-danger" disabled title="删除" style="pointer-events:none;">-</button>';
        }
        html += '</td>';
        html += '</tr>';
    });
    tbody.html(html);
    
    $('.admin-form-select-sm').select2({
        width: '100%',
        placeholder: '请选择',
        allowClear: true,
        language: 'zh-CN',
        minimumResultsForSearch: 5
    });
}

function addParamRow(index) {
    const newRow = {
        queryType: '',
        apiQueryType: '',
        apiQueryTypeCn: '',
        isTimeField: 0
    };
    
    if (index !== undefined && index >= 0) {
        paramList.splice(index + 1, 0, newRow);
    } else {
        paramList.push(newRow);
    }
    renderParamTable();
}

function updateParamField(index, field, value) {
    if (paramList[index]) {
        paramList[index][field] = value;
    }
}

function deleteParamRow(index) {
    if (paramList.length > 1) {
        paramList.splice(index, 1);
        renderParamTable();
    } else {
        Dialog.toast('至少保留一行参数', {type: 'warning', timeout: 1000});
    }
}

function saveParams() {
    if (!currentResourceCode) return;
    
    const promises = [];
    
    paramList.forEach(function(param) {
        if (param.id) {
            promises.push($.ajax({
                url: '/buquery/api/admin/resource-param/update',
                method: 'POST',
                contentType: 'application/json',
                data: JSON.stringify({
                    id: param.id,
                    resourceCode: currentResourceCode,
                    queryType: param.queryType,
                    apiQueryType: param.apiQueryType,
                    apiQueryTypeCn: param.apiQueryTypeCn,
                    isTimeField: param.isTimeField || 0,
                    updateTime: Math.floor(Date.now() / 1000)
                })
            }));
        } else if (param.queryType || param.apiQueryType) {
            promises.push($.ajax({
                url: '/buquery/api/admin/resource-param/create',
                method: 'POST',
                contentType: 'application/json',
                data: JSON.stringify({
                    resourceCode: currentResourceCode,
                queryType: param.queryType,
                apiQueryType: param.apiQueryType,
                apiQueryTypeCn: param.apiQueryTypeCn,
                isTimeField: param.isTimeField || 0,
                createTime: Math.floor(Date.now() / 1000),
                updateTime: Math.floor(Date.now() / 1000)
                })
            }));
        }
    });
    
    return Promise.all(promises);
}

function validateResource() {
    const resourceCode = $('#resourceCodeInput').val();
    const apiUrl = $('#apiUrl').val();
    const resourceName = $('#resourceName').val();
    const resultTable = $('#resultTable').val();
    
    if (!resourceCode || !apiUrl || !resourceName || !resultTable) {
        Dialog.toast('请先填写资源编码、接口地址、资源名称和结果表名', {type: 'error', timeout: 1000});
        return $.Deferred().reject('必填项未填写').promise();
    }
    
    const excludeResourceCode = currentResourceCode || '';
    
    clearErrorIcons();
    
    const deferred = $.Deferred();
    
    $.ajax({
        url: '/buquery/api/admin/resource/checkDuplicate',
        method: 'POST',
        contentType: 'application/json',
        data: JSON.stringify({
            resourceCode: resourceCode,
            apiUrl: apiUrl,
            resourceName: resourceName,
            resultTable: resultTable,
            excludeResourceCode: excludeResourceCode
        }),
        success: function(response) {
            if (response && response.code === 200 && response.data) {
                if (response.data.isDuplicate) {
                    const duplicateFields = response.data.duplicateFields || [];
                    if (duplicateFields.includes('resourceCode')) {
                        showErrorIcon('resourceCodeError');
                    }
                    if (duplicateFields.includes('apiUrl')) {
                        showErrorIcon('apiUrlError');
                    }
                    if (duplicateFields.includes('resourceName')) {
                        showErrorIcon('resourceNameError');
                    }
                    if (duplicateFields.includes('resultTable')) {
                        showErrorIcon('resultTableError');
                    }
                    deferred.reject('资源信息重复');
                    return;
                }
                
                if (!paramList || paramList.length === 0) {
                    Dialog.toast('请先在资源参数管理中添加参数', {type: 'error', timeout: 1000});
                    deferred.reject('未添加资源参数');
                    return;
                }
                
                for (let i = 0; i < paramList.length; i++) {
                    const param = paramList[i];
                    if (!param.queryType || !param.apiQueryType) {
                        Dialog.toast('请填写完整的资源参数（查询类型和 API 参数编码不能为空）', {type: 'error', timeout: 1000});
                        deferred.reject('资源参数不完整');
                        return;
                    }
                }
                
                deferred.resolve();
            } else {
                Dialog.toast('校验失败：' + (response.message || '未知错误'), {type: 'error', timeout: 1000});
                deferred.reject('校验失败');
            }
        },
        error: function(error) {
            console.error('校验失败:', error);
            Dialog.toast('校验失败', {type: 'error', timeout: 1000});
            deferred.reject('校验失败');
        }
    });
    
    return deferred.promise();
}

function testAndFetchMetadata() {
    const resourceCode = $('#resourceCodeInput').val();
    const apiUrl = $('#apiUrl').val();
    const resourceName = $('#resourceName').val();
    const resultTable = $('#resultTable').val();
    
    if (!resourceCode || !apiUrl || !resourceName || !resultTable) {
        Dialog.toast('请先填写资源编码、接口地址、资源名称和结果表名', {type: 'error', timeout: 1000});
        return;
    }
    
    validateResource().done(function() {
        const testParams = [];
        paramList.forEach(function(param) {
            if (param.queryType && param.apiQueryType) {
                testParams.push({
                    queryType: param.queryType,
                    apiQueryType: param.apiQueryType,
                    apiQueryTypeCn: param.apiQueryTypeCn || '',
                    isTimeField: param.isTimeField || 0
                });
            }
        });
        
        if (testParams.length === 0) {
            Dialog.toast('请至少填写一个有效的资源参数', {type: 'error', timeout: 1000});
            return;
        }
        
        $.ajax({
            url: '/buquery/api/admin/resource/test',
            method: 'POST',
            contentType: 'application/json',
            data: JSON.stringify({
                resourceCode: resourceCode,
                apiUrl: apiUrl,
                apiMethod: $('#apiMethod').val(),
                params: testParams
            }),
            success: function(response) {
                if (response && response.code === 200) {
                    Dialog.toast('获取成功', {type: 'success', timeout: 1000});
                    if (response.data && response.data.metadata) {
                        metadataList = response.data.metadata;
                        renderMetadataTable();
                    }
                } else {
                    Dialog.toast('获取失败：' + (response.message || '未知错误'), {type: 'error', timeout: 1000});
                }
            },
            error: function(error) {
                console.error('获取失败:', error);
                Dialog.toast('获取失败，请检查接口地址和网络连接', {type: 'error', timeout: 1000});
            }
        });
    });
}

function showErrorIcon(iconId) {
    $('#' + iconId).show();
}

function clearErrorIcons() {
    $('.admin-form-error-icon').hide();
}

function loadMetadata() {
    const resourceCode = $('#resourceCodeInput').val();
    if (!resourceCode) {
        Dialog.toast('请先填写资源编码', {type: 'warning', timeout: 1000});
        return;
    }
    
    $.ajax({
        url: '/buquery/api/admin/metadata/list',
        method: 'GET',
        data: { 
            resourceCode: resourceCode,
            pageNo: 1,
            pageItems: 100
        },
        success: function(response) {
            if (response && response.code === 200 && response.data) {
                metadataList = response.data.list || [];
                renderMetadataTable();
            }
        }
    });
}

function renderMetadataTable() {
    const tbody = $('#metadataTable tbody');
    if (!metadataList || metadataList.length === 0) {
        tbody.html('<tr><td colspan="10" class="admin-empty">暂无数据，请点击"更新元数据"按钮</td></tr>');
        return;
    }
    
    const isViewMode = CryptoUtils.getUrlParam('view') === 'true';
    
    let html = '';
    metadataList.forEach(function(item, index) {
        const displaySelect = '<select class="admin-form-select admin-form-select-sm" onchange="updateMetadataField(' + index + ', \'isDisplay\', this.value)">'
            + '<option value="1" ' + (item.isDisplay === 1 ? 'selected' : '') + '>是</option>'
            + '<option value="0" ' + (item.isDisplay !== 1 ? 'selected' : '') + '>否</option>'
            + '</select>';
        
        let formatOptions = '<option value="">请选择</option>';
        fieldFormatDict.forEach(function(d) {
            formatOptions += '<option value="' + d.code + '" ' + (item.fieldFormat === d.code ? 'selected' : '') + '>' + d.name + '</option>';
        });
        
        let funcOptions = '<option value="">请选择</option>';
        formatFunctionDict.forEach(function(d) {
            funcOptions += '<option value="' + d.code + '" ' + (item.fieldFormatFunction === d.code ? 'selected' : '') + '>' + d.name + '</option>';
        });
        
        const showFieldNameValue = item.showFieldName || item.fieldNameCn || '';
        
        html += '<tr>';
        html += '<td style="display:none;">' + (index + 1) + '</td>';
        html += '<td><input type="text" class="admin-form-input admin-form-input-sm" value="' + (item.fieldNameEn || '') + '" onchange="updateMetadataField(' + index + ', \'fieldNameEn\', this.value)"></td>';
        html += '<td><input type="text" class="admin-form-input admin-form-input-sm" value="' + (item.fieldNameCn || '') + '" onchange="updateMetadataField(' + index + ', \'fieldNameCn\', this.value)"></td>';
        html += '<td><input type="text" class="admin-form-input admin-form-input-sm" value="' + (item.showFieldEn || '') + '" onchange="updateMetadataField(' + index + ', \'showFieldEn\', this.value)"></td>';
        html += '<td><input type="text" class="admin-form-input admin-form-input-sm" value="' + showFieldNameValue + '" onchange="updateMetadataField(' + index + ', \'showFieldName\', this.value)"></td>';
        html += '<td style="display:none;"><select class="admin-form-select admin-form-select-sm" onchange="updateMetadataField(' + index + ', \'fieldFormat\', this.value)">' + formatOptions + '</select></td>';
        html += '<td><select class="admin-form-select admin-form-select-sm" onchange="updateMetadataField(' + index + ', \'fieldFormatFunction\', this.value)">' + funcOptions + '</select></td>';
        html += '<td>' + displaySelect + '</td>';
        html += '<td><input type="number" class="admin-form-input admin-form-input-sm" value="' + (item.displayOrder || 0) + '" style="width:60px;" onchange="updateMetadataField(' + index + ', \'displayOrder\', this.value)"></td>';
        html += '<td class="col-actions">';
        if (!isViewMode) {
            html += '<button class="admin-btn admin-btn-sm admin-btn-danger" onclick="deleteMetadataRow(' + index + ')">删除</button>';
        } else {
            html += '<button class="admin-btn admin-btn-sm admin-btn-danger" disabled style="pointer-events:none;">删除</button>';
        }
        html += '</td>';
        html += '</tr>';
    });
    tbody.html(html);
}


function addMetadataRow() {
    const resourceCode = $('#resourceCodeInput').val();
    if (!resourceCode) {
        Dialog.toast('请先填写资源编码', {type: 'warning', timeout: 1000});
        return;
    }
    
    metadataList.push({
        resourceCode: resourceCode,
        fieldNameEn: '',
        fieldNameCn: '',
        showFieldName: '',
        fieldType: 'varchar',
        fieldFormat: '',
        fieldFormatFunction: '',
        isDisplay: 1,
        displayOrder: metadataList.length
    });
    renderMetadataTable();
}

function updateMetadataField(index, field, value) {
    if (field === 'isDisplay') {
        value = parseInt(value);
    }
    if (field === 'displayOrder') {
        value = parseInt(value) || 0;
    }
    
    // 先更新当前项
    metadataList[index][field] = value;
    
    // 如果是展示名称字段，需要重新排序
    if (field === 'fieldNameCn') {
        // 展示名称修改后，重新排序整个列表
        metadataList.sort((m1, m2) => {
            const cn1 = m1.fieldNameCn || '';
            const cn2 = m2.fieldNameCn || '';
            return cn1.localeCompare(cn2, 'zh-CN');
        });
        renderMetadataTable();
        return;
    }
    
    // 如果是需要同步的字段，找到所有相同中文名称的项并同步更新
    const syncFields = ['showFieldEn', 'showFieldName', 'fieldFormatFunction', 'isDisplay', 'displayOrder'];
    if (syncFields.includes(field)) {
        const currentItem = metadataList[index];
        const fieldNameCn = currentItem.fieldNameCn;
        
        if (fieldNameCn) {
            metadataList.forEach(function(item, i) {
                if (i !== index && item.fieldNameCn === fieldNameCn) {
                    item[field] = value;
                }
            });
            renderMetadataTable();
        }
    }
}

function cancelResource() {
    backToResourceList();
}

function updateMetadata() {
    testAndFetchMetadata();
}

function deleteMetadataRow(index) {
    const currentItem = metadataList[index];
    const fieldNameCn = currentItem.fieldNameCn;
    
    if (fieldNameCn) {
        // 删除所有相同中文名称的项
        metadataList = metadataList.filter(function(item, i) {
            return i !== index && item.fieldNameCn !== fieldNameCn;
        });
    } else {
        // 如果没有中文名称，只删除当前项
        metadataList.splice(index, 1);
    }
    
    renderMetadataTable();
}

function saveResource() {
    const data = {
        resourceCode: $('#resourceCodeInput').val(),
        resourceName: $('#resourceName').val(),
        apiUrl: $('#apiUrl').val(),
        apiMethod: $('#apiMethod').val(),
        resultTable: $('#resultTable').val(),
        apiRemark: $('#apiRemark').val(),
        needSchema: $('#needSchema').is(':checked') ? 1 : 0,
        needTimeFilter: $('#needTimeFilter').is(':checked') ? 1 : 0,
        sortOrder: parseInt($('#sortOrder').val()) || 0,
        status: 1
    };
    
    if (!data.resourceCode || !data.resourceName || !data.apiUrl || !data.resultTable) {
        Dialog.toast('请填写必填项', {type: 'warning', timeout: 1000});
        return;
    }
    
    validateResource().done(function() {
        const url = currentResourceCode ? '/buquery/api/admin/resource/update' : '/buquery/api/admin/resource/create';
        
        $.ajax({
            url: url,
            method: 'POST',
            contentType: 'application/json',
            data: JSON.stringify(data),
            success: function(response) {
                if (response && response.code === 200) {
                    const resourceCode = data.resourceCode;
                    currentResourceCode = resourceCode;
                    
                    saveParams().then(function() {
                        saveMetadata(resourceCode, data.resultTable);
                    }).catch(function(error) {
                        console.error('保存参数失败:', error);
                        Dialog.toast('保存资源成功，但保存参数失败', {type: 'warning', timeout: 2000});
                        saveMetadata(resourceCode, data.resultTable);
                    });
                } else {
                    Dialog.toast('保存失败：' + (response.message || '未知错误'), {type: 'error', timeout: 1000});
                }
            },
            error: function(error) {
                console.error('保存失败:', error);
                Dialog.toast('保存失败', {type: 'error', timeout: 1000});
            }
        });
    });
}

function saveMetadata(resourceCode, resultTable) {
    if (!metadataList || metadataList.length === 0) {
        Dialog.toast('保存成功', {type: 'success', timeout: 1000});
        setTimeout(function() {
            window.close();
        }, 1000);
        return;
    }
    
    $.ajax({
        url: '/buquery/api/admin/metadata/batchSave',
        method: 'POST',
        contentType: 'application/json',
        data: JSON.stringify({
            resourceCode: resourceCode,
            resultTable: resultTable,
            metadata: metadataList
        }),
        success: function(response) {
            if (response && response.code === 200) {
                Dialog.toast('保存成功', {type: 'success', timeout: 1000});
                setTimeout(function() {
                    window.close();
                }, 1000);
            } else {
                Dialog.toast('元数据保存失败：' + (response.message || '未知错误'), {type: 'error', timeout: 1000});
            }
        },
        error: function(error) {
            console.error('保存元数据失败:', error);
            Dialog.toast('元数据保存失败', {type: 'error', timeout: 1000});
        }
    });
}
