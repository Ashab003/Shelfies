import axios from 'axios';
import { getToken, clearToken } from './auth';

// Get API URL from environment variable or use default (Spring Boot backend on 8081)
const API_BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8081/api';

// Create axios instance with default config
const apiClient = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
  timeout: 40000, // 40s: a bit more than the backend's 30s timeout to Python, so we get its error message instead
});

// Spring Boot errors look like { code, message }; validation errors look like { field: "message" }
function getErrorMessage(error, fallback) {
  const data = error.response?.data;
  if (data?.message) return data.message;
  if (data && typeof data === 'object') {
    const firstFieldError = Object.values(data)[0];
    if (typeof firstFieldError === 'string') return firstFieldError;
  }
  return fallback;
}

// Before every request: log it, and attach the JWT if we are logged in
apiClient.interceptors.request.use(
  (config) => {
    console.log(`API Request: ${config.method.toUpperCase()} ${config.url}`);
    const token = getToken();
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    console.error('API Request Error:', error);
    return Promise.reject(error);
  }
);

// After every response: log it. A 401 means our token is expired/revoked -> go back to login.
// (Not for the login request itself: there a 401 just means "wrong password")
apiClient.interceptors.response.use(
  (response) => {
    console.log(`API Response: ${response.config.url}`, response.data);
    return response;
  },
  (error) => {
    console.error('API Response Error:', error.response?.data || error.message);
    const isLoginRequest = error.config?.url?.includes('/auth/login');
    if (error.response?.status === 401 && !isLoginRequest && getToken()) {
      clearToken();
    }
    return Promise.reject(error);
  }
);

/**
 * API methods
 */
export const api = {
  // ---------------- AUTH ----------------

  // Logs in with username or email; returns { token, message }
  login: async (usernameOrEmail, password) => {
    try {
      const response = await apiClient.post('/auth/login', { usernameOrEmail, password });
      return response.data;
    } catch (error) {
      throw new Error(getErrorMessage(error, 'Login failed'));
    }
  },

  // Creates a new account; returns the created user (without password)
  register: async ({ fullName, username, email, password }) => {
    try {
      const response = await apiClient.post('/auth/register-user', { fullName, username, email, password });
      return response.data;
    } catch (error) {
      throw new Error(getErrorMessage(error, 'Sign up failed'));
    }
  },

  // Returns { fullName } of the logged-in user
  getCurrentUser: async () => {
    const response = await apiClient.get('/auth/me');
    return response.data;
  },

  // Revokes the token on the backend
  logout: async () => {
    await apiClient.post('/auth/logout');
  },

  // ---------------- APP ----------------

  /**
   * Detect product from image
   * @param {string} imageData - Base64 encoded image data
   * @returns {Promise} Detection result
   */
  detectProduct: async (imageData) => {
    try {
      const response = await apiClient.post('/ai/detect', {
        image: imageData
      });
      return response.data;
    } catch (error) {
      throw new Error(getErrorMessage(error, 'Failed to detect product'));
    }
  },

  /**
   * Get all products
   * @param {Object} params - Query parameters (category, search)
   * @returns {Promise} List of products
   */
  getProducts: async (params = {}) => {
    try {
      const response = await apiClient.get('/products', { params });
      return response.data;
    } catch (error) {
      throw new Error('Failed to fetch products');
    }
  },

  /**
   * Get a specific product by ID
   * @param {number} productId - Product ID
   * @returns {Promise} Product details
   */
  getProduct: async (productId) => {
    try {
      const response = await apiClient.get(`/products/${productId}`);
      return response.data;
    } catch (error) {
      throw new Error('Failed to fetch product');
    }
  },

  /**
   * Update product details
   * @param {number} productId - Product ID
   * @param {Object} data - Update data (count, name, etc.)
   * @returns {Promise} Updated product
   */
  updateProduct: async (productId, data) => {
    try {
      const response = await apiClient.put(`/products/${productId}`, data);
      return response.data;
    } catch (error) {
      throw new Error(getErrorMessage(error, 'Failed to update product'));
    }
  },

  /**
   * Get inventory statistics
   * @returns {Promise} Statistics object
   */
  getStats: async () => {
    try {
      const response = await apiClient.get('/stats');
      return response.data;
    } catch (error) {
      throw new Error('Failed to fetch statistics');
    }
  },

  /**
   * Get scan history
   * @param {Object} params - Query parameters (limit, product_id)
   * @returns {Promise} Scan history
   */
  getScanHistory: async (params = {}) => {
    try {
      const response = await apiClient.get('/history', { params });
      return response.data;
    } catch (error) {
      throw new Error('Failed to fetch scan history');
    }
  },

  /**
   * Health check
   * @returns {Promise} Health status
   */
  healthCheck: async () => {
    try {
      const response = await apiClient.get('/health');
      return response.data;
    } catch (error) {
      throw new Error('Backend is not responding');
    }
  }
};

export default api;