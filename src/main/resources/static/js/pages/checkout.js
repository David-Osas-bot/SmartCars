(() => {
    const C = window.SmartCart;
    const form = document.getElementById("checkout-form");
    if (!C || !form) return;

    // Nothing to check out: back to the cart
    if (!C.get().items.length) {
        window.location.replace("/account/cart");
        return;
    }
    C.paintSummary();

    const show = (el, on) => el.classList.toggle("hidden", !on);
    const panels = [...form.querySelectorAll("[data-panel]")];
    const dots = [...document.querySelectorAll("[data-step-dot]")];
    const labels = [...document.querySelectorAll("[data-step-label]")];
    const backBtn = form.querySelector("[data-back]");
    const nextBtn = form.querySelector("[data-next]");
    const review = form.querySelector("[data-review]");
    const main = document.getElementById("main");
    let step = 0;

    const DOT_BASE = "grid h-8 w-8 shrink-0 place-items-center rounded-full border text-xs font-medium";
    const DOT = {
        todo: "border-neutral-300 text-neutral-500 dark:border-neutral-700",
        active: "border-2 border-black text-black dark:border-white dark:text-white",
        done: "border-black bg-black text-white dark:border-white dark:bg-white dark:text-black",
    };
    const LABEL = {
        todo: "hidden text-neutral-500 sm:inline",
        current: "hidden font-medium text-black sm:inline dark:text-white",
    };

    // Earliest delivery date is today
    const dateInput = form.querySelector('[name="deliveryDate"]');
    if (dateInput) dateInput.min = new Date().toISOString().slice(0, 10);

    function valid(panel) {
        let ok = true;
        panel.querySelectorAll("[required]").forEach((field) => {
            const bad = !field.checkValidity();
            field.setAttribute("aria-invalid", String(bad));
            if (bad && ok) field.focus();
            if (bad) ok = false;
        });
        return ok;
    }

    form.addEventListener("input", (e) => {
        if (e.target.getAttribute("aria-invalid") === "true" && e.target.checkValidity()) {
            e.target.setAttribute("aria-invalid", "false");
        }
    });

    function fillReview() {
        const d = new FormData(form);
        const rows = [
            ["Name", d.get("fullName")],
            ["Phone", d.get("phone")],
            ["Email", d.get("email")],
            ["Address", [d.get("street"), d.get("city"), d.get("state")].filter(Boolean).join(", ")],
            ["Delivery date", d.get("deliveryDate") || "No preference"],
            ["Notes", d.get("notes") || "None"],
            ["Total", C.naira(C.totals().total)],
        ];
        review.replaceChildren(
            ...rows.map(([k, v]) => {
                const row = document.createElement("div");
                row.className = "flex justify-between gap-6 py-3";
                const dt = document.createElement("dt");
                dt.className = "text-neutral-500";
                dt.textContent = k;
                const dd = document.createElement("dd");
                dd.className = "text-right font-medium";
                dd.textContent = v; // textContent: typed input is never parsed as HTML
                row.append(dt, dd);
                return row;
            })
        );
    }

    function render() {
        panels.forEach((p, i) => show(p, i === step));
        dots.forEach((dot, i) => {
            const state = i < step ? "done" : i === step ? "active" : "todo";
            dot.className = `${DOT_BASE} ${DOT[state]}`;
            dot.textContent = i < step ? "✓" : String(i + 1);
            if (i === step) dot.setAttribute("aria-current", "step");
            else dot.removeAttribute("aria-current");
        });
        labels.forEach((label, i) => (label.className = i <= step ? LABEL.current : LABEL.todo));
        backBtn.disabled = step === 0;
        nextBtn.textContent = step === panels.length - 1 ? "Place order" : "Continue";
        if (step === panels.length - 1) fillReview();
        main.scrollTo({ top: 0, behavior: "smooth" });
        panels[step].querySelector("h2")?.focus({ preventScroll: true });
    }

    function placeOrder() {
        // TODO(backend): POST the order, start the Paystack transaction, clear the cart only after payment
        C.clear();
        show(document.querySelector("[data-checkout]"), false);
        show(document.querySelector("[data-steps]"), false);
        show(document.querySelector("[data-done]"), true);
    }

    nextBtn.addEventListener("click", () => {
        if (!valid(panels[step])) return;
        if (step === panels.length - 1) return placeOrder();
        step += 1;
        render();
    });

    backBtn.addEventListener("click", () => {
        if (step > 0) {
            step -= 1;
            render();
        }
    });

    render();
})();