/**
 * Sawaari Dynamic Fare Calculation Service
 * Highly optimized for Pakistan ride markets (Karachi, Lahore, Islamabad)
 */

// Dynamic local rate configs as a fallback if Database query is unavailable
const fallbackRates = {
  BIKE: { baseFare: 50.0, perKmRate: 15.0, perMinRate: 1.5, minimumFare: 70.0 },
  RICKSHAW: { baseFare: 80.0, perKmRate: 25.0, perMinRate: 2.0, minimumFare: 100.0 },
  ECONOMY: { baseFare: 120.0, perKmRate: 35.0, perMinRate: 3.0, minimumFare: 180.0 },
  COMFORT: { baseFare: 180.0, perKmRate: 48.0, perMinRate: 4.0, minimumFare: 260.0 }
};

/**
 * Calculates fare according to base configuration, distance, duration runtime, and surge density multipliers.
 * Formula:
 *    Subtotal = Base Fare + (Distance * Per Km Rate) + (Duration * Per Minute Rate)
 *    SurgedTotal = Subtotal * Surge Multiplier
 *    FinalFare = Max(SurgedTotal, Minimum Fare)
 * 
 * @param {string} category - Vehicle type category (BIKE, RICKSHAW, ECONOMY, COMFORT)
 * @param {number} distanceKm - Calculated distance of the route in Kilometers
 * @param {number} durationMins - Est. travel time of the route in Minutes
 * @param {object} customConfig - Optional direct config from DB record
 * @returns {object} Detailed breakdown of calculated ride fare in PKR
 */
function calculateFare(category, distanceKm, durationMins, customConfig = null) {
  // Validate inputs
  const safeDistance = Math.max(0, parseFloat(distanceKm) || 0);
  const safeDuration = Math.max(0, parseInt(durationMins) || 0);
  const vehicleType = (category || 'ECONOMY').toUpperCase();

  // Load appropriate configuration
  const config = customConfig || fallbackRates[vehicleType] || fallbackRates.ECONOMY;
  const surge = parseFloat(config.surgeMultiplier || config.surge_multiplier) || 1.0;
  const base = parseFloat(config.baseFare || config.base_fare) || 0;
  const perKm = parseFloat(config.perKmRate || config.per_km_rate) || 0;
  const perMin = parseFloat(config.perMinRate || config.per_min_rate) || 0;
  const minFare = parseFloat(config.minimumFare || config.minimum_fare) || 0;

  // Formula derivation
  const distanceCost = safeDistance * perKm;
  const durationCost = safeDuration * perMin;
  const initialSubtotal = base + distanceCost + durationCost;
  
  // Apply surge pricing for high demand hours (e.g. office hours, heatwaves, or security roadblocks)
  const surgedSubtotal = initialSubtotal * surge;
  
  // Enforce floor rate limitation (Minimum Fare)
  const isMinApplied = surgedSubtotal < minFare;
  const finalFarePkr = isMinApplied ? minFare : Math.round(surgedSubtotal);

  return {
    category: vehicleType,
    inputs: {
      distanceKm: safeDistance,
      durationMins: safeDuration,
      surgeMultiplier: surge
    },
    breakdown: {
      baseFare: base,
      distanceCharge: Math.round(distanceCost * 100) / 100,
      durationCharge: Math.round(durationCost * 100) / 100,
      subtotal: Math.round(initialSubtotal * 100) / 100,
      surgedTotal: Math.round(surgedSubtotal * 100) / 100,
      minimumFare: minFare,
      isMinimumFareApplied: isMinApplied
    },
    finalFare: Math.round(finalFarePkr)
  };
}

module.exports = {
  calculateFare,
  fallbackRates
};
