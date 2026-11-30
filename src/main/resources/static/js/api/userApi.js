// const API_BASE_URL = "http://localhost:8080/api/users";

export async function registerUser(userData) {
    const response = await fetch(`http://localhost:8080/api/users/register`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify(userData)
    });

    const data = await response.json();

    if (!response.ok) {
        throw new Error(data.message || "Registration failed");
    }

    return data;
}