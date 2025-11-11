// Variables para construir la URL de Google
const googleAuthBaseURL = "https://accounts.google.com/o/oauth2/v2/auth";
const redirectURI = encodeURIComponent("http://localhost:8080/grant-code");
const responseType = "code";
const clientID = "963183553397-c5h3msr4v0kuhjp7rn9ab7ejqmbhvisg.apps.googleusercontent.com";
const scope = encodeURIComponent("https://www.googleapis.com/auth/userinfo.email https://www.googleapis.com/auth/userinfo.profile openid");
const accessType = "offline";

// Armar la URL de autenticación de Google
const googleLoginURL = `${googleAuthBaseURL}?redirect_uri=${redirectURI}&response_type=${responseType}&client_id=${clientID}&scope=${scope}&access_type=${accessType}`;

// Función para hacer login con Google
document.getElementById("googleLoginBtn").addEventListener("click", () => {
  window.location.href = googleLoginURL;
});

// Función para hacer login con credenciales
document.getElementById("loginForm").addEventListener("submit", async (e) => {
  e.preventDefault();
  
  const email = document.getElementById("email").value;
  const password = document.getElementById("password").value;

  try {
    const response = await fetch("http://localhost:8080/login", {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
      },
      body: JSON.stringify({ email, password }),
    });

    if (!response.ok) {
      throw new Error("Error en la autenticación");
    }

    const data = await response.json();
    
    // Guardar tokens en localStorage
    localStorage.setItem("accessToken", data.accessToken);
    localStorage.setItem("refreshToken", data.refreshToken);
    localStorage.setItem("expirationTime", data.expirationTime);

    // Redirigir a la página principal
    window.location.href = "/";
  } catch (error) {
    console.error("Error:", error);
    alert("Error de autenticación: " + error.message);
  }
});