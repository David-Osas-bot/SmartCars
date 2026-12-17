(() => {
    const KEY = "smartcars.cart";
    const ADDONS = { warranty: 2_500_000, insurance: 1_800_000 };
    const VAT_RATE = 0.075;
    const DELIVERY = 250_000;
    const PROMOS = { SMART10: 0.1 }; // demo code: 10% off the subtotal

    const naira = (n) => "₦" + new Intl.NumberFormat("en-NG").format(Math.round(n));
    const same = (a, b) => String(a) === String(b);

    function load() {
        try {
            const d = JSON.parse(localStorage.getItem(KEY));
            return {
                items: Array.isArray(d?.items) ? d.items : [],
                saved: Array.isArray(d?.saved) ? d.saved : [],
                promo: d?.promo ?? null,
            };
        } catch {
            return { items: [], saved: [], promo: null };
        }
    }

    function store(state) {
        try {
            localStorage.setItem(KEY, JSON.stringify(state));
        } catch {
            /* storage full or blocked: the cart just won't persist */
        }
    }

    const get = () => load();

    function add(car) {
        const price = Number(car.price);
        if (!car.id || !Number.isFinite(price) || price <= 0) return;
        const s = load();
        if (s.items.some((i) => same(i.id, car.id))) return;
        const fromSaved = s.saved.find((i) => same(i.id, car.id));
        s.saved = s.saved.filter((i) => !same(i.id, car.id));
        s.items.push(
            fromSaved ?? {
                id: String(car.id),
                name: String(car.name ?? ""),
                subtitle: String(car.subtitle ?? ""),
                price,
                image: String(car.image ?? ""),
                warranty: false,
                insurance: false,
            }
        );
        store(s);
    }

    function remove(id) {
        const s = load();
        s.items = s.items.filter((i) => !same(i.id, id));
        store(s);
    }

    function saveForLater(id) {
        const s = load();
        const car = s.items.find((i) => same(i.id, id));
        if (!car) return;
        s.items = s.items.filter((i) => !same(i.id, id));
        s.saved.push(car);
        store(s);
    }

    function moveToCart(id) {
        const s = load();
        const car = s.saved.find((i) => same(i.id, id));
        if (!car) return;
        s.saved = s.saved.filter((i) => !same(i.id, id));
        s.items.push(car);
        store(s);
    }

    function setAddon(id, key, on) {
        if (!(key in ADDONS)) return;
        const s = load();
        const car = s.items.find((i) => same(i.id, id));
        if (!car) return;
        car[key] = !!on;
        store(s);
    }

    function applyPromo(raw) {
        const code = String(raw || "").trim().toUpperCase();
        if (!code) return { ok: false, message: "Enter a promo code." };
        if (!(code in PROMOS)) return { ok: false, message: "That code isn't valid." };
        const s = load();
        s.promo = code;
        store(s);
        return { ok: true, message: `${code} applied: ${PROMOS[code] * 100}% off.` };
    }

    function clear() {
        const s = load();
        store({ items: [], saved: s.saved, promo: null });
    }

    const lineTotal = (item) =>
        Number(item.price) +
        (item.warranty ? ADDONS.warranty : 0) +
        (item.insurance ? ADDONS.insurance : 0);

    function totals() {
        const s = load();
        const subtotal = s.items.reduce((sum, i) => sum + lineTotal(i), 0);
        const discount = Math.round(subtotal * (PROMOS[s.promo] ?? 0));
        const vat = Math.round((subtotal - discount) * VAT_RATE);
        const delivery = s.items.length ? DELIVERY : 0;
        return { subtotal, discount, vat, delivery, total: subtotal - discount + vat + delivery };
    }

    function paintSummary(root = document) {
        const t = totals();
        root.querySelectorAll("[data-out]").forEach((el) => {
            const v = t[el.dataset.out];
            if (v === undefined) return;
            el.textContent = el.dataset.out === "discount" ? "−" + naira(v) : naira(v);
        });
        root.querySelectorAll("[data-discount-row]").forEach((el) =>
            el.classList.toggle("hidden", t.discount === 0)
        );
    }

    window.SmartCart = {
        ADDONS, naira, get, add, remove, saveForLater, moveToCart,
        setAddon, applyPromo, clear, lineTotal, totals, paintSummary,
    };

    // "Add to cart" buttons on any page (Browse, Orders, ...)
    document.addEventListener("click", (e) => {
        const btn = e.target.closest("[data-add-to-cart]");
        if (!btn) return;
        e.preventDefault();
        const d = btn.dataset;
        add({ id: d.carId, name: d.carName, subtitle: d.carSubtitle, price: d.carPrice, image: d.carImage });
        window.location.href = "/account/cart";
    });
})();