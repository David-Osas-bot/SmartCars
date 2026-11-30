/*
  SmartCars auth pages (sign in / sign up)
  Place at: src/main/resources/static/js/auth.js
*/
(() => {
    'use strict';

    const $ = (selector, scope = document) => scope.querySelector(selector);
    const fill = (selector, html) => { const el = $(selector); if (el) el.innerHTML = html; };

    const store = {
        get: (key) => { try { return localStorage.getItem(key); } catch { return null; } },
        set: (key, value) => { try { localStorage.setItem(key, value); } catch { /* ignore */ } },
    };

    /* ---------- Theme (same "theme" key as the landing page) ---------- */
    const root = document.documentElement;
    if (store.get('theme') === 'dark') root.classList.add('dark');

    $('#themeBtn')?.addEventListener('click', () => {
        root.classList.toggle('dark');
        store.set('theme', root.classList.contains('dark') ? 'dark' : 'light');
    });

    /* ---------- Showcase carousel ---------- */
    // Placeholder content (swap for real testimonials or an API later). Images live in static/images/categories.
    const IMG_BASE = '/images/categories';
    const SLIDES = [
        { image: 'hero-car', quote: 'The most transparent car purchase I’ve ever made.', name: 'Ngozi Eze', detail: 'Lexus LX 600 owner' },
        { image: 'car-suv', quote: 'Delivered to Abuja in 48 hours with a full tank and a handwritten note.', name: 'Ibrahim Musa', detail: 'Toyota Land Cruiser owner' },
        { image: 'car-sedan', quote: 'Got a fair trade-in value instantly and drove away in a certified Camry the same week.', name: 'Folake Adeyemi', detail: 'Camry owner' },
    ];

    const photoSlide = ({ image }, i) => `
    <div class="auth-slide">
      <img src="${IMG_BASE}/${image}.jpg" alt="" ${i === 0 ? 'fetchpriority="high"' : 'loading="lazy"'}
           class="auth-slide-img h-full w-full object-cover object-[60%_center] grayscale"
           onerror="this.style.display='none'" />
    </div>`;

    // All quotes share one grid cell, so the block is as tall as the longest quote and nothing jumps
    const caption = ({ quote, name, detail }, i) => `
    <figure class="auth-caption col-start-1 row-start-1" role="group" aria-roledescription="slide" aria-label="${i + 1} of ${SLIDES.length}">
      <blockquote class="font-display text-[clamp(2.25rem,3.4vw,3.75rem)] leading-[1.02] tracking-tight">“${quote}”</blockquote>
      <figcaption class="mt-4 text-[17px] text-neutral-300">${name} <span class="mx-1" aria-hidden="true">•</span> ${detail}</figcaption>
    </figure>`;

    const dot = (_, i) => `
    <button type="button" class="auth-dot flex h-6 w-10 items-center" data-dot="${i}" aria-label="Show testimonial ${i + 1}">
      <span class="auth-bar"><span class="auth-bar-fill"></span></span>
    </button>`;

    const showcase = $('#showcase');

    if (showcase) {
        fill('#showcaseImages', SLIDES.map(photoSlide).join(''));
        fill('#showcaseCaptions', SLIDES.map(caption).join(''));
        fill('#showcaseDots', SLIDES.map(dot).join(''));

        const photos = [...showcase.querySelectorAll('.auth-slide')];
        const captions = [...showcase.querySelectorAll('.auth-caption')];
        const dots = [...showcase.querySelectorAll('.auth-dot')];
        let current = 0;

        const show = (index) => {
            current = (index + SLIDES.length) % SLIDES.length;

            photos.forEach((el, i) => el.classList.toggle('is-active', i === current));
            captions.forEach((el, i) => {
                el.classList.toggle('is-active', i === current);
                el.setAttribute('aria-hidden', String(i !== current));
            });
            dots.forEach((el, i) => {
                el.classList.toggle('is-active', i === current);
                el.classList.toggle('is-done', i < current);
                if (i === current) el.setAttribute('aria-current', 'true');
                else el.removeAttribute('aria-current');
            });
        };

        // Autoplay: when the active progress bar finishes its animation, move on.
        // (Hover/focus pauses that animation in CSS, so the carousel pauses with it.)
        showcase.addEventListener('animationend', (e) => {
            if (e.animationName === 'auth-progress') show(current + 1);
        });

        showcase.addEventListener('click', (e) => {
            const target = e.target.closest('[data-dot]');
            if (target) show(Number(target.dataset.dot));
        });

        show(0);
    }


    /* ---------- Show / hide password ---------- */

    document.querySelectorAll("[data-toggle-password]").forEach((button) => {
        const inputId = button.getAttribute("aria-controls");
        const input = document.getElementById(inputId);

        if (!input) {
            console.warn(`Password input not found: ${inputId}`);
            return;
        }

        button.addEventListener("click", () => {
            const shouldReveal = input.type === "password";

            input.type = shouldReveal ? "text" : "password";

            button.setAttribute("aria-pressed", String(shouldReveal));
            button.setAttribute(
                "aria-label",
                shouldReveal ? "Hide password" : "Show password"
            );

            const [eyeIcon, eyeOffIcon] = button.querySelectorAll("svg");

            if (eyeIcon && eyeOffIcon) {
                eyeIcon.classList.toggle("hidden", shouldReveal);
                eyeOffIcon.classList.toggle("hidden", !shouldReveal);
            }
        });
    });


    /* ---------- Form validation ---------- */
    // Mirrors the server-side rules (always validate on the server too: this is for fast feedback only).
    const MIN_PASSWORD = 8;
    const PHONE_NG = /^(?:\+?234|0)[789][01]\d{8}$/;   // 0803 000 0000, 08030000000, +234 803 000 0000

    const labelOf = (input) => $(`label[for="${input.id}"]`)?.textContent.trim() ?? 'This field';

    // Returns an error message, or '' when the field is fine
    const messageFor = (input, form) => {
        const value = input.value;

        if (input.validity.valueMissing) return input.dataset.errorRequired || `${labelOf(input)} is required.`;
        if (input.validity.typeMismatch) return 'Enter a valid email address.';
        if (input.autocomplete === 'new-password' && value.length < MIN_PASSWORD) return `Use at least ${MIN_PASSWORD} characters.`;
        if (input.dataset.match && value !== form.elements[input.dataset.match]?.value) return 'Passwords don’t match.';
        if (input.dataset.validate === 'phone' && !PHONE_NG.test(value.replace(/[\s-]/g, ''))) return 'Enter a valid Nigerian phone number, e.g. 0803 000 0000.';
        return '';
    };

    const showError = (input, message) => {
        const error = document.getElementById(`${input.id}-error`);
        input.setAttribute('aria-invalid', String(Boolean(message)));
        if (error) {
            error.textContent = message;
            error.hidden = !message;
        }
    };

    const validate = (input, form) => {
        const message = messageFor(input, form);
        showError(input, message);
        return !message;
    };

    const fieldsOf = (form) => [...form.elements].filter((el) => el.matches('input:not([type="hidden"])'));

    const setLoading = (form, loading) => {
        const button = $('button[type="submit"]', form);
        if (!button) return;
        const label = $('[data-label]', button);
        label.dataset.default ??= label.textContent;

        button.disabled = loading;
        button.setAttribute('aria-busy', String(loading));
        $('[data-spinner]', button).hidden = !loading;
        label.textContent = loading ? button.dataset.loadingText : label.dataset.default;
    };

    document.querySelectorAll('[data-auth-form]').forEach((form) => {
        // Validate a typed-in field when the user leaves it, then keep it fresh while they fix it.
        // Empty fields and checkboxes only complain on submit, so tabbing past them stays quiet.
        form.addEventListener('focusout', (e) => {
            const input = e.target;
            if (input.matches('input:not([type="hidden"]):not([type="checkbox"])') && input.value !== '') validate(input, form);
        });

        form.addEventListener('input', (e) => {
            const input = e.target;
            if (input.getAttribute('aria-invalid') === 'true') validate(input, form);

            // Changing the password re-checks the confirmation if it was already filled in
            const confirm = form.querySelector(`[data-match="${input.name}"]`);
            if (confirm && confirm.value !== '') validate(confirm, form);
        });


        form.addEventListener('submit', (e) => {
            const invalid = fieldsOf(form).filter(
                (input) => !validate(input, form)
            );

            if (invalid.length) {
                e.preventDefault();
                invalid[0].focus();
                return;
            }

            // API-driven forms manage their own loading state.
            if (form.hasAttribute('data-async-auth')) {
                return;
            }

            // Normal HTML form submissions
            setLoading(form, true);
        });


        // Coming back with the browser's back button shouldn't leave the button stuck on "Signing in…"
        window.addEventListener('pageshow', (e) => { if (e.persisted) setLoading(form, false); });
    });
})();