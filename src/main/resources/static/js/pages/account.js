/**
 * Account dashboard behaviour: wishlist + compare toggles.
 * Buttons carry data-car-id and aria-pressed; CSS (aria-pressed: variants) handles the look,
 * so this file only flips state and talks to the server.
 */
(() => {
    const csrfToken = document.querySelector('meta[name="_csrf"]')?.content;
    const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.content;

    /** Calls the server; POST adds, DELETE removes. Returns true on success. */
    async function sync(url, add) {
        try {
            const headers = csrfToken && csrfHeader ? { [csrfHeader]: csrfToken } : {};
            const res = await fetch(url, { method: add ? 'POST' : 'DELETE', headers, credentials: 'same-origin' });
            return res.ok;
        } catch {
            return false;
        }
    }

    /** Optimistic toggle: flip immediately, roll back if the request fails. */
    async function toggle(button, endpoint, onChange) {
        const add = button.getAttribute('aria-pressed') !== 'true';
        const apply = (value) => {
            button.setAttribute('aria-pressed', String(value));
            onChange?.(value);
        };

        apply(add);
        button.disabled = true;
        const ok = await sync(`${endpoint}/${button.dataset.carId}`, add);
        button.disabled = false;
        if (!ok) apply(!add);
    }

    document.addEventListener('click', (event) => {
        const wishlist = event.target.closest('[data-wishlist-toggle]');
        if (wishlist) return toggle(wishlist, '/account/wishlist');

        const compare = event.target.closest('[data-compare-toggle]');
        if (compare) {
            toggle(compare, '/account/compare', (on) => {
                compare.querySelector('[data-compare-label]').textContent = on ? 'Comparing' : 'Compare';
            });
        }
    });
})();