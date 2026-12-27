/** Front-end only: new tickets are saved in this browser and are not sent anywhere. */
(() => {
    const KEY = 'smartcars.tickets';
    const form = document.querySelector('[data-ticket]');
    const list = document.querySelector('[data-tickets]');
    const template = list.firstElementChild.cloneNode(true);
    let tickets = [];
    try {
        const saved = JSON.parse(localStorage.getItem(KEY));
        if (Array.isArray(saved)) tickets = saved;
    } catch { /* none yet */ }

    function show(ticket) {
        const row = template.cloneNode(true);
        const [title, number] = row.querySelectorAll('p');
        title.textContent = ticket.subject;
        number.textContent = `#T-${ticket.number}`;
        list.prepend(row);
    }

    form.addEventListener('submit', (e) => {
        e.preventDefault();
        const subject = form.elements.subject.value.trim();
        const message = form.elements.message.value.trim();
        if (!subject || !message) return;
        const ticket = { number: 2305 + tickets.length, subject, message, category: form.elements.category.value };
        tickets.push(ticket);
        try { localStorage.setItem(KEY, JSON.stringify(tickets)); } catch { /* ignore */ }
        show(ticket);
        form.reset();
        document.querySelector('[data-status]').textContent = 'Ticket added to your list. It has not been sent to anyone yet.';
    });

    tickets.forEach(show);
})();
