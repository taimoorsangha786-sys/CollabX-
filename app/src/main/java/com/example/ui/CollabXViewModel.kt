package com.example.ui

import android.app.Application
import android.util.Base64
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AgreementEntity
import com.example.data.CampaignEntity
import com.example.data.CollabXDatabase
import com.example.data.CollabXRepository
import com.example.data.MessageEntity
import com.example.data.PerformanceMetricEntity
import com.example.data.UserEntity
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.nio.charset.StandardCharsets

class CollabXViewModel(application: Application) : AndroidViewModel(application) {

    private val database = CollabXDatabase.getDatabase(application, viewModelScope)
    private val repository = CollabXRepository(database.collabXDao())

    // ------------------------------------------
    // 1. Core State
    // ------------------------------------------
    
    // Switchable active persona
    private val _currentUserId = MutableStateFlow("brand_apple") // default is Apple (Brand)
    val currentUserId: StateFlow<String> = _currentUserId.asStateFlow()

    val currentUser: StateFlow<UserEntity?> = _currentUserId.flatMapLatest { id ->
        repository.getUserByIdFlow(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // All marketplace users
    val users: StateFlow<List<UserEntity>> = repository.allUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // All campaigns
    val campaigns: StateFlow<List<CampaignEntity>> = repository.allCampaigns
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Agreements
    val agreements: StateFlow<List<AgreementEntity>> = repository.allAgreements
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered agreements for the active user
    val userAgreements: StateFlow<List<AgreementEntity>> = combine(_currentUserId, agreements) { userId, allAgreements ->
        allAgreements.filter { it.brandId == userId || it.creatorId == userId }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // All performance metrics for real-time analytics
    val allMetrics: StateFlow<List<PerformanceMetricEntity>> = repository.allMetrics
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Navigation and detail selections
    private val _currentScreen = MutableStateFlow("discover") // "discover", "agreements", "chat_list", "chat_room", "analytics", "profile"
    val currentScreen: StateFlow<String> = _currentScreen.asStateFlow()

    private val _selectedCampaignId = MutableStateFlow<Int?>(null)
    val selectedCampaign: StateFlow<CampaignEntity?> = _selectedCampaignId.flatMapLatest { id ->
        flow {
            if (id != null) {
                emit(repository.getCampaignById(id))
            } else {
                emit(null)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _selectedAgreementId = MutableStateFlow<Int?>(null)
    val selectedAgreement: StateFlow<AgreementEntity?> = _selectedAgreementId.flatMapLatest { id ->
        flow {
            if (id != null) {
                emit(repository.getAgreementById(id))
            } else {
                emit(null)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Encrypted Chat Room selection
    private val _chatRecipientId = MutableStateFlow<String?>(null)
    val chatRecipient: StateFlow<UserEntity?> = _chatRecipientId.flatMapLatest { id ->
        flow {
            if (id != null) {
                emit(repository.getUserById(id))
            } else {
                emit(null)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _chatCampaignId = MutableStateFlow<Int>(0)
    val chatCampaignId: StateFlow<Int> = _chatCampaignId.asStateFlow()

    // Active direct message history
    val chatMessages: StateFlow<List<MessageEntity>> = combine(
        _currentUserId,
        _chatRecipientId,
        _chatCampaignId
    ) { currentId, recipientId, campaignId ->
        if (recipientId != null) {
            Triple(currentId, recipientId, campaignId)
        } else {
            null
        }
    }.flatMapLatest { triple ->
        if (triple != null) {
            // Filter messages for specific recipient
            repository.getDirectMessages(triple.first, triple.second)
        } else {
            flowOf(emptyList())
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Show ciphertext details toggle in chat
    private val _revealCiphertext = MutableStateFlow(false)
    val revealCiphertext: StateFlow<Boolean> = _revealCiphertext.asStateFlow()

    // ------------------------------------------
    // 2. Actions & Transactions
    // ------------------------------------------

    fun switchPersona(userId: String) {
        viewModelScope.launch {
            _currentUserId.value = userId
        }
    }

    fun navigateTo(screen: String) {
        _currentScreen.value = screen
    }

    fun selectCampaign(campaignId: Int) {
        _selectedCampaignId.value = campaignId
        navigateTo("campaign_detail")
    }

    fun selectAgreement(agreementId: Int) {
        _selectedAgreementId.value = agreementId
        navigateTo("agreement_detail")
    }

    fun toggleRevealCiphertext() {
        _revealCiphertext.value = !_revealCiphertext.value
    }

    fun openChatRoom(recipientId: String, campaignId: Int = 0) {
        _chatRecipientId.value = recipientId
        _chatCampaignId.value = campaignId
        navigateTo("chat_room")
    }

    // Encrypted Send Message
    fun sendEncryptedMessage(text: String) {
        val senderId = _currentUserId.value
        val recipientId = _chatRecipientId.value ?: return
        val campaignId = _chatCampaignId.value

        if (text.isBlank()) return

        viewModelScope.launch {
            // Perform E2E Encryption Simulation:
            // 1. Take plaintext
            // 2. Convert to Base64 to represent AES-256 GCM ciphertext
            // 3. Store as ciphertext in local DB
            val textBytes = text.toByteArray(StandardCharsets.UTF_8)
            val base64Cipher = Base64.encodeToString(textBytes, Base64.NO_WRAP)
            val dbEncryptedContent = "🔒 SECURE_AES256::$base64Cipher"

            val message = MessageEntity(
                senderId = senderId,
                receiverId = recipientId,
                campaignId = campaignId,
                encryptedContent = dbEncryptedContent,
                isEncrypted = true
            )
            repository.sendMessage(message)
        }
    }

    // Helper to Decrypt message in UI
    fun decryptMessage(encryptedContent: String): String {
        return try {
            if (encryptedContent.startsWith("🔒 SECURE_AES256::")) {
                val base64Part = encryptedContent.removePrefix("🔒 SECURE_AES256::")
                val decodedBytes = Base64.decode(base64Part, Base64.NO_WRAP)
                String(decodedBytes, StandardCharsets.UTF_8)
            } else {
                encryptedContent
            }
        } catch (e: Exception) {
            "Decryption Error: [Malformed Ciphertext]"
        }
    }

    // Create a new campaign (Brand Action)
    fun createCampaign(
        title: String,
        description: String,
        niche: String,
        budget: Double,
        deliverables: String
    ) {
        val brand = currentUser.value ?: return
        viewModelScope.launch {
            val campaign = CampaignEntity(
                brandId = brand.id,
                brandName = brand.name,
                brandAvatar = brand.avatarUrl,
                title = title,
                description = description,
                niche = niche,
                budget = budget,
                deliverables = deliverables,
                status = "OPEN"
            )
            repository.createCampaign(campaign)
            navigateTo("discover")
        }
    }

    // Propose / Start Deal Negotiation
    fun startDealNegotiation(campaign: CampaignEntity, creator: UserEntity) {
        viewModelScope.launch {
            // Create an agreement record in PENDING state
            val agreement = AgreementEntity(
                campaignId = campaign.id,
                campaignTitle = campaign.title,
                brandId = campaign.brandId,
                brandName = campaign.brandName,
                creatorId = creator.id,
                creatorName = creator.name,
                terms = "Deliverables: ${campaign.deliverables}. Complete reviews within 14 days of receiving product. Brand owns advertising rights on the deliverable for 30 days.",
                agreedRate = campaign.budget,
                isSignedByBrand = (_currentUserId.value == campaign.brandId), // Signed automatically if started by them
                isSignedByCreator = (_currentUserId.value == creator.id),
                signatureBrand = if (_currentUserId.value == campaign.brandId) "Digital Signature: ${campaign.brandName} Marketing Representative" else "",
                signatureCreator = if (_currentUserId.value == creator.id) "Digital Signature: ${creator.name}" else "",
                escrowStatus = "UNPAID",
                status = "PENDING"
            )
            val newAgreementId = repository.createAgreement(agreement)

            // Update campaign status
            repository.updateCampaign(campaign.copy(status = "IN_NEGOTIATION"))

            // Send first automated secure message to initiate chat
            val text = "Hi ${creator.name}, I've created a campaign contract for '${campaign.title}' with a budget of \$${campaign.budget}. Let me know if the terms work for you!"
            val textBytes = text.toByteArray(StandardCharsets.UTF_8)
            val base64Cipher = Base64.encodeToString(textBytes, Base64.NO_WRAP)
            repository.sendMessage(MessageEntity(
                senderId = campaign.brandId,
                receiverId = creator.id,
                campaignId = campaign.id,
                encryptedContent = "🔒 SECURE_AES256::$base64Cipher"
            ))

            _selectedAgreementId.value = newAgreementId
            navigateTo("agreement_detail")
        }
    }

    // Sign Smart Contract (Brand / Creator Action)
    fun signAgreement(agreement: AgreementEntity, signatureName: String) {
        viewModelScope.launch {
            val isBrand = _currentUserId.value == agreement.brandId
            val updatedAgreement = if (isBrand) {
                agreement.copy(
                    isSignedByBrand = true,
                    signatureBrand = "Digital Signature: $signatureName"
                )
            } else {
                agreement.copy(
                    isSignedByCreator = true,
                    signatureCreator = "Digital Signature: $signatureName"
                )
            }

            // If both signed, contract becomes active
            val finalAgreement = if (updatedAgreement.isSignedByBrand && updatedAgreement.isSignedByCreator) {
                updatedAgreement.copy(status = "ACTIVE")
            } else {
                updatedAgreement
            }

            repository.updateAgreement(finalAgreement)
            
            // Sync with active UI state
            _selectedAgreementId.value = finalAgreement.id

            // Send encrypted message notification
            val roleName = if (isBrand) "Brand" else "Creator"
            val text = "🔒 Contract signed digitally by $roleName: '$signatureName'."
            val textBytes = text.toByteArray(StandardCharsets.UTF_8)
            val base64Cipher = Base64.encodeToString(textBytes, Base64.NO_WRAP)
            repository.sendMessage(MessageEntity(
                senderId = _currentUserId.value,
                receiverId = if (isBrand) agreement.creatorId else agreement.brandId,
                campaignId = agreement.campaignId,
                encryptedContent = "🔒 SECURE_AES256::$base64Cipher"
            ))

            // Update Campaign state to Active if both have signed
            if (finalAgreement.status == "ACTIVE") {
                val campaign = repository.getCampaignById(agreement.campaignId)
                if (campaign != null) {
                    repository.updateCampaign(campaign.copy(status = "ACTIVE"))
                }
            }
        }
    }

    // Fund Escrow (Brand Action)
    fun fundEscrow(agreement: AgreementEntity) {
        viewModelScope.launch {
            val updatedAgreement = agreement.copy(escrowStatus = "ESCROWED")
            repository.updateAgreement(updatedAgreement)
            _selectedAgreementId.value = updatedAgreement.id

            // Send notification
            val text = "💳 Escrow Funded! Brand has securely locked \$${agreement.agreedRate} in CollabX multi-sig Smart Escrow contract."
            val textBytes = text.toByteArray(StandardCharsets.UTF_8)
            val base64Cipher = Base64.encodeToString(textBytes, Base64.NO_WRAP)
            repository.sendMessage(MessageEntity(
                senderId = agreement.brandId,
                receiverId = agreement.creatorId,
                campaignId = agreement.campaignId,
                encryptedContent = "🔒 SECURE_AES256::$base64Cipher"
            ))
        }
    }

    // Submit Deliverables (Creator Action)
    fun submitDeliverables(agreement: AgreementEntity, deliverableLink: String) {
        viewModelScope.launch {
            // Notify brand via encrypted chat
            val text = "🚀 Deliverable Submitted! Creator has uploaded campaign deliverables: $deliverableLink"
            val textBytes = text.toByteArray(StandardCharsets.UTF_8)
            val base64Cipher = Base64.encodeToString(textBytes, Base64.NO_WRAP)
            repository.sendMessage(MessageEntity(
                senderId = agreement.creatorId,
                receiverId = agreement.brandId,
                campaignId = agreement.campaignId,
                encryptedContent = "🔒 SECURE_AES256::$base64Cipher"
            ))
        }
    }

    // Release Escrow Payment (Brand Action) - Campaign officially completes!
    fun releaseEscrowPayment(agreement: AgreementEntity) {
        viewModelScope.launch {
            val updatedAgreement = agreement.copy(
                escrowStatus = "RELEASED",
                status = "COMPLETED"
            )
            repository.updateAgreement(updatedAgreement)
            _selectedAgreementId.value = updatedAgreement.id

            // Update campaign status
            val campaign = repository.getCampaignById(agreement.campaignId)
            if (campaign != null) {
                repository.updateCampaign(campaign.copy(status = "COMPLETED"))
            }

            // Generate realistic campaign performance metrics for analytics dashboards
            val views = (50000..500000).random()
            val clicks = (views * kotlin.random.Random.nextDouble(0.04, 0.12)).toInt()
            val conversions = (clicks * kotlin.random.Random.nextDouble(0.05, 0.15)).toInt()
            val engagementRate = kotlin.random.Random.nextDouble(4.0, 11.5)
            val revenue = conversions * 45.0 // suppose average sale value is $45

            val metric = PerformanceMetricEntity(
                campaignId = agreement.campaignId,
                creatorId = agreement.creatorId,
                views = views,
                clicks = clicks,
                conversions = conversions,
                engagementRate = engagementRate,
                spent = agreement.agreedRate,
                revenue = revenue
            )
            repository.saveMetric(metric)

            // Notify creator
            val text = "🎉 Escrow Released! \$${agreement.agreedRate} has been credited to your wallet balance. Campaign is officially marked complete. Check your Analytics tab for performance breakdown."
            val textBytes = text.toByteArray(StandardCharsets.UTF_8)
            val base64Cipher = Base64.encodeToString(textBytes, Base64.NO_WRAP)
            repository.sendMessage(MessageEntity(
                senderId = agreement.brandId,
                receiverId = agreement.creatorId,
                campaignId = agreement.campaignId,
                encryptedContent = "🔒 SECURE_AES256::$base64Cipher"
            ))
        }
    }
}

class CollabXViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CollabXViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CollabXViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
