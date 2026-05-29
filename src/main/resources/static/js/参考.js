$(document).ready(function() {
    // 加载统计数据
    loadStatistics();
    // 加载预警记录
    loadAlertList();
});

/**
 * 加载首页统计数据
 * 从后端获取模块实例统计信息并渲染
 */
function loadStatistics() {
    apiRequest('/home/statistics')
        .then(function(response) {
            if (response && response.code === 200) {
                const moduleStats = response.data;
                renderModuleStats(moduleStats);
            }
        })
        .catch(function(error) {
            console.error('加载统计数据失败:', error);
            showError('加载统计数据失败');
        });
}

/**
 * 渲染模块统计信息
 * 根据后端返回的模块统计数据，动态生成统计卡片
 * @param {Object} moduleStats 模块统计数据
 */
function renderModuleStats(moduleStats) {
    const $container = $('#moduleStats');
    if (!moduleStats || Object.keys(moduleStats).length === 0) {
        $container.html('<div class="empty-data">暂无模块数据</div>');
        return;
    }
    
    let html = '';
    Object.values(moduleStats).forEach(function(module) {
        html += `
            <div class="module-stat">
                <div class="module-name">${module.moduleName}</div>
                <div class="module-status">
                    <div class="status-item total">
                        <span class="status-label">总量</span>
                        <span class="status-value">${module.total || 0}</span>
                    </div>
                    <div class="status-item normal">
                        <span class="status-label">正常</span>
                        <span class="status-value">${module.normal || 0}</span>
                    </div>
                    <div class="status-item warning">
                        <span class="status-label">警告</span>
                        <span class="status-value">${module.warning || 0}</span>
                    </div>
                    <div class="status-item error">
                        <span class="status-label">错误</span>
                        <span class="status-value">${module.error || 0}</span>
                    </div>
                </div>
            </div>
        `;
    });
    
    $container.html(html);
}

/**
 * 加载预警记录
 * 从后端获取最新的预警记录并渲染
 */
function loadAlertList() {
    apiRequest('/home/alert/list')
        .then(function(response) {
            if (response && response.code === 200) {
                const alertList = response.data;
                renderAlertList(alertList);
            }
        })
        .catch(function(error) {
            console.error('加载预警记录失败:', error);
            showError('加载预警记录失败');
        });
}

/**
 * 渲染预警记录列表
 * 根据后端返回的预警记录数据，动态生成记录列表
 * @param {Array} alertList 预警记录列表
 */
function renderAlertList(alertList) {
    const $container = $('.alert-list');
    if (!alertList || alertList.length === 0) {
        $container.html('<div class="empty-data">暂无告警记录</div>');
        return;
    }
    
    let html = '';
    alertList.forEach(function(alert) {
        html += `
            <div class="alert-item">
                <span class="alert-time">${alert.alertTime || ''}</span>
                <span class="alert-title">${alert.alertTitle || ''}</span>
                <span class="alert-level">${alert.alertLevel || ''}</span>
            </div>
        `;
    });
    
    $container.html(html);
}

/**
 * 显示错误信息
 * @param {string} message 错误信息
 */
function showError(message) {
    alert(message);
}

/**
 * 显示加载中状态
 * @param {jQuery} $element 要显示加载状态的元素
 */
function showLoading($element) {
    $element.html('<div class="loading">加载中...</div>');
}