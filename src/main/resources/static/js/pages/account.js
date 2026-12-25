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
        return ok;
    }

    document.addEventListener('click', async (event) => {
        const wishlist = event.target.closest('[data-wishlist-toggle]');
        if (wishlist) {
            if (await toggle(wishlist, '/account/wishlist')) {
                const saved = wishlist.getAttribute('aria-pressed') === 'true';
                const badge = document.querySelector('[data-badge="Wishlist"]');
                if (badge) {
                    const count = Math.max(0, Number(badge.textContent) + (saved ? 1 : -1));
                    badge.textContent = count;
                    badge.classList.toggle('hidden', count === 0);
                }
                wishlist.dispatchEvent(new CustomEvent('wishlist:changed', { bubbles: true, detail: { saved } }));
            }
            return;
        }

        const compare = event.target.closest('[data-compare-toggle]');
        if (compare) {
            toggle(compare, '/account/compare', (on) => {
                compare.querySelector('[data-compare-label]').textContent = on ? 'Comparing' : 'Compare';
            });
        }
    });
})();
