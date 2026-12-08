/* 红色经典图书资源管理系统 - 页面交互 */
(function () {
    'use strict';

    // 删除等危险操作统一二次确认
    document.querySelectorAll('form[data-confirm]').forEach(function (form) {
        form.addEventListener('submit', function (event) {
            var message = form.getAttribute('data-confirm') || '确定执行该操作吗？';
            if (!window.confirm(message)) {
                event.preventDefault();
            }
        });
    });

    // 密码显示/隐藏
    document.querySelectorAll('.password-toggle').forEach(function (button) {
        button.addEventListener('click', function () {
            var targetId = button.getAttribute('data-target');
            var input = document.getElementById(targetId);
            if (!input) {
                return;
            }
            var show = input.type === 'password';
            input.type = show ? 'text' : 'password';
            button.textContent = show ? '隐藏' : '显示';
        });
    });

    // 登录页演示账号一键填充
    document.querySelectorAll('.demo-account').forEach(function (card) {
        card.addEventListener('click', function () {
            var username = card.getAttribute('data-demo-user');
            var password = card.getAttribute('data-demo-password');
            var usernameInput = document.getElementById('username');
            var passwordInput = document.getElementById('password');
            if (usernameInput) {
                usernameInput.value = username;
            }
            if (passwordInput) {
                passwordInput.value = password;
            }
            if (usernameInput) {
                usernameInput.focus();
            }
        });
    });

    // 管理后台移动端侧边栏
    var adminMenuButton = document.querySelector('[data-admin-menu]');
    var adminSidebar = document.querySelector('.admin-sidebar');
    if (adminMenuButton && adminSidebar) {
        var backdrop = document.createElement('div');
        backdrop.className = 'admin-backdrop';
        document.body.appendChild(backdrop);

        var closeMenu = function () {
            adminSidebar.classList.remove('open');
            backdrop.classList.remove('show');
        };

        adminMenuButton.addEventListener('click', function () {
            adminSidebar.classList.toggle('open');
            backdrop.classList.toggle('show');
        });

        backdrop.addEventListener('click', closeMenu);
        adminSidebar.querySelectorAll('a').forEach(function (link) {
            link.addEventListener('click', closeMenu);
        });
    }

    // 提示信息 4 秒后自动淡出
    document.querySelectorAll('.alert-dismissible').forEach(function (alert) {
        window.setTimeout(function () {
            if (window.bootstrap && window.bootstrap.Alert) {
                window.bootstrap.Alert.getOrCreateInstance(alert).close();
            }
        }, 4000);
    });
})();
