$(document).ready(function() {
    checkAdminPermission();
    loadBusinessFirst();
    
    function checkAdminPermission() {
        $.ajax({
            url: '/buquery/api/permission/admin/page',
            method: 'GET',
            success: function(response) {
                if (response && response.code === 200 && response.data === true) {
                    $('.fh-admin-link').show();
                } else {
                    $('.fh-admin-link').hide();
                }
            },
            error: function(error) {
                console.error('检查后台管理权限失败:', error);
                $('.fh-admin-link').hide();
            }
        });
    }
    
    function loadBusinessFirst() {
        $.ajax({
            url: '/buquery/api/business/firstLevel',
            method: 'GET',
            success: function(response) {
                if (response && response.code === 200 && response.data) {
                    renderModuleSections(response.data);
                }
            },
            error: function(error) {
                console.error('加载业务一级分类失败:', error);
            }
        });
    }
    
    function renderModuleSections(firstLevelList) {
        const icons = [
            'M20 2H4c-1.1 0-2 .9-2 2v18l4-4h14c1.1 0 2-.9 2-2V4c0-1.1-.9-2-2-2zm-2 12H6v-2h12v2zm0-3H6V9h12v2zm0-3H6V6h12v2z',
            'M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z',
            'M10 20v-6h4v6h5v-8h3L12 3 2 12h3v8z',
            'M8 5v14l11-7z',
            'M19 3H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zm-5 14H7v-2h7v2zm3-4H7v-2h10v2zm0-4H7V7h10v2z',
            'M12 7V3H2v18h20V7H12zM6 19H4v-2h2v2zm0-4H4v-2h2v2zm0-4H4V9h2v2zm0-4H4V5h2v2zm4 12H8v-2h2v2zm0-4H8v-2h2v2zm0-4H8V9h2v2zm0-4H8V5h2v2zm10 12h-8v-2h2v-2h-2v-2h2v-2h-2V9h8v10zm-2-8h-2v2h2v-2zm0 4h-2v2h2v-2z',
            'M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-1 17.93c-3.95-.49-7-3.85-7-7.93 0-.62.08-1.21.21-1.79L9 15v1c0 1.1.9 2 2 2v1.93zm6.9-2.54c-.26-.81-1-1.39-1.9-1.39h-1v-3c0-.55-.45-1-1-1H8v-2h2c.55 0 1-.45 1-1V7h2c1.1 0 2-.9 2-2v-.41c2.93 1.19 5 4.06 5 7.41 0 2.08-.8 3.97-2.1 5.39z',
            'M19.35 10.04C18.67 6.59 15.64 4 12 4 9.11 4 6.6 5.64 5.35 8.04 2.34 8.36 0 10.91 0 14c0 3.31 2.69 6 6 6h13c2.76 0 5-2.24 5-5 0-2.64-2.05-4.78-4.65-4.96z',
            'M15.5 14h-.79l-.28-.27C15.41 12.59 16 11.11 16 9.5 16 5.91 13.09 3 9.5 3S3 5.91 3 9.5 5.91 16 9.5 16c1.61 0 3.09-.59 4.23-1.57l.27.28v.79l5 4.99L20.49 19l-4.99-5zm-6 0C7.01 14 5 11.99 5 9.5S7.01 5 9.5 5 14 7.01 14 9.5 11.99 14 9.5 14z',
            'M11.99 2C6.47 2 2 6.48 2 12s4.47 10 9.99 10C17.52 22 22 17.52 22 12S17.52 2 11.99 2zM12 20c-4.42 0-8-3.58-8-8s3.58-8 8-8 8 3.58 8 8-3.58 8-8 8zm3.5-9c.83 0 1.5-.67 1.5-1.5S16.33 8 15.5 8 14 8.67 14 9.5s.67 1.5 1.5 1.5zm-7 0c.83 0 1.5-.67 1.5-1.5S9.33 8 8.5 8 7 8.67 7 9.5 7.67 11 8.5 11zm3.5 6.5c2.33 0 4.31-1.46 5.11-3.5H6.89c.8 2.04 2.78 3.5 5.11 3.5z'
        ];
        
        let html = '';
        firstLevelList.forEach(function(firstLevel, index) {
            html += `
                <div class="fh-module-section" data-first="${firstLevel.businessFirst}">
                    <div class="fh-module-title-row">
                        <h2 class="fh-module-title">${firstLevel.businessFirstName}</h2>
                        <a href="javascript:void(0)" class="fh-task-list-link" data-first="${firstLevel.businessFirst}" data-name="${firstLevel.businessFirstName}">任务列表</a>
                    </div>
                    <div class="fh-app-grid" id="appGrid_${firstLevel.businessFirst}">
                        <div class="fh-loading">加载中...</div>
                    </div>
                </div>
            `;
        });
        $('#mainContainer').html(html);
        
        $('.fh-task-list-link').off('click').on('click', function() {
            const businessFirst = $(this).data('first');
            const firstName = $(this).data('name');
            var encryptedParams = CryptoUtils.encryptUrlParams({ first: businessFirst, firstName: firstName });
            window.open('task.html?' + encryptedParams, '_blank');
        });
        
        firstLevelList.forEach(function(firstLevel, index) {
            loadSecondLevel(firstLevel.businessFirst, icons, index);
        });
    }
    
    function loadSecondLevel(businessFirst, icons, iconIndex) {
        $.ajax({
            url: '/buquery/api/business/secondLevel',
            method: 'GET',
            data: { businessFirst: businessFirst },
            success: function(response) {
                if (response && response.code === 200 && response.data) {
                    renderAppGrid(businessFirst, response.data, icons, iconIndex);
                } else {
                    $(`#appGrid_${businessFirst}`).html('<div class="fh-placeholder-section"><p>暂无数据</p></div>');
                }
            },
            error: function(error) {
                console.error('加载业务二级分类失败:', error);
                $(`#appGrid_${businessFirst}`).html('<div class="fh-placeholder-section"><p>加载失败</p></div>');
            }
        });
    }
    
    function renderAppGrid(businessFirst, secondLevelList, icons, iconIndex) {
        let html = '';
        secondLevelList.forEach(function(secondLevel, index) {
            const iconPath = icons[(iconIndex + index) % icons.length];

            const description = secondLevel.businessSecondDescription || '点击进入查询';
            const isBatch = secondLevel.businessSecondBatchBool == 1;
            const batchTag = isBatch ? '<span class="fh-batch-tag">批量</span>' : '';
            html += `
                <div class="fh-app-card" data-first="${businessFirst}" data-second="${secondLevel.businessSecond}" data-batch="${isBatch ? 1 : 0}">
                    ${batchTag}
                    <div class="fh-card-icon">
                        <svg viewBox="0 0 24 24" width="40" height="40" fill="currentColor">
                            <path d="${iconPath}"/>
                        </svg>
                    </div>
                    <div class="fh-card-info">
                        <div class="fh-card-name">${secondLevel.businessSecondName}</div>
                        <div class="fh-card-desc">${description}</div>
                    </div>
                </div>
            `;
        });
        $(`#appGrid_${businessFirst}`).html(html);
        
        bindCardEvents();
    }
    
    function bindCardEvents() {
        $('.fh-app-card').off('click').on('click', function() {
            const businessFirst = $(this).data('first');
            const businessSecond = $(this).data('second');
            const isBatch = $(this).data('batch') == 1;
            var encryptedParams = CryptoUtils.encryptUrlParams({ first: businessFirst, second: businessSecond });
            
            if (isBatch) {
                window.open('batch_search.html?' + encryptedParams, '_blank');
            } else {
                window.open('search.html?' + encryptedParams, '_blank');
            }
        });
    }
});