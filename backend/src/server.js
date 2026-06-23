/**
 * Sawaari Real-Time Ride Booking & Tracking API
 * Main Entry Point - Node.js & Socket.IO Real-time Relay Server
 */

const express = require('express');
const http = require('http');
const { Server } = require('socket.io');
const cors = require('cors');
require('dotenv').config();

// Imports and setup
const { calculateFare } = require('./services/fareService');
const { JWT_SECRET } = require('./middleware/rbac');

// Router imports (to be created next)
const authRouter = require('./routes/auth');
const driversRouter = require('./routes/drivers');
const ridesRouter = require('./routes/rides');

const app = express();
const server = http.createServer(app);

// Configure dynamic socket.io configuration for real-time mobile app connections
const io = new Server(server, {
  cors: {
    origin: "*",
    methods: ["GET", "POST"]
  },
  pingTimeout: 60000,
  pingInterval: 25000
});

// Port selection (8080 default or specified by cloud environment)
const PORT = process.env.PORT || 8080;

app.use(cors());
app.use(express.json());

// Main healthy ping-test route
app.get('/api/health', (req, res) => {
  res.status(200).json({
    success: true,
    message: "Sawaari Pakistan Server is fully operational",
    timestamp: new Date().toISOString()
  });
});

// REST Endpoint Routing
app.use('/api/auth', authRouter);
app.use('/api/drivers', driversRouter);
app.use('/api/rides', ridesRouter);

// Global Error Handling Middleware
app.use((err, req, res, next) => {
  console.error("Backend Error Occurred:", err.stack);
  res.status(err.status || 500).json({
    success: false,
    error: err.message || "Internal server error state"
  });
});

// =========================================================================
// REAL-TIME SOCKET.IO ENGINE SETUP
// =========================================================================

// Temporary active mappings for demo tracking of connected sockets and vehicles
const activeTrips = new Map(); // rideId -> { driverId, riderId, lastLat, lastLng, status }
const liveDrivers = new Map(); // driverId -> { socketId, lat, lng, isOnlineOrBusy }

io.on('connection', (socket) => {
  console.log(`[Socket.IO] New client connection established. Id: ${socket.id}`);

  // 1. Join Ride Session Room
  socket.on('join_ride', ({ rideId, userId, role }) => {
    const roomName = `ride_${rideId}`;
    socket.join(roomName);
    console.log(`[Socket.IO] User ${userId} (${role}) joined real-time tracking room: ${roomName}`);
    
    // Notify room contributors
    socket.to(roomName).emit('user_joined_room', { userId, role });
  });

  // 2. Real-time Location Updates
  socket.on('driver:update_location', ({ rideId, driverId, lat, lng }) => {
    const roomName = `ride_${rideId}`;
    
    // Save driver coordinates locally to server map
    liveDrivers.set(driverId, { socketId: socket.id, lat, lng, isOnlineOrBusy: 'BUSY' });
    
    // Keep active trip state synced
    if (activeTrips.has(rideId)) {
      const trip = activeTrips.get(rideId);
      trip.lastLat = lat;
      trip.lastLng = lng;
      activeTrips.set(rideId, trip);
    } else {
      activeTrips.set(rideId, { driverId, lastLat: lat, lastLng: lng, status: "STARTED" });
    }

    // Broadcast instant displacement event to riders
    io.to(roomName).emit('driver:location_changed', {
      rideId,
      driverId,
      lat,
      lng,
      timestamp: Date.now()
    });
  });

  // 3. Real-time In-App Chat Messenger
  socket.on('chat:send_message', ({ rideId, senderRole, senderName, text }) => {
    const roomName = `ride_${rideId}`;
    console.log(`[Chat] Message from ${senderName} in ride room ${rideId}: "${text}"`);

    const messageData = {
      rideId,
      senderRole, // "RIDER" or "DRIVER"
      senderName,
      text,
      timestamp: Date.now()
    };

    // Broadcast message instantaneously to all peers in the active trip room
    io.to(roomName).emit('chat:message_received', messageData);
  });

  // 4. Bargaining: Live Fare Bid Offer from localized Driver
  socket.on('bid:submit_offer', ({ rideId, driverId, driverName, rating, bidAmount }) => {
    const riderRoom = `ride_${rideId}`;
    console.log(`[Bidding] Driver ${driverName} submitted live offer of PKR ${bidAmount} on trip ID ${rideId}`);

    // Broadcast proposal straight to the rider
    io.to(riderRoom).emit('bid:received', {
      rideId,
      driverId,
      driverName,
      rating,
      bidAmount,
      timestamp: Date.now()
    });
  });

  // 5. Bargaining: Rider Accepts Bid
  socket.on('bid:accept_offer', ({ rideId, driverId, acceptedFare }) => {
    const roomName = `ride_${rideId}`;
    console.log(`[Bidding] Rider accepted offer of PKR ${acceptedFare} for ride ${rideId} by driver ${driverId}`);

    // Update active trip tracking setup
    activeTrips.set(rideId, { driverId, lastLat: null, lastLng: null, status: "CONFIRMED" });

    // Inform both partners of success
    io.to(roomName).emit('bid:match_success', {
      status: "CONFIRMED",
      rideId,
      driverId,
      negotiatedFare: acceptedFare
    });
  });

  // 6. Emergency SOS Help Event Broadcaster
  socket.on('sos:triggered', ({ rideId, userId, userName, userRole, lat, lng }) => {
    const roomName = `ride_${rideId}`;
    console.log(`[SOS WARNING] Emergency SOS triggered by ${userName} (Role: ${userRole}) on active trip ${rideId}!`);

    const sosPayload = {
      rideId,
      userId,
      userName,
      userRole,
      coordinates: { lat, lng },
      timestamp: Date.now()
    };

    // Notify counterpart of critical threat
    io.to(roomName).emit('sos:alert_received', sosPayload);
    // Notify Sawaari Admin Emergency Center
    io.emit('admin:sos_alert', sosPayload);
  });

  // 7. Disconnection Cleanup logic
  socket.on('disconnect', () => {
    console.log(`[Socket.IO] Client socket disconnected. Id: ${socket.id}`);
    
    // Purge socket association mappings
    for (const [drvId, details] of liveDrivers.entries()) {
      if (details.socketId === socket.id) {
        liveDrivers.delete(drvId);
        console.log(`[Socket.IO] Auto-purged driver ${drvId} registry due to connection end.`);
        break;
      }
    }
  });
});

// Startup Notification
server.listen(PORT, () => {
  console.log(`=============================================================`);
  console.log(` Sawaari Backend is listening on custom Port: ${PORT}`);
  console.log(` Real-time Tracking and Messaging socket engines linked!`);
  console.log(`=============================================================`);
});

module.exports = { app, server, io };
