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

    const panels = [...form.querySelectorAll("[data-panel]")];
    const stepEls = [...document.querySelectorAll("[data-steps] li")];
    const backBtn = form.querySelector("[data-back]");
    const nextBtn = form.querySelector("[data-next]");
    const review = form.querySelector("[data-review]");
    let step = 0;

    function valid(panel) {
        let ok = true;
        panel.querySelectorAll("[required]").forEach((field) => {
            const bad = !field.checkValidity();
            field.classList.toggle("is-invalid", bad);
            if (bad && ok) field.focus();
            if (bad) ok = false;
        });
        return ok;
    }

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
                const dt = document.createElement("dt");
                const dd = document.createElement("dd");
                dt.textContent = k;
                dd.textContent = v; // textContent: typed input is never parsed as HTML
                row.append(dt, dd);
                return row;
            })
        );
    }

    function render() {
        panels.forEach((p, i) => (p.hidden = i !== step));
        stepEls.forEach((li, i) => {
            li.classList.toggle("is-active", i === step);
            li.classList.toggle("is-done", i < step);
        });
        backBtn.disabled = step === 0;
        nextBtn.textContent = step === panels.length - 1 ? "Place order" : "Continue";
        if (step === panels.length - 1) fillReview();
        window.scrollTo({ top: 0, behavior: "smooth" });
    }

    function placeOrder() {
        C.clear(); // demo only: no payment, no server call
        document.querySelector("[data-checkout]").hidden = true;
        document.querySelector("[data-steps]").hidden = true;
        document.querySelector("[data-done]").hidden = false;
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
})();