package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.TextStyle
import android.widget.Toast
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.example.viewmodel.Landmark
import com.example.viewmodel.SawaariViewModel
import com.example.BuildConfig
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.max

// Google Maps Compose Imports
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.CameraPosition
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState

// --- Localization Mapper Keys ---
object LocaleKeys {
    val enTexts = mapOf(
        "app_title" to "Sawaari",
        "tagline" to "Pakistan's Premier Smart Booking App",
        "role_rider" to "Rider",
        "role_driver" to "Driver",
        "role_admin" to "Admin Board",
        "lang_toggle" to "اردو (Urdu)",
        "pickup" to "Pickup Location",
        "dropoff" to "Drop-off Destination",
        "suggested_fare" to "Sawaari Base Estimate",
        "propose_fare" to "Bargain Offered Fare",
        "book_now" to "Search Local Core Bids",
        "vehicle_type" to "Category Choice",
        "cash" to "Cash Payment",
        "jazzcash" to "JazzCash Wallet",
        "easypaisa" to "Easypaisa Wallet",
        "card" to "Credit/Debit Card",
        "wallet_bal" to "User Balance:",
        "driver_verify" to "Upload Validation Records",
        "driver_status" to "verification Status:",
        "status_pending" to "Documents Under Audit",
        "status_approved" to "Approved & Live",
        "status_rejected" to "Suspended / Rejected",
        "online" to "Go Online",
        "offline" to "Go Offline",
        "submit_verify" to "Submit Docs to Registrar",
        "rejection_reason" to "Admin Reason: ",
        "disputes" to "Customer Flagged Disputes",
        "set_fares" to "Adjust Tariff Configurations",
        "analytics" to "System Health Analytics",
        "emerg_sos" to "Trigger Emergency SOS Alert",
        "sos_activated" to "EMERGENCY BROADCAST LIVE",
        "sos_sub" to "Pakistan emergency forces (Police 15 & Rescue 1122) alerted with real-time GPS link. Keep calm.",
        "promo_holder" to "Enter Promo Code",
        "apply" to "Apply",
        "bargain_console" to "Fare Negotiation Center",
        "active_trip" to "On-Trip Dashboard",
        "rating_title" to "Ride Completed! Rate Sawaari",
        "chat_placeholder" to "Send a message to driver...",
        "send" to "Send",
        "nearby_offers" to "Bids from Local Drivers",
        "counter_offer" to "Driver Counter-Bid:",
        "accept" to "Accept Bid",
        "cnic" to "CNIC Number (35201-xxxxxxx-x)",
        "license" to "Driving License Number",
        "model" to "Vehicle Brand & Model name",
        "plate" to "License Plate Number",
        "admin_margin" to "Margin Rate (Commissions)",
        "active_trips" to "Live Triangulated Rides",
        "dispute_resolved" to "Dispute settled successfully.",
        "payouts_completed" to "Payout processing done.",
        "recent_trips" to "Historic Travel Logs"
    )

    val urTexts = mapOf(
        "app_title" to "سواری پاکستان",
        "tagline" to "پاکستان کی سب سے بہترین سمارٹ رائیڈ ایپ",
        "role_rider" to "سوار (کسٹمر)",
        "role_driver" to "ڈرائیور",
        "role_admin" to "ایڈمنسٹریٹر",
        "lang_toggle" to "English (انگریزی)",
        "pickup" to "پک اپ کا مقام",
        "dropoff" to "منزل گاہ کا مقام",
        "suggested_fare" to "سواری تجویز کردہ کرایہ",
        "propose_fare" to "سودا بازی کی پیشکش",
        "book_now" to "قریبی ڈرائیورز تلاش کریں",
        "vehicle_type" to "سواری کی قسم منتخب کریں",
        "cash" to "نقدی ادائیگی (کیش)",
        "jazzcash" to "جاز کیش ویلٹ",
        "easypaisa" to "ایزی پیسہ ویلٹ",
        "card" to "کریڈٹ کارڈ / بینک کارڈ",
        "wallet_bal" to "میرا بیلنس:",
        "driver_verify" to "ڈرائیور تصدیق فارم",
        "driver_status" to "تصدیقی حیثیت:",
        "status_pending" to "کاغذی کاروائی جاری",
        "status_approved" to "منظور شدہ اور لائیو",
        "status_rejected" to "مسترد / معطل",
        "online" to "ڈیوٹی پر آئیں (آن لائن)",
        "offline" to "آف لائن ہوں (آرام کریں)",
        "submit_verify" to "تصدیقی دستاویزات جمع کروائیں",
        "rejection_reason" to "ایڈمن وجہ: ",
        "disputes" to "کسٹمر کی درج شکایات",
        "set_fares" to "کرایہ ٹیرف تبدیل کریں",
        "analytics" to "فنانشل اینالیٹکس رپورٹ",
        "emerg_sos" to "ہنگامی مدد (SOS)",
        "sos_activated" to "ہنگامی الرٹ جاری کر دیا گیا ہے",
        "sos_sub" to "پاکستانی قانون نافذ کرنے والے اداروں (پولیس 15 اور ریسکیو 1122) کو لائیو لنک بھیج دیا گیا ہے۔",
        "promo_holder" to "پرومو کوڈ درج کریں",
        "apply" to "لاگو کریں",
        "bargain_console" to "کرایہ سودا بازی سیل",
        "active_trip" to "سفر کی لائیو مانیٹرنگ",
        "rating_title" to "رائڈ ختم! اپنا فیڈ بیک فراہم کریں",
        "chat_placeholder" to "ڈرائیور کو پیغام بھیجیں...",
        "send" to "پیغام بھیجیں",
        "nearby_offers" to "قریبی ڈرائیورز کی آفرز",
        "counter_offer" to "ڈرائیور کی جوابی آفر:",
        "accept" to "قبول کریں",
        "cnic" to "شناختی کارڈ نمبر (CNIC)",
        "license" to "ڈرائیونگ لائسنس نمبر",
        "model" to "گاڑی کا برانڈ اور ماڈل",
        "plate" to "نمبر پلیٹ درج کریں",
        "admin_margin" to "ایڈمن کمیشن شرح فیصد",
        "active_trips" to "لائیو جاری سواریاں",
        "dispute_resolved" to "شکایت حل کر دی گئی ہے۔",
        "payouts_completed" to "ڈرائیورز ادائیگیاں مکمل ہو گئیں۔",
        "recent_trips" to "گزشتہ سفر کے ریکارڈ"
    )
}

// Global Localization Helper
@Composable
fun getLocalText(key: String, lang: String): String {
    return if (lang == "ur") {
        LocaleKeys.urTexts[key] ?: LocaleKeys.enTexts[key] ?: key
    } else {
        LocaleKeys.enTexts[key] ?: key
    }
}

// --- MAIN ENTRY POINT RENDERER ---
@Composable
fun SawaariAppContainer(viewModel: SawaariViewModel) {
    val isDarkMode by viewModel.isDarkMode.collectAsState()
    val activeRole by viewModel.currentRole.collectAsState()
    val lang by viewModel.language.collectAsState()
    val user by viewModel.currentUser.collectAsState()
    val sosTriggered by viewModel.sosTriggered.collectAsState()

    var showProfileSetup by remember { mutableStateOf(false) }

    // Base background styling incorporating elegant forest-green tones
    MyApplicationTheme(darkTheme = isDarkMode) {
        Scaffold(
            topBar = {
                SawaariTopBar(viewModel, activeRole, lang, onProfileClick = { showProfileSetup = !showProfileSetup })
            },
            bottomBar = {
                SawaariBottomRoleBar(viewModel, activeRole, lang)
            },
            containerColor = MaterialTheme.colorScheme.background,
            modifier = Modifier.testTag("sawaari_main_scaffold")
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.background,
                                CardSurfaceCharcoal.copy(alpha = 0.85f),
                                DeepCharcoalBg
                            )
                        )
                    )
            ) {
                // If user profiles are loading
                if (user == null) {
                    SawaariMockAuthScreen(viewModel, lang)
                } else if (showProfileSetup) {
                    SawaariUserProfileScreen(viewModel, onDismiss = { showProfileSetup = false }, lang)
                } else {
                    AnimatedContent(
                        targetState = activeRole,
                        transitionSpec = {
                            fadeIn(animationSpec = tween(220)) togetherWith fadeOut(
                                animationSpec = tween(220)
                            )
                        },
                        label = "RoleCrossfade"
                    ) { role ->
                        when (role) {
                            "RIDER" -> SawaariRiderDashboard(viewModel, lang)
                            "DRIVER" -> SawaariDriverDashboard(viewModel, lang)
                            "ADMIN" -> SawaariAdminDashboard(viewModel, lang)
                        }
                    }
                }

                // Global Emergency SOS Flashing Overlay
                if (sosTriggered) {
                    SawaariSOSDialog(viewModel, lang)
                }
            }
        }
    }
}

