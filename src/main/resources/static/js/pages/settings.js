/** Front-end only: preferences are saved in this browser. Passwords are never stored. */
(() => {
    const KEY = 'smartcars.prefs';
    const root = document.documentElement;
    let prefs = {};
    try { prefs = JSON.parse(localStorage.getItem(KEY)) || {}; } catch { /* defaults */ }
    const store = (key, value) => {
        try { localStorage.setItem(key, value); } catch { /* ignore */ }
    };

    const darkSwitch = document.querySelector('[data-pref="darkMode"]');
    document.querySelectorAll('[data-pref]').forEach((el) => {
        const key = el.dataset.pref;
        const prop = el.type === 'checkbox' ? 'checked' : 'value';
        if (el !== darkSwitch && key in prefs) el[prop] = prefs[key];
        el.addEventListener('change', () => {
            if (el === darkSwitch) {
                root.classList.toggle('dark', el.checked);
                store('theme', el.checked ? 'dark' : 'light');
                return;
            }
            prefs[key] = el[prop];
            store(KEY, JSON.stringify(prefs));
            window.applyPrefs();
        });
    });

    // keep the switch in step with the moon button in the top bar
    const syncDark = () => (darkSwitch.checked = root.classList.contains('dark'));
    new MutationObserver(syncDark).observe(root, { attributes: true, attributeFilter: ['class'] });
    syncDark();

    document.querySelectorAll('[data-reveal]').forEach((btn) => btn.addEventListener('click', () => {
        const input = btn.previousElementSibling;
        const show = input.type === 'password';
        input.type = show ? 'text' : 'password';
        btn.setAttribute('aria-pressed', String(show));
    }));

    const form = document.querySelector('[data-password]');
    form.addEventListener('submit', (e) => {
        e.preventDefault();
        const same = form.elements.current.value === form.elements.next.value;
        document.querySelector('[data-password-status]').textContent = same
            ? 'The new password must be different.'
            : 'Password not changed yet: this needs the backend.';
        if (!same) form.reset();
    });

    document.querySelector('[data-end-session]').addEventListener('click', (e) => e.target.closest('li').remove());
})();
