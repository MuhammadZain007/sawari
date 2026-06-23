package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

// --- Room Entities ---

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val name: String,
    val phone: String,
    val email: String,
    val role: String, // "RIDER", "DRIVER", "ADMIN"
    val walletBalance: Double = 500.0,
    val rating: Float = 4.8f,
    val homeLocation: String = "Clifton Sea View, Karachi",
    val workLocation: String = "I.I. Chundrigar Road, Karachi",
    val profilePhoto: String = ""
)

@Entity(tableName = "driver_docs")
data class DriverDocEntity(
    @PrimaryKey val driverId: String,
    val cnicNo: String,
    val licenseNo: String,
    val vehicleModel: String,
    val plateNumber: String,
    val category: String, // "BIKE", "RICKSHAW", "ECONOMY", "COMFORT"
    val docStatus: String, // "PENDING", "APPROVED", "REJECTED"
    val rejectionReason: String = ""
)

@Entity(tableName = "rides")
data class RideEntity(
    @PrimaryKey val id: String,
    val riderId: String,
    val riderName: String,
    val driverId: String?,
    val driverName: String?,
    val pickup: String,
    val dropoff: String,
    val distance: Double,
    val duration: Int,
    val calculatedFare: Double,
    val negotiatedFare: Double,
    val status: String, // "REQUESTED", "BARGAINING", "CONFIRMED", "ON_WAY", "STARTED", "COMPLETED", "CANCELLED"
    val category: String,
    val paymentMethod: String, // "CASH", "JAZZCASH", "EASYPAISA", "CARD"
    val paymentStatus: String // "PENDING", "PAID", "REFUNDED"
)

@Entity(tableName = "ride_offers")
data class RideOfferEntity(
    @PrimaryKey val id: String,
    val rideId: String,
    val driverId: String,
    val driverName: String,
    val driverRating: Float,
    val amount: Double,
    val status: String // "PENDING", "REJECTED", "ACCEPTED"
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val rideId: String,
    val sender: String, // "RIDER", "DRIVER"
    val text: String,
    val timestamp: Long
)

@Entity(tableName = "rate_configs")
data class RateConfigEntity(
    @PrimaryKey val category: String,
    val baseFare: Double,
    val perKmRate: Double,
    val perMinRate: Double,
    val minimumFare: Double,
    val surgeMultiplier: Double = 1.0
)

@Entity(tableName = "complaints")
data class ComplaintEntity(
    @PrimaryKey val id: String,
    val rideId : String,
    val reporterName: String,
    val description: String,
    val status: String // "OPEN", "RESOLVED"
)


// --- Room DAO ---

@Dao
interface SawaariDao {
    // Users
    @Query("SELECT * FROM users WHERE id = :userId")
    suspend fun getUser(userId: String): UserEntity?

    @Query("SELECT * FROM users WHERE phone = :phone LIMIT 1")
    suspend fun getUserByPhone(phone: String): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Query("SELECT * FROM users WHERE role = :role")
    fun getUsersByRoleFlow(role: String): Flow<List<UserEntity>>

    // Driver Docs
    @Query("SELECT * FROM driver_docs")
    fun getAllDriverDocsFlow(): Flow<List<DriverDocEntity>>

    @Query("SELECT * FROM driver_docs WHERE driverId = :driverId")
    suspend fun getDriverDocs(driverId: String): DriverDocEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDriverDocs(docs: DriverDocEntity)

    @Query("UPDATE driver_docs SET docStatus = :status, rejectionReason = :reason WHERE driverId = :driverId")
    suspend fun updateDriverDocStatus(driverId: String, status: String, reason: String)

    // Rides
    @Query("SELECT * FROM rides ORDER BY id DESC")
    fun getAllRidesFlow(): Flow<List<RideEntity>>

    @Query("SELECT * FROM rides WHERE id = :rideId")
    suspend fun getRide(rideId: String): RideEntity?

    @Query("SELECT * FROM rides WHERE riderId = :riderId ORDER BY id DESC")
    fun getRidesForRider(riderId: String): Flow<List<RideEntity>>

    @Query("SELECT * FROM rides WHERE driverId = :driverId ORDER BY id DESC")
    fun getRidesForDriver(driverId: String): Flow<List<RideEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRide(ride: RideEntity)

    @Query("UPDATE rides SET status = :status WHERE id = :rideId")
    suspend fun updateRideStatus(rideId: String, status: String)

    @Query("UPDATE rides SET driverId = :driverId, driverName = :driverName, negotiatedFare = :fare, status = :status WHERE id = :rideId")
    suspend fun acceptRideBid(rideId: String, driverId: String, driverName: String, fare: Double, status: String)

    @Query("UPDATE rides SET paymentStatus = :payStatus WHERE id = :rideId")
    suspend fun updateRidePaymentStatus(rideId: String, payStatus: String)

    // Ride Offers (Bargaining)
    @Query("SELECT * FROM ride_offers WHERE rideId = :rideId AND status = 'PENDING'")
    fun getOffersForRide(rideId: String): Flow<List<RideOfferEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOffer(offer: RideOfferEntity)

    @Query("UPDATE ride_offers SET status = :status WHERE id = :offerId")
    suspend fun updateOfferStatus(offerId: String, status: String)

    @Query("UPDATE ride_offers SET status = 'REJECTED' WHERE rideId = :rideId AND id != :acceptedOfferId")
    suspend fun rejectAllOtherOffers(rideId: String, acceptedOfferId: String)

    // Chats
    @Query("SELECT * FROM messages WHERE rideId = :rideId ORDER BY timestamp ASC")
    fun getMessagesForRide(rideId: String): Flow<List<MessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity)

    // Rate Configs
    @Query("SELECT * FROM rate_configs")
    fun getRateConfigsFlow(): Flow<List<RateConfigEntity>>

    @Query("SELECT * FROM rate_configs WHERE category = :category")
    suspend fun getRateConfig(category: String): RateConfigEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRateConfig(config: RateConfigEntity)

    // Complaints
    @Query("SELECT * FROM complaints")
    fun getComplaintsFlow(): Flow<List<ComplaintEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComplaint(complaint: ComplaintEntity)

    @Query("UPDATE complaints SET status = :status WHERE id = :id")
    suspend fun updateComplaintStatus(id: String, status: String)

    // --- Clean App Deletions ---
    @Query("DELETE FROM users")
    suspend fun clearUsers()

    @Query("DELETE FROM driver_docs")
    suspend fun clearDriverDocs()

    @Query("DELETE FROM rides")
    suspend fun clearRides()

    @Query("DELETE FROM ride_offers")
    suspend fun clearRideOffers()

    @Query("DELETE FROM messages")
    suspend fun clearMessages()

    @Query("DELETE FROM rate_configs")
    suspend fun clearRateConfigs()

    @Query("DELETE FROM complaints")
    suspend fun clearComplaints()
}


// --- Room Database ---

@Database(
    entities = [
        UserEntity::class,
        DriverDocEntity::class,
        RideEntity::class,
        RideOfferEntity::class,
        MessageEntity::class,
        RateConfigEntity::class,
        ComplaintEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class SawaariDatabase : RoomDatabase() {
    abstract fun dao(): SawaariDao

    companion object {
        @Volatile
        private var INSTANCE: SawaariDatabase? = null

        fun getDatabase(context: Context): SawaariDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SawaariDatabase::class.java,
                    "sawaari_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
