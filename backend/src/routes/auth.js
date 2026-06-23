/**
 * Sawaari Authentication REST Router
 * Supports User on-boarding, secure password hashing, and token generation
 */

const express = require('express');
const router = express.Router();
const bcrypt = require('bcryptjs');
const jwt = require('jsonwebtoken');

const { JWT_SECRET, authenticateToken } = require('../middleware/rbac');

// In-Memory dataset fallback to ensure the backend is fully runnable in local environments
const mockUsersDb = new Map();

// Seed a default admin account
const adminPasswordHash = bcrypt.hashSync("PakistanAdmin2026!", 10);
mockUsersDb.set("03001234567", {
  id: "admin-sawaari-unique-uuid",
  name: "Zarrar Khan",
  phone: "03001234567",
  email: "admin@sawaari.pk",
  passwordHash: adminPasswordHash,
  role: "ADMIN",
  walletBalance: 250000.0,
  rating: 5.0
});

/**
 * @route POST /api/auth/signup
 * @desc Register a new Rider or Driver on the platform
 */
router.post('/signup', async (req, res) => {
  try {
    const { name, phone, email, password, role } = req.body;

    if (!name || !phone || !password) {
      return res.status(400).json({
        success: false,
        error: "Missing mandatory fields: name, phone, and password"
      });
    }

    // Validate role permissions
    const selectedRole = (role || 'RIDER').toUpperCase();
    if (!['RIDER', 'DRIVER', 'ADMIN'].includes(selectedRole)) {
      return res.status(400).json({
        success: false,
        error: "Role designated is invalid. Permitted designations: RIDER, DRIVER"
      });
    }

    // Check query constraints
    if (mockUsersDb.has(phone)) {
      return res.status(409).json({
        success: false,
        error: "A Sawaari user with this pak phone number is already registered."
      });
    }

    // Secure custom crypt password hashing
    const saltRounds = 10;
    const passwordHash = await bcrypt.hash(password, saltRounds);

    const newUser = {
      id: `usr_${Math.random().toString(36).substring(2, 11)}`,
      name,
      phone,
      email: email || "",
      passwordHash,
      role: selectedRole,
      walletBalance: selectedRole === 'DRIVER' ? 0.0 : 500.0,
      rating: 4.8,
      homeLocation: "Clifton Sea View, Karachi",
      workLocation: "I.I. Chundrigar Road, Karachi"
    };

    // Save record
    mockUsersDb.set(phone, newUser);

    // Create JWT Token
    const token = jwt.sign(
      { id: newUser.id, name: newUser.name, phone: newUser.phone, role: newUser.role },
      JWT_SECRET,
      { expiresIn: '30d' }
    );

    res.status(201).json({
      success: true,
      message: "Registration successful. Welcome to Sawaari Pakistan!",
      token,
      user: {
        id: newUser.id,
        name: newUser.name,
        phone: newUser.phone,
        email: newUser.email,
        role: newUser.role,
        walletBalance: newUser.walletBalance
      }
    });

  } catch (error) {
    res.status(500).json({ success: false, error: error.message });
  }
});

/**
 * @route POST /api/auth/login
 * @desc Login with registered Pakistan phone number and verify password
 */
router.post('/login', async (req, res) => {
  try {
    const { phone, password } = req.body;

    if (!phone || !password) {
      return res.status(400).json({
        success: false,
        error: "Phone number and password credentials must be entered."
      });
    }

    const user = mockUsersDb.get(phone);
    if (!user) {
      return res.status(401).json({
        success: false,
        error: "Invalid login credentials. User not found under this number."
      });
    }

    // Verify safe crypt equality
    const isMatched = await bcrypt.compare(password, user.passwordHash);
    if (!isMatched) {
      return res.status(401).json({
        success: false,
        error: "Invalid lock combination. Password check failed."
      });
    }

    // Generate JWT Token
    const token = jwt.sign(
      { id: user.id, name: user.name, phone: user.phone, role: user.role },
      JWT_SECRET,
      { expiresIn: '30d' }
    );

    res.status(200).json({
      success: true,
      message: "Login authorized successfully.",
      token,
      user: {
        id: user.id,
        name: user.name,
        phone: user.phone,
        email: user.email,
        role: user.role,
        walletBalance: user.walletBalance,
        rating: user.rating
      }
    });

  } catch (error) {
    res.status(500).json({ success: false, error: error.message });
  }
});

/**
 * @route GET /api/auth/profile
 * @desc Retrieve current authenticated identity profile
 * @access Private (Verified via JWT auth middleware)
 */
router.get('/profile', authenticateToken, (req, res) => {
  // Pull database records matching decoded user token (from req.user)
  const currentIdentity = Array.from(mockUsersDb.values()).find(u => u.id === req.user.id);

  if (!currentIdentity) {
    return res.status(404).json({
      success: false,
      error: "User Profile not found in modern records."
    });
  }

  res.status(200).json({
    success: true,
    user: {
      id: currentIdentity.id,
      name: currentIdentity.name,
      phone: currentIdentity.phone,
      email: currentIdentity.email,
      role: currentIdentity.role,
      walletBalance: currentIdentity.walletBalance,
      rating: currentIdentity.rating,
      homeLocation: currentIdentity.homeLocation,
      workLocation: currentIdentity.workLocation
    }
  });
});

module.exports = router;
export { mockUsersDb };
