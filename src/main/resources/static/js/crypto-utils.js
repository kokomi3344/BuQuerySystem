(function() {
    var AES_IV = CryptoJS.enc.Utf8.parse('1234567890abcdef');
    var AES_KEY = 'UrlParamEncKey16';
    var _publicKey = null;
    var _publicKeyLoading = false;
    var _publicKeyCallbacks = [];
    var _encryptEnabled = null;
    var _encryptEnabledLoading = false;
    var _encryptEnabledCallbacks = [];

    function getEncryptEnabled(callback) {
        if (_encryptEnabled !== null) {
            callback(_encryptEnabled);
            return;
        }
        _encryptEnabledCallbacks.push(callback);
        if (_encryptEnabledLoading) return;
        _encryptEnabledLoading = true;

        var xhr = new XMLHttpRequest();
        xhr.open('GET', '/buquery/api/admin/encryptEnabled', true);
        xhr.onreadystatechange = function() {
            if (xhr.readyState === 4) {
                _encryptEnabledLoading = false;
                if (xhr.status === 200) {
                    try {
                        var resp = JSON.parse(xhr.responseText);
                        if (resp.code === 200 && resp.data !== undefined) {
                            _encryptEnabled = resp.data;
                            var cbs = _encryptEnabledCallbacks.slice();
                            _encryptEnabledCallbacks = [];
                            cbs.forEach(function(cb) { cb(_encryptEnabled); });
                            return;
                        }
                    } catch(e) {}
                }
                _encryptEnabled = true;
                var cbs = _encryptEnabledCallbacks.slice();
                _encryptEnabledCallbacks = [];
                cbs.forEach(function(cb) { cb(_encryptEnabled); });
            }
        };
        xhr.send();
    }

    function getPublicKey(callback) {
        if (_publicKey) {
            callback(_publicKey);
            return;
        }
        _publicKeyCallbacks.push(callback);
        if (_publicKeyLoading) return;
        _publicKeyLoading = true;

        var xhr = new XMLHttpRequest();
        xhr.open('GET', '/buquery/api/admin/publicKey', true);
        xhr.onreadystatechange = function() {
            if (xhr.readyState === 4) {
                _publicKeyLoading = false;
                if (xhr.status === 200) {
                    try {
                        var resp = JSON.parse(xhr.responseText);
                        if (resp.code === 200 && resp.data) {
                            _publicKey = resp.data;
                            var cbs = _publicKeyCallbacks.slice();
                            _publicKeyCallbacks = [];
                            cbs.forEach(function(cb) { cb(_publicKey); });
                            return;
                        }
                    } catch(e) {}
                }
                _publicKeyLoading = false;
                _publicKeyCallbacks = [];
            }
        };
        xhr.send();
    }

    function generateAesKey() {
        var keyChars = 'ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789';
        var key = '';
        for (var i = 0; i < 16; i++) {
            key += keyChars.charAt(Math.floor(Math.random() * keyChars.length));
        }
        return key;
    }

    function aesEncrypt(data, key) {
        var keyBytes = CryptoJS.enc.Utf8.parse(key);
        var encrypted = CryptoJS.AES.encrypt(data, keyBytes, {
            iv: AES_IV,
            mode: CryptoJS.mode.CBC,
            padding: CryptoJS.pad.Pkcs7
        });
        return encrypted.toString();
    }

    function aesDecrypt(encryptedBase64, key) {
        var keyBytes = CryptoJS.enc.Utf8.parse(key);
        var decrypted = CryptoJS.AES.decrypt(encryptedBase64, keyBytes, {
            iv: AES_IV,
            mode: CryptoJS.mode.CBC,
            padding: CryptoJS.pad.Pkcs7
        });
        return decrypted.toString(CryptoJS.enc.Utf8);
    }

    function rsaEncrypt(data, publicKeyBase64) {
        var encrypt = new JSEncrypt();
        encrypt.setPublicKey('-----BEGIN PUBLIC KEY-----\n' + publicKeyBase64 + '\n-----END PUBLIC KEY-----');
        return encrypt.encrypt(data);
    }

    function encryptParams(params, callback) {
        getPublicKey(function(publicKey) {
            var aesKey = generateAesKey();
            var jsonStr = (typeof params === 'string') ? params : JSON.stringify(params);
            var encryptedData = aesEncrypt(jsonStr, aesKey);
            var aesKeyBase64 = CryptoJS.enc.Base64.stringify(CryptoJS.enc.Utf8.parse(aesKey));
            var encryptedKey = rsaEncrypt(aesKeyBase64, publicKey);
            if (!encryptedKey) {
                callback(null, null);
                return;
            }
            callback(encryptedData, encryptedKey);
        });
    }

    window.CryptoUtils = {
        encryptUrlParams: function(params) {
            if (!_encryptEnabled) {
                if (typeof params === 'object') {
                    var parts = [];
                    for (var key in params) {
                        if (params.hasOwnProperty(key) && params[key] !== undefined && params[key] !== null) {
                            parts.push(encodeURIComponent(key) + '=' + encodeURIComponent(params[key]));
                        }
                    }
                    return parts.join('&');
                }
                return params || '';
            }
            if (typeof params === 'object') {
                var parts = [];
                for (var key in params) {
                    if (params.hasOwnProperty(key) && params[key] !== undefined && params[key] !== null) {
                        parts.push(encodeURIComponent(key) + '=' + encodeURIComponent(params[key]));
                    }
                }
                params = parts.join('&');
            }
            if (!params) return '';
            var encrypted = aesEncrypt(params, AES_KEY);
            return '_ep=' + encodeURIComponent(encrypted);
        },

        decryptUrlParams: function() {
            var urlParams = new URLSearchParams(window.location.search);
            var ep = urlParams.get('_ep');
            if (!ep) {
                var result = {};
                urlParams.forEach(function(value, key) {
                    result[key] = value;
                });
                return Object.keys(result).length > 0 ? result : null;
            }
            try {
                var decrypted = aesDecrypt(ep, AES_KEY);
                var result = {};
                var pairs = decrypted.split('&');
                for (var i = 0; i < pairs.length; i++) {
                    var pair = pairs[i].split('=');
                    if (pair.length === 2) {
                        result[decodeURIComponent(pair[0])] = decodeURIComponent(pair[1]);
                    }
                }
                return result;
            } catch (e) {
                console.error('URL 参数解密失败', e);
                var result = {};
                urlParams.forEach(function(value, key) {
                    if (key !== '_ep') {
                        result[key] = value;
                    }
                });
                return Object.keys(result).length > 0 ? result : null;
            }
        },

        getUrlParam: function(name) {
            var decryptedParams = this.decryptUrlParams();
            if (decryptedParams && decryptedParams[name] !== undefined) {
                return decryptedParams[name];
            }
            var urlParams = new URLSearchParams(window.location.search);
            return urlParams.get(name);
        }
    };

    var originalAjax = $.ajax;

    $.ajax = function(urlOrOptions, options) {
        var settings;
        if (typeof urlOrOptions === 'string') {
            settings = options || {};
            settings.url = urlOrOptions;
        } else {
            settings = urlOrOptions || {};
        }

        var url = settings.url || '';
        var isApiRequest = url.indexOf('/api/') !== -1;
        var isPublicKeyApi = url.indexOf('/api/admin/publicKey') !== -1;
        var isEncryptEnabledApi = url.indexOf('/api/admin/encryptEnabled') !== -1;

        if (!isApiRequest || isPublicKeyApi || isEncryptEnabledApi || settings._skipEncrypt) {
            return originalAjax.call($, settings);
        }

        if (_encryptEnabled === false) {
            return originalAjax.call($, settings);
        }

        var deferred = $.Deferred();
        var method = (settings.method || settings.type || 'GET').toUpperCase();

        if (method === 'GET') {
            var params = settings.data || {};
            if (typeof params === 'string') {
                try { params = JSON.parse(params); } catch(e) { params = {}; }
            }

            encryptParams(params, function(ep, key) {
                if (!ep || !key) {
                    originalAjax.call($, settings).then(deferred.resolve, deferred.reject);
                    return;
                }
                var newSettings = $.extend({}, settings, {
                    data: { _ep: ep, _key: key },
                    _skipEncrypt: true
                });
                delete newSettings._skipEncrypt;
                originalAjax.call($, newSettings).then(deferred.resolve, deferred.reject);
            });
        } else {
            var postData = settings.data;
            if (typeof postData === 'string') {
                try { postData = JSON.parse(postData); } catch(e) {}
            }

            encryptParams(postData, function(ep, key) {
                if (!ep || !key) {
                    originalAjax.call($, settings).then(deferred.resolve, deferred.reject);
                    return;
                }
                var newSettings = $.extend({}, settings, {
                    data: JSON.stringify({ _ep: ep, _key: key }),
                    contentType: 'application/json;charset=UTF-8',
                    _skipEncrypt: true
                });
                delete newSettings._skipEncrypt;
                originalAjax.call($, newSettings).then(deferred.resolve, deferred.reject);
            });
        }

        return deferred.promise(settings);
    };

    $.ajax._originalAjax = originalAjax;

    getEncryptEnabled(function(enabled) {
        console.log('加密开关状态：' + (enabled ? '开启' : '关闭'));
    });
})();
