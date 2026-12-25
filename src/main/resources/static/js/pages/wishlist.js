/** Wishlist page: drop un-saved cards, keep the count and empty state in step, share the list. */
(() => {
    const grid = document.querySelector('[data-wishlist-grid]');
    const share = document.querySelector('[data-share-wishlist]');

    function refresh() {
        const n = grid.querySelectorAll('article').length;
        document.querySelector('[data-wishlist-count]').textContent = `${n} saved ${n === 1 ? 'car' : 'cars'}`;
        grid.classList.toggle('hidden', n === 0);
        share.classList.toggle('hidden', n === 0);
        document.querySelector('[data-wishlist-empty]').classList.toggle('hidden', n !== 0);
    }

    // account.js fires this once the server has confirmed the change
    document.addEventListener('wishlist:changed', (event) => {
        if (event.detail.saved) return;
        event.target.closest('article')?.remove();
        refresh();
    });

    // The page is private, so share the cars themselves rather than this URL
    share.addEventListener('click', async () => {
        const text = [...grid.querySelectorAll('article')].map((card) => {
            const link = card.querySelector('a[href]');
            return `${card.querySelector('h3').textContent}: ${link.href}`;
        }).join('\n');
        const label = share.querySelector('[data-label]');

        try {
            if (navigator.share) {
                await navigator.share({ title: 'My SmartCars wishlist', text });
            } else {
                await navigator.clipboard.writeText(text);
                label.textContent = 'Copied';
                setTimeout(() => (label.textContent = 'Share wishlist'), 2000);
            }
        } catch { /* cancelled or blocked */ }
    });
})();
