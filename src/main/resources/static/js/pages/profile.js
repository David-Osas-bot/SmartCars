/** Front-end only: details and addresses are saved in this browser. */
(() => {
    const $ = (s) => document.querySelector(s);
    const KEY = 'smartcars.profile';
    const details = $('[data-details]');
    const dialog = $('[data-dialog]');
    const form = $('[data-address-form]');
    const state = {
        addresses: [
            { label: 'Home', line: '22 Admiralty Way, Lekki Phase 1, Lagos', isDefault: true },
            { label: 'Office', line: 'Plot 1061 Herbert Macaulay Way, Abuja', isDefault: false },
        ],
    };
    try { Object.assign(state, JSON.parse(localStorage.getItem(KEY))); } catch { /* keep defaults */ }
    const save = () => {
        try { localStorage.setItem(KEY, JSON.stringify(state)); } catch { /* ignore */ }
    };
    let editing = -1;

    function render() {
        $('[data-addresses]').replaceChildren(...state.addresses.map((a, i) => {
            const row = $('[data-address]').content.cloneNode(true);
            row.querySelector('[data-label]').textContent = a.label;
            row.querySelector('[data-line]').textContent = a.line;
            row.querySelector('[data-default]').hidden = !a.isDefault;
            row.querySelector('[data-edit]').addEventListener('click', () => edit(i));
            return row;
        }));
    }

    function edit(i) {
        editing = i;
        form.reset();
        const a = state.addresses[i];
        if (a) {
            form.elements.label.value = a.label;
            form.elements.line.value = a.line;
            form.elements.isDefault.checked = a.isDefault;
        }
        $('[data-delete]').hidden = !a;
        dialog.showModal();
    }

    /** Keeps exactly one default, then saves and redraws. */
    function commit() {
        if (state.addresses.length && !state.addresses.some((a) => a.isDefault)) state.addresses[0].isDefault = true;
        save();
        render();
        dialog.close();
    }

    form.addEventListener('submit', (e) => {
        e.preventDefault();
        const entry = {
            label: form.elements.label.value.trim(),
            line: form.elements.line.value.trim(),
            isDefault: form.elements.isDefault.checked,
        };
        if (!entry.label || !entry.line) return;
        if (entry.isDefault) state.addresses.forEach((a) => (a.isDefault = false));
        if (editing < 0) state.addresses.push(entry);
        else state.addresses[editing] = entry;
        commit();
    });
    $('[data-delete]').addEventListener('click', () => {
        state.addresses.splice(editing, 1);
        commit();
    });
    $('[data-add]').addEventListener('click', () => edit(-1));
    $('[data-close]').addEventListener('click', () => dialog.close());

    ['name', 'email', 'phone'].forEach((n) => {
        if (state[n]) details.elements[n].value = state[n];
    });
    details.addEventListener('submit', (e) => {
        e.preventDefault();
        ['name', 'email', 'phone'].forEach((n) => (state[n] = details.elements[n].value.trim()));
        save();
        $('[data-saved]').textContent = 'Saved';
    });
    details.addEventListener('input', () => ($('[data-saved]').textContent = ''));

    const photo = $('[data-photo]');
    $('[data-change-photo]').addEventListener('click', () => photo.click());
    photo.addEventListener('change', () => {
        if (!photo.files[0]) return;
        const avatar = $('[data-avatar]');
        avatar.style.backgroundImage = `url("${URL.createObjectURL(photo.files[0])}")`;
        avatar.textContent = '';
    });

    render();
})();
