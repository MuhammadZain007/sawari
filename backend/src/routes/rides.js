/**
 * Sawaari Rides Booking & Dynamic Fair Bargaining REST Router
 * Implements dispatcher pipelines, live estimation, and status progressions
 */

const express = require('express');
const router = express.Router();

const { calculateFare } = require('../services/fareService');
const { authenticateToken, restrictTo } = require('../middleware/rbac');

// In-Memory store representing the active rides dataset
const mockRidesDb = new Map();

/**
 * @route POST /api/rides/estimate
 * @desc Get accurate dynamic estimation before requesting of any ride
 * @access Private
 */
router.post('/estimate', authenticateToken, (req, res) => {
  try {
    const { category, distanceKm, durationMins } = req.body;

    if (!category || distanceKm === undefined || durationMins === undefined) {
      return res.status(400).json({
        success: false,
        error: "Distance (KM), category, and time duration (Mins) must be entered to compile Pakistan fare estimations."
      });
    }

    const estimateDetails = calculateFare(category, distanceKm, durationMins);

    res.status(200).json({
      success: true,
      estimation: estimateDetails
    });

  } catch (error) {
    res.status(500).json({ success: false, error: error.message });
  }
});

/**
 * @route POST /api/rides/request
 * @desc Rider launches high-demand auction for taxi trip
 * @access Private (Riders only)
 */
router.post('/request', authenticateToken, restrictTo('RIDER'), (req, res) => {
  try {
    const { pickup, dropoff, distanceKm, durationMins, category, paymentMethod } = req.body;

    if (!pickup || !dropoff || !distanceKm || !durationMins || !category) {
      return res.status(400).json({
        success: false,
        error: "Pickup, dropoff, category, distance, and duration are required to allocate taxi dispatch."
      });
    }

    // Dynamic quote formulation
    const estimation = calculateFare(category, distanceKm, durationMins);

    const rideId = `ride_${Math.random().toString(36).substring(2, 11)}`;
    const newRide = {
      id: rideId,
      riderId: req.user.id,
      riderName: req.user.name,
      driverId: null,
      driverName: null,
      pickup,
      dropoff,
      distance: parseFloat(distanceKm),
      duration: parseInt(durationMins),
      calculatedFare: estimation.finalFare,
      negotiatedFare: estimation.finalFare, // Starts at initial calculation estimate
      status: "REQUESTED",
      category: category.toUpperCase(),
      paymentMethod: (paymentMethod || 'CASH').toUpperCase(),
      paymentStatus: "PENDING",
      createdAt: new Date().toISOString()
    };

    mockRidesDb.set(rideId, newRide);

    res.status(201).json({
      success: true,
      message: "Ride request broadcasted to all surrounding active taxi drivers.",
      ride: newRide
    });

  } catch (error) {
    res.status(500).json({ success: false, error: error.message });
  }
});

/**
 * @route GET /api/rides/active-pool
 * @desc Online drivers retrieve pending matching passenger requests in Karachi/Lahore
 * @access Private (Drivers only)
 */
router.get('/active-pool', authenticateToken, restrictTo('DRIVER', 'ADMIN'), (req, res) => {
  const ridesList = Array.from(mockRidesDb.values());
  // Scan pool for active REQUESTED offers matching category types
  const pendingRequests = ridesList.filter(r => r.status === 'REQUESTED');

  res.status(200).json({
    success: true,
    matchingPoolCount: pendingRequests.length,
    requests: pendingRequests
  });
});

/**
 * @route PATCH /api/rides/:rideId/status
 * @desc Transition the progress status of a taxi transaction
 * @access Private
 */
router.patch('/:rideId/status', authenticateToken, (req, res) => {
  try {
    const { rideId } = req.params;
    const { status, paymentStatus } = req.body;

    const ride = mockRidesDb.get(rideId);
    if (!ride) {
      return res.status(404).json({
        success: false,
        error: "Requested trip ticket not found in database records."
      });
    }

    if (status) {
      const allowedTransitions = ['REQUESTED', 'BARGAINING', 'CONFIRMED', 'ON_WAY', 'STARTED', 'COMPLETED', 'CANCELLED'];
      const targetStatus = status.toUpperCase();

      if (!allowedTransitions.includes(targetStatus)) {
        return res.status(400).json({
          success: false,
          error: "Sawaari platform transition invalid status state."
        });
      }
      ride.status = targetStatus;
    }

    if (paymentStatus) {
      ride.paymentStatus = paymentStatus.toUpperCase();
    }

    mockRidesDb.set(rideId, ride);

    res.status(200).json({
      success: true,
      message: `Ride state updated successfully.`,
      ride
    });

  } catch (error) {
    res.status(500).json({ success: false, error: error.message });
  }
});

module.exports = router;
export { mockRidesDb };
