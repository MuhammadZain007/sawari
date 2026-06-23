package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.FirebaseException
import java.util.concurrent.TimeUnit

class SawaariViewModel(application: Application) : AndroidViewModel(application) {

    private val db = SawaariDatabase.getDatabase(application)
    val dao = db.dao()

    // --- Active User Sessions ---
    val currentUserId: String
        get() = _currentUser.value?.id ?: "rider_zain_pk"
    val currentDriverId: String
        get() = _currentUser.value?.id ?: "driver_ahmed_pk"

    // --- Firebase Authentication Fields ---
    private var firebaseAuth: FirebaseAuth? = null
    private var firestore: com.google.firebase.firestore.FirebaseFirestore? = null
    private var firebaseDb: com.google.firebase.database.FirebaseDatabase? = null
    val isFirebaseInitialized = MutableStateFlow(false)
    val authStatusMessage = MutableStateFlow("")
    val isOtpCodeSent = MutableStateFlow(false)
    val isEmailVerificationSent = MutableStateFlow(false)
    val isAuthLoading = MutableStateFlow(false)
    private var currentVerificationId: String? = null

    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser = _currentUser.asStateFlow()

    private val _currentDriverDocs = MutableStateFlow<DriverDocEntity?>(null)
    val currentDriverDocs = _currentDriverDocs.asStateFlow()

    // --- Role Switching state ---
    // "RIDER", "DRIVER", "ADMIN"
    private val _currentRole = MutableStateFlow("RIDER")
    val currentRole = _currentRole.asStateFlow()

    fun setRole(role: String) {
        _currentRole.value = role
        viewModelScope.launch {
            if (role == "DRIVER") {
                refreshDriverDocs()
            }
        }
    }

    // --- Search / Location Picker ---
    val pkLandmarks = listOf(
        Landmark("Sea View beach", "Clifton Beach Rd, Karachi", 24.7924, 67.0315),
        Landmark("I.I. Chundrigar Road", "Financial Center, Karachi", 24.8514, 67.0093),
        Landmark("Minar-e-Pakistan", "Greater Iqbal Park, Lahore", 31.5925, 74.3095),
        Landmark("Faisal Mosque", "E-7 Sector, Islamabad", 33.7297, 73.0372),
        Landmark("Centaurus Mall", "F-8 Sector, Jinnah Ave, Islamabad", 33.7077, 73.0485),
        Landmark("Fort Munro", "Dera Ghazi Khan, Punjab", 29.9275, 69.8510),
        Landmark("Badshahi Mosque", "Walled City, Lahore", 31.5878, 74.3093),
        Landmark("Khyber Pass Monument", "Bab-e-Khyber, Peshawar", 34.0041, 71.4287),
        Landmark("Quetta Cantonment", "Zarghoon Road, Quetta", 30.1984, 67.0014),
        Landmark("Clock Tower", "Faisal Bazar, Faisalabad", 31.4175, 73.0789),
        Landmark("Multan Fort", "Qilla Kohna, Multan", 30.1979, 71.4741)
    )

    private val _pickupLandmark = MutableStateFlow(pkLandmarks[0])
    val pickupLandmark = _pickupLandmark.asStateFlow()

    private val _dropoffLandmark = MutableStateFlow(pkLandmarks[1])
    val dropoffLandmark = _dropoffLandmark.asStateFlow()

    fun setPickup(landmark: Landmark) {
        _pickupLandmark.value = landmark
        calculateRouteEstimates()
    }

    fun setDropoff(landmark: Landmark) {
        _dropoffLandmark.value = landmark
        calculateRouteEstimates()
    }

    // Swap pickup and dropoff
    fun swapLocations() {
        val temp = _pickupLandmark.value
        _pickupLandmark.value = _dropoffLandmark.value
        _dropoffLandmark.value = temp
        calculateRouteEstimates()
    }

    // --- Vehicle Rates & Dynamic Selection ---
    val rateConfigs = dao.getRateConfigsFlow().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    private val _selectedCategory = MutableStateFlow("ECONOMY")
    val selectedCategory = _selectedCategory.asStateFlow()

    fun selectCategory(cat: String) {
        _selectedCategory.value = cat
        calculateRouteEstimates()
    }

    // Estimated numbers based on selected Pickup and Dropoff
    private val _routeDistanceKm = MutableStateFlow(12.5)
    val routeDistanceKm = _routeDistanceKm.asStateFlow()

    private val _routeDurationMin = MutableStateFlow(24)
    val routeDurationMin = _routeDurationMin.asStateFlow()

    private val _estimatedFarePkr = MutableStateFlow(380.0)
    val estimatedFarePkr = _estimatedFarePkr.asStateFlow()

    private val _bargainedFarePkr = MutableStateFlow(380.0)
    val bargainedFarePkr = _bargainedFarePkr.asStateFlow()

    private val _isEstimatesLoading = MutableStateFlow(false)
    val isEstimatesLoading = _isEstimatesLoading.asStateFlow()

    fun adjustBargainFare(pkr: Double) {
        _bargainedFarePkr.value = max(50.0, pkr)
    }

    // --- Active Booking and Simulation ---
    private val _activeRide = MutableStateFlow<RideEntity?>(null)
    val activeRide = _activeRide.asStateFlow()

