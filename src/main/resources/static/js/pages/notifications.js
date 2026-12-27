/** Front-end only: which notifications were read is remembered in this browser. */
(() => {
    const KEY = 'smartcars.readNotifications';
    const items = [...document.querySelectorAll('button[data-id]')];
    let read = [];
    try {
        const stored = JSON.parse(localStorage.getItem(KEY));
        if (Array.isArray(stored)) read = stored;
    } catch { /* storage blocked or empty */ }

    function render() {
        items.forEach((item) => {
            if (read.includes(item.dataset.id)) item.removeAttribute('data-unread');
        });
        const unread = items.filter((item) => item.hasAttribute('data-unread')).length;
        document.querySelector('[data-unread-count]').textContent = unread ? `${unread} unread` : 'All caught up';
        document.querySelector('[data-read-all]').disabled = unread === 0;

        const badge = document.querySelector('aside a[href$="/account/notifications"] span.rounded');
        if (badge) {
            badge.textContent = unread;
            badge.classList.toggle('hidden', unread === 0);
        }
        document.querySelector('header a[aria-label="Notifications"] span')?.classList.toggle('hidden', unread === 0);
    }

    function markRead(ids) {
        read = [...new Set([...read, ...ids])];
        try { localStorage.setItem(KEY, JSON.stringify(read)); } catch { /* ignore */ }
        render();
    }

    items.forEach((item) => item.addEventListener('click', () => markRead([item.dataset.id])));
    document.querySelector('[data-read-all]').addEventListener('click', () => markRead(items.map((i) => i.dataset.id)));
    render();
})();
