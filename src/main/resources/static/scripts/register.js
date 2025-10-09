const API_BASE_URL = 'http://localhost:8080/api';

async function fetchProperties(api, method = 'GET', body = null) {
    const res = await fetch(API_BASE_URL+api, {
        method,
        headers: {
            "Content-Type": "application/json"
        },
        ...(body && { body: JSON.stringify(body) })
    });
    return res;
}


// Notification system
function showNotification(message, type = 'success') {
    const notification = document.createElement('div');
    notification.className = `fixed top-4 right-4 px-6 py-3 rounded-lg text-white font-medium z-50 transform transition-all duration-300 ${
        type === 'success' ? 'bg-green-500' : 'bg-red-500'
    }`;
    notification.textContent = message;

    document.body.appendChild(notification);

    setTimeout(() => {
        notification.style.transform = 'translateX(100%)';
        setTimeout(() => {
            document.body.removeChild(notification);
        }, 300);
    }, 3000);
}
//REGISTER

document.getElementById('registerForm').addEventListener('submit', async function(e) {
    e.preventDefault();
    const name = document.getElementById('regName').value;
    const password = document.getElementById('regPassword').value;
    const confirmPassword = document.getElementById('regConfirmPassword').value;
    // Validaciones
    if (!name || !password || !confirmPassword) {
        alert('Por favor, completa todos los campos');
        return;
    }

    if (password !== confirmPassword) {
        alert('Las contraseñas no coinciden');
        return;
    }

    if (password.length < 6) {
        alert('La contraseña debe tener al menos 6 caracteres');
        return;
    }
    const res = await fetchProperties("/register", "POST",
        {
            username: name,
            password: password
        });
    if (!res.ok) {
        const data = await res.json();
        showNotification('Error creating user: ' + data.detail, 'error');
        return;
    }
    showNotification('User created successfully!', 'success');
    window.location.href = 'login.html';
    document.getElementById('registerForm').reset();
});


