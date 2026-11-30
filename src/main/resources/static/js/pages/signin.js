
import { loginUser } from "../api/authApi.js";

const form = document.getElementById("signinForm");
const message = document.getElementById("signinMessage");

if (form) {
    form.addEventListener("submit", async (event) => {
        event.preventDefault();

        const button = form.querySelector('button[type="submit"]');
        const label = button?.querySelector("[data-label]");
        const spinner = button?.querySelector("[data-spinner]");

        if (!button || !label) {
            console.error("Sign-in button or label could not be found.");
            return;
        }

        const originalText = label.dataset.default || label.textContent.trim();

        // Clear any previous message.
        if (message) {
            message.textContent = "";
            message.hidden = true;
            message.className = "auth-alert mt-6";
        }

        // Start loading.
        button.disabled = true;
        button.setAttribute("aria-busy", "true");
        label.textContent = button.dataset.loadingText || "Signing in...";

        if (spinner) {
            spinner.hidden = false;
        }

        try {
            const credentials = {
                email: form.elements.email.value.trim(),
                password: form.elements.password.value
            };

            // Call the login API.
            const data = await loginUser(credentials);

            console.log("Login response:", data);

            // Show success message.
            if (message) {
                message.textContent = data?.message || "Login successful.";
                message.className = "auth-alert auth-alert--success mt-6";
                message.hidden = false;
            }

            // Redirect after successful login.
            // The backend should set the authentication cookie.
            const nextInput = form.querySelector('input[name="next"]');
            const redirectUrl =
                data?.redirectUrl ||
                nextInput?.value ||
                "/";

            window.setTimeout(() => {
                window.location.assign(redirectUrl);
            }, 700);

        } catch (error) {
            console.error("Sign-in error:", error);

            if (message) {
                message.textContent =
                    error?.message || "Unable to sign in. Please try again.";

                message.className = "auth-alert auth-alert--error mt-6";
                message.hidden = false;
            }

            // Allow another attempt after a failed login.
            button.disabled = false;
            button.removeAttribute("aria-busy");
            label.textContent = originalText;

            if (spinner) {
                spinner.hidden = true;
            }
        }
    });
}
