package com.example.data

import android.content.Context
import androidx.room.*
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

// ==========================================
// 1. Entities
// ==========================================

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String, // e.g., "brand_1", "creator_1"
    val name: String,
    val username: String,
    val avatarUrl: String,
    val role: String, // "BRAND" or "CREATOR"
    val niche: String, // e.g., "Tech & Gadgets", "Fashion & Lifestyle", "Gaming", "Health & Wellness"
    val rate: Double, // Rate per post/campaign
    val followersCount: Int,
    val bio: String,
    val socialPlatform: String // "Instagram", "YouTube", "TikTok", "Twitch", "N/A" (for brand)
)

@Entity(tableName = "campaigns")
data class CampaignEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val brandId: String,
    val brandName: String,
    val brandAvatar: String,
    val title: String,
    val description: String,
    val niche: String,
    val budget: Double,
    val deliverables: String, // Comma separated or simple list
    val status: String, // "OPEN", "IN_NEGOTIATION", "ACTIVE", "COMPLETED"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "agreements")
data class AgreementEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val campaignId: Int,
    val campaignTitle: String,
    val brandId: String,
    val brandName: String,
    val creatorId: String,
    val creatorName: String,
    val terms: String,
    val agreedRate: Double,
    val isSignedByBrand: Boolean,
    val isSignedByCreator: Boolean,
    val signatureBrand: String,
    val signatureCreator: String,
    val escrowStatus: String, // "UNPAID", "ESCROWED", "RELEASED"
    val status: String, // "PENDING", "ACTIVE", "COMPLETED"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val senderId: String,
    val receiverId: String,
    val campaignId: Int, // Context link
    val encryptedContent: String, // Simulating AES-256 ciphertext
    val isEncrypted: Boolean = true,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "performance_metrics")
data class PerformanceMetricEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val campaignId: Int,
    val creatorId: String,
    val views: Int,
    val clicks: Int,
    val conversions: Int,
    val engagementRate: Double, // e.g., 4.5 (%)
    val spent: Double,
    val revenue: Double, // Earning for creator / sales for brand
    val timestamp: Long = System.currentTimeMillis()
)

// ==========================================
// 2. DAO Interface
// ==========================================

@Dao
interface CollabXDao {
    // Users
    @Query("SELECT * FROM users")
    fun getAllUsersFlow(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE role = :role")
    fun getUsersByRoleFlow(role: String): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    fun getUserByIdFlow(id: String): Flow<UserEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    // Campaigns
    @Query("SELECT * FROM campaigns ORDER BY timestamp DESC")
    fun getAllCampaignsFlow(): Flow<List<CampaignEntity>>

    @Query("SELECT * FROM campaigns WHERE brandId = :brandId ORDER BY timestamp DESC")
    fun getCampaignsByBrandFlow(brandId: String): Flow<List<CampaignEntity>>

    @Query("SELECT * FROM campaigns WHERE id = :id LIMIT 1")
    suspend fun getCampaignById(id: Int): CampaignEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCampaign(campaign: CampaignEntity): Long

    @Update
    suspend fun updateCampaign(campaign: CampaignEntity)

    // Agreements
    @Query("SELECT * FROM agreements ORDER BY timestamp DESC")
    fun getAllAgreementsFlow(): Flow<List<AgreementEntity>>

    @Query("SELECT * FROM agreements WHERE brandId = :brandId OR creatorId = :creatorId ORDER BY timestamp DESC")
    fun getAgreementsForUserFlow(brandId: String, creatorId: String): Flow<List<AgreementEntity>>

    @Query("SELECT * FROM agreements WHERE id = :id LIMIT 1")
    suspend fun getAgreementById(id: Int): AgreementEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAgreement(agreement: AgreementEntity): Long

    @Update
    suspend fun updateAgreement(agreement: AgreementEntity)

    // Messages
    @Query("SELECT * FROM messages WHERE campaignId = :campaignId ORDER BY timestamp ASC")
    fun getMessagesForCampaignFlow(campaignId: Int): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages WHERE (senderId = :user1 AND receiverId = :user2) OR (senderId = :user2 AND receiverId = :user1) ORDER BY timestamp ASC")
    fun getDirectMessagesFlow(user1: String, user2: String): Flow<List<MessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity)

    // Performance Metrics
    @Query("SELECT * FROM performance_metrics WHERE campaignId = :campaignId ORDER BY timestamp DESC")
    fun getMetricsByCampaignFlow(campaignId: Int): Flow<List<PerformanceMetricEntity>>

