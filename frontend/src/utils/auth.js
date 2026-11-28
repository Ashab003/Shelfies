// Keeps the JWT in localStorage so the user stays logged in after a page refresh

const TOKEN_KEY = 'shelfies_token';

// Returns the saved token, or null if not logged in
export function getToken() {
  return localStorage.getItem(TOKEN_KEY);
}

// Saves the token we got from /api/auth/login
export function saveToken(token) {
  localStorage.setItem(TOKEN_KEY, token);
}

// Removes the token and tells App.jsx to show the login page again
export function clearToken() {
  localStorage.removeItem(TOKEN_KEY);
  window.dispatchEvent(new Event('shelfies-logout'));
}
