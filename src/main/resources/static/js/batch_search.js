$(document).ready(function() {
    const businessFirst = CryptoUtils.getUrlParam('first');
    const businessSecond = CryptoUtils.getUrlParam('second');
    
    let allQueryTypes = [];
    let selectedBusinessId = null;
    let selectedQueryType = null;
    let allResources = [];
    let selectedTimeType = '24h';
    let startTimeValue = '';
    let endTimeValue = '';
    let queryTypeValidationRules = {};
    let isUploadedMode = false;
    let uploadedLines = [];
    
    loadQueryTypeValidationRules();
    loadThirdLevel();
    
    function loadQueryTypeValidationRules() {
        $.ajax({
            url: '/buquery/api/dictionary/list',
            method: 'GET',
            data: { type: 'query_type' },
            success: function(response) {
                if (response && response.code === 200 && response.data) {
                    response.data.forEach(function(item) {
                        if (item.remark) {
                            queryTypeValidationRules[item.code] = item.remark;
                        }
                    });
                }
            }
        });
    }
    
    function loadThirdLevel() {
        if (!businessFirst || !businessSecond) {
            Dialog.toast('参数错误', {type: 'error'});
            return;
        }
        $.ajax({
            url: '/buquery/api/business/thirdList',
            method: 'GET',
            data: { businessFirst: businessFirst, businessSecond: businessSecond },
            success: function(response) {
                if (response && response.code === 200 && response.data) {
                    allQueryTypes = response.data;
                    renderQueryTypeList(response.data);
                    loadAllResources(response.data);
                }
            },
            error: function(error) {
                Dialog.toast('加载查询类型失败', {type: 'error'});
            }
        });
    }
    
    function loadAllResources(queryTypes) {
        if (!queryTypes || queryTypes.length === 0) {
            $('#resourceList').html('<span class="no-resource-tip">暂无可用资源</span>');
            return;
        }
        
        const resourceMap = new Map();
        let loadedCount = 0;
        
        queryTypes.forEach(function(item) {
            $.ajax({
                url: '/buquery/api/resource/listByBusinessId',
                method: 'GET',
                data: { businessId: item.businessId },
                success: function(response) {
                    if (response && response.code === 200 && response.data) {
                        response.data.forEach(function(resource) {
                            if (!resourceMap.has(resource.resourceCode)) {
                                resourceMap.set(resource.resourceCode, {
                                    resourceCode: resource.resourceCode,
                                    resourceName: resource.resourceName,
                                    timeFilter: resource.timeFilter,
                                    businessIds: [item.businessId]
                                });
                            } else {
                                const existing = resourceMap.get(resource.resourceCode);
                                if (!existing.businessIds.includes(item.businessId)) {
                                    existing.businessIds.push(item.businessId);
                                }
                            }
                        });
                    }
                    
                    loadedCount++;
                    if (loadedCount === queryTypes.length) {
                        allResources = Array.from(resourceMap.values());
                        allResources.sort(function(a, b) {
                            return (a.resourceCode || '').localeCompare(b.resourceCode || '');
                        });
                        renderResourceSelect(allResources);
                    }
                },
                error: function(error) {
                    loadedCount++;
                    if (loadedCount === queryTypes.length) {
                        allResources = Array.from(resourceMap.values());
                        allResources.sort(function(a, b) {
                            return (a.resourceCode || '').localeCompare(b.resourceCode || '');
                        });
                        renderResourceSelect(allResources);
                    }
                }
            });
        });
    }
    
    function renderQueryTypeList(thirdList) {
        let html = '';
        thirdList.forEach(function(item, index) {
            const checked = index === 0 ? 'checked' : '';
            html += `
                <label class="query-type-item">
                    <input type="radio" name="queryType" value="${item.businessThird}" data-id="${item.businessId}" data-name="${item.businessThirdName}" ${checked}>
                    <span>${item.businessThirdName}</span>
                </label>
            `;
        });
        $('#queryTypeList').html(html);
        
        if (thirdList.length > 0) {
            selectedBusinessId = thirdList[0].businessId;
            selectedQueryType = thirdList[0].businessThird;
            updateAppTitle(thirdList[0].businessThirdName);
        }
    }
    
    function updateAppTitle(queryTypeName) {
        $('#appTitle').text('批量任务创建 - ' + queryTypeName);
    }
    
    function renderResourceSelect(resources) {
        if (!resources || resources.length === 0) {
            $('#resourceList').html('<span class="no-resource-tip">暂无可用资源</span>');
            updateTimeFilterVisibility(false);
            return;
        }
        
        let html = `
            <label class="resource-item resource-select-all">
                <input type="checkbox" id="resourceSelectAll">
                <span>全选</span>
            </label>
        `;
        resources.forEach(function(resource) {
            html += `
                <label class="resource-item" data-time-filter="${resource.timeFilter || 0}" data-business-ids="${resource.businessIds.join(',')}">
                    <input type="checkbox" value="${resource.resourceCode}">
                    <span>${resource.resourceName || resource.resourceCode}</span>
                </label>
            `;
        });
        $('#resourceList').html(html);
        
        $('#resourceSelectAll').prop('checked', true);
        $('#resourceSelectAll').closest('.resource-item').addClass('active');
        $('#resourceList .resource-item:not(.resource-select-all) input[type="checkbox"]').each(function() {
            $(this).prop('checked', true);
            $(this).closest('.resource-item').addClass('active');
        });
        
        let allBusinessIds = [];
        let hasTimeFilter = false;
        resources.forEach(function(resource) {
            const businessIds = resource.businessIds || [];
            allBusinessIds = allBusinessIds.concat(businessIds);
            if (resource.timeFilter === 1) {
                hasTimeFilter = true;
            }
        });
        allBusinessIds = [...new Set(allBusinessIds)];
        
        const filteredQueryTypes = allQueryTypes.filter(function(item) {
            return allBusinessIds.includes(item.businessId);
        });
        
        renderQueryTypeList(filteredQueryTypes);
        
        if (filteredQueryTypes.length > 0) {
            selectedBusinessId = filteredQueryTypes[0].businessId;
            selectedQueryType = filteredQueryTypes[0].businessThird;
            updateResourceDisabledState(selectedBusinessId);
        }
        
        updateTimeFilterVisibility(hasTimeFilter);
    }
    
    function updateTimeFilterVisibility(hasTimeFilter) {
        if (hasTimeFilter) {
            $('.fh-time-range').show();
        } else {
            $('.fh-time-range').hide();
        }
    }
    
    $('#queryTypeList').on('change', 'input[type="radio"]', function() {
        selectedBusinessId = parseInt($(this).data('id'));
        selectedQueryType = $(this).val();
        updateAppTitle($(this).data('name'));
        
        updateResourceDisabledState(selectedBusinessId);
    });
    
    function updateResourceDisabledState(businessId) {
        const $resources = $('#resourceList .resource-item:not(.resource-select-all)');
        
        $resources.each(function() {
            const businessIdsStr = $(this).data('business-ids');
            const businessIds = businessIdsStr ? businessIdsStr.toString().split(',').map(Number) : [];
            
            if (businessIds.includes(businessId)) {
                $(this).removeClass('disabled');
            } else {
                $(this).addClass('disabled');
                $(this).find('input[type="checkbox"]').prop('checked', false);
                $(this).removeClass('active');
            }
        });
        
        const totalResources = $('#resourceList .resource-item:not(.resource-select-all):not(.disabled)').length;
        const selectedResources = $('#resourceList .resource-item:not(.resource-select-all):not(.disabled) input[type="checkbox"]:checked').length;
        
        if (selectedResources === totalResources && totalResources > 0) {
            $('#resourceSelectAll').prop('checked', true);
            $('#resourceSelectAll').closest('.resource-item').addClass('active');
        } else {
            $('#resourceSelectAll').prop('checked', false);
            $('#resourceSelectAll').closest('.resource-item').removeClass('active');
        }
    }
    
    $('#resourceList').on('change', '#resourceSelectAll', function() {
        const isChecked = $(this).prop('checked');
        
        if (isChecked) {
            $(this).closest('.resource-item').addClass('active');
        } else {
            $(this).closest('.resource-item').removeClass('active');
        }
        
        $('#resourceList .resource-item:not(.resource-select-all):not(.disabled) input[type="checkbox"]').each(function() {
            $(this).prop('checked', isChecked);
            if (isChecked) {
                $(this).closest('.resource-item').addClass('active');
            } else {
                $(this).closest('.resource-item').removeClass('active');
            }
        });
        
        const selectedResources = $('#resourceList .resource-item:not(.resource-select-all):not(.disabled) input[type="checkbox"]:checked');
        
        if (selectedResources.length === 0) {
            updateTimeFilterVisibility(false);
            return;
        }
        
        let hasTimeFilter = false;
        selectedResources.each(function() {
            const $item = $(this).closest('.resource-item');
            const timeFilter = $item.data('time-filter');
            if (timeFilter === 1) {
                hasTimeFilter = true;
            }
        });
        
        updateTimeFilterVisibility(hasTimeFilter);
    });
    
    $('#resourceList').on('change', '.resource-item:not(.resource-select-all):not(.disabled) input[type="checkbox"]', function() {
        const $label = $(this).closest('.resource-item');
        
        if ($(this).prop('checked')) {
            $label.addClass('active');
        } else {
            $label.removeClass('active');
        }
        
        const totalResources = $('#resourceList .resource-item:not(.resource-select-all):not(.disabled) input[type="checkbox"]').length;
        const selectedResources = $('#resourceList .resource-item:not(.resource-select-all):not(.disabled) input[type="checkbox"]:checked').length;
        
        if (selectedResources === totalResources && totalResources > 0) {
            $('#resourceSelectAll').prop('checked', true);
            $('#resourceSelectAll').closest('.resource-item').addClass('active');
        } else {
            $('#resourceSelectAll').prop('checked', false);
            $('#resourceSelectAll').closest('.resource-item').removeClass('active');
        }
        
        if (selectedResources === 0) {
            updateTimeFilterVisibility(false);
            return;
        }
        
        let hasTimeFilter = false;
        $('#resourceList .resource-item:not(.resource-select-all):not(.disabled) input[type="checkbox"]:checked').each(function() {
            const $item = $(this).closest('.resource-item');
            const timeFilter = $item.data('time-filter');
            if (timeFilter === 1) {
                hasTimeFilter = true;
            }
        });
        
        updateTimeFilterVisibility(hasTimeFilter);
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
    
    $('#batchEditor').on('input', function() {
        updateQueryValuesCount();
        updateLineNumbers();
    });
    
    $('#batchEditor').on('scroll', function() {
        $('#lineNumbers').scrollTop($(this).scrollTop());
    });
    
    $('#batchEditor').on('focus', function() {
        $('.batch-editor-wrapper').removeClass('validation-error');
    });
    
    $('#batchEditor').on('keydown', function(e) {
        if (e.key === 'Enter') {
            document.execCommand('insertLineBreak');
            e.preventDefault();
        }
    });
    
    $('#uploadBtn').click(function() {
        $('#fileInput').click();
    });
    
    $('#fileInput').change(function(e) {
        const file = e.target.files[0];
        if (!file) return;
        
        const reader = new FileReader();
        reader.onload = function(e) {
            try {
                const data = new Uint8Array(e.target.result);
                const workbook = XLSX.read(data, { type: 'array' });
                
                const firstSheet = workbook.Sheets[workbook.SheetNames[0]];
                const jsonData = XLSX.utils.sheet_to_json(firstSheet, { header: 1 });
                
                uploadedLines = [];
                for (let i = 1; i < jsonData.length; i++) {
                    if (jsonData[i] && jsonData[i][0]) {
                        const value = String(jsonData[i][0]).trim();
                        if (value) {
                            uploadedLines.push(value);
                        }
                    }
                }
                
                isUploadedMode = true;
                renderUploadedLines();
                validateAndHighlightErrors();
                
                Dialog.toast('成功导入 ' + uploadedLines.length + ' 条数据', {type: 'success'});
            } catch (err) {
                Dialog.toast('文件解析失败：' + err.message, {type: 'error'});
            }
        };
        reader.readAsArrayBuffer(file);
        
        $('#fileInput').val('');
    });
    
    function renderUploadedLines() {
        let editorHtml = '';
        uploadedLines.forEach(function(line, index) {
            const escapedLine = line.replace(/</g, '&lt;').replace(/>/g, '&gt;');
            editorHtml += '<div class="line-wrapper" data-index="' + index + '">' +
                '<div class="line-content">' + escapedLine + '</div>' +
                '<div class="line-delete-btn" title="删除">×</div>' +
                '</div>';
        });
        $('#batchEditor').html(editorHtml);
        $('#batchEditor').attr('contenteditable', 'false').addClass('readonly');
        updateLineNumbers();
        updateQueryValuesCount();
    }
    
    function validateAndHighlightErrors() {
        if (!selectedQueryType || uploadedLines.length === 0) return;
        
        const invalidItems = validateAllQueryValues(selectedQueryType, uploadedLines);
        const invalidLines = new Set(invalidItems.map(item => item.line));
        
        $('.line-wrapper').each(function(index) {
            const lineNum = index + 1;
            if (invalidLines.has(lineNum)) {
                $(this).addClass('error');
            }
        });
        
        $('.line-number').each(function(index) {
            const lineNum = index + 1;
            if (invalidLines.has(lineNum)) {
                $(this).addClass('error');
            }
        });
        
        if (invalidItems.length > 0) {
            $('.batch-editor-wrapper').addClass('validation-error');
            $('#errorActions').show();
        } else {
            $('.batch-editor-wrapper').removeClass('validation-error');
            $('#errorActions').hide();
        }
    }
    
    $('#batchEditor').on('click', '.line-delete-btn', function() {
        const $wrapper = $(this).closest('.line-wrapper');
        const index = $wrapper.data('index');
        
        if (isUploadedMode) {
            uploadedLines.splice(index, 1);
            renderUploadedLines();
            validateAndHighlightErrors();
        } else {
            let lines = getEditorLines();
            lines.splice(index, 1);
            
            let editorHtml = '';
            lines.forEach(function(line, lineIndex) {
                const escapedLine = line.replace(/</g, '&lt;').replace(/>/g, '&gt;');
                editorHtml += '<div class="line-wrapper" data-index="' + lineIndex + '">' +
                    '<div class="line-content">' + escapedLine + '</div>' +
                    '<div class="line-delete-btn" title="删除">×</div>' +
                    '</div>';
            });
            $('#batchEditor').html(editorHtml);
            updateLineNumbers();
            updateQueryValuesCount();
            
            const invalidItems = validateAllQueryValues(selectedQueryType, lines);
            if (invalidItems.length > 0) {
                const invalidLines = new Set(invalidItems.map(item => item.line));
                
                $('.line-wrapper').each(function(idx) {
                    const lineNum = idx + 1;
                    if (invalidLines.has(lineNum)) {
                        $(this).addClass('error');
                    }
                });
                
                $('.line-number').each(function(idx) {
                    const lineNum = idx + 1;
                    if (invalidLines.has(lineNum)) {
                        $(this).addClass('error');
                    }
                });
                
                $('.batch-editor-wrapper').addClass('validation-error');
                $('#errorActions').show();
            } else {
                $('.batch-editor-wrapper').removeClass('validation-error');
                $('#errorActions').hide();
                clearHighlight();
            }
        }
    });
    
    $('#deleteAllErrors').click(function() {
        if (!selectedQueryType) return;
        
        if (isUploadedMode) {
            const invalidItems = validateAllQueryValues(selectedQueryType, uploadedLines);
            const invalidValues = new Set(invalidItems.map(item => item.value));
            
            uploadedLines = uploadedLines.filter(function(line) {
                return !invalidValues.has(line);
            });
            
            renderUploadedLines();
            validateAndHighlightErrors();
        } else {
            let lines = getEditorLines();
            const invalidItems = validateAllQueryValues(selectedQueryType, lines);
            const invalidValues = new Set(invalidItems.map(item => item.value));
            
            lines = lines.filter(function(line) {
                return !invalidValues.has(line);
            });
            
            let editorHtml = '';
            lines.forEach(function(line, lineIndex) {
                const escapedLine = line.replace(/</g, '&lt;').replace(/>/g, '&gt;');
                editorHtml += '<div class="line-wrapper" data-index="' + lineIndex + '">' +
                    '<div class="line-content">' + escapedLine + '</div>' +
                    '<div class="line-delete-btn" title="删除">×</div>' +
                    '</div>';
            });
            $('#batchEditor').html(editorHtml);
            updateLineNumbers();
            updateQueryValuesCount();
            
            clearHighlight();
        }
    });
    
    function updateLineNumbers() {
        const lines = getEditorLines();
        let html = '';
        for (let i = 1; i <= lines.length; i++) {
            html += '<div class="line-number">' + i + '</div>';
        }
        $('#lineNumbers').html(html);
    }
    
    function getEditorLines() {
        if (isUploadedMode) {
            return uploadedLines;
        }
        
        const $wrappers = $('.line-wrapper');
        if ($wrappers.length > 0) {
            const lines = [];
            $wrappers.each(function() {
                const text = $(this).find('.line-content').text();
                lines.push(text);
            });
            return lines;
        }
        
        const editor = document.getElementById('batchEditor');
        let text = editor.innerText || editor.textContent;
        if (!text) return [];
        
        let lines = text.split('\n');
        
        if (lines.length > 0 && lines[lines.length - 1] === '') {
            lines = lines.slice(0, -1);
        }
        
        return lines;
    }
    
    function updateQueryValuesCount() {
        const values = getUniqueQueryValues();
        $('#queryValuesCount').text('已输入：' + values.length + ' 条');
    }
    
    function getUniqueQueryValues() {
        if (isUploadedMode) {
            const uniqueValues = [];
            const seen = new Set();
            for (let line of uploadedLines) {
                if (line && !seen.has(line)) {
                    seen.add(line);
                    uniqueValues.push(line);
                }
            }
            return uniqueValues;
        }
        
        const lines = getEditorLines();
        const uniqueValues = [];
        const seen = new Set();
        
        for (let line of lines) {
            const value = line.trim();
            if (value && !seen.has(value)) {
                seen.add(value);
                uniqueValues.push(value);
            }
        }
        
        return uniqueValues;
    }
    
    function validateQueryValue(queryType, value) {
        const regex = queryTypeValidationRules[queryType];
        
        if (!regex) {
            return { valid: true };
        }
        
        try {
            const reg = new RegExp(regex);
            const valid = reg.test(value);
            
            return {
                valid: valid,
                message: valid ? '' : '格式不正确'
            };
        } catch (e) {
            return { valid: true };
        }
    }
    
    function validateAllQueryValues(queryType, queryValues) {
        const invalidItems = [];
        
        queryValues.forEach(function(value, index) {
            const result = validateQueryValue(queryType, value);
            if (!result.valid) {
                invalidItems.push({
                    line: index + 1,
                    value: value,
                    message: result.message
                });
            }
        });
        
        return invalidItems;
    }
    
    function highlightInvalidLines(invalidItems) {
        const lines = getEditorLines();
        const invalidLines = new Set(invalidItems.map(item => item.line));
        
        let editorHtml = '';
        lines.forEach(function(line, index) {
            const lineNum = index + 1;
            const isError = invalidLines.has(lineNum);
            const errorClass = isError ? ' error' : '';
            const escapedLine = line.replace(/</g, '&lt;').replace(/>/g, '&gt;');
            editorHtml += '<div class="line-wrapper' + errorClass + '" data-index="' + index + '">' +
                '<div class="line-content">' + escapedLine + '</div>' +
                '<div class="line-delete-btn" title="删除">×</div>' +
                '</div>';
        });
        
        $('#batchEditor').html(editorHtml);
        $('#batchEditor').attr('contenteditable', 'false').addClass('readonly');
        
        let lineNumbersHtml = '';
        lines.forEach(function(line, index) {
            const lineNum = index + 1;
            const isError = invalidLines.has(lineNum);
            const errorClass = isError ? ' error' : '';
            lineNumbersHtml += '<div class="line-number' + errorClass + '">' + lineNum + '</div>';
        });
        $('#lineNumbers').html(lineNumbersHtml);
        
        if (invalidItems.length > 0) {
            $('.batch-editor-wrapper').addClass('validation-error');
            $('#errorActions').show();
        } else {
            $('.batch-editor-wrapper').removeClass('validation-error');
            $('#errorActions').hide();
        }
    }
    
    function clearHighlight() {
        $('.batch-editor-wrapper').removeClass('validation-error');
        $('#errorActions').hide();
        $('#batchEditor').attr('contenteditable', 'true').removeClass('readonly');
    }
    
    $('#batchCreateBtn').click(function() {
        const queryValues = getUniqueQueryValues();
        
        if (queryValues.length === 0) {
            Dialog.toast('请输入至少一个查询值', {type: 'warning'});
            return;
        }
        
        if (!selectedQueryType) {
            Dialog.toast('请选择查询类型', {type: 'warning'});
            return;
        }
        
        const selectedResourceCodes = [];
        $('#resourceList .resource-item:not(.resource-select-all):not(.disabled) input[type="checkbox"]:checked').each(function() {
            selectedResourceCodes.push($(this).val());
        });
        
        if (selectedResourceCodes.length === 0) {
            Dialog.toast('请至少选择一个资源', {type: 'warning'});
            return;
        }
        
        if (isUploadedMode) {
            const invalidItems = validateAllQueryValues(selectedQueryType, uploadedLines);
            if (invalidItems.length > 0) {
                Dialog.toast('存在 ' + invalidItems.length + ' 条格式错误的数据，请删除后再提交', {type: 'warning'});
                return;
            }
        } else {
            const invalidItems = validateAllQueryValues(selectedQueryType, queryValues);
            if (invalidItems.length > 0) {
                highlightInvalidLines(invalidItems);
                return;
            }
        }
        
        clearHighlight();
        
        const paramsList = [];
        queryValues.forEach(function(queryValue) {
            paramsList.push({
                queryType: selectedQueryType,
                queryValue: queryValue,
                resourceCodes: selectedResourceCodes
            });
        });
        
        const taskData = {
            businessFirst: businessFirst,
            businessSecond: businessSecond,
            businessThird: selectedQueryType,
            params: paramsList,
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
                    Dialog.toast('成功创建 ' + queryValues.length + ' 个任务', {type: 'success'});
                    setTimeout(function() {
                        var encryptedParams = CryptoUtils.encryptUrlParams({ first: businessFirst, second: businessSecond });
                        window.open('task.html?' + encryptedParams, '_blank');
                    }, 1000);
                } else {
                    Dialog.toast('创建失败：' + (response.message || '未知错误'), {type: 'error'});
                }
            },
            error: function(error) {
                Dialog.toast('创建失败，请稍后重试', {type: 'error'});
            }
        });
    });
});