    @Query("SELECT * FROM performance_metrics WHERE creatorId = :creatorId ORDER BY timestamp DESC")
    fun getMetricsByCreatorFlow(creatorId: String): Flow<List<PerformanceMetricEntity>>

    @Query("SELECT * FROM performance_metrics")
    fun getAllMetricsFlow(): Flow<List<PerformanceMetricEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMetric(metric: PerformanceMetricEntity)
}

// ==========================================
// 3. Room Database
// ==========================================

@Database(
    entities = [
        UserEntity::class,
        CampaignEntity::class,
        AgreementEntity::class,
        MessageEntity::class,
        PerformanceMetricEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class CollabXDatabase : RoomDatabase() {
    abstract fun collabXDao(): CollabXDao

    companion object {
        @Volatile
        private var INSTANCE: CollabXDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): CollabXDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    CollabXDatabase::class.java,
                    "collabx_database"
                )
                .addCallback(CollabXDatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class CollabXDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateDatabase(database.collabXDao())
                }
            }
        }

        suspend fun populateDatabase(dao: CollabXDao) {
            // Seeding Users (Brands & Creators)
            val users = listOf(
                UserEntity(
                    id = "brand_nike",
                    name = "Nike",
                    username = "@nike",
                    avatarUrl = "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=150",
                    role = "BRAND",
                    niche = "Health & Wellness",
                    rate = 0.0,
                    followersCount = 140000000,
                    bio = "Just Do It. Premium athletic wear, shoes, and sports gear.",
                    socialPlatform = "Instagram"
                ),
                UserEntity(
                    id = "brand_gymshark",
                    name = "Gymshark",
                    username = "@gymshark",
                    avatarUrl = "https://images.unsplash.com/photo-1517838277536-f5f99be501cd?w=150",
                    role = "BRAND",
                    niche = "Health & Wellness",
                    rate = 0.0,
                    followersCount = 6000000,
                    bio = "Be a visionary. Revolutionary workout clothing & activewear.",
                    socialPlatform = "TikTok"
                ),
                UserEntity(
                    id = "brand_apple",
                    name = "Apple Inc.",
                    username = "@apple",
                    avatarUrl = "https://images.unsplash.com/photo-1563206767-5b18f218e8de?w=150",
                    role = "BRAND",
                    niche = "Tech & Gadgets",
                    rate = 0.0,
                    followersCount = 31000000,
                    bio = "Think Different. Creator of the iPhone, Mac, and iPad.",
                    socialPlatform = "YouTube"
                ),
                UserEntity(
                    id = "brand_sephora",
                    name = "Sephora Beauty",
                    username = "@sephora",
                    avatarUrl = "https://images.unsplash.com/photo-1596462502278-27bfdc403348?w=150",
                    role = "BRAND",
                    niche = "Fashion & Lifestyle",
                    rate = 0.0,
                    followersCount = 21000000,
                    bio = "We belong to something beautiful. Top skincare & makeup.",
                    socialPlatform = "Instagram"
                ),
                UserEntity(
                    id = "brand_epic_games",
                    name = "Epic Games",
                    username = "@epicgames",
                    avatarUrl = "https://images.unsplash.com/photo-1553481187-be93c21490a9?w=150",
                    role = "BRAND",
                    niche = "Gaming",
                    rate = 0.0,
                    followersCount = 5000000,
                    bio = "Creators of Fortnite, Unreal Engine, and the Epic Games Store.",
                    socialPlatform = "Twitch"
                ),
                // Creators
                UserEntity(
                    id = "creator_linus",
                    name = "Linus Tech Vlog",
                    username = "@linustech",
                    avatarUrl = "https://images.unsplash.com/photo-1531427186611-ecfd6d936c79?w=150",
                    role = "CREATOR",
                    niche = "Tech & Gadgets",
                    rate = 2500.0,
                    followersCount = 15600000,
                    bio = "Passionate tech reviews, crazy hardware builds, and explanations.",
                    socialPlatform = "YouTube"
                ),
                UserEntity(
                    id = "creator_sarah",
                    name = "Sarah Glam",
                    username = "@sarahglam",
                    avatarUrl = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=150",
                    role = "CREATOR",
                    niche = "Fashion & Lifestyle",
                    rate = 750.0,
                    followersCount = 1200000,
                    bio = "Daily fashion inspo, makeup tutorials, and skincare secrets.",
                    socialPlatform = "Instagram"
                ),
                UserEntity(
                    id = "creator_alex_fit",
                    name = "Alex Iron Coach",
                    username = "@alex_ironfit",
                    avatarUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=150",
                    role = "CREATOR",
                    niche = "Health & Wellness",
                    rate = 450.0,
                    followersCount = 850000,
                    bio = "Get shredded. Free workout tips, meal prep, and high intensity vibes.",
                    socialPlatform = "TikTok"
                ),
                UserEntity(
                    id = "creator_shroud",
                    name = "Shroud Plays",
                    username = "@shroud",
                    avatarUrl = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=150",
                    role = "CREATOR",
                    niche = "Gaming",
                    rate = 3500.0,
                    followersCount = 9800000,
                    bio = "Insane mechanics. Daily high-tier competitive tactical gameplay.",
                    socialPlatform = "Twitch"
                )
            )

            users.forEach { dao.insertUser(it) }

            // Seeding Campaigns
            val campaign1Id = dao.insertCampaign(CampaignEntity(
                brandId = "brand_gymshark",
                brandName = "Gymshark",
                brandAvatar = "https://images.unsplash.com/photo-1517838277536-f5f99be501cd?w=150",
                title = "Apex Seamless Wear Launch",
                description = "We are launching our revolutionary sweat-wicking Apex series. Looking for athletes to share authentic reviews and high-energy gym motivation showcasing the outfit.",
                niche = "Health & Wellness",
                budget = 1200.0,
                deliverables = "1 TikTok video, 1 Instagram story tagging @gymshark",
                status = "OPEN"
            )).toInt()

            val campaign2Id = dao.insertCampaign(CampaignEntity(
                brandId = "brand_apple",
                brandName = "Apple Inc.",
                brandAvatar = "https://images.unsplash.com/photo-1563206767-5b18f218e8de?w=150",
                title = "iPhone 18 Ultra Pro Review",
                description = "Review the cutting-edge camera sensors of the upcoming iPhone. We require a deeply technical review of low-light video performance and a cinematic field-test comparison.",
                niche = "Tech & Gadgets",
                budget = 6000.0,
                deliverables = "1 Dedicated YouTube video (10+ minutes), 2 tweets/X posts",
                status = "IN_NEGOTIATION"
            )).toInt()

            val campaign3Id = dao.insertCampaign(CampaignEntity(
                brandId = "brand_epic_games",
                brandName = "Epic Games",
                brandAvatar = "https://images.unsplash.com/photo-1553481187-be93c21490a9?w=150",
                title = "Unreal Fest Gaming Showcase",
                description = "Promote the spectacular indie games built using Unreal Engine 5. Play these showcase titles live with your viewers to highlight real-time Nanite and Lumen visuals.",
                niche = "Gaming",
                budget = 4000.0,
                deliverables = "3-hour live stream play-test with interactive game key giveaway",
                status = "ACTIVE"
            )).toInt()

            val campaign4Id = dao.insertCampaign(CampaignEntity(
                brandId = "brand_sephora",
                brandName = "Sephora Beauty",
                brandAvatar = "https://images.unsplash.com/photo-1596462502278-27bfdc403348?w=150",
                title = "Summer Sun Hydration Routine",
                description = "Showcase our exclusive summer glow hydrating skincare pack. Focus on a quick morning routine video showing refreshing application and smooth skin texture in natural sunlight.",
                niche = "Fashion & Lifestyle",
                budget = 1500.0,
                deliverables = "1 Instagram Reel, 1 YouTube Short with links in bio",
                status = "COMPLETED"
            )).toInt()

            // Seeding Agreements
            // Gymshark agreement (Completed)
            dao.insertAgreement(AgreementEntity(
                campaignId = campaign4Id,
                campaignTitle = "Summer Sun Hydration Routine",
                brandId = "brand_sephora",
                brandName = "Sephora Beauty",
                creatorId = "creator_sarah",
                creatorName = "Sarah Glam",
                terms = "Deliver 1 Reel demonstrating skincare hydration before July 10th. Use #SephoraSummer. Keep review authentic. Sephora retains rights to run ads on this Reel for 30 days.",
                agreedRate = 1500.0,
                isSignedByBrand = true,
                isSignedByCreator = true,
                signatureBrand = "Sephora Mktg VP",
                signatureCreator = "Sarah Glam",
                escrowStatus = "RELEASED",
                status = "COMPLETED"
            ))

            // Epic Games agreement (Active)
            dao.insertAgreement(AgreementEntity(
                campaignId = campaign3Id,
                campaignTitle = "Unreal Fest Gaming Showcase",
                brandId = "brand_epic_games",
                brandName = "Epic Games",
                creatorId = "creator_shroud",
                creatorName = "Shroud Plays",
                terms = "Perform a continuous 3-hour livestream of nominated Unreal Engine 5 indie games. Distribute 50 game keys via custom chat bot command. Ensure visual fidelity is set to max settings.",
                agreedRate = 3500.0,
                isSignedByBrand = true,
                isSignedByCreator = true,
                signatureBrand = "Epic Developer Relations",
                signatureCreator = "Shroud",
                escrowStatus = "ESCROWED",
                status = "ACTIVE"
            ))

            // Apple agreement (In Negotiation / Pending Signature)
            dao.insertAgreement(AgreementEntity(
                campaignId = campaign2Id,
                campaignTitle = "iPhone 18 Ultra Pro Review",
                brandId = "brand_apple",
                brandName = "Apple Inc.",
                creatorId = "creator_linus",
                creatorName = "Linus Tech Vlog",
                terms = "Full technical review of iPhone 18 Ultra's ProRAW and Spatial Video capabilities. Linus Media Group maintains final edit approval. Absolute confidentiality until embargo lifts on official launch day.",
                agreedRate = 5500.0,
                isSignedByBrand = true,
                isSignedByCreator = false,
                signatureBrand = "Apple PR Global Lead",
                signatureCreator = "",
                escrowStatus = "UNPAID",
                status = "PENDING"
            ))

            // Seeding Messages (Chat logs)
            // Apple - Linus negotiation chat
            dao.insertMessage(MessageEntity(
                senderId = "brand_apple",
                receiverId = "creator_linus",
                campaignId = campaign2Id,
                encryptedContent = "U2VjdXJlQ2hhdEtleTo6SGVsbG8gTGludXMsIHdlIHdvdWxkIGxvdmUgdG8gaGF2ZSB5b3UgcmV2aWV3IHRoZSBuZXcgaVBob25lIDE4IGZvciBvdXIgZ2xvYmFsIGxhdW5jaC4=" // Decrypted: "Hello Linus, we would love to have you review the new iPhone 18 for our global launch."
            ))
            dao.insertMessage(MessageEntity(
                senderId = "creator_linus",
                receiverId = "brand_apple",
                campaignId = campaign2Id,
                encryptedContent = "U2VjdXJlQ2hhdEtleTo6U291bmRzIGdyZWF0ISBXZSdyZSBrZWVuLiBPdXIgYmFzZSByYXRlIGZvciBhIGZ1bGwgZGVkaWNhdGVkIHZpZGVvIGlzICQ2LDAwMCwgYnV0IHNpbmNlIHdlIGdldCBlYXJseSBlbWJhcmdvIGFjY2Vzcywgd2UgY2FuIGRvIGl0IGZvciAkNSw1MDAu" // Decrypted: "Sounds great! We're keen. Our base rate for a full dedicated video is $6,000, but since we get early embargo access, we can do it for $5,500."
            ))
            dao.insertMessage(MessageEntity(
                senderId = "brand_apple",
                receiverId = "creator_linus",
                campaignId = campaign2Id,
                encryptedContent = "U2VjdXJlQ2hhdEtleTo6VGhhbmtzLCBMaW51cy4gJDUsNTAwIHdvcmtzIGZvciB1cy4gSSBoYXZlIGRyYWZ0ZWQgdGhlIGFncmVlbWVudCB3aXRoIGZ1bGwgY29uZmlkZW50aWFsaXR5IGVtYmFyZ28gdGVybXMuIFBsZWFzZSByZXZpZXcgYW5kIHNpZ24gaXQu" // Decrypted: "Thanks, Linus. $5,500 works for us. I have drafted the agreement with full confidentiality embargo terms. Please review and sign it."
            ))

            // Epic - Shroud chat
            dao.insertMessage(MessageEntity(
                senderId = "brand_epic_games",
                receiverId = "creator_shroud",
                campaignId = campaign3Id,
                encryptedContent = "U2VjdXJlQ2hhdEtleTo6SHkgU2hyb3VkLCB0aGUgJDMsNTAwIGZ1bmRzIGFyZSBub3cgc2VjdXJlbHkgbG9ja2VkIGluIHRoZSBDb2xsYWJYIGVzY3Jvdy4gWW91IGFyZSBnb29kIHRvIGdvIGxpdmUgd2l0aCB0aGUgVW5yZWFsIEZlc3Qgc3RyZWFtIQ==" // Decrypted: "Hy Shroud, the $3,500 funds are now securely locked in the CollabX escrow. You are good to go live with the Unreal Fest stream!"
            ))
            dao.insertMessage(MessageEntity(
                senderId = "creator_shroud",
                receiverId = "brand_epic_games",
                campaignId = campaign3Id,
                encryptedContent = "U2VjdXJlQ2hhdEtleTo6TGV0J3MgZ28hIEFjdGl2YXRpbmcgdGhlIGtleSBnaXZlYXdheSBib3Qgbm93LiBTdHJlYW0gc3RhcnRpbmcgaW4gNSBtaW51dGVzLg==" // Decrypted: "Let's go! Activating the key giveaway bot now. Stream starting in 5 minutes."
            ))

            // Seeding Performance Metrics for analytics
            // Completed Sephora Campaign
            dao.insertMetric(PerformanceMetricEntity(
                campaignId = campaign4Id,
                creatorId = "creator_sarah",
                views = 185000,
                clicks = 12400,
                conversions = 980,
                engagementRate = 7.8,
                spent = 1500.0,
                revenue = 4900.0
            ))

            // Active Epic Games Campaign Metrics (accumulating real-time)
            dao.insertMetric(PerformanceMetricEntity(
                campaignId = campaign3Id,
                creatorId = "creator_shroud",
                views = 420000,
                clicks = 38000,
                conversions = 1450,
                engagementRate = 9.2,
                spent = 3500.0,
                revenue = 11600.0
            ))
            
            // Older metrics for historic graphs (seeding trends)
            dao.insertMetric(PerformanceMetricEntity(
                campaignId = campaign4Id,
                creatorId = "creator_sarah",
                views = 95000,
                clicks = 5400,
                conversions = 420,
                engagementRate = 6.4,
                spent = 1500.0,
                revenue = 2100.0,
                timestamp = System.currentTimeMillis() - (24 * 3600 * 1000) // 1 day ago
            ))
            dao.insertMetric(PerformanceMetricEntity(
                campaignId = campaign4Id,
                creatorId = "creator_sarah",
                views = 150000,
                clicks = 9800,
                conversions = 730,
                engagementRate = 7.2,
                spent = 1500.0,
                revenue = 3650.0,
                timestamp = System.currentTimeMillis() - (12 * 3600 * 1000) // 12 hrs ago
            ))
        }
    }
}

