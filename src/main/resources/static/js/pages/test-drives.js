(() => {
    const dialog = document.querySelector('[data-dialog]');
    const form = dialog.querySelector('form');
    const grid = document.querySelector('[data-calendar]');
    const booked = new Set([...document.querySelectorAll('li[data-date]')].map((li) => li.dataset.date));
    const iso = (d) => `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
    const today = new Date();
    let month = new Date(today.getFullYear(), today.getMonth(), 1);

    function draw() {
        document.querySelector('[data-month-label]').textContent =
            month.toLocaleDateString('en-GB', { month: 'long', year: 'numeric' });
        grid.innerHTML = ['Su', 'Mo', 'Tu', 'We', 'Th', 'Fr', 'Sa']
            .map((d) => `<span class="text-neutral-500">${d}</span>`).join('');
        const day = new Date(month);
        day.setDate(1 - month.getDay());
        for (let i = 0; i < 42; i++) {
            const cell = document.createElement('span');
            cell.textContent = day.getDate();
            cell.className = 'mx-auto grid h-9 w-9 place-items-center rounded-md';
            if (day.getMonth() !== month.getMonth()) cell.classList.add('text-neutral-400');
            if (iso(day) === iso(today)) cell.classList.add('bg-neutral-100', 'dark:bg-neutral-800');
            if (booked.has(iso(day))) cell.classList.add('font-bold', 'ring-1', 'ring-current');
            grid.append(cell);
            day.setDate(day.getDate() + 1);
        }
    }

    document.querySelectorAll('[data-month]').forEach((btn) => btn.addEventListener('click', () => {
        month.setMonth(month.getMonth() + Number(btn.dataset.month));
        draw();
    }));

    document.querySelectorAll('[data-book]').forEach((btn) => btn.addEventListener('click', () => {
        form.reset();
        const { id, car, day, time } = btn.dataset;
        form.elements.id.value = id ?? '';
        if (id) {
            form.elements.carId.value = car;
            form.elements.date.value = day;
            form.elements.time.value = time;
        }
        dialog.showModal();
    }));

    dialog.querySelector('[data-close]').addEventListener('click', () => dialog.close());

    document.querySelectorAll('[data-cancel]').forEach((f) => f.addEventListener('submit', (e) => {
        if (!confirm('Cancel this test drive?')) e.preventDefault();
    }));

    draw();
})();
