/**
 * Sawaari Authentication & Role-Based Access Control (RBAC) Middleware Definitions
 */

const jwt = require('jsonwebtoken');

// Fetch JWT signature phrase from environment variables or use secure local fallback
const JWT_SECRET = process.env.JWT_SECRET || 'sawaari_super_secure_secret_pkr_2026';

/**
 * Main authentication middleware validating token integrity in headers
 */
function authenticateToken(req, res, next) {
  const authHeader = req.headers['authorization'];
  // Expect format "Bearer TOKEN_STRING"
  const token = authHeader && authHeader.split(' ')[1];

  if (!token) {
    return res.status(401).json({
      success: false,
      error: 'Access denied. Authorization token not supplied.'
    });
  }

  try {
    const decoded = jwt.verify(token, JWT_SECRET);
    req.user = decoded; // Contains id, phone, role, rating, name
    next();
  } catch (err) {
    return res.status(403).json({
      success: false,
      error: 'Access token has expired or is invalid.'
    });
  }
}

/**
 * Flexible RBAC modifier validating current authenticated role against permissible lists
 * @param {Array<string>} allowedRoles - Array of roles permitted (e.g. ['ADMIN'], ['ADMIN', 'DRIVER'])
 */
function restrictTo(...allowedRoles) {
  return (req, res, next) => {
    // Rely on authenticated user credentials set by authenticating middleware
    if (!req.user) {
      return res.status(500).json({
        success: false,
        error: 'Middleware order error. User identity not parsed yet.'
      });
    }

    const hasPermission = allowedRoles.includes(req.user.role);
    if (!hasPermission) {
      return res.status(403).json({
        success: false,
        error: `Access Forbidden. Role '${req.user.role}' lacks sufficient privileges to perform this action.`
      });
    }

    next();
  };
}

// Named Quick-Shorthands for routes
const isAdmin = [authenticateToken, restrictTo('ADMIN')];
const isDriver = [authenticateToken, restrictTo('DRIVER', 'ADMIN')];
const isAnyUser = [authenticateToken, restrictTo('RIDER', 'DRIVER', 'ADMIN')];

module.exports = {
  authenticateToken,
  restrictTo,
  isAdmin,
  isDriver,
  isAnyUser,
  JWT_SECRET
};