// ==========================================
// 4. Repository
// ==========================================

class CollabXRepository(private val dao: CollabXDao) {
    val allUsers: Flow<List<UserEntity>> = dao.getAllUsersFlow()
    fun getUsersByRole(role: String): Flow<List<UserEntity>> = dao.getUsersByRoleFlow(role)
    fun getUserByIdFlow(id: String): Flow<UserEntity?> = dao.getUserByIdFlow(id)
    suspend fun getUserById(id: String): UserEntity? = dao.getUserById(id)
    suspend fun saveUser(user: UserEntity) = dao.insertUser(user)

    val allCampaigns: Flow<List<CampaignEntity>> = dao.getAllCampaignsFlow()
    fun getCampaignsByBrand(brandId: String): Flow<List<CampaignEntity>> = dao.getCampaignsByBrandFlow(brandId)
    suspend fun getCampaignById(id: Int): CampaignEntity? = dao.getCampaignById(id)
    suspend fun createCampaign(campaign: CampaignEntity): Int = dao.insertCampaign(campaign).toInt()
    suspend fun updateCampaign(campaign: CampaignEntity) = dao.updateCampaign(campaign)

    val allAgreements: Flow<List<AgreementEntity>> = dao.getAllAgreementsFlow()
    fun getAgreementsForUser(brandId: String, creatorId: String): Flow<List<AgreementEntity>> =
        dao.getAgreementsForUserFlow(brandId, creatorId)
    suspend fun getAgreementById(id: Int): AgreementEntity? = dao.getAgreementById(id)
    suspend fun createAgreement(agreement: AgreementEntity): Int = dao.insertAgreement(agreement).toInt()
    suspend fun updateAgreement(agreement: AgreementEntity) = dao.updateAgreement(agreement)

    fun getMessagesForCampaign(campaignId: Int): Flow<List<MessageEntity>> = dao.getMessagesForCampaignFlow(campaignId)
    fun getDirectMessages(user1: String, user2: String): Flow<List<MessageEntity>> = dao.getDirectMessagesFlow(user1, user2)
    suspend fun sendMessage(message: MessageEntity) = dao.insertMessage(message)

    val allMetrics: Flow<List<PerformanceMetricEntity>> = dao.getAllMetricsFlow()
    fun getMetricsByCampaign(campaignId: Int): Flow<List<PerformanceMetricEntity>> = dao.getMetricsByCampaignFlow(campaignId)
    fun getMetricsByCreator(creatorId: String): Flow<List<PerformanceMetricEntity>> = dao.getMetricsByCreatorFlow(creatorId)
    suspend fun saveMetric(metric: PerformanceMetricEntity) = dao.insertMetric(metric)
}
