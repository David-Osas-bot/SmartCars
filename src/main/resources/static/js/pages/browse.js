/**
 * Browse cars page.
 *  1. Filters      – any change in #filterForm re-submits it (clean URLs, chips can be un-selected)
 *  2. Filter drawer – the "Filters" button below the xl breakpoint
 *  3. View toggle  – grid <-> list, stored in localStorage (CSS reacts to <html data-view>)
 *  4. Save search  – POSTs the current query string
 *  5. Load more    – fetches the next batch and appends it without a page reload
 * Wishlist + compare buttons live in account.js.
 */
(() => {
    'use strict';

    const $ = (selector, root = document) => root.querySelector(selector);

    function csrfHeaders() {
        const token = $('meta[name="_csrf"]')?.content;
        const header = $('meta[name="_csrf_header"]')?.content;
        return token && header ? { [header]: token } : {};
    }

    // ---------------------------------------------------------------- 1. Filters
    function initFilters() {
        const form = $('#filterForm');
        if (!form) return;

        const price = $('[data-price-range]', form);
        const priceLabel = $('[data-price-label]', form);
        const naira = new Intl.NumberFormat('en-NG');
        const submit = () => form.requestSubmit();

        // Radios can't be un-selected natively: clicking the selected pill clears it.
        form.querySelectorAll('input[type="radio"]').forEach((radio) => {
            radio.dataset.wasChecked = String(radio.checked);
            radio.addEventListener('click', () => {
                const clearing = radio.dataset.wasChecked === 'true';
                form.querySelectorAll(`input[name="${radio.name}"]`).forEach((r) => { r.dataset.wasChecked = 'false'; });
                if (clearing) radio.checked = false;
                else radio.dataset.wasChecked = 'true';
                submit();
            });
        });

        // Selects (including the sort select outside the form) and the price slider submit on change.
        [...form.elements]
            .filter((el) => el.matches('select, input[type="range"]'))
            .forEach((el) => el.addEventListener('change', submit));

        price?.addEventListener('input', () => {
            const atMax = Number(price.value) >= Number(price.max);
            priceLabel.textContent = atMax ? 'Any' : `₦${naira.format(price.value)}`;
        });

        // Keep the URL tidy: drop empty values, the untouched slider and the default sort.
        form.addEventListener('formdata', ({ formData }) => {
            for (const [key, value] of [...formData]) if (value === '') formData.delete(key);
            if (price && Number(price.value) >= Number(price.max)) formData.delete('maxPrice');
            if (formData.get('sort') === 'recommended') formData.delete('sort');
        });
    }

    // ---------------------------------------------------------------- 2. Filter drawer
    function initFilterDrawer() {
        const button = $('[data-filter-toggle]');
        const panel = $('#filterForm');
        if (!button || !panel) return;

        button.addEventListener('click', () => {
            const open = panel.classList.toggle('hidden') === false;
            button.setAttribute('aria-expanded', String(open));
        });
    }

    // ---------------------------------------------------------------- 3. Grid / list
    function initViewToggle() {
        const root = document.documentElement;
        const buttons = document.querySelectorAll('[data-view-toggle]');

        const apply = (view) => {
            root.dataset.view = view;
            buttons.forEach((b) => b.setAttribute('aria-pressed', String(b.dataset.viewToggle === view)));
        };

        apply(root.dataset.view === 'list' ? 'list' : 'grid');
        buttons.forEach((button) => button.addEventListener('click', () => {
            apply(button.dataset.viewToggle);
            try { localStorage.setItem('browseView', button.dataset.viewToggle); } catch (e) { /* ignore */ }
        }));
    }

    // ---------------------------------------------------------------- 4. Save search
    function initSaveSearch() {
        const button = $('[data-save-search]');
        if (!button) return;
        const label = $('[data-label]', button);
        const original = label.textContent;

        const flash = (text) => {
            label.textContent = text;
            setTimeout(() => { label.textContent = original; button.disabled = false; }, 2000);
        };

        button.addEventListener('click', async () => {
            button.disabled = true;
            try {
                const response = await fetch(button.dataset.url, {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/x-www-form-urlencoded', ...csrfHeaders() },
                    body: new URLSearchParams({ query: location.search.slice(1) }),
                });
                flash(response.ok ? 'Search saved' : 'Could not save');
            } catch (e) {
                flash('Could not save');
            }
        });
    }

    // ---------------------------------------------------------------- 5. Load more
    function initLoadMore() {
        const results = $('#results');
        const footer = $('#loadMore');
        if (!results || !footer) return;

        footer.addEventListener('click', async (event) => {
            const link = event.target.closest('[data-load-more]');
            if (!link) return;
            event.preventDefault();
            link.setAttribute('aria-busy', 'true');

            try {
                const response = await fetch(link.href);
                if (!response.ok) throw new Error(response.status);
                const page = new DOMParser().parseFromString(await response.text(), 'text/html');

                // The server returns every car up to the new limit; append only the ones not shown yet.
                const fresh = [...page.getElementById('results').children].slice(results.children.length);
                results.append(...fresh);
                footer.innerHTML = page.getElementById('loadMore').innerHTML;
                history.replaceState(null, '', link.href);
            } catch (e) {
                location.assign(link.href); // fall back to a normal page load
            }
        });
    }

    initFilters();
    initFilterDrawer();
    initViewToggle();
    initSaveSearch();
    initLoadMore();
})();