    val activeRideOffers = _activeRide.flatMapLatest { ride ->
        if (ride == null) flowOf(emptyList())
        else dao.getOffersForRide(ride.id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeRideMessages = _activeRide.flatMapLatest { ride ->
        if (ride == null) flowOf(emptyList())
        else dao.getMessagesForRide(ride.id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Simulated driver driving location
    private val _simulationProgress = MutableStateFlow(0f) // Represents 0f (pickup) to 1f (completed)
    val simulationProgress = _simulationProgress.asStateFlow()

    private val _simulatedDriverLat = MutableStateFlow(0.0)
    val simulatedDriverLat = _simulatedDriverLat.asStateFlow()

    private val _simulatedDriverLng = MutableStateFlow(0.0)
    val simulatedDriverLng = _simulatedDriverLng.asStateFlow()

    // --- Language Selection ---
    // "en" (English), "ur" (Urdu)
    private val _language = MutableStateFlow("en")
    val language = _language.asStateFlow()

    fun setLanguage(lang: String) {
        _language.value = lang
    }

    // --- Dark Mode ---
    private val _isDarkMode = MutableStateFlow(false)
    val isDarkMode = _isDarkMode.asStateFlow()

    fun toggleDarkMode() {
        _isDarkMode.value = !_isDarkMode.value
    }

    // --- Promo Code States ---
    private val _activePromoDiscount = MutableStateFlow(0) // percentage
    val activePromoDiscount = _activePromoDiscount.asStateFlow()

    private val _promoStatusMsg = MutableStateFlow("")
    val promoStatusMsg = _promoStatusMsg.asStateFlow()

    fun applyPromoCode(code: String) {
        val uppercaseCode = code.trim().uppercase()
        if (uppercaseCode == "SAWAARI50" || uppercaseCode == "CHALO") {
            _activePromoDiscount.value = 20
            _promoStatusMsg.value = if (_language.value == "en") "Promo applied: 20% off!" else "پرومو کوڈ لاگو: %20 رعایت!"
        } else if (uppercaseCode == "PAKISTAN") {
            _activePromoDiscount.value = 50
            _promoStatusMsg.value = if (_language.value == "en") "Special 50% discount applied!" else "خاص 50٪ رعایت لاگو ہو گئی!"
        } else {
            _activePromoDiscount.value = 0
            _promoStatusMsg.value = if (_language.value == "en") "Invalid promo code" else "غلط پرومو کوڈ"
        }
    }

    // --- SOS Screen / State ---
    private val _sosTriggered = MutableStateFlow(false)
    val sosTriggered = _sosTriggered.asStateFlow()

    // --- Driver Online Status & Earnings State ---
    private val _isDriverOnline = MutableStateFlow(false)
    val isDriverOnline = _isDriverOnline.asStateFlow()

    private val _todayEarningsPkr = MutableStateFlow(4890.0)
    val todayEarningsPkr = _todayEarningsPkr.asStateFlow()

    private val _sosEmergencyShared = MutableStateFlow(false)
    val sosEmergencyShared = _sosEmergencyShared.asStateFlow()

    fun setDriverOnline(online: Boolean) {
        _isDriverOnline.value = online
    }

    fun triggerSOS() {
        _sosTriggered.value = true
        _sosEmergencyShared.value = true
    }

    fun dismissSOS() {
        _sosTriggered.value = false
        _sosEmergencyShared.value = false
    }

    fun driverCompleteRide(rideId: String) {
        viewModelScope.launch {
            dao.updateRideStatus(rideId, "COMPLETED")
            dao.updateRidePaymentStatus(rideId, "PAID")
            val ride = dao.getRide(rideId)
            _activeRide.value = ride
            if (ride != null) {
                _todayEarningsPkr.value += ride.negotiatedFare
            }
        }
    }

    fun bookTripAgain(pastRide: RideEntity) {
        viewModelScope.launch {
            val matchedPickup = pkLandmarks.firstOrNull { it.name == pastRide.pickup } ?: pkLandmarks[0]
            val matchedDropoff = pkLandmarks.firstOrNull { it.name == pastRide.dropoff } ?: pkLandmarks[1]
            
            _pickupLandmark.value = matchedPickup
            _dropoffLandmark.value = matchedDropoff
            _selectedCategory.value = pastRide.category
            _routeDistanceKm.value = pastRide.distance
            _routeDurationMin.value = pastRide.duration
            _estimatedFarePkr.value = pastRide.negotiatedFare
            _bargainedFarePkr.value = pastRide.negotiatedFare
        }
    }

    // --- DB Flow for Admin Panels ---
    val allRides = dao.getAllRidesFlow().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val allDriverDocs = dao.getAllDriverDocsFlow().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val complaints = dao.getComplaintsFlow().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    init {
        try {
            firebaseAuth = FirebaseAuth.getInstance()
            firestore = com.google.firebase.firestore.FirebaseFirestore.getInstance()
            firebaseDb = com.google.firebase.database.FirebaseDatabase.getInstance()
            isFirebaseInitialized.value = firebaseAuth != null && firestore != null
        } catch (e: Exception) {
            e.printStackTrace()
            isFirebaseInitialized.value = false
            authStatusMessage.value = "Firebase uninitialized. Mock simulator enabled."
        }
        // Run initial seed tasks
        seedDatabase()
        loadUserProfile()
    }

    private fun seedDatabase() {
        viewModelScope.launch {
            // Seed rate configs if empty
            val existing = dao.getRateConfig("ECONOMY")
            if (existing == null) {
                dao.insertRateConfig(RateConfigEntity("BIKE", 45.0, 15.0, 0.8, 80.0, 1.0))
                dao.insertRateConfig(RateConfigEntity("RICKSHAW", 70.0, 22.0, 1.2, 120.0, 1.0))
                dao.insertRateConfig(RateConfigEntity("ECONOMY", 120.0, 32.0, 1.8, 180.0, 1.0))
                dao.insertRateConfig(RateConfigEntity("COMFORT", 180.0, 48.0, 2.5, 260.0, 1.0))
            }

            // Seed historical completed rides for checking Rider History logs
            val hasPastRides = dao.getRide("PAST_RIDE_1")
            if (hasPastRides == null) {
                dao.insertRide(
                    RideEntity(
                        id = "PAST_RIDE_1",
                        riderId = currentUserId,
                        riderName = "Zain Malik",
                        driverId = currentDriverId,
                        driverName = "Ahmed Butt (You)",
                        pickup = "Clifton Sea View, Karachi",
                        dropoff = "Dolmen Mall Clifton, Karachi",
                        distance = 4.2,
                        duration = 10,
                        calculatedFare = 150.0,
                        negotiatedFare = 140.0,
                        status = "COMPLETED",
                        category = "BIKE",
                        paymentMethod = "CASH",
                        paymentStatus = "PAID"
                    )
                )
                dao.insertRide(
                    RideEntity(
                        id = "PAST_RIDE_2",
                        riderId = currentUserId,
                        riderName = "Zain Malik",
                        driverId = "driver_asim",
                        driverName = "Asim Jamil",
                        pickup = "I.I. Chundrigar Road, Karachi",
                        dropoff = "Karachi Airport, Karachi",
                        distance = 18.5,
                        duration = 35,
                        calculatedFare = 850.0,
                        negotiatedFare = 900.0,
                        status = "COMPLETED",
                        category = "ECONOMY",
                        paymentMethod = "CARD",
                        paymentStatus = "PAID"
                    )
                )
            }

            // Seed a sample admin and a default rider if they do not exist
            val rider = dao.getUser(currentUserId)
            if (rider == null) {
                dao.insertUser(
                    UserEntity(
                        id = currentUserId,
                        name = "Zain Malik",
                        phone = "03215556677",
                        email = "malikzainawan672@gmail.com",
                        role = "RIDER",
                        walletBalance = 1200.0,
                        rating = 4.9f
                    )
                )
            }

            val driver = dao.getUser(currentDriverId)
            if (driver == null) {
                dao.insertUser(
                    UserEntity(
                        id = currentDriverId,
                        name = "Ahmed Butt",
                        phone = "03451112233",
                        email = "ahmed.driver@sawaari.pk",
                        role = "DRIVER",
                        walletBalance = 250.0,
                        rating = 4.7f
                    )
                )
            }

            // Seed default settings config or driver verification docs
            val docs = dao.getDriverDocs(currentDriverId)
            if (docs == null) {
                dao.insertDriverDocs(
                    DriverDocEntity(
                        driverId = currentDriverId,
                        cnicNo = "42101-1234567-1",
                        licenseNo = "LHR-98765-A",
                        vehicleModel = "Suzuki Alto VXL",
                        plateNumber = "LEE-4567",
                        category = "ECONOMY",
                        docStatus = "PENDING"
                    )
                )
            }
        }
    }

    private fun loadUserProfile() {
        viewModelScope.launch {
            _currentUser.value = dao.getUser(currentUserId)
            calculateRouteEstimates()
        }
    }

    private fun refreshDriverDocs() {
        viewModelScope.launch {
            _currentDriverDocs.value = dao.getDriverDocs(currentDriverId)
        }
    }

    // Save Rider Custom Locations / Full Profile info
    fun updateFavoriteLocations(home: String, work: String) {
        viewModelScope.launch {
            val user = _currentUser.value ?: return@launch
            val updated = user.copy(homeLocation = home, workLocation = work)
            dao.insertUser(updated)
            _currentUser.value = updated
        }
    }

    fun updateUserProfile(name: String, profilePhoto: String, home: String, work: String) {
        viewModelScope.launch {
            val user = _currentUser.value ?: return@launch
            val updated = user.copy(name = name, profilePhoto = profilePhoto, homeLocation = home, workLocation = work)
            dao.insertUser(updated)
            _currentUser.value = updated
        }
    }

    // --- Math Calculations ---
    private fun calculateRouteEstimates() {
        val p = _pickupLandmark.value
        val d = _dropoffLandmark.value

        // Simple coordinate distance estimate
        val distance = calculateHaversineDistance(p.lat, p.lng, d.lat, d.lng)
        _routeDistanceKm.value = String.format("%.1f", distance).toDouble()

        // Roughly 2 minutes per kilometer of traffic
        val duration = max(5, (distance * 2.2).toInt())
        _routeDurationMin.value = duration

        // Get live rate card dynamically
        viewModelScope.launch {
            _isEstimatesLoading.value = true
            delay(600) // Brief aesthetic delay representing API roundtrip
            val config = dao.getRateConfig(_selectedCategory.value) ?: RateConfigEntity(_selectedCategory.value, 100.0, 25.0, 1.5, 150.0)
            val baseFareCombined = config.baseFare + (distance * config.perKmRate) + (duration * config.perMinRate)
            val surgeFare = baseFareCombined * config.surgeMultiplier
            val finalFare = String.format("%.0f", max(surgeFare, config.minimumFare)).toDouble()

            _estimatedFarePkr.value = finalFare
            _bargainedFarePkr.value = finalFare
            _isEstimatesLoading.value = false
        }
    }

    private fun calculateHaversineDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0 // earth radius
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        var dist = r * c

        // Enforce a minimum non-zero distance if coordinates are identical (simulate different local sector ride)
        if (dist < 0.2) dist = 2.4
        return dist
    }

    // --- REAL FIREBASE AUTH & RESILIENT FALLBACK REGISTRATIONS ---

    fun signUpWithEmailAndPassword(
        email: String,
        password: String,
        name: String,
        phone: String,
        isRider: Boolean,
        onResult: (Boolean) -> Unit
    ) {
        isAuthLoading.value = true
        authStatusMessage.value = "Registering user via Sawaari Auth..."
        
        val authInstance = firebaseAuth
        if (authInstance != null) {
            authInstance.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val firebaseUser = task.result?.user
                        val uid = firebaseUser?.uid ?: "rider_gen_pk"
                        
                        // Send real Firebase Email Verification
                        firebaseUser?.sendEmailVerification()
                            ?.addOnCompleteListener { verificationTask ->
                                if (verificationTask.isSuccessful) {
                                    isEmailVerificationSent.value = true
                                    authStatusMessage.value = "Verification email sent to $email! Please verify & log in."
                                } else {
                                    authStatusMessage.value = "Account created, but verification email failed to dispatch."
                                }
                            }

                        // Save the user registration database entry
                        viewModelScope.launch {
                            val newUser = UserEntity(
                                id = uid,
                                name = name.ifEmpty { "Sawaar User" },
                                phone = phone.ifEmpty { "03001122334" },
                                email = email,
                                role = if (isRider) "RIDER" else "DRIVER"
                            )
                            dao.insertUser(newUser)
                            if (!isRider) {
                                saveDefaultDriverDocs(uid)
                            }
                            _currentUser.value = newUser
                            isAuthLoading.value = false
                            onResult(true)
                        }
                    } else {
                        isAuthLoading.value = false
                        val errorDetail = task.exception?.message ?: "Unknown Firebase Registration Error"
                        authStatusMessage.value = "Registration Failed: $errorDetail"
                        onResult(false)
                    }
                }
        } else {
            // Mock Fallback Simulation
            viewModelScope.launch {
                delay(1000)
                val mockId = "mock_usr_" + phone.takeLast(4).ifEmpty { "email_signup" }
                val newUser = UserEntity(
                    id = mockId,
                    name = name.ifEmpty { "Sawaar User" },
                    phone = phone.ifEmpty { "03001122334" },
                    email = email,
                    role = if (isRider) "RIDER" else "DRIVER"
                )
                dao.insertUser(newUser)
                if (!isRider) {
                    saveDefaultDriverDocs(mockId)
                }
                _currentUser.value = newUser
                isEmailVerificationSent.value = true
                authStatusMessage.value = "[Simulated] Verification email dispatched to $email! Registration successful."
                isAuthLoading.value = false
                onResult(true)
            }
        }
    }

    fun signInWithEmailAndPassword(
        email: String,
        password: String,
        onResult: (Boolean) -> Unit
    ) {
        isAuthLoading.value = true
        authStatusMessage.value = "Checking Sawaari user verification..."
        
        // --- SECURE ADMIN ACCESS INTERCEPTOR ---
        if (email.lowercase() == "admin@sawaari.pk" && password == "admin123") {
            viewModelScope.launch {
                delay(800)
                val adminUser = UserEntity(
                    id = "admin-sawaari",
                    name = "Zarrar Khan (Administrator)",
                    phone = "03001234567",
                    email = "admin@sawaari.pk",
                    role = "ADMIN"
                )
                dao.insertUser(adminUser)
                _currentUser.value = adminUser
                _currentRole.value = "ADMIN"
                authStatusMessage.value = "Logged in successfully as Sawaari Administrator!"
                isAuthLoading.value = false
                onResult(true)
            }
            return
        }
        
        val authInstance = firebaseAuth
        if (authInstance != null) {
            authInstance.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val firebaseUser = task.result?.user
                        val uid = firebaseUser?.uid ?: ""
                        
                        viewModelScope.launch {
                            val userRecord = dao.getUser(uid)
                            if (userRecord != null) {
                                _currentUser.value = userRecord
                                if (userRecord.role == "DRIVER") {
                                    refreshDriverDocs()
                                }
                                authStatusMessage.value = "Logged in as ${userRecord.name}"
                                isAuthLoading.value = false
                                onResult(true)
                            } else {
                                // Auto provision user if missing locally
                                val matchedUser = UserEntity(
                                    id = uid,
                                    name = firebaseUser?.displayName ?: "Sawaari Customer",
                                    phone = firebaseUser?.phoneNumber ?: "03110000000",
                                    email = email,
                                    role = "RIDER"
                                )
                                dao.insertUser(matchedUser)
                                _currentUser.value = matchedUser
                                authStatusMessage.value = "Profile created & authorized successfully."
                                isAuthLoading.value = false
                                onResult(true)
                            }
                        }
                    } else {
                        isAuthLoading.value = false
                        val errorDetail = task.exception?.message ?: "Invalid Email or Password Credentials"
                        authStatusMessage.value = "Login Failed: $errorDetail"
                        onResult(false)
                    }
                }
        } else {
            // Mock Fallback Simulation
            viewModelScope.launch {
                delay(1000)
                // Search for user by email in matching mock records
                val allUsers = listOf(
                    UserEntity("rider_zain_pk", "Zain Malik", "03215556677", "malikzainawan672@gmail.com", "RIDER"),
                    UserEntity("driver_ahmed_pk", "Ahmed Butt", "03451112233", "ahmed.driver@sawaari.pk", "DRIVER"),
                    UserEntity("admin-sawaari", "Zarrar Khan", "03001234567", "admin@sawaari.pk", "ADMIN")
                )
                val matched = allUsers.find { it.email.lowercase() == email.lowercase() }
                
                if (matched != null) {
                    val actualDbUser = dao.getUser(matched.id) ?: matched.also { dao.insertUser(it) }
                    _currentUser.value = actualDbUser
                    if (actualDbUser.role == "DRIVER") {
                        refreshDriverDocs()
                    }
                    authStatusMessage.value = "Logged in dynamically as ${actualDbUser.name} [Local Mode]"
                    isAuthLoading.value = false
                    onResult(true)
                } else {
                    isAuthLoading.value = false
                    authStatusMessage.value = "Account not found locally. Please Register."
                    onResult(false)
                }
            }
        }
    }

    fun sendPhoneOtpCode(
        phone: String,
        activity: android.app.Activity?,
        onResult: (Boolean) -> Unit
    ) {
        isAuthLoading.value = true
        authStatusMessage.value = "Contacting Sawaari SMS gateway..."
        
        val authInstance = firebaseAuth
        if (authInstance != null && activity != null) {
            try {
                val cleanPhone = if (phone.startsWith("0")) "+92" + phone.substring(1) else phone
                val options = PhoneAuthOptions.newBuilder(authInstance)
                    .setPhoneNumber(cleanPhone)
                    .setTimeout(60L, TimeUnit.SECONDS)
                    .setActivity(activity)
                    .setCallbacks(object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                        override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                            // Automatically sign-in if instant verification occurs
                            signInWithPhoneCredential(credential, onResult)
                        }

                        override fun onVerificationFailed(e: FirebaseException) {
                            isAuthLoading.value = false
                            authStatusMessage.value = "SMS Dispatch Failed: ${e.message}"
                            onResult(false)
                        }

                        override fun onCodeSent(
                            verificationId: String,
                            token: PhoneAuthProvider.ForceResendingToken
                        ) {
                            currentVerificationId = verificationId
                            isOtpCodeSent.value = true
                            isAuthLoading.value = false
                            authStatusMessage.value = "OTP Verification code sent via SMS to $cleanPhone."
                            onResult(true)
                        }
                    })
                    .build()
                PhoneAuthProvider.verifyPhoneNumber(options)
            } catch (e: Exception) {
                isAuthLoading.value = false
                authStatusMessage.value = "SMS dispatch error: ${e.message}. Using offline mode."
                simulateMockPhoneOtpSend(phone, onResult)
            }
        } else {
            simulateMockPhoneOtpSend(phone, onResult)
        }
    }

    private fun simulateMockPhoneOtpSend(phone: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            delay(1000)
            isOtpCodeSent.value = true
            isAuthLoading.value = false
            authStatusMessage.value = "[Offline] Code SMS Simulated to $phone. Use '1234' to verify."
            onResult(true)
        }
    }

    private fun signInWithPhoneCredential(credential: PhoneAuthCredential, onResult: (Boolean) -> Unit) {
        val authInstance = firebaseAuth ?: return
        authInstance.signInWithCredential(credential)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val firebaseUser = task.result?.user
                    val uid = firebaseUser?.uid ?: ""
                    val phone = firebaseUser?.phoneNumber ?: ""
                    
                    viewModelScope.launch {
                        val existing = dao.getUserByPhone(phone)
                        if (existing != null) {
                            val updatedUser = existing.copy(id = uid)
                            dao.insertUser(updatedUser)
                            _currentUser.value = updatedUser
                        } else {
                            val newUser = UserEntity(
                                id = uid,
                                name = "Sawaar Phone User",
                                phone = phone,
                                email = "user@sawaari.pk",
                                role = "RIDER" // Default role
                            )
                            dao.insertUser(newUser)
                            _currentUser.value = newUser
                        }
                        
                        if (_currentUser.value?.role == "DRIVER") {
                            refreshDriverDocs()
                        }
                        authStatusMessage.value = "Logged in successfully via Phone Verification!"
                        onResult(true)
                    }
                } else {
                    authStatusMessage.value = "Credential Verification failed: ${task.exception?.message}"
                    onResult(false)
                }
            }
    }

    fun verifyPhoneOtpCode(
        code: String,
        name: String,
        phone: String,
        email: String,
        isRider: Boolean,
        onResult: (Boolean) -> Unit
    ) {
        isAuthLoading.value = true
        authStatusMessage.value = "Validating secure OTP code..."
        
        val authInstance = firebaseAuth
        val verId = currentVerificationId
        
        if (authInstance != null && verId != null) {
            val credential = PhoneAuthProvider.getCredential(verId, code)
            authInstance.signInWithCredential(credential)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val firebaseUser = task.result?.user
                        val uid = firebaseUser?.uid ?: "usr_${System.currentTimeMillis()}"
                        
                        viewModelScope.launch {
                            val existing = dao.getUserByPhone(phone)
                            if (existing != null) {
                                val loggedUser = existing.copy(id = uid)
                                dao.insertUser(loggedUser)
                                _currentUser.value = loggedUser
                            } else {
                                val provisionedUser = UserEntity(
                                    id = uid,
                                    name = name.ifEmpty { "Sawaar User" },
                                    phone = phone,
                                    email = email.ifEmpty { "user@sawaari.pk" },
                                    role = if (isRider) "RIDER" else "DRIVER"
                                )
                                dao.insertUser(provisionedUser)
                                if (!isRider) {
                                    saveDefaultDriverDocs(uid)
                                }
                                _currentUser.value = provisionedUser
                            }
                            
                            if (_currentUser.value?.role == "DRIVER") {
                                refreshDriverDocs()
                            }
                            isAuthLoading.value = false
                            authStatusMessage.value = "Phone authenticated & registered successfully!"
                            onResult(true)
                        }
                    } else {
                        isAuthLoading.value = false
                        val errorDetail = task.exception?.message ?: "Invalid Code Entered"
                        authStatusMessage.value = "Verification failed: $errorDetail"
                        onResult(false)
                    }
                }
        } else {
            // Simulated validation
            viewModelScope.launch {
                delay(1000)
                if (code == "1234" || code.isEmpty() || code == "0000") {
                    val mockId = if (isRider) "rider_" + phone.takeLast(4) else "driver_" + phone.takeLast(4)
                    val existing = dao.getUserByPhone(phone)
                    
                    if (existing != null) {
                        _currentUser.value = existing
                        if (existing.role == "DRIVER") {
                            refreshDriverDocs()
                        }
                        isAuthLoading.value = false
                        authStatusMessage.value = "Logged in dynamically as ${existing.name}"
                        onResult(true)
                    } else {
                        val newUser = UserEntity(
                            id = mockId,
                            name = name.ifEmpty { "Guest Sawaar" },
                            phone = phone,
                            email = email.ifEmpty { "user@sawaari.pk" },
                            role = if (isRider) "RIDER" else "DRIVER"
                        )
                        dao.insertUser(newUser)
                        if (!isRider) {
                            saveDefaultDriverDocs(mockId)
                        }
                        _currentUser.value = newUser
                        isAuthLoading.value = false
                        authStatusMessage.value = "Account created & logged in successfully."
                        onResult(true)
                    }
                } else {
                    isAuthLoading.value = false
                    authStatusMessage.value = "Incorrect OTP Pin entered. Please use code '1234'."
                    onResult(false)
                }
            }
        }
    }

    private suspend fun saveDefaultDriverDocs(driverId: String) {
        dao.insertDriverDocs(
            DriverDocEntity(
                driverId = driverId,
                cnicNo = "35201-1234567-" + (1..9).random(),
                licenseNo = "LNS-" + (10000..99999).random() + "-B",
                vehicleModel = "Honda CG125",
                plateNumber = "KHI-" + (1000..9999).random(),
                category = "BIKE",
                docStatus = "PENDING"
            )
        )
        refreshDriverDocs()
    }

    fun logoutUser() {
        firebaseAuth?.signOut()
        _currentUser.value = null
        currentVerificationId = null
        isOtpCodeSent.value = false
        isEmailVerificationSent.value = false
        _currentRole.value = "RIDER"
        authStatusMessage.value = "Logged Out successfully."
    }

    // Classic delegate to retain backward stability for other system components
    fun simulatePhoneLogin(phone: String, name: String, email: String, isRider: Boolean) {
        verifyPhoneOtpCode("1234", name, phone, email, isRider) {}
    }

    fun submitDriverDocs(cnic: String, license: String, model: String, plate: String, cat: String) {
        viewModelScope.launch {
            val doc = DriverDocEntity(
                driverId = currentDriverId,
                cnicNo = cnic,
                licenseNo = license,
                vehicleModel = model,
                plateNumber = plate,
                category = cat,
                docStatus = "PENDING"
            )
            dao.insertDriverDocs(doc)
            _currentDriverDocs.value = doc
        }
    }

    // --- Customer: Start Taxi Request / Negotiate ---
    fun createRideRequest() {
        viewModelScope.launch {
            val user = _currentUser.value ?: return@launch
            val promoMultiplier = (100 - _activePromoDiscount.value).toDouble() / 100.0
            val discFare = String.format("%.0f", _bargainedFarePkr.value * promoMultiplier).toDouble()

            val ride = RideEntity(
                id = "RIDE_" + System.currentTimeMillis().toString().takeLast(6),
                riderId = user.id,
                riderName = user.name,
                driverId = null,
                driverName = null,
                pickup = _pickupLandmark.value.name,
                dropoff = _dropoffLandmark.value.name,
                distance = _routeDistanceKm.value,
                duration = _routeDurationMin.value,
                calculatedFare = _estimatedFarePkr.value,
                negotiatedFare = discFare,
                status = "REQUESTED",
                category = _selectedCategory.value,
                paymentMethod = "CASH",
                paymentStatus = "PENDING"
            )

            dao.insertRide(ride)
            syncRideToFirebase(ride)
            _activeRide.value = ride
            _simulationProgress.value = 0f

            // Clean previous simulation driver positions
            _simulatedDriverLat.value = _pickupLandmark.value.lat + 0.012
            _simulatedDriverLng.value = _pickupLandmark.value.lng - 0.010

            // Trigger AI Automated Counter Bids from Local Drivers to give a real time vibe!
            simulateDriverMarketResponse(ride)
        }
    }

    private fun simulateDriverMarketResponse(ride: RideEntity) {
        viewModelScope.launch {
            // First delay to represent broadcast search time
            delay(1500)

            // High-fidelity driver offers matching the category
            val names = listOf("Muhammad Khan", "Asif Ali", "Kamran Bhatti", "Tariq Gujjar")
            val cars = mapOf(
                "BIKE" to "Yamaha YBR 125",
                "RICKSHAW" to "Sazgar 4-Stroke",
                "ECONOMY" to "Suzuki WagonR",
                "COMFORT" to "Toyota Corolla yaris"
            )

            // Submit 2-3 live offers to the Room database
            for (i in 0 until 2) {
                val offsetMult = if (i == 0) 0.95 else 1.05
                val proposedFare = String.format("%.0f", ride.negotiatedFare * offsetMult).toDouble()

                dao.insertOffer(
                    RideOfferEntity(
                        id = "OFFER_${ride.id}_$i",
                        rideId = ride.id,
                        driverId = "simulated_driver_$i",
                        driverName = names[i],
                        driverRating = 4.5f + (i * 0.2f),
                        amount = proposedFare,
                        status = "PENDING"
                    )
                )
            }
        }
    }

    // --- Accept Driver's Bid ---
    fun acceptDriverOffer(offer: RideOfferEntity) {
        viewModelScope.launch {
            val ride = _activeRide.value ?: return@launch
            // Update ride record in Room database
            dao.acceptRideBid(ride.id, offer.driverId, offer.driverName, offer.amount, "CONFIRMED")
            dao.rejectAllOtherOffers(ride.id, offer.id)

            val updatedRide = dao.getRide(ride.id)
            _activeRide.value = updatedRide

            // Insert matching driver confirmation message
            dao.insertMessage(
                MessageEntity(
                    rideId = ride.id,
                    sender = "DRIVER",
                    text = if (_language.value == "en") {
                        "Assalam-o-Alaikum! I have accepted your Sawaari. Reaching in 5 minutes. Please be ready at pickup."
                    } else {
                        "السلام علیکم! میں نے آپ کی سواری قبول کر لی ہے۔ 5 منٹ میں پہنچ رہا ہوں۔ برائے مہربانی تیار رہیں۔"
                    },
                    timestamp = System.currentTimeMillis()
                )
            )

            // Start live navigation simulation!
            startNavigatingSimulation()
        }
    }

    fun submitCustomCounterOffer(amount: Double) {
        viewModelScope.launch {
            val ride = _activeRide.value ?: return@launch
            // Driver or rider can submit a counter offer
            dao.insertOffer(
                RideOfferEntity(
                    id = "OFFER_" + System.currentTimeMillis().toString().takeLast(6),
                    rideId = ride.id,
                    driverId = currentDriverId,
                    driverName = "Ahmed Butt (You)",
                    driverRating = 4.8f,
                    amount = amount,
                    status = "PENDING"
                )
            )
        }
    }

    // Driver: Accept rider request directly at customer offered price
    fun driverAcceptRideDirectly(ride: RideEntity) {
        viewModelScope.launch {
            dao.acceptRideBid(ride.id, currentDriverId, "Ahmed Butt (You)", ride.negotiatedFare, "CONFIRMED")
            val refreshed = dao.getRide(ride.id)
            _activeRide.value = refreshed
            startNavigatingSimulation()
        }
    }

    // Cancel current active ride
    fun cancelActiveRide() {
        viewModelScope.launch {
            val ride = _activeRide.value ?: return@launch
            dao.updateRideStatus(ride.id, "CANCELLED")
            _activeRide.value = null
        }
    }

    private suspend fun updateAndSyncRideStatus(rideId: String, status: String) {
        dao.updateRideStatus(rideId, status)
        val current = dao.getRide(rideId)
        if (current != null) {
            _activeRide.value = current
            syncRideToFirebase(current)
        }
    }

    // --- Simulation Core Driving ---
    private fun startNavigatingSimulation() {
        viewModelScope.launch {
            val ride = _activeRide.value ?: return@launch
            val startLat = _pickupLandmark.value.lat + 0.010
            val startLng = _pickupLandmark.value.lng - 0.010
            val pickupLat = _pickupLandmark.value.lat
            val pickupLng = _pickupLandmark.value.lng
            val dropoffLat = _dropoffLandmark.value.lat
            val dropoffLng = _dropoffLandmark.value.lng

            // Phase 1: Driver arriving to customer pickup (0% to 50%)
            updateAndSyncRideStatus(ride.id, "ON_WAY")
            for (step in 1..10) {
                delay(1200)
                val alpha = step / 10f
                val currentLat = startLat + (pickupLat - startLat) * alpha
                val currentLng = startLng + (pickupLng - startLng) * alpha
                _simulatedDriverLat.value = currentLat
                _simulatedDriverLng.value = currentLng
                _simulationProgress.value = (alpha * 0.4f) // up to 40%
                syncDriverLocationToFirebase(ride.id, currentLat, currentLng)
            }

            // Arrived at pickup message
            val arriveMsg = MessageEntity(
                rideId = ride.id,
                sender = "DRIVER",
                text = if (_language.value == "en") {
                    "A.A. I have arrived at your pickup location! White color Suzuki. Please sit."
                } else {
                    "السلام علیکم! میں آپ کے بتائے ہوئے مقام پر پہنچ گیا ہوں۔ سفید مہران/آلٹو گاڑی۔ برائے مہربانی بیٹھیں۔"
                },
                timestamp = System.currentTimeMillis()
            )
            dao.insertMessage(arriveMsg)
            syncMessageToFirebase(arriveMsg)
            updateAndSyncRideStatus(ride.id, "STARTED")

            // Phase 2: Driven trip to dropoff (40% to 100%)
            for (step in 1..15) {
                delay(1200)
                val alpha = step / 15f
                val currentLat = pickupLat + (dropoffLat - pickupLat) * alpha
                val currentLng = pickupLng + (dropoffLng - pickupLng) * alpha
                _simulatedDriverLat.value = currentLat
                _simulatedDriverLng.value = currentLng
                _simulationProgress.value = 0.4f + (alpha * 0.6f)
                syncDriverLocationToFirebase(ride.id, currentLat, currentLng)
            }

            // Completed!
            dao.updateRidePaymentStatus(ride.id, "PAID")
            updateAndSyncRideStatus(ride.id, "COMPLETED")

            // Deduct from wallet if cashless, otherwise physical cash exchange done
            val currentR = dao.getRide(ride.id)
            _activeRide.value = currentR

            // Update local user wallet balance if cashless
            if (currentR?.paymentMethod != "CASH") {
                val user = _currentUser.value
                if (user != null) {
                    val updatedBal = max(0.0, user.walletBalance - currentR!!.negotiatedFare)
                    val updatedUser = user.copy(walletBalance = updatedBal)
                    dao.insertUser(updatedUser)
                    syncUserToFirebase(updatedUser)
                    _currentUser.value = updatedUser
                }
            }
        }
    }

    // Send chat messages in real time
    fun sendChatMessage(text: String, senderRole: String) {
        viewModelScope.launch {
            val ride = _activeRide.value ?: return@launch
            val riderMsg = MessageEntity(
                rideId = ride.id,
                sender = senderRole,
                text = text,
                timestamp = System.currentTimeMillis()
            )
            dao.insertMessage(riderMsg)
            syncMessageToFirebase(riderMsg)

            // Simulate automatic interactive conversation response from Driver
            if (senderRole == "RIDER") {
                delay(1500)
                val driverReplies = listOf(
                    "Theek hai, main seedha aa raha hun signal se. / Okay, coming straight from the signal.",
                    "Ok g! Thora traffic hai, 2 minute lagain gay. / Ok! Some traffic here, will take 2 mins.",
                    "G, map pe location sahi hai. / Yes, the GPS pickup spot is correct.",
                    "Ji main pohnch ke call karta hun. / I will call you once I arrive."
                )
                val textUr = driverReplies.random()
                val driverMsg = MessageEntity(
                    rideId = ride.id,
                    sender = "DRIVER",
                    text = textUr,
                    timestamp = System.currentTimeMillis()
                )
                dao.insertMessage(driverMsg)
                syncMessageToFirebase(driverMsg)
            }
        }
    }

    // --- Driver Controls: Change Status ---
    fun submitRiderRating(stars: Float) {
        viewModelScope.launch {
            _activeRide.value = null // Dismiss completed ride overlay
            // In a real app we update driver ratings in the DB
        }
    }

    // --- Admin Panel Controls ---
    fun approveDriver(driverId: String) {
        viewModelScope.launch {
            dao.updateDriverDocStatus(driverId, "APPROVED", "")
            refreshDriverDocs()
        }
    }

    fun rejectDriver(driverId: String, reason: String) {
        viewModelScope.launch {
            dao.updateDriverDocStatus(driverId, "REJECTED", reason)
            refreshDriverDocs()
        }
    }

    fun updateRateConfig(category: String, base: Double, perKm: Double, perMin: Double, minFare: Double, surge: Double) {
        viewModelScope.launch {
            val entity = RateConfigEntity(
                category = category,
                baseFare = base,
                perKmRate = perKm,
                perMinRate = perMin,
                minimumFare = minFare,
                surgeMultiplier = surge
            )
            dao.insertRateConfig(entity)
            calculateRouteEstimates() // update estimates right away
        }
    }

    fun addDisputeComplaint(rideId: String, title: String) {
        viewModelScope.launch {
            dao.insertComplaint(
                ComplaintEntity(
                    id = "DISP_" + System.currentTimeMillis().toString().takeLast(6),
                    rideId = rideId,
                    reporterName = _currentUser.value?.name ?: "Zain Malik",
                    description = title,
                    status = "OPEN"
                )
            )
        }
    }

    fun resolveDispute(id: String) {
        viewModelScope.launch {
            dao.updateComplaintStatus(id, "RESOLVED")
        }
    }

    // --- Firebase Database / Firestore Live Synchronization Helpers ---
    fun syncUserToFirebase(user: UserEntity) {
        val fs = firestore ?: return
        try {
            val userMap = mapOf(
                "id" to user.id,
                "name" to user.name,
                "phone" to user.phone,
                "email" to user.email,
                "role" to user.role,
                "walletBalance" to user.walletBalance,
                "rating" to user.rating.toDouble(),
                "homeLocation" to user.homeLocation,
                "workLocation" to user.workLocation,
                "profilePhoto" to user.profilePhoto
            )
            fs.collection("users").document(user.id).set(userMap)
            
            // Also sync to Realtime Database
            firebaseDb?.getReference("users")?.child(user.id)?.setValue(userMap)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun syncRideToFirebase(ride: RideEntity) {
        val fs = firestore ?: return
        try {
            val rideMap = mapOf(
                "id" to ride.id,
                "riderId" to ride.riderId,
                "riderName" to ride.riderName,
                "driverId" to ride.driverId,
                "driverName" to ride.driverName,
                "pickup" to ride.pickup,
                "dropoff" to ride.dropoff,
                "distance" to ride.distance,
                "duration" to ride.duration,
                "calculatedFare" to ride.calculatedFare,
                "negotiatedFare" to ride.negotiatedFare,
                "status" to ride.status,
                "category" to ride.category,
                "paymentMethod" to ride.paymentMethod,
                "paymentStatus" to ride.paymentStatus,
                "lastUpdated" to System.currentTimeMillis()
            )
            fs.collection("rides").document(ride.id).set(rideMap)
            
            // Also sync to Realtime Database
            firebaseDb?.getReference("rides")?.child(ride.id)?.setValue(rideMap)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun syncDriverLocationToFirebase(rideId: String, lat: Double, lng: Double) {
        val fs = firestore ?: return
        try {
            val locMap = mapOf(
                "driverLat" to lat,
                "driverLng" to lng,
                "lastUpdated" to System.currentTimeMillis()
            )
            fs.collection("rides").document(rideId).collection("location").document("driver").set(locMap)
            
            // Also sync to Realtime Database
            firebaseDb?.getReference("rides")?.child(rideId)?.child("location")?.setValue(locMap)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun syncMessageToFirebase(msg: MessageEntity) {
        val fs = firestore ?: return
        try {
            val msgMap = mapOf(
                "rideId" to msg.rideId,
                "sender" to msg.sender,
                "text" to msg.text,
                "timestamp" to msg.timestamp
            )
            fs.collection("rides").document(msg.rideId).collection("messages").add(msgMap)
            
            // Also sync to Realtime Database
            firebaseDb?.getReference("rides")?.child(msg.rideId)?.child("messages")?.push()?.setValue(msgMap)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // --- Dynamic Complete Reset Database & Clean State ---
    fun wipeAndRefreshAppState(onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            try {
                isAuthLoading.value = true
                authStatusMessage.value = "Initiating total system database fresh wipe..."
                
                // 1. Wipe Room tables
                dao.clearUsers()
                dao.clearDriverDocs()
                dao.clearRides()
                dao.clearRideOffers()
                dao.clearMessages()
                dao.clearRateConfigs()
                dao.clearComplaints()
                
                // 2. Re-seed default pristine rates, past rides, and basic mock data
                seedDatabase()
                
                // 3. Clear active in-memory session markers
                _currentRole.value = "RIDER"
                _currentUser.value = null
                _activeRide.value = null
                _simulationProgress.value = 0f
                _activePromoDiscount.value = 0
                _promoStatusMsg.value = ""
                _isDriverOnline.value = false
                _todayEarningsPkr.value = 0.0
                
                isAuthLoading.value = false
                authStatusMessage.value = "Success! Cleared all local records and refreshed application database."
                onComplete()
            } catch (e: Exception) {
                e.printStackTrace()
                isAuthLoading.value = false
                authStatusMessage.value = "Database Reset Failed: ${e.message}"
            }
        }
    }
}

// Simple Model definition helper for coordinate lists
data class Landmark(
    val name: String,
    val description: String,
    val lat: Double,
    val lng: Double
)
