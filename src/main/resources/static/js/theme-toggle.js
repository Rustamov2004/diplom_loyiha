(function () {
    const storageKey = 'dashboard-theme';

    const applyTheme = (theme) => {
        const nextTheme = theme === 'dark' ? 'dark' : 'light';
        document.body.setAttribute('data-theme', nextTheme);
        document.querySelectorAll('[data-theme-toggle]').forEach((button) => {
            const label = button.querySelector('[data-theme-label]');
            button.setAttribute('aria-pressed', String(nextTheme === 'dark'));
            button.setAttribute('title', nextTheme === 'dark' ? "Kunduzgi rejim" : "Tungi rejim");
            if (label) {
                label.textContent = nextTheme === 'dark' ? 'Kunduz' : 'Tungi';
            }
        });
    };

    const savedTheme = localStorage.getItem(storageKey);
    applyTheme(savedTheme || 'light');

    window.addEventListener('DOMContentLoaded', () => {
        document.querySelectorAll('[data-theme-toggle]').forEach((button) => {
            button.addEventListener('click', () => {
                const current = document.body.getAttribute('data-theme') === 'dark' ? 'dark' : 'light';
                const next = current === 'dark' ? 'light' : 'dark';
                localStorage.setItem(storageKey, next);
                applyTheme(next);
            });
        });
    });
})();