// --- PREMIUM TOP APP BAR & FLAGS ---
@Composable
fun SawaariTopBar(
    viewModel: SawaariViewModel,
    role: String,
    lang: String,
    onProfileClick: () -> Unit
) {
    val isDark by viewModel.isDarkMode.collectAsState()
    val user by viewModel.currentUser.collectAsState()

    Surface(
        color = CardSurfaceCharcoal,
        tonalElevation = 6.dp,
        border = BorderStroke(1.dp, CardBorderGrey),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Elegant Crescent Flag & App Title
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(PakGreen, CircleShape)
                        .border(1.5.dp, GoldBeige, CircleShape)
                        .clickable { onProfileClick() },
                    contentAlignment = Alignment.Center
                ) {
                    // Custom micro crescent & star vector representation
                    Text("☪", color = GoldBeige, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = getLocalText("app_title", lang),
                        color = GoldBeige,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = getLocalText("tagline", lang),
                        color = TextMuted,
                        fontSize = 11.sp,
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 1
                    )
                }
            }

            // Quick Actions: (DarkMode, Urdu/En select, Wallet Balance displays)
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (user != null) {
                    IconButton(
                        onClick = onProfileClick,
                        modifier = Modifier.size(32.dp).testTag("top_profile_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = "Profile",
                            tint = GoldBeige,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))

                    Text(
                        text = "PKR ${String.format("%.0f", user?.walletBalance)}",
                        color = NeonAccent,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier
                            .background(PakGreen.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }

                IconButton(
                    onClick = { viewModel.toggleDarkMode() },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                        contentDescription = "Toggle Theme",
                        tint = GoldBeige,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                TextButton(
                    onClick = { viewModel.setLanguage(if (lang == "ur") "en" else "ur") },
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    modifier = Modifier.height(30.dp)
                ) {
                    Text(
                        text = getLocalText("lang_toggle", lang),
                        color = GoldBeige,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

// --- OPT-IN ROLE TABS (Rider/Driver/Admin Sandbox Switcher) ---
@Composable
fun SawaariBottomRoleBar(
    viewModel: SawaariViewModel,
    activeRole: String,
    lang: String
) {
    Surface(
        color = CardSurfaceCharcoal,
        border = BorderStroke(1.dp, CardBorderGrey),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(vertical = 4.dp, horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            val rolesMap = listOf(
                Triple("RIDER", Icons.Default.PersonPin, "role_rider"),
                Triple("DRIVER", Icons.Default.LocalTaxi, "role_driver")
            )

            rolesMap.forEach { (roleKey, iconVec, textId) ->
                val selected = activeRole == roleKey
                val activeTint = if (selected) GoldBeige else TextMuted
                val activeBg = if (selected) PakGreen.copy(alpha = 0.35f) else Color.Transparent

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(activeBg)
                        .clickable { viewModel.setRole(roleKey) }
                        .padding(vertical = 10.dp)
                        .testTag("role_tab_$roleKey")
                ) {
                    Icon(
                        imageVector = iconVec,
                        contentDescription = roleKey,
                        tint = activeTint,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = getLocalText(textId, lang),
                        color = activeTint,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

// --- AUTH MOCK / OTP PHONE REGISTRATION SCREEN ---
@Composable
fun SawaariMockAuthScreen(viewModel: SawaariViewModel, lang: String) {
    var authMethodType by remember { mutableStateOf("PHONE") } // "PHONE", "EMAIL", "ADMIN"
    val authMethodPhone = authMethodType == "PHONE"
    var isSignInMode by remember { mutableStateOf(true) }
    
    var phoneInput by remember { mutableStateOf("03215556677") } // Zain Malik default for seamless testing
    var nameInput by remember { mutableStateOf("Zain Malik") }
    var emailInput by remember { mutableStateOf("malikzainawan672@gmail.com") }
    var passwordInput by remember { mutableStateOf("") }
    var isRiderRole by remember { mutableStateOf(true) }

    var stepVerifyOtp by remember { mutableStateOf(false) }
    var otpInput by remember { mutableStateOf("") }

    val focus = LocalFocusManager.current
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val activity = context as? android.app.Activity

    // View Model states
    val isAuthLoading by viewModel.isAuthLoading.collectAsState()
    val authStatusMessage by viewModel.authStatusMessage.collectAsState()
    val isOtpCodeSent by viewModel.isOtpCodeSent.collectAsState()
    val isEmailVerificationSent by viewModel.isEmailVerificationSent.collectAsState()
    val isFirebaseInitialized by viewModel.isFirebaseInitialized.collectAsState()

    var statusMessageToShow by remember { mutableStateOf("") }
    
    LaunchedEffect(authStatusMessage) {
        if (authStatusMessage.isNotEmpty()) {
            statusMessageToShow = authStatusMessage
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 24.dp, vertical = 32.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Minimal Circular Logo Shield
        Box(
            modifier = Modifier
                .size(80.dp)
                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.DirectionsCar,
                contentDescription = "Car Logo",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = getLocalText("app_title", lang),
            color = MaterialTheme.colorScheme.primary,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = getLocalText("tagline", lang),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        // AUTH METHOD SWITCH - Gorgeous Pill selector supporting three tabs
        Column(
            modifier = Modifier
                .fillMaxWidth(1.0f)
                .padding(bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(32.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                    .padding(3.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1.1f)
                        .clip(RoundedCornerShape(32.dp))
                        .background(if (authMethodType == "PHONE") MaterialTheme.colorScheme.primary else Color.Transparent)
                        .clickable { 
                            authMethodType = "PHONE" 
                            statusMessageToShow = ""
                            stepVerifyOtp = false
                        }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Phone,
                            contentDescription = null,
                            tint = if (authMethodType == "PHONE") Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (lang == "en") "Phone OTP" else "فون کوڈ",
                            color = if (authMethodType == "PHONE") Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(1.1f)
                        .clip(RoundedCornerShape(32.dp))
                        .background(if (authMethodType == "EMAIL") MaterialTheme.colorScheme.primary else Color.Transparent)
                        .clickable { 
                            authMethodType = "EMAIL" 
                            statusMessageToShow = ""
                            stepVerifyOtp = false
                        }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Email,
                            contentDescription = null,
                            tint = if (authMethodType == "EMAIL") Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (lang == "en") "Email Login" else "ای میل لاگ ان",
                            color = if (authMethodType == "EMAIL") Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(1.0f)
                        .clip(RoundedCornerShape(32.dp))
                        .background(if (authMethodType == "ADMIN") MaterialTheme.colorScheme.primary else Color.Transparent)
                        .clickable { 
                            authMethodType = "ADMIN" 
                            isSignInMode = true
                            statusMessageToShow = ""
                            stepVerifyOtp = false
                        }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = if (authMethodType == "ADMIN") Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (lang == "en") "Admin" else "ایڈمن",
                            color = if (authMethodType == "ADMIN") Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        if (statusMessageToShow.isNotEmpty()) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (statusMessageToShow.contains("Fail") || statusMessageToShow.contains("error") || statusMessageToShow.contains("Incorrect") || statusMessageToShow.contains("Denied")) 
                        MaterialTheme.colorScheme.errorContainer 
                    else 
                        MaterialTheme.colorScheme.secondaryContainer
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (statusMessageToShow.contains("Fail") || statusMessageToShow.contains("error") || statusMessageToShow.contains("Denied")) Icons.Default.Info else Icons.Default.Check,
                        contentDescription = null,
                        tint = if (statusMessageToShow.contains("Fail") || statusMessageToShow.contains("error") || statusMessageToShow.contains("Denied")) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = statusMessageToShow,
                        color = if (statusMessageToShow.contains("Fail") || statusMessageToShow.contains("error") || statusMessageToShow.contains("Denied")) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSecondaryContainer,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        if (isAuthLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(36.dp)
                )
            }
        }

        if (!stepVerifyOtp) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(elevation = 1.dp, shape = RoundedCornerShape(24.dp), clip = false)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    // Sign In / Register Mode Selector (Hidden entirely in admin mode)
                    if (authMethodType != "ADMIN") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 20.dp)
                                .clip(RoundedCornerShape(32.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                .padding(4.dp)
                        ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(32.dp))
                                .background(if (isSignInMode) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                                .clickable { 
                                    isSignInMode = true 
                                    statusMessageToShow = ""
                                }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (lang == "en") "Sign In" else "لاگ ان",
                                color = if (isSignInMode) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(32.dp))
                                .background(if (!isSignInMode) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                                .clickable { 
                                    isSignInMode = false 
                                    statusMessageToShow = ""
                                }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (lang == "en") "Register" else "رجسٹریشن",
                                color = if (!isSignInMode) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                    } // end of authMethodType != "ADMIN" check

                    Text(
                        text = if (isSignInMode) {
                            if (lang == "en") "Sign In to Sawaari" else "سائن ان کریں"
                        } else {
                            if (lang == "en") "Register New Account" else "نیا اکاؤنٹ رجسٹر کریں"
                        },
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    // Form Fields
                    if (authMethodType == "ADMIN") {
                        // --- SECURE ADMINISTRATOR WARNING BANNER ---
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.15f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .border(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = "Security Shield",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = if (lang == "en") "SECURE ADMINISTRATOR CONSOLE" else "محفوظ ایڈمنسٹریٹر کنسول",
                                    color = MaterialTheme.colorScheme.error,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    letterSpacing = 0.5.sp
                                )
                                Text(
                                    text = if (lang == "en") "Restricted to authorized operators." else "رسائی صرف مجاز آپریٹرز کے لیے مخصوص ہے۔",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 10.sp
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))

                        // Admin Email input
                        OutlinedTextField(
                            value = emailInput,
                            onValueChange = { emailInput = it },
                            label = { Text(if (lang == "en") "Admin Email Address" else "ایڈمن ای میل") },
                            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                focusedBorderColor = MaterialTheme.colorScheme.error,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                focusedLabelColor = MaterialTheme.colorScheme.error
                            ),
                            placeholder = { Text("admin@sawaari.pk") },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_email_input")
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        // Admin Password input
                        OutlinedTextField(
                            value = passwordInput,
                            onValueChange = { passwordInput = it },
                            label = { Text(if (lang == "en") "Secure Access Key" else "سیکیورٹی کوڈ") },
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                focusedBorderColor = MaterialTheme.colorScheme.error,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                focusedLabelColor = MaterialTheme.colorScheme.error
                            ),
                            visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_password_input")
                        )
                    } else if (authMethodType == "PHONE") {
                        // --- PHONE AUTH LAYOUT ---
                        if (!isSignInMode) {
                            // Full Name
                            OutlinedTextField(
                                value = nameInput,
                                onValueChange = { nameInput = it },
                                label = { Text(if (lang == "en") "Full Name" else "پورا نام") },
                                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                    focusedLabelColor = MaterialTheme.colorScheme.primary,
                                    unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("auth_name_input")
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        // Mobile Number
                        OutlinedTextField(
                            value = phoneInput,
                            onValueChange = { phoneInput = it },
                            label = { Text(if (lang == "en") "Mobile Number" else "موبائل نمبر") },
                            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                            colors = OutlinedTextFieldDefaults.colors(
                                  focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                focusedLabelColor = MaterialTheme.colorScheme.primary,
                                unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            placeholder = { Text("03xxxxxxxxx") },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_phone_input")
                        )

                        if (!isSignInMode) {
                            Spacer(modifier = Modifier.height(12.dp))
                            // Email Address (Optional for Phone Register)
                            OutlinedTextField(
                                value = emailInput,
                                onValueChange = { emailInput = it },
                                label = { Text(if (lang == "en") "Email Address" else "ای میل ایڈریس") },
                                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                    focusedLabelColor = MaterialTheme.colorScheme.primary,
                                    unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("auth_email_input")
                            )
                        }

                    } else {
                        // --- EMAIL & PASSWORD AUTH LAYOUT ---
                        if (!isSignInMode) {
                            // Full Name
                            OutlinedTextField(
                                value = nameInput,
                                onValueChange = { nameInput = it },
                                label = { Text(if (lang == "en") "Full Name" else "پورا نام") },
                                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            // Phone
                            OutlinedTextField(
                                value = phoneInput,
                                onValueChange = { phoneInput = it },
                                label = { Text(if (lang == "en") "Mobile Number" else "موبائل نمبر") },
                                leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                                ),
                                placeholder = { Text("03xxxxxxxxx") },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        // Email
                        OutlinedTextField(
                            value = emailInput,
                            onValueChange = { emailInput = it },
                            label = { Text(if (lang == "en") "Email Address" else "ای میل ایڈریس") },
                            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                            ),
                            placeholder = { Text("user@sawaari.pk") },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        // Password Field
                        OutlinedTextField(
                            value = passwordInput,
                            onValueChange = { passwordInput = it },
                            label = { Text(if (lang == "en") "Password" else "پاس ورڈ") },
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                            ),
                            visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // Role Selector Field (only for Registration)
                    if (!isSignInMode) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = if (lang == "en") "Select Your Role:" else "اپنا کردار منتخب کریں:",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(32.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(32.dp))
                                    .background(if (isRiderRole) MaterialTheme.colorScheme.primary else Color.Transparent)
                                    .clickable { isRiderRole = true }
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = getLocalText("role_rider", lang),
                                    color = if (isRiderRole) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(32.dp))
                                    .background(if (!isRiderRole) MaterialTheme.colorScheme.primary else Color.Transparent)
                                    .clickable { isRiderRole = false }
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = getLocalText("role_driver", lang),
                                    color = if (!isRiderRole) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // ACTION BUTTON
                    Button(
                        onClick = {
                            focus.clearFocus()
                            if (authMethodType == "PHONE") {
                                if (phoneInput.isNotEmpty()) {
                                    if (isSignInMode) {
                                        scope.launch {
                                            val existing = viewModel.dao.getUserByPhone(phoneInput)
                                            if (existing != null) {
                                                isRiderRole = existing.role == "RIDER"
                                                viewModel.sendPhoneOtpCode(phoneInput, activity) { success ->
                                                    if (success) stepVerifyOtp = true
                                                }
                                            } else {
                                                statusMessageToShow = if (lang == "en") {
                                                    "Phone number not registered. Please switch to Register."
                                                } else {
                                                    "نمبر درج نہیں ہے۔ براہ کرم رجسٹریشن کریں۔"
                                                }
                                            }
                                        }
                                    } else {
                                        viewModel.sendPhoneOtpCode(phoneInput, activity) { success ->
                                            if (success) stepVerifyOtp = true
                                        }
                                    }
                                } else {
                                    statusMessageToShow = "Please enter mobile number first"
                                }
                            } else if (authMethodType == "EMAIL") {
                                // Email Auth Mode Actions
                                if (emailInput.isNotEmpty() && passwordInput.isNotEmpty()) {
                                    if (isSignInMode) {
                                        viewModel.signInWithEmailAndPassword(emailInput, passwordInput) { success ->
                                            // Handle successful logic redirection done implicitly byViewModel on State update
                                        }
                                    } else {
                                        viewModel.signUpWithEmailAndPassword(emailInput, passwordInput, nameInput, phoneInput, isRiderRole) { success ->
                                            // Successfully completed
                                        }
                                    }
                                } else {
                                    statusMessageToShow = "Please fill in Email and Password fields."
                                }
                            } else {
                                // Admin Auth Mode Actions (Strict validation against admin credentials)
                                val trimmedEmail = emailInput.trim()
                                if (trimmedEmail.isNotEmpty() && passwordInput.isNotEmpty()) {
                                    if (trimmedEmail.lowercase() == "admin@sawaari.pk" && passwordInput == "admin123") {
                                        viewModel.signInWithEmailAndPassword(trimmedEmail, passwordInput) { success ->
                                            // Interceptor handles the rest
                                        }
                                    } else {
                                        statusMessageToShow = if (lang == "en") {
                                            "Access Denied: Invalid administrator credentials."
                                        } else {
                                            "رسائی مسترد کر دی گئی: غلط لاگ ان معلومات۔"
                                        }
                                    }
                                } else {
                                    statusMessageToShow = if (lang == "en") {
                                        "Please enter your secure admin credentials."
                                    } else {
                                        "براہ کرم اپنی ایڈمن لاگ ان اسناد درج کریں۔"
                                    }
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (authMethodType == "ADMIN") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(32.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("auth_submit_btn")
                    ) {
                        Text(
                            text = if (authMethodType == "ADMIN") {
                                if (lang == "en") "Authenticate Admin Console" else "محفوظ لاگ ان کریں"
                            } else if (isSignInMode) {
                                if (lang == "en") "Sign In Securely" else "سائن ان کریں"
                            } else {
                                if (authMethodPhone) {
                                    if (lang == "en") "Send OTP Verification SMS" else "تصدیقی کوڈ (OTP) بھیجیں"
                                } else {
                                    if (lang == "en") "Register & Verify Email" else "رجسٹر کریں"
                                }
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }

                    // Bottom helper tip for testing
                    if (isSignInMode) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (lang == "en") {
                                when (authMethodType) {
                                    "PHONE" -> "Tip: Try pre-registered phone 03215556677 (rider) or 03451112233 (driver)"
                                    "EMAIL" -> "Tip: Try pre-registered email malikzainawan672@gmail.com paired with offline mode simulation."
                                    else -> "Secure Token Authorization required for Administrative access."
                                }
                            } else {
                                when (authMethodType) {
                                    "PHONE" -> "ٹپ: سائن ان کے لیے پہلے سے پبلش شدہ ٹیسٹ اکاؤنٹس آن اسکرین معاونت میں دستیاب ہیں"
                                    "EMAIL" -> "ٹپ: سائن ان کے لیے ای میل اور آف لائن موڈ استعمال کریں"
                                    else -> "انتظامی اختیارات تک رسائی کے لیے سیکیورٹی اسناد درکار ہیں"
                                }
                            },
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                    }
                }
            }
        } else {
            // OTP verification step card (For Phone Authentication Flow)
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(elevation = 1.dp, shape = RoundedCornerShape(24.dp), clip = false)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (lang == "en") "Verify OTP Code" else "کوڈ کی تصدیق کریں",
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Text(
                        text = (if (lang == "en") "We sent dynamic OTP verification code to \n" else "ہم نے کوڈ ارسال کیا ہے \n") + phoneInput,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    OutlinedTextField(
                        value = otpInput,
                        onValueChange = { otpInput = it },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = MaterialTheme.colorScheme.primary,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                        ),
                        placeholder = { Text("Enter 4-Digit Code") },
                        shape = RoundedCornerShape(12.dp),
                        textStyle = LocalTextStyle.current.copy(
                            textAlign = TextAlign.Center,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 4.sp
                        ),
                        modifier = Modifier
                            .width(200.dp)
                            .testTag("auth_otp_input")
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            viewModel.verifyPhoneOtpCode(otpInput, nameInput, phoneInput, emailInput, isRiderRole) { success ->
                                if (success) {
                                    focus.clearFocus()
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(32.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("auth_verify_btn")
                    ) {
                        Text(
                            text = if (lang == "en") "Verify & Proceed" else "کوڈ کی تصدیق کریں اور آگے بڑھیں",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    TextButton(
                        onClick = { stepVerifyOtp = false },
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text(
                            text = if (lang == "en") "Back to Edit Phone" else "موبائل نمبر تبدیل کریں",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}// --- RIDER (CUSTOMER) CORE SCREEN ---
@Composable
fun SawaariRiderDashboard(viewModel: SawaariViewModel, lang: String) {
    val pickup by viewModel.pickupLandmark.collectAsState()
    val dropoff by viewModel.dropoffLandmark.collectAsState()
    val activeRide by viewModel.activeRide.collectAsState()
    val activePromoDiscount by viewModel.activePromoDiscount.collectAsState()
    val promoStatusMsg by viewModel.promoStatusMsg.collectAsState()

    var searchConfirmed by remember { mutableStateOf(false) }
    var pickupQuery by remember { mutableStateOf(pickup?.name ?: "") }
    var dropoffQuery by remember { mutableStateOf(dropoff?.name ?: "") }
    var promoCodeText by remember { mutableStateOf("") }

    // Bi-directional state flow sync:
    LaunchedEffect(pickup) {
        if (pickup != null) {
            pickupQuery = pickup.name
        }
    }
    LaunchedEffect(dropoff) {
        if (dropoff != null) {
            dropoffQuery = dropoff.name
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // SIMULATED MAP CONTAINER (Occupies top portion)
        Box(
            modifier = Modifier
                .weight(1.1f)
                .fillMaxWidth()
        ) {
            SimulatedMapCanvas(viewModel, modifier = Modifier.fillMaxSize())

            // Floating Header indicating Travel Details
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSurfaceCharcoal.copy(alpha = 0.9f)),
                border = BorderStroke(1.dp, CardBorderGrey),
                modifier = Modifier
                    .padding(12.dp)
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.MyLocation, "loc", tint = PakGreenLight, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${pickup.name} ➔ ${dropoff.name}",
                        color = TextWhite,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = { viewModel.swapLocations() },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(Icons.Default.SwapVert, "swap", tint = GoldBeige, modifier = Modifier.size(16.dp))
                    }
                }
            }

            // RED EMERGENCY SOS TRIGGER
            Button(
                onClick = { viewModel.triggerSOS() },
                colors = ButtonDefaults.buttonColors(containerColor = AlertRed, contentColor = TextWhite),
                shape = CircleShape,
                modifier = Modifier
                    .padding(12.dp)
                    .size(52.dp)
                    .align(Alignment.BottomEnd)
            ) {
                Text(
                    text = "SOS",
                    color = TextWhite,
                    fontWeight = FontWeight.Black,
                    fontSize = 10.sp
                )
            }
        }

        // CONTROL TERMINAL (Bottom Scrollable Dashboard)
        if (activeRide == null) {
            Surface(
                color = CardSurfaceCharcoal,
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                border = BorderStroke(1.dp, CardBorderGrey),
                modifier = Modifier
                    .weight(1.6f)
                    .fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    if (!searchConfirmed) {
                        // --- UNCONFIRMED RIDE: SEGMENTED SELECTOR ---
                        var selectedRiderTab by remember { mutableStateOf("BOOK_RIDE") }
                        
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(DeepCharcoalBg),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            listOf(
                                "BOOK_RIDE" to (if (lang == "en") "Book Ride" else "سفر بک کریں"),
                                "RIDE_HISTORY" to (if (lang == "en") "Ride History" else "سفر کی تاریخ")
                            ).forEach { (tabKey, label) ->
                                val active = selectedRiderTab == tabKey
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { selectedRiderTab = tabKey }
                                        .background(if (active) PakGreen.copy(alpha = 0.35f) else Color.Transparent)
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        color = if (active) GoldBeige else TextMuted,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }

                        if (selectedRiderTab == "BOOK_RIDE") {
                            // --- UNCONFIRMED RIDE SEARCH SCREEN ---
                            Text(
                                text = if (lang == "en") "Where are you going?" else "آپ کہاں جانا چاہتے ہیں؟",
                                color = GoldBeige,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )

                            // Relative vertical path visualizer next to text fields
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Connecting pin visualizer axis column
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .width(24.dp)
                                        .padding(top = 16.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .background(PakGreenLight, CircleShape)
                                            .border(2.dp, GoldBeige, CircleShape)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .width(2.dp)
                                            .height(84.dp)
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(PakGreenLight, CardBorderGrey, AlertRed)
                                                )
                                            )
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .background(AlertRed, CircleShape)
                                            .border(2.dp, GoldBeige, CircleShape)
                                    )
                                }

                                // Autocomplete Location TextFields
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    AutocompleteLocationInput(
                                        label = if (lang == "en") "Pickup Point" else "پک اپ پوائنٹ",
                                        query = pickupQuery,
                                        onQueryChange = {
                                            pickupQuery = it
                                            val match = viewModel.pkLandmarks.firstOrNull { l -> l.name.equals(it, ignoreCase = true) }
                                            if (match != null) {
                                                viewModel.setPickup(match)
                                            }
                                        },
                                        landmarkSelected = pickup,
                                        onLandmarkSelected = { viewModel.setPickup(it) },
                                        landmarks = viewModel.pkLandmarks,
                                        leadIcon = Icons.Default.MyLocation,
                                        leadIconColor = PakGreenLight,
                                        placeholder = if (lang == "en") "Type to search pickup landmark..." else "پک اپ جگہ کا نام لکھیں"
                                    )

                                    AutocompleteLocationInput(
                                        label = if (lang == "en") "Destination Dropoff" else "منزل کا پتہ",
                                        query = dropoffQuery,
                                        onQueryChange = {
                                            dropoffQuery = it
                                            val match = viewModel.pkLandmarks.firstOrNull { l -> l.name.equals(it, ignoreCase = true) }
                                            if (match != null) {
                                                viewModel.setDropoff(match)
                                            }
                                        },
                                        landmarkSelected = dropoff,
                                        onLandmarkSelected = { viewModel.setDropoff(it) },
                                        landmarks = viewModel.pkLandmarks,
                                        leadIcon = Icons.Default.PinDrop,
                                        leadIconColor = AlertRed,
                                        placeholder = if (lang == "en") "Type destination dropoff address..." else "منزل کا نام لکھیں"
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            // Large conspicuous "Find a Ride" button
                            Button(
                                onClick = { 
                                    searchConfirmed = true 
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PakGreen, contentColor = TextWhite),
                                border = BorderStroke(1.dp, GoldBeige),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                                .fillMaxWidth()
                                                .height(52.dp)
                                                .testTag("find_ride_btn")
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Search, "find")
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (lang == "en") "Find a Ride" else "گاڑی تلاش کریں",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                            }
                        } else {
                            // --- CLEAN MINIMAL RIDE HISTORY SCREEN ---
                            val allRides by viewModel.allRides.collectAsState()
                            val pastRides = allRides.filter { it.status == "COMPLETED" }
                            
                            Text(
                                text = if (lang == "en") "Your Ride History" else "آپ کے گزشتہ اسفار",
                                color = GoldBeige,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )
                            
                            if (pastRides.isEmpty()) {
                                Column(
                                    modifier = Modifier.padding(24.dp).fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(Icons.Default.History, "empty", tint = TextMuted, modifier = Modifier.size(40.dp))
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = if (lang == "en") "No completed past trips found." else "گزشتہ سفر کی کوئی تفصیلات نہیں ملیں۔",
                                        color = TextMuted,
                                        fontSize = 12.sp
                                    )
                                }
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    pastRides.forEach { r ->
                                        val iconVec = when (r.category) {
                                            "BIKE" -> Icons.Default.DirectionsBike
                                            "RICKSHAW" -> Icons.Default.ElectricScooter
                                            "ECONOMY" -> Icons.Default.DirectionsCar
                                            else -> Icons.Default.LocalTaxi
                                        }
                                        Card(
                                            colors = CardDefaults.cardColors(containerColor = DeepCharcoalBg),
                                            border = BorderStroke(1.dp, CardBorderGrey),
                                            modifier = Modifier.fillMaxWidth().testTag("ride_history_card_${r.id}")
                                        ) {
                                            Column(modifier = Modifier.padding(12.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Icon(iconVec, "vehicle", tint = GoldBeige, modifier = Modifier.size(18.dp))
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text(
                                                            text = r.category,
                                                            color = GoldBeige,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 12.sp
                                                        )
                                                    }
                                                    Text(
                                                        text = if (r.id == "PAST_RIDE_1") "June 14, 2026" else "June 12, 2026",
                                                        color = TextMuted,
                                                        fontSize = 11.sp
                                                    )
                                                }
                                                
                                                Spacer(modifier = Modifier.height(8.dp))
                                                Text(
                                                    text = "${r.pickup} ➔ ${r.dropoff}",
                                                    color = TextWhite,
                                                    fontSize = 11.sp,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                
                                                Spacer(modifier = Modifier.height(10.dp))
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = "PKR ${r.negotiatedFare.toInt()}",
                                                        color = NeonAccent,
                                                        fontWeight = FontWeight.Black,
                                                        fontSize = 14.sp
                                                    )
                                                    Button(
                                                        onClick = {
                                                            viewModel.bookTripAgain(r)
                                                            selectedRiderTab = "BOOK_RIDE"
                                                            searchConfirmed = true
                                                        },
                                                        colors = ButtonDefaults.buttonColors(containerColor = PakGreen),
                                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                        shape = RoundedCornerShape(4.dp),
                                                        modifier = Modifier.height(28.dp).testTag("book_again_${r.id}")
                                                    ) {
                                                        Text(if (lang == "en") "Book Again" else "دوبارہ بک کریں", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        } else {
                        // --- CONFIRMED ROUTE: SELECT VEHICLE & BARGAIN ---
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = getLocalText("tagline", lang),
                                color = GoldBeige,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            
                            TextButton(
                                onClick = { searchConfirmed = false },
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                modifier = Modifier.height(30.dp)
                            ) {
                                Icon(Icons.Default.Edit, null, tint = GoldBeige, modifier = Modifier.size(13.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (lang == "en") "Edit Route" else "روٹ تبدیل کریں",
                                    color = GoldBeige,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Vehicle Selection List
                        Text(getLocalText("vehicle_type", lang), color = TextMuted, fontSize = 12.sp)
                        RiderCategorySelector(viewModel, lang)

                        Spacer(modifier = Modifier.height(12.dp))

                        // Bargaining / Suggested Fare stepper box
                        RiderBargainStepperBox(viewModel, lang)

                        Spacer(modifier = Modifier.height(12.dp))

                        // Promo card
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = promoCodeText,
                                onValueChange = { promoCodeText = it },
                                placeholder = { Text(getLocalText("promo_holder", lang), fontSize = 12.sp) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = GoldBeige,
                                    unfocusedBorderColor = CardBorderGrey,
                                    focusedTextColor = GoldBeige
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            )

                            Button(
                                onClick = { viewModel.applyPromoCode(promoCodeText) },
                                colors = ButtonDefaults.buttonColors(containerColor = GoldBeige, contentColor = DeepCharcoalBg),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text(getLocalText("apply", lang), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }

                        if (promoStatusMsg.isNotEmpty()) {
                            Text(
                                text = promoStatusMsg,
                                color = if (activePromoDiscount > 0) NeonAccent else AlertRed,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Submit Booking Action
                        Button(
                            onClick = { viewModel.createRideRequest() },
                            colors = ButtonDefaults.buttonColors(containerColor = PakGreen, contentColor = TextWhite),
                            border = BorderStroke(1.dp, GoldBeige),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("request_ride_btn")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CheckCircle, "chk")
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = getLocalText("book_now", lang),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // TRIP MANAGEMENT OVERLAY PANEL (When ride is processing)
            Surface(
                color = CardSurfaceCharcoal,
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                border = BorderStroke(1.dp, CardBorderGrey),
                modifier = Modifier
                    .weight(1.6f)
                    .fillMaxWidth()
            ) {
                RiderOnTripPanel(viewModel, activeRide!!, lang)
            }
        }
    }
}

// --- RIDER CATEGORY LIST SELECTOR ---
@Composable
fun RiderCategorySelector(viewModel: SawaariViewModel, lang: String) {
    val selectedCat by viewModel.selectedCategory.collectAsState()
    val distance by viewModel.routeDistanceKm.collectAsState()
    val duration by viewModel.routeDurationMin.collectAsState()
    val isEstimatesLoading by viewModel.isEstimatesLoading.collectAsState()

    val cats = listOf(
        Triple("BIKE", "Sawaari Bike (Moto)", Icons.Default.DirectionsBike),
        Triple("RICKSHAW", "Sawaari Rickshaw (Auto)", Icons.Default.ElectricRickshaw),
        Triple("ECONOMY", "Sawaari Mini (Alto/WagonR)", Icons.Default.DirectionsCar),
        Triple("COMFORT", "Sawaari Deluxe (Comfort Sedan)", Icons.Default.LocalTaxi)
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        cats.forEach { (catId, displayName, iconVec) ->
            val active = selectedCat == catId
            val cardColor = if (active) PakGreen.copy(alpha = 0.4f) else CardSurfaceCharcoal
            val borderColor = if (active) GoldBeige else CardBorderGrey

            val categoryBill = getCategoryEstimate(catId, distance, duration)

            Card(
                colors = CardDefaults.cardColors(containerColor = cardColor),
                border = BorderStroke(1.2.dp, borderColor),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .width(150.dp)
                    .clickable { viewModel.selectCategory(catId) }
                    .testTag("category_card_$catId")
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Box(
                        modifier = Modifier
                            .background(PakGreen.copy(alpha = 0.2f), CircleShape)
                            .padding(6.dp)
                    ) {
                        Icon(iconVec, "cat", tint = GoldBeige, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (lang == "ur") getLocalText("vehicle_$catId", lang) else displayName,
                        color = TextWhite,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    if (isEstimatesLoading) {
                        SkeletonBox(modifier = Modifier.width(60.dp).height(12.dp))
                    } else {
                        Text(
                            text = "PKR ${categoryBill.toInt()}",
                            color = NeonAccent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${distance} km • ${duration} mins",
                        color = TextMuted,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}

// --- RIDER BARGAIN STEPER AND PAYMENT TYPE ---
@Composable
fun RiderBargainStepperBox(viewModel: SawaariViewModel, lang: String) {
    val suggestedFare by viewModel.estimatedFarePkr.collectAsState()
    val bargainedFare by viewModel.bargainedFarePkr.collectAsState()
    val isEstimatesLoading by viewModel.isEstimatesLoading.collectAsState()

    var bargainModeIsCounter by remember { mutableStateOf(false) }

    // Synchronize bargained rate with suggested fare if Accept Suggested is selected
    LaunchedEffect(suggestedFare, bargainModeIsCounter) {
        if (!bargainModeIsCounter) {
            viewModel.adjustBargainFare(suggestedFare)
        }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = DeepCharcoalBg),
        border = BorderStroke(1.dp, CardBorderGrey),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Segment Switch Pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(CardSurfaceCharcoal)
                    .padding(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(32.dp))
                        .background(if (!bargainModeIsCounter) PakGreen.copy(alpha = 0.4f) else Color.Transparent)
                        .clickable { bargainModeIsCounter = false }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = if (!bargainModeIsCounter) GoldBeige else TextMuted,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (lang == "en") "Accept Fare" else "کرایہ منظور کریں",
                            color = if (!bargainModeIsCounter) GoldBeige else TextMuted,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(32.dp))
                        .background(if (bargainModeIsCounter) PakGreen.copy(alpha = 0.4f) else Color.Transparent)
                        .clickable { bargainModeIsCounter = true }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = if (bargainModeIsCounter) GoldBeige else TextMuted,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (lang == "en") "Counter-offer" else "کرایہ کم/زیادہ کریں",
                            color = if (bargainModeIsCounter) GoldBeige else TextMuted,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // Fare Output row
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(getLocalText("suggested_fare", lang), color = TextMuted, fontSize = 11.sp)
                    if (isEstimatesLoading) {
                        Spacer(modifier = Modifier.height(4.dp))
                        SkeletonBox(modifier = Modifier.width(80.dp).height(14.dp))
                    } else {
                        Text("PKR ${suggestedFare.toInt()}", color = TextWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Clean display of the active rate
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = if (bargainModeIsCounter) {
                            if (lang == "en") "Your Counter-Offer" else "آپ کی پیشکش"
                        } else {
                            if (lang == "en") "Direct Fare Mode" else "براہ راست کرایہ"
                        },
                        color = TextMuted,
                        fontSize = 11.sp
                    )
                    if (isEstimatesLoading) {
                        Spacer(modifier = Modifier.height(4.dp))
                        SkeletonBox(modifier = Modifier.width(100.dp).height(18.dp))
                    } else {
                        Text(
                            text = "PKR ${bargainedFare.toInt()}",
                            color = GoldBeige,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }

            // Display numeric input slider if Counter-Offer is active
            if (bargainModeIsCounter) {
                Spacer(modifier = Modifier.height(8.dp))
                
                val rangeMin = max(50.0, suggestedFare * 0.6)
                val rangeMax = suggestedFare * 1.6
                
                val currentSliderValue = bargainedFare.coerceIn(rangeMin, rangeMax)
                
                Slider(
                    value = currentSliderValue.toFloat(),
                    onValueChange = { newValue ->
                        // Round to nearest 10 PKR for pristine user experience
                        val rounded = (Math.round(newValue / 10.0) * 10.0).toDouble()
                        viewModel.adjustBargainFare(rounded)
                    },
                    valueRange = rangeMin.toFloat()..rangeMax.toFloat(),
                    colors = SliderDefaults.colors(
                        thumbColor = GoldBeige,
                        activeTrackColor = PakGreen,
                        inactiveTrackColor = CardBorderGrey
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Min: PKR ${rangeMin.toInt()}", color = TextMuted, fontSize = 10.sp)
                    Text(text = "Max: PKR ${rangeMax.toInt()}", color = TextMuted, fontSize = 10.sp)
                }
            }

            Divider(color = CardBorderGrey, modifier = Modifier.padding(vertical = 10.dp))

            // Payment choices
            Text(if (lang == "en") "Select Booking Wallet/Method" else "ادائیگی کرنے کا طریقہ کار", color = TextMuted, fontSize = 10.sp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("CASH" to "cash", "JAZZCASH" to "jazzcash", "EASYPAISA" to "easypaisa", "CARD" to "card").forEach { (payKey, labelId) ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, CardBorderGrey)
                            .background(CardSurfaceCharcoal)
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = payKey,
                            color = if (payKey == "CASH") GoldBeige else TextMuted,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }
    }
}

// --- ON-TRIP RADIAL PROGRESS & CHAT PANEL FOR CUSTOMER ---
@Composable
fun RiderOnTripPanel(viewModel: SawaariViewModel, ride: RideEntity, lang: String) {
    val offers by viewModel.activeRideOffers.collectAsState()
    val messages by viewModel.activeRideMessages.collectAsState()
    val progress by viewModel.simulationProgress.collectAsState()

    var chatText by remember { mutableStateOf("") }
    var showChatOverlay by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Upper Status section
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "ID: ${ride.id}",
                    color = GoldBeige,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = when (ride.status) {
                        "REQUESTED" -> if (lang == "en") "Broadcasting Ride to Drivers..." else "ڈرائیورز ڈھونڈ رہے ہیں..."
                        "BARGAINING" -> if (lang == "en") "Fare Bargaining Active" else "کرایہ سودے بازی جاری"
                        "CONFIRMED" -> if (lang == "en") "Driver Accepted Offer!" else "ڈرائیور نے قبول کر لیا!"
                        "ON_WAY" -> if (lang == "en") "Sawaari Driver details arriving..." else "ڈرائیور آپ کی طرف آ رہا ہے..."
                        "STARTED" -> if (lang == "en") "Active Sawaari Trip Safe Guarded" else "سفر جاری ہے"
                        "COMPLETED" -> if (lang == "en") "Arrived at Dropoff!" else "منزل پر پہنچ گئے!"
                        else -> ride.status
                    },
                    color = NeonAccent,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black
                )
            }

            // Radial Progression Badge
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(DeepCharcoalBg, CircleShape)
                    .border(1.5.dp, GoldBeige, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${(progress * 100).toInt()}%",
                    color = GoldBeige,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Phase 1: If ride is REQUESTED, we show nearby offers we can choose to accept!
        if (ride.status == "REQUESTED" || ride.status == "BARGAINING") {
            Text(getLocalText("nearby_offers", lang), color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 12.sp)

            if (offers.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = GoldBeige, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(if (lang == "en") "Pulsing local digital meters..." else "قریبی سواریاں موصول ہو رہی ہیں...", color = TextMuted, fontSize = 11.sp)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(offers) { offer ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = DeepCharcoalBg),
                            border = BorderStroke(1.dp, CardBorderGrey),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(12.dp)
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(offer.driverName, color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Star, null, tint = GoldBeige, modifier = Modifier.size(12.dp))
                                        Text("${offer.driverRating} rating", color = TextMuted, fontSize = 10.sp)
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("PKR ${offer.amount.toInt()}", color = NeonAccent, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Button(
                                        onClick = { viewModel.acceptDriverOffer(offer) },
                                        colors = ButtonDefaults.buttonColors(containerColor = PakGreen),
                                        contentPadding = PaddingValues(horizontal = 12.dp),
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier.testTag("accept_offer_${offer.id}")
                                    ) {
                                        Text(getLocalText("accept", lang), fontSize = 10.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Phase 2: Trip confirmed! Show driver info + live tracking canvas or chat trigger!
            Card(
                colors = CardDefaults.cardColors(containerColor = DeepCharcoalBg),
                border = BorderStroke(1.dp, CardBorderGrey),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Profile avatar placeholder
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(PakGreen, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(ride.driverName?.take(1) ?: "D", color = GoldBeige, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(ride.driverName ?: "Captain", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("Active Corolla • LEE-4567 • Cash", color = TextMuted, fontSize = 10.sp)
                    }
                    Button(
                        onClick = { showChatOverlay = !showChatOverlay },
                        colors = ButtonDefaults.buttonColors(containerColor = if (showChatOverlay) GoldBeige else PakGreen),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Text(
                            text = if (showChatOverlay) "Hide Chat" else "Chat Box",
                            fontSize = 11.sp,
                            color = if (showChatOverlay) DeepCharcoalBg else TextWhite
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Interactive Chats Segment inside Trip Box
            if (showChatOverlay) {
                Box(modifier = Modifier.weight(1.5f)) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Chats logs
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .border(1.dp, CardBorderGrey, RoundedCornerShape(8.dp))
                                .background(DeepCharcoalBg)
                                .padding(8.dp)
                        ) {
                            if (messages.isEmpty()) {
                                Text(
                                    "No messages with captain yet.",
                                    color = TextMuted,
                                    fontSize = 11.sp,
                                    modifier = Modifier.align(Alignment.Center)
                                )
                            } else {
                                LazyColumn(modifier = Modifier.fillMaxSize()) {
                                    items(messages) { msg ->
                                        val isMe = msg.sender == "RIDER"
                                        val align = if (isMe) Alignment.End else Alignment.Start
                                        val chatBg = if (isMe) PakGreen else CardSurfaceCharcoal

                                        Column(
                                            horizontalAlignment = align,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 3.dp)
                                        ) {
                                            Text(
                                                text = msg.text,
                                                color = TextWhite,
                                                fontSize = 11.sp,
                                                modifier = Modifier
                                                    .background(chatBg, RoundedCornerShape(8.dp))
                                                    .padding(8.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Text input row
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            OutlinedTextField(
                                value = chatText,
                                onValueChange = { chatText = it },
                                placeholder = { Text(getLocalText("chat_placeholder", lang), fontSize = 11.sp) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = GoldBeige,
                                    unfocusedBorderColor = CardBorderGrey,
                                    focusedTextColor = GoldBeige
                                ),
                                textStyle = LocalTextStyle.current.copy(fontSize = 12.sp),
                                modifier = Modifier.weight(1f).height(44.dp).testTag("rider_chat_input")
                            )

                            IconButton(
                                onClick = {
                                    if (chatText.isNotEmpty()) {
                                        viewModel.sendChatMessage(chatText, "RIDER")
                                        chatText = ""
                                    }
                                },
                                modifier = Modifier
                                    .background(GoldBeige, CircleShape)
                                    .size(36.dp)
                                    .testTag("rider_chat_send_btn")
                            ) {
                                Icon(Icons.Default.Send, "send", tint = DeepCharcoalBg, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            } else {
                var showShareTripDialog by remember { mutableStateOf(false) }
                
                Column(
                    modifier = Modifier
                        .weight(1.5f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (ride.status == "STARTED" || ride.status == "CONFIRMED") {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = DeepCharcoalBg),
                            border = BorderStroke(1.dp, CardBorderGrey),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = if (lang == "en") "Active Trip Features" else "فعال سفر کی خصوصیات",
                                    color = GoldBeige,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    // Mini Red SOS Pill
                                    Button(
                                        onClick = { viewModel.triggerSOS() },
                                        colors = ButtonDefaults.buttonColors(containerColor = AlertRed),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(44.dp)
                                            .testTag("sos_floating_btn")
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Icon(Icons.Default.Warning, null, tint = TextWhite, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = if (lang == "en") "SOS Alert" else "ایس او ایس",
                                                color = TextWhite,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Black
                                            )
                                        }
                                    }

                                    // Share Trip Pill
                                    Button(
                                        onClick = { showShareTripDialog = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = CardSurfaceCharcoal, contentColor = GoldBeige),
                                        border = BorderStroke(1.dp, CardBorderGrey),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(44.dp)
                                            .testTag("share_trip_btn")
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Icon(Icons.Default.Share, null, tint = GoldBeige, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = if (lang == "en") "Share Trip" else "سفر شیئر کریں",
                                                color = GoldBeige,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.height(20.dp))
                    }
                }

                if (showShareTripDialog) {
                    SawaariShareTripDialog(ride = ride, onDismiss = { showShareTripDialog = false }, lang = lang)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Phase 3: Completed Star Rating view pops up over completed triggers
        if (ride.status == "COMPLETED") {
            SawaariRatingPopup(viewModel, lang)
        } else {
            // Cancel ride safety button
            OutlinedButton(
                onClick = { viewModel.cancelActiveRide() },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = AlertRed),
                border = BorderStroke(1.dp, AlertRed.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (lang == "en") "Cancel Ride request" else "سواری منسوخ کریں", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }
    }
}

// --- DRIVER ONBOARDING & MAP DASHBOARD SCREEN ---
@Composable
fun SawaariDriverDashboard(viewModel: SawaariViewModel, lang: String) {
    val userDocs by viewModel.currentDriverDocs.collectAsState()
    val allRides by viewModel.allRides.collectAsState()
    val activeRide by viewModel.activeRide.collectAsState()

    // Inputs for documents verify form
    var cnicNum by remember { mutableStateOf("42101-9876543-9") }
    var licenseNum by remember { mutableStateOf("KHI-7776-90") }
    var vehicleModel by remember { mutableStateOf("Honda Civic i-VTEC") }
    var plateNum by remember { mutableStateOf("BFY-8921") }
    var selectedCat by remember { mutableStateOf("ECONOMY") }

    if (userDocs == null || userDocs?.docStatus == "REJECTED") {
        // Verification / documents submission board
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(getLocalText("driver_verify", lang), color = GoldBeige, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(
                if (lang == "en") {
                    "Pakistani transport authorities mandate registering your valid CNIC identity card and driving license before Sawaari dispatch approvals."
                } else {
                    "سواری ایپ پر کام کرنے کے لیے اپنا شناختی کارڈ اور ڈرائیونگ لائسنس کا اندراج لازمی کریں۔"
                },
                color = TextMuted, fontSize = 12.sp, modifier = Modifier.padding(bottom = 16.dp)
            )

            if (userDocs?.docStatus == "REJECTED") {
                Card(
                    colors = CardDefaults.cardColors(containerColor = AlertRed.copy(alpha = 0.2f)),
                    border = BorderStroke(1.dp, AlertRed),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    Text(
                        text = getLocalText("rejection_reason", lang) + (userDocs?.rejectionReason ?: "Blured image"),
                        color = TextWhite,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // Input Fields
            OutlinedTextField(
                value = cnicNum,
                onValueChange = { cnicNum = it },
                label = { Text(getLocalText("cnic", lang)) },
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldBeige, unfocusedBorderColor = CardBorderGrey),
                modifier = Modifier.fillMaxWidth().testTag("cnic_input")
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = licenseNum,
                onValueChange = { licenseNum = it },
                label = { Text(getLocalText("license", lang)) },
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldBeige, unfocusedBorderColor = CardBorderGrey),
                modifier = Modifier.fillMaxWidth().testTag("license_input")
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = vehicleModel,
                onValueChange = { vehicleModel = it },
                label = { Text(getLocalText("model", lang)) },
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldBeige, unfocusedBorderColor = CardBorderGrey),
                modifier = Modifier.fillMaxWidth().testTag("model_input")
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = plateNum,
                onValueChange = { plateNum = it },
                label = { Text(getLocalText("plate", lang)) },
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldBeige, unfocusedBorderColor = CardBorderGrey),
                modifier = Modifier.fillMaxWidth().testTag("plate_input")
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Select vehicle category
            Text(getLocalText("vehicle_type", lang), color = TextMuted, fontSize = 12.sp)
            Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf("BIKE", "RICKSHAW", "ECONOMY", "COMFORT").forEach { cat ->
                    val active = selectedCat == cat
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, if (active) GoldBeige else CardBorderGrey, RoundedCornerShape(4.dp))
                            .background(if (active) PakGreen.copy(alpha = 0.3f) else CardSurfaceCharcoal)
                            .clickable { selectedCat = cat }
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(cat, color = if (active) GoldBeige else TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = { viewModel.submitDriverDocs(cnicNum, licenseNum, vehicleModel, plateNum, selectedCat) },
                colors = ButtonDefaults.buttonColors(containerColor = GoldBeige, contentColor = DeepCharcoalBg),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth().testTag("submit_docs_btn")
            ) {
                Text(getLocalText("submit_verify", lang), fontWeight = FontWeight.ExtraBold)
            }
        }
    } else if (userDocs?.docStatus == "PENDING") {
        // Waiting approval screen state
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Default.HourglassEmpty, "pending", tint = GoldBeige, modifier = Modifier.size(64.dp))
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                getLocalText("status_pending", lang),
                color = GoldBeige,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                if (lang == "en") {
                    "Your Sawaari Driver documents are submitted. Admin is reviewing the CNIC and verification files. Go to the Admin tab to instantly approve this account!"
                } else {
                    "آپ کی رجسٹریشن کی درخواست جمع کر دی گئی ہے۔ فوری مدد کے لیے ایڈمن پینل کے ٹیب پر جائیں اور اس اکاؤنٹ کو منظور کریں۔"
                },
                color = TextMuted,
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
        }
    } else {
        // Approved Active driver workspace
        val driverOnline by viewModel.isDriverOnline.collectAsState()
        val earnings by viewModel.todayEarningsPkr.collectAsState()

        Column(modifier = Modifier.fillMaxSize()) {
            // Upper small stats bar
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSurfaceCharcoal),
                border = BorderStroke(1.dp, CardBorderGrey),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(if (lang == "en") "Today's Earnings" else "آج کی ڈرائیور اجرت", color = TextMuted, fontSize = 10.sp)
                        Text("PKR ${earnings.toInt()}", color = NeonAccent, fontWeight = FontWeight.Black, fontSize = 18.sp)
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (driverOnline) (if (lang == "en") "ONLINE" else "آن لائن") else (if (lang == "en") "OFFLINE" else "آف لائن"),
                            color = if (driverOnline) NeonAccent else AlertRed,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(end = 6.dp)
                        )
                        Switch(
                            checked = driverOnline,
                            onCheckedChange = { viewModel.setDriverOnline(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = NeonAccent,
                                checkedTrackColor = PakGreen.copy(alpha = 0.5f),
                                uncheckedThumbColor = TextMuted,
                                uncheckedTrackColor = CardBorderGrey
                            ),
                            modifier = Modifier.testTag("driver_online_toggle")
                        )
                    }
                }
            }

            // Drivers screen: Ride Requests Pool or active ride
            if (activeRide == null) {
                if (!driverOnline) {
                    // Offline Prompt Card
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CardSurfaceCharcoal),
                            border = BorderStroke(1.dp, CardBorderGrey),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Default.CloudOff, "offline", tint = AlertRed, modifier = Modifier.size(56.dp))
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = if (lang == "en") "You are Offline" else "آپ آف لائن ہیں",
                                    color = TextWhite,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = if (lang == "en") "Toggle to Online to start scanning, receiving local cash ride requests, and making revenue." else "سواریوں کے ڈسپیچز موصول کرنے اور اجرت کمانے کے لیے آن لائن جائیں۔",
                                    color = TextMuted,
                                    fontSize = 12.sp,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(20.dp))
                                Button(
                                    onClick = { viewModel.setDriverOnline(true) },
                                    colors = ButtonDefaults.buttonColors(containerColor = PakGreen),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("go_online_fallback_btn")
                                ) {
                                    Text(if (lang == "en") "Go Online Now" else "ابھی آن لائن جائیں", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                } else {
                    val pendingRides = allRides.filter { it.status == "REQUESTED" }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        if (pendingRides.isEmpty()) {
                            Column(
                                modifier = Modifier.align(Alignment.Center),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Default.WifiTethering, "online", tint = NeonAccent, modifier = Modifier.size(52.dp))
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    if (lang == "en") "Online & Scanning Pakistan rides..." else "آن لائن ہیں! قریبی رائیڈز تلاش کر رہے ہیں...",
                                    color = TextMuted,
                                    fontSize = 12.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        } else {
                            Column(modifier = Modifier.fillMaxSize()) {
                                Text(
                                    if (lang == "en") "Available Dispatch Requests in Karachi/Lahore" else "دستیاب قریبی سواریاں",
                                    color = GoldBeige,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )

                                LazyColumn(
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    items(pendingRides) { r ->
                                        Card(
                                            colors = CardDefaults.cardColors(containerColor = CardSurfaceCharcoal),
                                            border = BorderStroke(1.dp, CardBorderGrey),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(modifier = Modifier.padding(12.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(r.riderName, color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                    Text("PKR ${r.negotiatedFare.toInt()}", color = NeonAccent, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                                }

                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text("From: ${r.pickup}", color = TextMuted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                Text("To: ${r.dropoff}", color = TextMuted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)

                                                Spacer(modifier = Modifier.height(8.dp))

                                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    Button(
                                                        onClick = { viewModel.driverAcceptRideDirectly(r) },
                                                        colors = ButtonDefaults.buttonColors(containerColor = PakGreen, contentColor = TextWhite),
                                                        modifier = Modifier.weight(1f).testTag("driver_accept_direct_${r.id}")
                                                    ) {
                                                        Text(if (lang == "en") "Accept Cash Bid" else "کیش ریٹ قبول کریں", fontSize = 12.sp)
                                                    }

                                                    // Counter fare bargaining bid
                                                    Button(
                                                        onClick = { viewModel.submitCustomCounterOffer(r.negotiatedFare + 50.0) },
                                                        colors = ButtonDefaults.buttonColors(containerColor = GoldBeige, contentColor = DeepCharcoalBg),
                                                        modifier = Modifier.weight(1f).testTag("driver_counter_bid_${r.id}")
                                                    ) {
                                                        Text("+50 PKR Counter", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Trip active simulation driving console for driver
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        if (activeRide?.status == "COMPLETED") {
                            // Automatically popup minimalist rating feedback interface right after driver completes the trip
                            SawaariDriverRatingPopup(viewModel, lang)
                        } else {
                            Icon(Icons.Default.Navigation, "nav", tint = NeonAccent, modifier = Modifier.size(48.dp))
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = if (lang == "en") "Active Dispatch Trip navigation" else "سفر کی لائیو نیویگیشن",
                                color = GoldBeige,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${activeRide?.pickup} ➔ ${activeRide?.dropoff}",
                                color = TextWhite,
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))

                            // Linear progress bar for simulation
                            val progress by viewModel.simulationProgress.collectAsState()
                            LinearProgressIndicator(
                                progress = { progress },
                                color = NeonAccent,
                                trackColor = CardBorderGrey,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(CircleShape)
                            )

                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = when {
                                    progress < 0.4f -> if (lang == "en") "Approaching customer pickup..." else "کسٹمر پک اپ مقام کی طرف جا رہے ہیں..."
                                    progress >= 1.0f -> if (lang == "en") "Arrived at destination drop-off!" else "سفر مکمل! کیش حاصل کریں"
                                    else -> if (lang == "en") "Driving safely to drop-off target..." else "منزل گیٹ کی طرف گاڑی چلائی جا رہی ہے..."
                                },
                                color = TextWhite,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Total due: PKR ${activeRide?.negotiatedFare?.toInt()}", color = GoldBeige, fontSize = 18.sp, fontWeight = FontWeight.Black)
                            
                            if (progress >= 1.0f) {
                                Spacer(modifier = Modifier.height(16.dp))
                                Button(
                                    onClick = { viewModel.driverCompleteRide(activeRide!!.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = PakGreen),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("driver_complete_ride_btn")
                                ) {
                                    Text(
                                        text = if (lang == "en") "Collect Cash & Fix Complete" else "کیش وصول کریں اور سفر مکمل کریں",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- ADMIN SYSTEM CONTROLS DASHBOARD ---
@Composable
fun SawaariAdminDashboard(viewModel: SawaariViewModel, lang: String) {
    val docs by viewModel.allDriverDocs.collectAsState()
    val configs by viewModel.rateConfigs.collectAsState()
    val complaints by viewModel.complaints.collectAsState()

    var activeTab by remember { mutableStateOf("PENDING_DOCS") }

    Column(modifier = Modifier.fillMaxSize()) {
        // Admin header tabs selection
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CardSurfaceCharcoal)
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            listOf(
                "PENDING_DOCS" to "Drivers",
                "FARE_SETTINGS" to "Tariff",
                "SYS_REPORTS" to "Complaints",
                "ANALYTICS" to "Charts",
                "SYSTEM_RESET" to "Reset App"
            ).forEach { (tabKey, label) ->
                val isSel = activeTab == tabKey
                TextButton(
                    onClick = { activeTab = tabKey },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = label,
                        color = if (isSel) GoldBeige else TextMuted,
                        fontSize = 11.sp,
                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Tab Screens Render
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            when (activeTab) {
                "PENDING_DOCS" -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Text(getLocalText("driver_verify", lang), color = GoldBeige, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(6.dp))

                        if (docs.none { it.docStatus == "PENDING" }) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(
                                    if (lang == "en") "No pending driver files for audit." else "تمام ڈرائیورز پہلے سے منظور شدہ ہیں۔",
                                    color = TextMuted,
                                    fontSize = 11.sp
                                )
                            }
                        } else {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(docs.filter { it.docStatus == "PENDING" }) { d ->
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = CardSurfaceCharcoal),
                                        border = BorderStroke(1.dp, CardBorderGrey),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text("Driver ID: ${d.driverId}", color = GoldBeige, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            Text("CNIC Ident: ${d.cnicNo}", color = TextWhite, fontSize = 12.sp)
                                            Text("License #: ${d.licenseNo}", color = TextWhite, fontSize = 12.sp)
                                            Text("Vehicle: ${d.vehicleModel} (${d.plateNumber})", color = TextWhite, fontSize = 12.sp)
                                            Text("Reg. Category: ${d.category}", color = NeonAccent, fontSize = 12.sp)

                                            Spacer(modifier = Modifier.height(10.dp))

                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Button(
                                                    onClick = { viewModel.approveDriver(d.driverId) },
                                                    colors = ButtonDefaults.buttonColors(containerColor = PakGreen),
                                                    modifier = Modifier.weight(1f).testTag("admin_approve_${d.driverId}")
                                                ) {
                                                    Text(if (lang == "en") "Approve" else "منظور کریں", fontSize = 11.sp)
                                                }

                                                Button(
                                                    onClick = { viewModel.rejectDriver(d.driverId, "CNIC Image blurry") },
                                                    colors = ButtonDefaults.buttonColors(containerColor = AlertRed),
                                                    modifier = Modifier.weight(1f).testTag("admin_reject_${d.driverId}")
                                                ) {
                                                    Text(if (lang == "en") "Reject" else "مسترد", fontSize = 11.sp)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                "FARE_SETTINGS" -> {
                    // Admin rates setup configuration editor
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(getLocalText("set_fares", lang), color = GoldBeige, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(12.dp))

                        configs.forEach { config ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = CardSurfaceCharcoal),
                                border = BorderStroke(1.dp, CardBorderGrey),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "Category: ${config.category}",
                                        color = GoldBeige,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))

                                    // Dynamic rate edits sliders/text representation
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Base Fare: PKR ${config.baseFare.toInt()}", color = TextWhite, fontSize = 11.sp)
                                        Text("Per KM: PKR ${config.perKmRate.toInt()}", color = TextWhite, fontSize = 11.sp)
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Per Min: PKR ${config.perMinRate.toInt()}", color = TextWhite, fontSize = 11.sp)
                                        Text("Min Fare: PKR ${config.minimumFare.toInt()}", color = TextWhite, fontSize = 11.sp)
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    // Rate bump action buttons
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        OutlinedButton(
                                            onClick = {
                                                viewModel.updateRateConfig(
                                                    category = config.category,
                                                    base = config.baseFare + 10.0,
                                                    perKm = config.perKmRate + 1.0,
                                                    perMin = config.perMinRate,
                                                    minFare = config.minimumFare + 20.0,
                                                    surge = config.surgeMultiplier
                                                )
                                            },
                                            border = BorderStroke(1.dp, CardBorderGrey),
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldBeige),
                                            shape = RoundedCornerShape(4.dp),
                                            modifier = Modifier.weight(1f).height(32.dp).testTag("bump_rate_${config.category}")
                                        ) {
                                            Text("+Bump rates 5%", fontSize = 9.sp)
                                        }

                                        OutlinedButton(
                                            onClick = {
                                                viewModel.updateRateConfig(
                                                    category = config.category,
                                                    base = max(10.0, config.baseFare - 10.0),
                                                    perKm = max(2.0, config.perKmRate - 1.0),
                                                    perMin = config.perMinRate,
                                                    minFare = max(10.0, config.minimumFare - 20.0),
                                                    surge = config.surgeMultiplier
                                                )
                                            },
                                            border = BorderStroke(1.dp, CardBorderGrey),
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = AlertRed),
                                            shape = RoundedCornerShape(4.dp),
                                            modifier = Modifier.weight(1f).height(32.dp)
                                        ) {
                                            Text("-Decrease rates", fontSize = 9.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                "SYS_REPORTS" -> {
                    // Customer complaints / disputes board
                    Column(modifier = Modifier.fillMaxSize()) {
                        Text(getLocalText("disputes", lang), color = GoldBeige, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(10.dp))

                        if (complaints.isEmpty()) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(
                                    if (lang == "en") "Zero dispute logs reported." else "کوئی شکایات موجود نہیں ہیں۔",
                                    color = TextMuted,
                                    fontSize = 11.sp
                                )
                            }
                        } else {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(complaints) { comp ->
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = CardSurfaceCharcoal),
                                        border = BorderStroke(1.dp, CardBorderGrey),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                Text("ID: ${comp.id}", color = GoldBeige, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                                Text(
                                                    text = comp.status,
                                                    color = if (comp.status == "OPEN") AlertRed else NeonAccent,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            Text("Reporter: ${comp.reporterName}", color = TextWhite, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                            Text("Desc: ${comp.description}", color = TextMuted, fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp))

                                            if (comp.status == "OPEN") {
                                                Spacer(modifier = Modifier.height(8.dp))
                                                Button(
                                                    onClick = { viewModel.resolveDispute(comp.id) },
                                                    colors = ButtonDefaults.buttonColors(containerColor = PakGreen),
                                                    modifier = Modifier.height(32.dp).testTag("resolve_complaint_${comp.id}")
                                                ) {
                                                    Text(if (lang == "en") "Resolve & Refund Sawaar" else "شکایت حل کریں اور ریفنڈ کریں", fontSize = 10.sp)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                "ANALYTICS" -> {
                    // Visual graphics/charts render using custom compose DrawScope canvas
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(getLocalText("analytics", lang), color = GoldBeige, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(if (lang == "en") "Weekly ride volume metrics" else "ہفتہ وار رائیڈز اینالیٹکس رپورٹ", color = TextMuted, fontSize = 11.sp)
                        Spacer(modifier = Modifier.height(16.dp))

                        CustomAnalyticsBarChart()

                        Spacer(modifier = Modifier.height(16.dp))

                        // Numeric Metrics Grid
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = CardSurfaceCharcoal),
                                border = BorderStroke(1.dp, CardBorderGrey),
                                modifier = Modifier.weight(1f).padding(vertical = 4.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("Active Sawaars", color = TextMuted, fontSize = 9.sp)
                                    Text("12.4K", color = GoldBeige, fontSize = 18.sp, fontWeight = FontWeight.Black)
                                }
                            }

                            Card(
                                colors = CardDefaults.cardColors(containerColor = CardSurfaceCharcoal),
                                border = BorderStroke(1.dp, CardBorderGrey),
                                modifier = Modifier.weight(1f).padding(vertical = 4.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("Est. Revenue", color = TextMuted, fontSize = 9.sp)
                                    Text("PKR 8.2M", color = NeonAccent, fontSize = 18.sp, fontWeight = FontWeight.Black)
                                }
                            }
                        }
                    }
                }
                "SYSTEM_RESET" -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (lang == "en") "Clean Wipe & Refresh App State" else "ڈیٹا بیس صاف کریں اور تازہ کریں",
                            color = GoldBeige,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Card(
                            colors = CardDefaults.cardColors(containerColor = CardSurfaceCharcoal),
                            border = BorderStroke(1.dp, CardBorderGrey),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = if (lang == "en") {
                                        "Warning: This action will completely purge all active rides, completed history logs, chats, complaints, driver verifications, and custom rates from your local Room Database. It resets the Sawaari application to its seed state so you can test it freshly."
                                    } else {
                                        "انتباہ: یہ عمل مقامی ڈیٹا بیس سے تمام فعال رائیڈز، پرانی معلومات، پیغامات، شکایات اور ڈرائیورز کی معلومات حذف کر دے گا۔ یہ رائیڈ ہیلنگ سیٹ اپ کو مکمل طور پر ری سیٹ کرے گا۔"
                                    },
                                    color = AlertRed,
                                    fontSize = 12.sp,
                                    lineHeight = 18.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        var resetStatusMessage by remember { mutableStateOf("") }
                        var isResetting by remember { mutableStateOf(false) }
                        val resetScope = rememberCoroutineScope()

                        if (isResetting) {
                            CircularProgressIndicator(color = GoldBeige, modifier = Modifier.size(36.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Purging Local SQLite Data...", color = TextMuted, fontSize = 12.sp)
                        } else {
                            Button(
                                onClick = {
                                    isResetting = true
                                    resetScope.launch {
                                        delay(1500) // Aesthetic delay for real operation feedback
                                        viewModel.wipeAndRefreshAppState {
                                            isResetting = false
                                            resetStatusMessage = if (lang == "en") {
                                                "Database wiped & re-seeded successfully!"
                                            } else {
                                                "ڈیٹا بیس کامیابی سے ری سیٹ کر دیا گیا!"
                                            }
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = AlertRed),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("admin_reset_data_btn")
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, tint = Color.White)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (lang == "en") "Reset Sawaari App (Fresh DB Now)" else "سیٹ اپ ری سیٹ کریں اور صاف ڈیٹا حاصل کریں",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }

                        if (resetStatusMessage.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Card(
                                colors = CardDefaults.cardColors(containerColor = PakGreen.copy(alpha = 0.2f)),
                                border = BorderStroke(1.dp, PakGreen),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = resetStatusMessage,
                                    color = NeonAccent,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- COMPOSE CANVAS ANALYTICS BAR CHART ---
@Composable
fun CustomAnalyticsBarChart() {
    val barValues = listOf(140f, 290f, 210f, 380f, 440f, 310f, 500f) // Simulated numbers
    val barDays = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

    val borderCol = CardBorderGrey
    val bgCol = DeepCharcoalBg
    val goldBeigeCol = GoldBeige
    val pakGreenCol = PakGreen

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .border(1.dp, borderCol, RoundedCornerShape(8.dp))
            .background(bgCol)
            .padding(12.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val canvasWidth = size.width
            val canvasHeight = size.height
            val barCount = barValues.size
            val spacing = 20f
            val totalSpacing = (barCount - 1) * spacing
            val barWidth = (canvasWidth - totalSpacing) / barCount
            val maxVal = 550f

            // Baseline coordinates
            drawLine(
                color = borderCol,
                start = Offset(0f, canvasHeight - 20f),
                end = Offset(canvasWidth, canvasHeight - 20f),
                strokeWidth = 2f
            )

            for (i in 0 until barCount) {
                val value = barValues[i]
                val pct = value / maxVal
                val height = (canvasHeight - 40f) * pct
                val left = i * (barWidth + spacing)
                val top = canvasHeight - 25f - height

                // Draw Bar
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(goldBeigeCol, pakGreenCol)
                    ),
                    topLeft = Offset(left, top),
                    size = Size(barWidth, height)
                )
            }
        }

        // Days Labels row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(top = 160.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            barDays.forEach { day ->
                Text(day, color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(24.dp), textAlign = TextAlign.Center)
            }
        }
    }
}

// --- SIMULATED GPS AUTO-SCALING MAP CANVAS & LIVE GOOGLE MAPS HYBRID ---
@Composable
fun SimulatedMapCanvas(viewModel: SawaariViewModel, modifier: Modifier = Modifier) {
    val pickup by viewModel.pickupLandmark.collectAsState()
    val dropoff by viewModel.dropoffLandmark.collectAsState()
    val driverLat by viewModel.simulatedDriverLat.collectAsState()
    val driverLng by viewModel.simulatedDriverLng.collectAsState()
    val progress by viewModel.simulationProgress.collectAsState()
    val ride by viewModel.activeRide.collectAsState()

    var useRealGoogleMap by remember { mutableStateOf(false) }

    val borderCol = CardBorderGrey
    val bgCol = DeepCharcoalBg
    val pakGreenCol = PakGreen
    val goldBeigeCol = GoldBeige
    val neonAccentCol = NeonAccent
    val alertRedCol = AlertRed

    Box(
        modifier = modifier
            .border(1.dp, borderCol, RoundedCornerShape(8.dp))
            .background(bgCol)
    ) {
        if (useRealGoogleMap) {
            // Live Google Map display
            val centerLat = (pickup.lat + dropoff.lat) / 2
            val centerLng = (pickup.lng + dropoff.lng) / 2
            val centerLatLng = LatLng(centerLat, centerLng)

            val cameraPositionState = rememberCameraPositionState {
                position = CameraPosition.fromLatLngZoom(centerLatLng, 12f)
            }

            // Smooth camera auto adjustment when locations update
            LaunchedEffect(pickup, dropoff) {
                cameraPositionState.position = CameraPosition.fromLatLngZoom(centerLatLng, 12f)
            }

            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState
            ) {
                // Pickup Pin
                Marker(
                    state = MarkerState(position = LatLng(pickup.lat, pickup.lng)),
                    title = "Pickup: ${pickup.name}",
                    snippet = pickup.description
                )

                // Dropoff Pin
                Marker(
                    state = MarkerState(position = LatLng(dropoff.lat, dropoff.lng)),
                    title = "Drop-off: ${dropoff.name}",
                    snippet = dropoff.description
                )

                // Active Live Driver Icon Marker!
                if (ride != null) {
                    Marker(
                        state = MarkerState(position = LatLng(driverLat, driverLng)),
                        title = "Driver: ${ride!!.driverName ?: "Sawaari Captain"}",
                        snippet = "Live Tracker (ETA: ${max(1, ride!!.duration - (progress * ride!!.duration).toInt())} mins)"
                    )

                    // Path trajectory
                    Polyline(
                        points = listOf(
                            LatLng(pickup.lat, pickup.lng),
                            LatLng(driverLat, driverLng),
                            LatLng(dropoff.lat, dropoff.lng)
                        ),
                        color = PakGreen,
                        width = 10f
                    )
                } else {
                    // Regular expected route line
                    Polyline(
                        points = listOf(
                            LatLng(pickup.lat, pickup.lng),
                            LatLng(dropoff.lat, dropoff.lng)
                        ),
                        color = PakGreen.copy(alpha = 0.7f),
                        width = 6f
                    )
                }
            }
        } else {
            // High-Performance procedural Pakistan Sat-GPS canvas
            Canvas(
                modifier = Modifier.fillMaxSize()
            ) {
                val width = size.width
                val height = size.height

                val lats = listOf(pickup.lat, dropoff.lat, driverLat)
                val lngs = listOf(pickup.lng, dropoff.lng, driverLng)
                val minLat = lats.minOrNull() ?: 24.0
                val maxLat = lats.maxOrNull() ?: 25.0
                val minLng = lngs.minOrNull() ?: 67.0
                val maxLng = lngs.maxOrNull() ?: 68.0

                val extraPadLat = (maxLat - minLat).coerceAtLeast(0.005) * 0.3
                val extraPadLng = (maxLng - minLng).coerceAtLeast(0.005) * 0.3

                val latSpan = (maxLat + extraPadLat) - (minLat - extraPadLat)
                val lngSpan = (maxLng + extraPadLng) - (minLng - extraPadLng)

                fun mapCoord(lat: Double, lng: Double): Offset {
                    val x = ((lng - (minLng - extraPadLng)) / lngSpan) * width
                    val y = (1.0 - ((lat - (minLat - extraPadLat)) / latSpan)) * height
                    return Offset(x.toFloat(), y.toFloat())
                }

                val pickupLoc = mapCoord(pickup.lat, pickup.lng)
                val dropoffLoc = mapCoord(dropoff.lat, dropoff.lng)
                val driverLoc = mapCoord(driverLat, driverLng)

                // Draw Map Grid Aesthetics
                for (yGrid in 0..10) {
                    val yVal = (height / 10f) * yGrid
                    drawLine(
                        color = borderCol.copy(alpha = 0.15f),
                        start = Offset(0f, yVal),
                        end = Offset(width, yVal),
                        strokeWidth = 1f
                    )
                }
                for (xGrid in 0..10) {
                    val xVal = (width / 10f) * xGrid
                    drawLine(
                        color = borderCol.copy(alpha = 0.15f),
                        start = Offset(xVal, 0f),
                        end = Offset(xVal, height),
                        strokeWidth = 1f
                    )
                }

                // Draw Simulated roads/paths (for aesthetic visual weight)
                drawCircle(
                    color = pakGreenCol.copy(alpha = 0.05f),
                    center = pickupLoc,
                    radius = 120f
                )
                drawCircle(
                    color = goldBeigeCol.copy(alpha = 0.05f),
                    center = dropoffLoc,
                    radius = 120f
                )

                // Draw linking road
                drawLine(
                    color = pakGreenCol.copy(alpha = 0.4f),
                    start = pickupLoc,
                    end = dropoffLoc,
                    strokeWidth = 6f,
                    cap = StrokeCap.Round
                )

                // Secondary glowing neon tracks
                drawLine(
                    color = goldBeigeCol.copy(alpha = 0.6f),
                    start = pickupLoc,
                    end = dropoffLoc,
                    strokeWidth = 2f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 15f), 0f)
                )

                // Draw Pickup Pin
                drawCircle(
                    color = neonAccentCol,
                    center = pickupLoc,
                    radius = 10f
                )
                drawCircle(
                    color = neonAccentCol.copy(alpha = 0.25f),
                    center = pickupLoc,
                    radius = 22f,
                    style = Stroke(width = 2f)
                )

                // Draw Dropoff Pin
                drawCircle(
                    color = alertRedCol,
                    center = dropoffLoc,
                    radius = 10f
                )
                drawCircle(
                    color = alertRedCol.copy(alpha = 0.25f),
                    center = dropoffLoc,
                    radius = 22f,
                    style = Stroke(width = 2f)
                )

                // Draw Animated vehicle dot representation if ride is active or CONFIRMED
                if (ride != null) {
                    drawCircle(
                        color = goldBeigeCol,
                        center = driverLoc,
                        radius = 12f
                    )
                    drawCircle(
                        color = Color.White,
                        center = driverLoc,
                        radius = 7f
                    )
                }
            }
        }

        // --- MAP CONTROLLER / TOGGLE HUD OVERLAY ---
        Row(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(10.dp)
                .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                .border(1.dp, CardBorderGrey.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                .padding(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Live Google Map",
                color = if (useRealGoogleMap) PakGreenLight else Color.Gray,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { useRealGoogleMap = true }
                    .padding(horizontal = 8.dp, vertical = 5.dp)
            )

            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(12.dp)
                    .background(Color.Gray.copy(alpha = 0.5f))
            )

            Text(
                text = "Vector HUD",
                color = if (!useRealGoogleMap) PakGreenLight else Color.Gray,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { useRealGoogleMap = false }
                    .padding(horizontal = 8.dp, vertical = 5.dp)
            )
        }

        // Live alert/warning overlay if Google Map selected but API Key is empty/placeholder
        if (useRealGoogleMap && (BuildConfig.MAPS_API_KEY.isEmpty() || BuildConfig.MAPS_API_KEY.contains("PLACEHOLDER") || BuildConfig.MAPS_API_KEY.contains("KEY"))) {
            Card(
                colors = CardDefaults.cardColors(containerColor = AlertRed.copy(alpha = 0.85f)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 50.dp)
                    .padding(horizontal = 14.dp)
                    .fillMaxWidth()
            ) {
                Text(
                    text = "Demo Mode: Sawaari procedural simulator active because Google Maps API Key is not set. Setup MAPS_API_KEY inside AI Studio Secrets Panel for real-world live rendering!",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(8.dp),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

// --- SOS PANIC EMERGENCY MODAL DIALOG ---
@Composable
fun SawaariSOSDialog(viewModel: SawaariViewModel, lang: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.85f))
            .clickable(enabled = false, onClick = {})
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = CardSurfaceCharcoal),
            border = BorderStroke(2.dp, AlertRed),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Pulse Animation on SOS icon
                val infiniteTransition = rememberInfiniteTransition(label = "pulse")
                val sizePulse by infiniteTransition.animateFloat(
                    initialValue = 48f,
                    targetValue = 68f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(1000, easing = LinearEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "pulseSize"
                )

                Box(
                    modifier = Modifier
                        .height(80.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Alert",
                        tint = AlertRed,
                        modifier = Modifier.size(sizePulse.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = getLocalText("sos_activated", lang),
                    color = AlertRed,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = getLocalText("sos_sub", lang),
                    color = TextWhite,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { viewModel.dismissSOS() },
                    colors = ButtonDefaults.buttonColors(containerColor = PakGreen)
                ) {
                    Text(if (lang == "en") "Cancel / I am Safe" else "منسوخ کریں / میں محفوظ ہوں", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// --- STAR RATING REVIEW POPUP OVERLAY ---
@Composable
fun SawaariRatingPopup(viewModel: SawaariViewModel, lang: String) {
    var ratingStars by remember { mutableStateOf(5) }
    var complaintText by remember { mutableStateOf("") }
    var reportedDispute by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.5f)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = CardSurfaceCharcoal),
            border = BorderStroke(1.dp, CardBorderGrey),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(getLocalText("rating_title", lang), color = GoldBeige, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))

                // Star row selection
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (i in 1..5) {
                        IconButton(onClick = { ratingStars = i }, modifier = Modifier.size(36.dp)) {
                            Icon(
                                imageVector = if (i <= ratingStars) Icons.Filled.Star else Icons.Outlined.Star,
                                contentDescription = "star",
                                tint = GoldBeige,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Dispute / Complaint Logger
                Text(
                    text = if (lang == "en") "Have any complaints? File a dispute with admin:" else "شکایت درج کریں (آپشنل):",
                    color = TextMuted,
                    fontSize = 10.sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = complaintText,
                    onValueChange = { complaintText = it },
                    placeholder = { Text(if (lang == "en") "e.g., Driver charged extra cash, missed route" else "کیا شکایت ہے؟ لکھیں...") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldBeige,
                        unfocusedBorderColor = CardBorderGrey
                    ),
                    textStyle = LocalTextStyle.current.copy(fontSize = 11.sp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                )

                if (complaintText.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Button(
                        onClick = {
                            viewModel.addDisputeComplaint("ACTIVE_RIDE", complaintText)
                            reportedDispute = true
                            complaintText = ""
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AlertRed),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Text(if (lang == "en") "File Official Dispute" else "شکایت جمع کروائیں", fontSize = 10.sp)
                    }

                    if (reportedDispute) {
                        Text("Dispute filed securely.", color = AlertRed, fontSize = 10.sp)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { viewModel.submitRiderRating(ratingStars.toFloat()) },
                    colors = ButtonDefaults.buttonColors(containerColor = PakGreen),
                    modifier = Modifier.fillMaxWidth().testTag("rating_submit_btn")
                ) {
                    Text(if (lang == "en") "Submit & Exit" else "جمع کروائیں اور بند کریں", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// --- SHARED SKELETON LOADER ANIMATION ---
@Composable
fun SkeletonBox(
    modifier: Modifier = Modifier,
    shape: CornerSize = CornerSize(8.dp)
) {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val alpha by transition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(shape))
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = alpha))
    )
}

// --- MINIMAL DESIGN USER PROFILE SETUP SCREEN ---
@Composable
fun SawaariUserProfileScreen(
    viewModel: SawaariViewModel,
    onDismiss: () -> Unit,
    lang: String
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val user = currentUser ?: return

    var nameInput by remember { mutableStateOf(user.name) }
    var homeInput by remember { mutableStateOf(user.homeLocation) }
    var workInput by remember { mutableStateOf(user.workLocation) }
    var selectedPhoto by remember { mutableStateOf(user.profilePhoto) }
    var uploadSuccessMessage by remember { mutableStateOf("") }
    var isUploading by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    // Predefined beautiful avatars for options
    val avatars = listOf(
        "https://images.unsplash.com/photo-1544005313-94ddf0286df2?q=80&w=150", 
        "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?q=80&w=150", 
        "https://images.unsplash.com/photo-1494790108377-be9c29b29330?q=80&w=150", 
        "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?q=80&w=150"  
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Title header
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("profile_back_btn")
            ) {
                Icon(Icons.Default.ArrowBack, "Back", tint = GoldBeige)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = if (lang == "en") "My Sawaari Profile" else "میرا پروفائل سیٹ اپ",
                color = GoldBeige,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // Active Profile Photo display card
        Card(
            colors = CardDefaults.cardColors(containerColor = DeepCharcoalBg),
            border = BorderStroke(1.2.dp, CardBorderGrey),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.padding(bottom = 24.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Large Avatar with Coil-like fallback or local circle
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .clip(CircleShape)
                        .background(PakGreen)
                        .border(2.dp, GoldBeige, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (selectedPhoto.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Brush.radialGradient(listOf(PakGreenLight, PakGreen))),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = nameInput.take(1).uppercase(),
                                color = GoldBeige,
                                fontSize = 36.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        Icon(Icons.Default.Person, "p", tint = GoldBeige, modifier = Modifier.size(48.dp))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Predefined Selector circles
                Text(
                    text = if (lang == "en") "Choose Avatar" else "پروفائل تصویر منتخب کریں",
                    color = TextMuted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    avatars.forEachIndexed { idx, url ->
                        val active = selectedPhoto == url
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(if (active) GoldBeige else CardSurfaceCharcoal)
                                .clickable {
                                    selectedPhoto = url
                                    uploadSuccessMessage = ""
                                }
                                .padding(2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .background(PakGreen.copy(alpha = 0.5f + (idx * 0.1f))),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = (idx + 1).toString(),
                                    color = if (active) DeepCharcoalBg else TextWhite,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Mock Photo upload button
                if (isUploading) {
                    CircularProgressIndicator(color = GoldBeige, modifier = Modifier.size(20.dp))
                } else {
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                isUploading = true
                                uploadSuccessMessage = ""
                                delay(1200) // Aesthetic delay for simulating image compression and API post
                                isUploading = false
                                selectedPhoto = "https://images.unsplash.com/photo-custom"
                                uploadSuccessMessage = if (lang == "en") "Custom photo uploaded!" else "پروفایل فوٹو کامیابی سے اپلوڈ ہو گئی!"
                            }
                        },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldBeige),
                        border = BorderStroke(1.dp, GoldBeige),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("upload_photo_btn")
                    ) {
                        Icon(Icons.Default.PhotoCamera, "cam", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (lang == "en") "Upload Custom Photo" else "اپنی تصویر لگائیں",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (uploadSuccessMessage.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = uploadSuccessMessage, color = NeonAccent, fontSize = 11.sp)
                }
            }
        }

        // Details setup Card
        Card(
            colors = CardDefaults.cardColors(containerColor = CardSurfaceCharcoal),
            border = BorderStroke(1.dp, CardBorderGrey),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    text = if (lang == "en") "Preferences & Details" else "ترجیحات اور معلومات",
                    color = GoldBeige,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )

                // Name Input
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    label = { Text(if (lang == "en") "Full Name" else "پورا نام") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite,
                        focusedBorderColor = GoldBeige,
                        unfocusedBorderColor = CardBorderGrey,
                        focusedLabelColor = GoldBeige,
                        unfocusedLabelColor = TextMuted
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("profile_name_input")
                )

                // Phone display (disabled)
                OutlinedTextField(
                    value = user.phone,
                    onValueChange = {},
                    enabled = false,
                    label = { Text(if (lang == "en") "Verified Phone" else "تصدیق شدہ فون نمبر") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextMuted,
                        unfocusedTextColor = TextMuted,
                        disabledTextColor = TextMuted,
                        disabledBorderColor = CardBorderGrey.copy(alpha = 0.5f),
                        disabledLabelColor = TextMuted
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // Home location preference
                OutlinedTextField(
                    value = homeInput,
                    onValueChange = { homeInput = it },
                    label = { Text(if (lang == "en") "Home Location Address" else "گھر کا پتہ") },
                    leadingIcon = { Icon(Icons.Default.Home, null, tint = PakGreenLight) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite,
                        focusedBorderColor = GoldBeige,
                        unfocusedBorderColor = CardBorderGrey,
                        focusedLabelColor = GoldBeige,
                        unfocusedLabelColor = TextMuted
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("profile_home_input")
                )

                // Work location preference
                OutlinedTextField(
                    value = workInput,
                    onValueChange = { workInput = it },
                    label = { Text(if (lang == "en") "Work Location Address" else "دفتر کا پتہ") },
                    leadingIcon = { Icon(Icons.Default.Work, null, tint = AlertRed) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite,
                        focusedBorderColor = GoldBeige,
                        unfocusedBorderColor = CardBorderGrey,
                        focusedLabelColor = GoldBeige,
                        unfocusedLabelColor = TextMuted
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("profile_work_input")
                )
            }
        }

        // Action Save Button
        Button(
            onClick = {
                viewModel.updateUserProfile(
                    name = nameInput,
                    profilePhoto = selectedPhoto,
                    home = homeInput,
                    work = workInput
                )
                onDismiss()
            },
            colors = ButtonDefaults.buttonColors(containerColor = PakGreen, contentColor = TextWhite),
            border = BorderStroke(1.dp, GoldBeige),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("profile_save_btn")
        ) {
            Text(
                text = if (lang == "en") "Save & Continue" else "محفوظ کریں اور آگے بڑھیں",
                fontSize = 15.sp,
                fontWeight = FontWeight.Black
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = {
                viewModel.logoutUser()
                onDismiss()
            },
            colors = ButtonDefaults.outlinedButtonColors(contentColor = AlertRed),
            border = BorderStroke(1.2.dp, AlertRed),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("profile_logout_btn")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.ExitToApp,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (lang == "en") "Log Out from Account" else "اکاؤنٹ سے لاگ آؤٹ کریں",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// --- AUTOCOMPLETE LOCATION INPUT ---
@Composable
fun AutocompleteLocationInput(
    label: String,
    query: String,
    onQueryChange: (String) -> Unit,
    landmarkSelected: Landmark,
    onLandmarkSelected: (Landmark) -> Unit,
    landmarks: List<Landmark>,
    leadIcon: ImageVector,
    leadIconColor: Color,
    placeholder: String
) {
    var isFocused by remember { mutableStateOf(false) }
    
    Column(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            label = { Text(label) },
            placeholder = { Text(placeholder) },
            leadingIcon = { Icon(leadIcon, "loc", tint = leadIconColor) },
            trailingIcon = {
                if (query.isNotEmpty() && isFocused) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.Default.Clear, "clear", tint = TextMuted)
                    }
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = TextWhite,
                unfocusedTextColor = TextWhite,
                focusedBorderColor = GoldBeige,
                unfocusedBorderColor = CardBorderGrey,
                focusedLabelColor = GoldBeige,
                unfocusedLabelColor = TextMuted
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { isFocused = it.isFocused }
        )
        
        // Show filtered matches if focused and user is typing
        val filtered = remember(query) {
            if (query.isEmpty()) emptyList()
            else landmarks.filter { 
                it.name.contains(query, ignoreCase = true) || 
                it.description.contains(query, ignoreCase = true) 
            }
        }
        
        if (isFocused && filtered.isNotEmpty()) {
            Spacer(modifier = Modifier.height(4.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSurfaceCharcoal),
                border = BorderStroke(1.dp, CardBorderGrey),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 160.dp)
            ) {
                LazyColumn(modifier = Modifier.padding(4.dp)) {
                    items(filtered) { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onLandmarkSelected(item)
                                    onQueryChange(item.name)
                                    isFocused = false
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.LocationOn, "pin", tint = leadIconColor, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(item.name, color = TextWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text(item.description, color = TextMuted, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- RATE ESTIMATOR HELPER ---
fun getCategoryEstimate(category: String, distance: Double, duration: Int): Double {
    val (base, perKm, perMin, minFare) = when (category) {
        "BIKE" -> Quad(45.0, 15.0, 0.8, 80.0)
        "RICKSHAW" -> Quad(70.0, 22.0, 1.2, 120.0)
        "ECONOMY" -> Quad(120.0, 32.0, 1.8, 180.0)
        else -> Quad(180.0, 48.0, 2.5, 260.0) // COMFORT
    }
    val raw = base + (distance * perKm) + (duration * perMin)
    return max(raw, minFare)
}

data class Quad(val base: Double, val perKm: Double, val perMin: Double, val minFare: Double)

// --- SHARE TRIP DIALOG ---
@Composable
fun SawaariShareTripDialog(ride: RideEntity, onDismiss: () -> Unit, lang: String) {
    val context = LocalContext.current
    val secureUrl = "https://sawaari.pk/track/${ride.id}?t=${System.currentTimeMillis() / 1000 + 3600}"
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (lang == "en") "Share Live Journey" else "سفر کی لائیو لوکیشن",
                color = GoldBeige,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        },
        text = {
            Column {
                Text(
                    text = if (lang == "en") "Share your live vehicle tracking URL with family or friends. Valid for next 60 minutes." else "اپنی لائیو لوکیشن کا لنک دوستوں کے ساتھ شیئر کریں۔ یہ لنک 1 گھنٹے کے لیے فعال رہے گا۔",
                    color = TextWhite,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                
                OutlinedTextField(
                    value = secureUrl,
                    onValueChange = {},
                    readOnly = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite,
                        focusedBorderColor = GoldBeige,
                        unfocusedBorderColor = CardBorderGrey
                    ),
                    textStyle = TextStyle(fontSize = 11.sp, fontFamily = FontFamily.Monospace),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                )
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        Toast.makeText(context, "Location shared via WhatsApp!", Toast.LENGTH_SHORT).show()
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PakGreen),
                    modifier = Modifier.testTag("share_whatsapp_btn")
                ) {
                    Text(if (lang == "en") "WhatsApp" else "واٹس ایپ", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                
                Button(
                    onClick = {
                        Toast.makeText(context, "Location shared via SMS!", Toast.LENGTH_SHORT).show()
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldBeige, contentColor = DeepCharcoalBg),
                    modifier = Modifier.testTag("share_sms_btn")
                ) {
                    Text(if (lang == "en") "SMS" else "میسج", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (lang == "en") "Close" else "بند کریں", color = TextMuted)
            }
        },
        containerColor = CardSurfaceCharcoal
    )
}

// --- POST-RIDE FEEDBACK FOR DRIVER ---
@Composable
fun SawaariDriverRatingPopup(viewModel: SawaariViewModel, lang: String) {
    var stars by remember { mutableStateOf(5) }
    var comment by remember { mutableStateOf("") }
    
    Card(
        colors = CardDefaults.cardColors(containerColor = DeepCharcoalBg),
        border = BorderStroke(1.dp, CardBorderGrey),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (lang == "en") "How was your rider?" else "سوار کیسا رہا؟",
                color = GoldBeige,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (lang == "en") "Your rating helps Sawaari keep Pakistan rides safe." else "آپ کی رائے سواری سروس کو محفوظ بنانے میں مدد کرتی ہے۔",
                color = TextMuted,
                fontSize = 10.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 2.dp, bottom = 12.dp)
            )
            
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (i in 1..5) {
                    IconButton(
                        onClick = { stars = i },
                        modifier = Modifier.size(36.dp).testTag("driver_star_$i")
                    ) {
                        Icon(
                            imageVector = if (i <= stars) Icons.Filled.Star else Icons.Outlined.Star,
                            contentDescription = "Star",
                            tint = GoldBeige,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = comment,
                onValueChange = { comment = it },
                placeholder = { Text(if (lang == "en") "Add brief rider review comments (e.g. friendly)..." else "سوار کے بارے میں کوئی تبصرہ لکھیں...", fontSize = 11.sp) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GoldBeige,
                    unfocusedBorderColor = CardBorderGrey,
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite
                ),
                maxLines = 2,
                modifier = Modifier.fillMaxWidth().height(68.dp).testTag("driver_feedback_comment_input")
            )
            
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = { viewModel.submitRiderRating(stars.toFloat()) },
                colors = ButtonDefaults.buttonColors(containerColor = PakGreen),
                modifier = Modifier.fillMaxWidth().height(44.dp).testTag("driver_feedback_submit_btn")
            ) {
                Text(if (lang == "en") "Submit & Exit" else "رائے جمع کریں اور بند کریں", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
    }
}
