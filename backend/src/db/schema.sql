-- Sawaari PostgreSQL Database Schema
-- Production-Ready Relational Representation

-- Create extensions for security and UUIDs
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Define custom enum types (fallback to string constraints if preferred, but standard in Postgres)
CREATE TYPE user_role AS ENUM ('RIDER', 'DRIVER', 'ADMIN');
CREATE TYPE doc_status AS ENUM ('PENDING', 'APPROVED', 'REJECTED');
CREATE TYPE vehicle_category AS ENUM ('BIKE', 'RICKSHAW', 'ECONOMY', 'COMFORT');
CREATE TYPE ride_status AS ENUM ('REQUESTED', 'BARGAINING', 'CONFIRMED', 'ON_WAY', 'STARTED', 'COMPLETED', 'CANCELLED');
CREATE TYPE payment_method AS ENUM ('CASH', 'JAZZCASH', 'EASYPAISA', 'CARD');
CREATE TYPE payment_status AS ENUM ('PENDING', 'PAID', 'REFUNDED');

-- =========================================================================
-- 1. USERS TABLE
-- =========================================================================
CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL UNIQUE,
    email VARCHAR(150) UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role user_role NOT NULL DEFAULT 'RIDER',
    wallet_balance NUMERIC(12, 2) NOT NULL DEFAULT 500.00,
    rating NUMERIC(3, 2) DEFAULT 4.80 CHECK (rating >= 1.0 AND rating <= 5.0),
    home_location VARCHAR(255) DEFAULT 'Clifton Sea View, Karachi',
    work_location VARCHAR(255) DEFAULT 'I.I. Chundrigar Road, Karachi',
    profile_photo TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- =========================================================================
-- 2. DRIVER DOCUMENTS & PROFILE TABLE
-- =========================================================================
CREATE TABLE driver_profiles (
    driver_id UUID PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
    cnic_no VARCHAR(20) NOT NULL UNIQUE,
    license_no VARCHAR(30) NOT NULL UNIQUE,
    vehicle_model VARCHAR(100) NOT NULL,
    plate_number VARCHAR(20) NOT NULL UNIQUE,
    category vehicle_category NOT NULL DEFAULT 'ECONOMY',
    doc_status doc_status NOT NULL DEFAULT 'PENDING',
    rejection_reason VARCHAR(255),
    is_online BOOLEAN NOT NULL DEFAULT FALSE,
    current_lat NUMERIC(9, 6),
    current_lng NUMERIC(9, 6),
    today_earnings_pkr NUMERIC(12, 2) NOT NULL DEFAULT 0.00,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- =========================================================================
-- 3. FARE CONFIGURATIONS TABLE (Policy management)
-- =========================================================================
CREATE TABLE rate_configs (
    category vehicle_category PRIMARY KEY,
    base_fare NUMERIC(10, 2) NOT NULL,
    per_km_rate NUMERIC(10, 2) NOT NULL,
    per_min_rate NUMERIC(10, 2) NOT NULL,
    minimum_fare NUMERIC(10, 2) NOT NULL,
    surge_multiplier NUMERIC(3, 2) NOT NULL DEFAULT 1.00,
    updated_by UUID REFERENCES users(id),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- =========================================================================
-- 4. RIDES TABLE (Requests & Active Journeys)
-- =========================================================================
CREATE TABLE rides (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    rider_id UUID NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    driver_id UUID REFERENCES users(id) ON DELETE SET NULL,
    pickup_address VARCHAR(255) NOT NULL,
    dropoff_address VARCHAR(255) NOT NULL,
    pickup_lat NUMERIC(9, 6),
    pickup_lng NUMERIC(9, 6),
    dropoff_lat NUMERIC(9, 6),
    dropoff_lng NUMERIC(9, 6),
    distance_km NUMERIC(6, 2) NOT NULL,
    duration_mins INT NOT NULL,
    calculated_fare_pkr NUMERIC(10, 2) NOT NULL,
    negotiated_fare_pkr NUMERIC(10, 2) NOT NULL,
    status ride_status NOT NULL DEFAULT 'REQUESTED',
    category vehicle_category NOT NULL,
    payment_method payment_method NOT NULL DEFAULT 'CASH',
    payment_status payment_status NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- =========================================================================
-- 5. RIDE OFFER BIDS TABLE (Bargaining / Auction Engine)
-- =========================================================================
CREATE TABLE ride_offers (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    ride_id UUID NOT NULL REFERENCES rides(id) ON DELETE CASCADE,
    driver_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    amount NUMERIC(10, 2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'ACCEPTED', 'REJECTED')),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- =========================================================================
-- 6. IN-APP CHAT MESSAGES
-- =========================================================================
CREATE TABLE messages (
    id SERIAL PRIMARY KEY,
    ride_id UUID NOT NULL REFERENCES rides(id) ON DELETE CASCADE,
    sender_id UUID NOT NULL REFERENCES users(id),
    sender_role VARCHAR(10) NOT NULL CHECK (sender_role IN ('RIDER', 'DRIVER')),
    text TEXT NOT NULL,
    timestamp TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- =========================================================================
-- 7. PAYMENTS TABLE (Gateway & Ledger)
-- =========================================================================
CREATE TABLE payments (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    ride_id UUID NOT NULL UNIQUE REFERENCES rides(id) ON DELETE RESTRICT,
    amount NUMERIC(12, 2) NOT NULL,
    payment_method payment_method NOT NULL,
    payment_status payment_status NOT NULL DEFAULT 'PENDING',
    transaction_reference VARCHAR(100),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- =========================================================================
-- INDEXES FOR READ OPTIMIZATION
-- =========================================================================
CREATE INDEX idx_users_phone ON users(phone);
CREATE INDEX idx_rides_status ON rides(status);
CREATE INDEX idx_rides_rider ON rides(rider_id);
CREATE INDEX idx_rides_driver ON rides(driver_id);
CREATE INDEX idx_driver_profiles_category ON driver_profiles(category);
CREATE INDEX idx_driver_profiles_status ON driver_profiles(doc_status);
CREATE INDEX idx_driver_profiles_location ON driver_profiles(is_online) WHERE is_online = TRUE;
CREATE INDEX idx_ride_offers_ride ON ride_offers(ride_id);
CREATE INDEX idx_messages_ride ON messages(ride_id);

-- Insert Default Karachi/Pakistan Base Rates
INSERT INTO rate_configs (category, base_fare, per_km_rate, per_min_rate, minimum_fare, surge_multiplier) VALUES
('BIKE', 50.00, 15.00, 1.50, 70.00, 1.00),
('RICKSHAW', 80.00, 25.00, 2.00, 100.00, 1.00),
('ECONOMY', 120.00, 35.00, 3.00, 180.00, 1.00),
('COMFORT', 180.00, 48.00, 4.00, 260.00, 1.00)
ON CONFLICT (category) DO NOTHING;
