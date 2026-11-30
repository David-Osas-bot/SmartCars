
import { registerUser } from "../api/userApi.js";

const signupForm = document.getElementById("signupForm");
const submitButton = signupForm.querySelector('button[type="submit"]');

function showToast(message, type = "success") {
    const toast = document.createElement("div");

    toast.className = `
        fixed right-5 top-5 z-[9999]
        rounded-xl px-5 py-4 shadow-lg
        text-sm font-medium text-white
        transition-all duration-300
        ${type === "success" ? "bg-emerald-600" : "bg-red-600"}
    `;

    toast.textContent = message;
    document.body.appendChild(toast);

    setTimeout(() => {
        toast.remove();
    }, 4000);
}

signupForm.addEventListener("submit", async (event) => {
    event.preventDefault();

    const userData = {
        firstName: document.getElementById("firstName").value.trim(),
        lastName: document.getElementById("lastName").value.trim(),
        email: document.getElementById("email").value.trim(),
        phone: document.getElementById("phone").value.trim(),
        password: document.getElementById("password").value
    };

    const confirmPassword = document.getElementById("confirmPassword").value;
    const termsAccepted = document.getElementById("terms").checked;

    if (userData.password !== confirmPassword) {
        showToast("Passwords do not match.", "error");
        return;
    }

    if (!termsAccepted) {
        showToast("Please accept the Terms and Privacy Policy.", "error");
        return;
    }

    const originalButtonHTML = submitButton.innerHTML;

    submitButton.disabled = true;

    try {
        const user = await registerUser(userData);

        showToast(`Welcome, ${user.firstName}! Your account has been created.`);

        signupForm.reset();

    } catch (error) {
        showToast(error.message || "Registration failed.", "error");

    } finally {
        submitButton.disabled = false;
        submitButton.innerHTML = originalButtonHTML;
    }
});
