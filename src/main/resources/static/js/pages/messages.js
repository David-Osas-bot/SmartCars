/** Front-end only: sent messages live on the page and reset on reload. */
(() => {
    const tabs = [...document.querySelectorAll('[data-thread]')];
    const panels = [...document.querySelectorAll('[data-panel]')];
    const form = document.querySelector('[data-composer]');
    const input = form.querySelector('[data-text]');
    const file = form.querySelector('[data-file]');
    let active = tabs[0].dataset.thread;

    const activePanel = () => panels.find((p) => p.dataset.panel === active);
    const scrollDown = () => {
        const box = activePanel().querySelector('[data-messages]');
        box.scrollTop = box.scrollHeight;
    };

    function markRead(tab) {
        tab.querySelector('[data-unread]')?.remove();
        const total = tabs.reduce((n, t) => n + Number(t.querySelector('[data-unread]')?.textContent ?? 0), 0);
        const badge = document.querySelector('aside a[href$="/account/messages"] span.rounded');
        if (badge) {
            badge.textContent = total;
            badge.classList.toggle('hidden', total === 0);
        }
    }

    function open(tab) {
        active = tab.dataset.thread;
        tabs.forEach((t) => t.setAttribute('aria-pressed', String(t === tab)));
        panels.forEach((p) => p.classList.toggle('hidden', p.dataset.panel !== active));
        markRead(tab);
        input.value = '';
        scrollDown();
    }

    function send(text) {
        const bubble = document.createElement('div');
        bubble.className = 'ml-auto w-fit max-w-[80%] rounded-2xl rounded-br-sm border border-black bg-black px-5 py-3 text-white dark:border-white dark:bg-white dark:text-black';
        const body = document.createElement('p');
        body.className = 'whitespace-pre-wrap break-words';
        body.textContent = text; // textContent, so typed HTML is never run
        const time = document.createElement('p');
        time.className = 'mt-1 text-xs opacity-60';
        time.textContent = new Date().toLocaleTimeString('en-GB', { hour: '2-digit', minute: '2-digit' });
        bubble.append(body, time);
        activePanel().querySelector('[data-messages]').append(bubble);

        const tab = tabs.find((t) => t.dataset.thread === active);
        tab.querySelector('[data-preview]').textContent = text;
        tab.querySelector('[data-when]').textContent = 'now';
        markRead(tab);
        scrollDown();
    }

    tabs.forEach((tab) => tab.addEventListener('click', () => open(tab)));
    form.addEventListener('submit', (e) => {
        e.preventDefault();
        const text = input.value.trim();
        if (!text) return;
        send(text);
        input.value = '';
    });
    form.querySelector('[data-attach]').addEventListener('click', () => file.click());
    file.addEventListener('change', () => {
        if (file.files[0]) send(`📎 ${file.files[0].name}`);
        file.value = '';
    });
    scrollDown();
})();
