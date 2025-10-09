const API_BASE_URL = 'http://localhost:8080/api';

document.getElementById('loginForm').addEventListener('submit', async (e) => {
    e.preventDefault();

    const username = document.getElementById('username').value;
    const password = document.getElementById('password').value;

    // Crear FormData como lo espera Spring Security
    const formData = new URLSearchParams();
    formData.append('username', username);
    formData.append('password', password);

    try {
        const response = await fetch(`${API_BASE_URL}/auth/login`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded',
            },
            body: formData,
            credentials: 'include'
        });
        if(response.status === 401){
            document.getElementById("msg-error").classList.remove("hidden");
            return;
        }
        const data = await response.json();

        if (response.ok && data.success) {
            window.location.href = '/index.html';
        }
    } catch (error) {
        console.error('Error:', error);
        if(error.status === 401){
            console.log("entro")
            document.getElementById("msg-error").classList.remove("hidden");
        }
    }
});