(() => {
    const C = window.SmartCart;
    if (!C) return;

    const $ = (sel, root = document) => root.querySelector(sel);
    // Tailwind's `hidden` class wins over `flex`/`grid` on the same element; the [hidden] attribute doesn't
    const show = (el, on) => el.classList.toggle("hidden", !on);

    const list = $("[data-list]");
    const savedGrid = $("[data-saved-grid]");
    const itemTpl = $("#item-tpl");
    const savedTpl = $("#saved-tpl");
    const promoInput = $("[data-promo-input]");
    const promoMsg = $("[data-promo-msg]");

    const setText = (root, key, text) => {
        const el = root.querySelector(`[data-f="${key}"]`);
        if (el) el.textContent = text;
    };

    function setImage(root, src, alt) {
        const img = root.querySelector('[data-f="image"]');
        if (!img) return;
        img.alt = alt || "";
        img.onerror = () => (img.style.visibility = "hidden");
        if (src) img.src = src;
    }

    function renderItem(item) {
        const node = itemTpl.content.firstElementChild.cloneNode(true);
        node.dataset.id = item.id;
        setImage(node, item.image, item.name);
        setText(node, "name", item.name);
        setText(node, "subtitle", item.subtitle || "");
        node.querySelectorAll("[data-addon]").forEach((cb) => (cb.checked = !!item[cb.dataset.addon]));
        node.querySelectorAll("[data-addon-price]").forEach(
            (el) => (el.textContent = "+" + C.naira(C.ADDONS[el.dataset.addonPrice]))
        );
        return node;
    }

    function renderSaved(car) {
        const node = savedTpl.content.firstElementChild.cloneNode(true);
        node.dataset.id = car.id;
        setImage(node, car.image, car.name);
        setText(node, "name", car.name);
        setText(node, "price", C.naira(car.price));
        return node;
    }

    // Numbers only, so ticking a checkbox doesn't rebuild the list
    function paint() {
        const { items } = C.get();
        list.querySelectorAll("[data-item]").forEach((node) => {
            const item = items.find((i) => String(i.id) === node.dataset.id);
            if (item) setText(node, "line", C.naira(C.lineTotal(item)));
        });
        C.paintSummary();
    }

    function build() {
        const { items, saved } = C.get();
        $("[data-count]").textContent = `${items.length} ${items.length === 1 ? "car" : "cars"}`;
        show($("[data-empty]"), items.length === 0);
        show($("[data-filled]"), items.length > 0);
        show($("[data-saved]"), saved.length > 0);
        list.replaceChildren(...items.map(renderItem));
        savedGrid.replaceChildren(...saved.map(renderSaved));
        paint();
    }

    list.addEventListener("click", (e) => {
        const btn = e.target.closest("[data-action]");
        if (!btn) return;
        const id = btn.closest("[data-item]").dataset.id;
        if (btn.dataset.action === "remove") C.remove(id);
        if (btn.dataset.action === "save") C.saveForLater(id);
        build();
    });

    list.addEventListener("change", (e) => {
        const box = e.target.closest("[data-addon]");
        if (!box) return;
        C.setAddon(box.closest("[data-item]").dataset.id, box.dataset.addon, box.checked);
        paint();
    });

    savedGrid.addEventListener("click", (e) => {
        const btn = e.target.closest('[data-action="move"]');
        if (!btn) return;
        C.moveToCart(btn.closest("[data-saved-item]").dataset.id);
        build();
    });

    $("[data-promo-apply]").addEventListener("click", () => {
        const result = C.applyPromo(promoInput.value);
        promoMsg.textContent = result.message;
        show(promoMsg, true);
        paint();
    });

    build();
})();