/* Orders page: shows a toast when an invoice download starts.
 * The download itself is a normal link (see fragments/orders.html), so nothing breaks if this fails. */
(() => {
    'use strict';

    const TOAST_MS = 3500;
    const region = () => document.getElementById('toast-region');

    function showToast(title, detail) {
        const host = region();
        if (!host) return;

        const toast = document.createElement('div');
        toast.className = 'pointer-events-auto w-72 rounded-lg border border-neutral-200 bg-white px-5 py-4 text-sm '
            + 'shadow-lg dark:border-neutral-800 dark:bg-neutral-950';

        const heading = document.createElement('p');
        heading.className = 'font-semibold';
        heading.textContent = title;

        const body = document.createElement('p');
        body.className = 'mt-1 text-neutral-500';
        body.textContent = detail;

        toast.append(heading, body);
        host.append(toast);
        setTimeout(() => toast.remove(), TOAST_MS);
    }

    document.addEventListener('click', (event) => {
        const link = event.target.closest('[data-invoice]');
        if (link) showToast('Invoice downloading…', `${link.dataset.invoice}.pdf`);
    });
})();