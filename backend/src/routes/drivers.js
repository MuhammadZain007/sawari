/**
 * Sawaari Driver Document & Vehicle Categories Management API
 * Controls the driver lifecycle: document filings, category tags, online status, and admin RBAC checks
 */

const express = require('express');
const router = express.Router();

const { authenticateToken, restrictTo, isAdmin, isDriver } = require('../middleware/rbac');

// In-Memory store for registered driver document files
const mockDriverDocsDb = new Map();

// Seed initial Driver Documents for testing
mockDriverDocsDb.set("drv_ahmed_id", {
  driverId: "drv_ahmed_id",
  cnicNo: "42101-1234567-3",
  licenseNo: "SINDH-P-98782",
  vehicleModel: "Suzuki Carry Bolan 2021",
  plateNumber: "KN-9821",
  category: "ECONOMY",
  docStatus: "APPROVED",
  rejectionReason: ""
});

/**
 * @route POST /api/drivers/documents
 * @desc Driver uploads registration documents (CNIC, license card, plate registration)
 * @access Private (Drivers only)
 */
router.post('/documents', authenticateToken, restrictTo('DRIVER'), (req, res) => {
  try {
    const { cnicNo, licenseNo, vehicleModel, plateNumber, category } = req.body;
    const driverId = req.user.id;

    if (!cnicNo || !licenseNo || !vehicleModel || !plateNumber || !category) {
      return res.status(400).json({
        success: false,
        error: "Missing fields! Please input cnicNo, licenseNo, vehicleModel, plateNumber, and category."
      });
    }

    const docCategory = category.toUpperCase();
    if (!['BIKE', 'RICKSHAW', 'ECONOMY', 'COMFORT'].includes(docCategory)) {
      return res.status(400).json({
        success: false,
        error: "Invalid category! Choose between BIKE, RICKSHAW, ECONOMY, COMFORT."
      });
    }

    // Save submitted files
    const docEntry = {
      driverId,
      cnicNo,
      licenseNo,
      vehicleModel,
      plateNumber,
      category: docCategory,
      docStatus: 'PENDING',
      rejectionReason: '',
      submittedAt: new Date().toISOString()
    };

    mockDriverDocsDb.set(driverId, docEntry);

    res.status(201).json({
      success: true,
      message: "Your Sawaari physical verification files are submitted. Sawaari Staff will verify details shortly.",
      documents: docEntry
    });

  } catch (error) {
    res.status(500).json({ success: false, error: error.message });
  }
});

/**
 * @route GET /api/drivers/documents/status
 * @desc Fetch current drivers registration status
 * @access Private (Drivers only)
 */
router.get('/documents/status', authenticateToken, restrictTo('DRIVER'), (req, res) => {
  const driverId = req.user.id;
  const docs = mockDriverDocsDb.get(driverId);

  if (!docs) {
    return res.status(200).json({
      success: true,
      registered: false,
      docStatus: "NONE",
      message: "Please submit physical documents to register as a service driver in Pakistan."
    });
  }

  res.status(200).json({
    success: true,
    registered: true,
    documents: docs
  });
});

/**
 * @route GET /api/drivers/admin/pending
 * @desc Get all pending driver documents awaiting administrative review
 * @access Private (Admin-Only restricted via RBAC guard)
 */
router.get('/admin/pending', isAdmin, (req, res) => {
  const allDocs = Array.from(mockDriverDocsDb.values());
  const pendingDocs = allDocs.filter(d => d.docStatus === 'PENDING');

  res.status(200).json({
    success: true,
    count: pendingDocs.length,
    pendingVerifications: pendingDocs
  });
});

/**
 * @route PATCH /api/drivers/admin/verify/:driverId
 * @desc Admin approves or rejects submitted driver credentials
 * @access Private (Admin-Only restricted via RBAC credentials)
 */
router.patch('/admin/verify/:driverId', isAdmin, (req, res) => {
  try {
    const { driverId } = req.params;
    const { action, reason } = req.body; // action: 'APPROVE' or 'REJECT'

    if (!action || !['APPROVE', 'REJECT'].includes(action)) {
      return res.status(400).json({
        success: false,
        error: "Action query is parameter-restricted. Select 'APPROVE' or 'REJECT'."
      });
    }

    const docs = mockDriverDocsDb.get(driverId);
    if (!docs) {
      return res.status(404).json({
        success: false,
        error: "Driver documents not found under this ID."
      });
    }

    if (action === 'APPROVE') {
      docs.docStatus = 'APPROVED';
      docs.rejectionReason = '';
    } else {
      docs.docStatus = 'REJECTED';
      docs.rejectionReason = reason || "Submitted verification files were blurred or incomplete.";
    }

    mockDriverDocsDb.set(driverId, docs);

    res.status(200).json({
      success: true,
      message: `Verification processing successful. Account status transitioned to: ${docs.docStatus}`,
      documents: docs
    });

  } catch (error) {
    res.status(500).json({ success: false, error: error.message });
  }
});

module.exports = router;
export { mockDriverDocsDb };
