package com.example.ui

import android.app.Application
import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.RequestEntity
import com.example.data.RequestRepository
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureRed
import com.example.ui.theme.PureWhite
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class NakliyatViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: RequestRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = RequestRepository(database.requestDao)
    }

    // List of past demands from Room persistence for Mini-CRM Management
    val allRequests: StateFlow<List<RequestEntity>> = repository.allRequests
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Layout Screen Toggles: "Form" vs "Operations"
    private val _activeTab = MutableStateFlow("Form")
    val activeTab: StateFlow<String> = _activeTab.asStateFlow()

    fun setActiveTab(tab: String) {
        _activeTab.value = tab
    }

    // FORM FIELDS: Client info
    val customerType = MutableStateFlow("Bireysel") // or "Kurumsal"
    val serviceType = MutableStateFlow("Ev Taşıma") // Options: Ev Taşıma, Ofis Taşıma, Kurumsal Taşıma, Şehirler Arası Taşıma, Eşya Depolama, Parça Eşya Taşıma
    val customerName = MutableStateFlow("")
    val customerPhone = MutableStateFlow("")
    val movingDate = MutableStateFlow("")
    val departureDistrict = MutableStateFlow("Kadıköy")
    val destinationDistrict = MutableStateFlow("Göztepe")
    val departureFloor = MutableStateFlow("1")
    val arrivalFloor = MutableStateFlow("1")
    val elevatorStatus = MutableStateFlow("Var") // "Var" or "Yok"
    val tcOrTaxNo = MutableStateFlow("")

    // Corporate Exclusive Fields
    val companyName = MutableStateFlow("")
    val taxOffice = MutableStateFlow("")
    val authorizedPerson = MutableStateFlow("")
    val companyPhone = MutableStateFlow("")
    val companyEmail = MutableStateFlow("")
    val invoicePreference = MutableStateFlow("E-Fatura") // "E-Fatura", "E-Arşiv", "Fiziksel Fatura"
    val corporateReference = MutableStateFlow("")

    // Storage fields
    val storageDuration = MutableStateFlow("3 Ay")
    val storageType = MutableStateFlow("Oda Depolama") // "Oda Depolama", "Full Depo", "Parça Depolama"

    // Intercity fields
    val intercityDestinationCity = MutableStateFlow("Ankara")
    val roadInsuranceStatus = MutableStateFlow("Var") // "Var" or "Yok"

    // DYNAMIC INVENTORY LIST (Pair of Item Name to Quantity)
    private val _itemsList = MutableStateFlow<List<Pair<String, Int>>>(
        listOf(
            "Buzdolabı" to 1,
            "Çamaşır Makinesi" to 1,
            "L Koltuk" to 1,
            "Yemek Masası" to 1,
            "TV Ünitesi" to 1
        )
    )
    val itemsList: StateFlow<List<Pair<String, Int>>> = _itemsList.asStateFlow()

    val customItemInput = MutableStateFlow("")

    fun addItem() {
        val name = customItemInput.value.trim()
        if (name.isNotEmpty()) {
            val current = _itemsList.value.toMutableList()
            val existingIndex = current.indexOfFirst { it.first.equals(name, ignoreCase = true) }
            if (existingIndex >= 0) {
                current[existingIndex] = current[existingIndex].first to (current[existingIndex].second + 1)
            } else {
                current.add(name to 1)
            }
            _itemsList.value = current
            customItemInput.value = ""
        }
    }

    fun incrementItem(index: Int) {
        val current = _itemsList.value.toMutableList()
        if (index in current.indices) {
            val item = current[index]
            current[index] = item.first to (item.second + 1)
            _itemsList.value = current
        }
    }

    fun decrementItem(index: Int) {
        val current = _itemsList.value.toMutableList()
        if (index in current.indices) {
            val item = current[index]
            if (item.second > 1) {
                current[index] = item.first to (item.second - 1)
            } else {
                current.removeAt(index)
            }
            _itemsList.value = current
        }
    }

    // Google Apps Script integration
    val googleScriptUrl = MutableStateFlow("YOUR_GOOGLE_SCRIPT_URL")

    // UI Feedback & Engine States
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    fun clearToast() {
        _toastMessage.value = null
    }

    private val _showContractDialog = MutableStateFlow(false)
    val showContractDialog: StateFlow<Boolean> = _showContractDialog.asStateFlow()

    fun dismissContractDialog() {
        _showContractDialog.value = false
    }

    // Info about generated Contract
    private val _lastGeneratedId = MutableStateFlow("")
    val lastGeneratedId: StateFlow<String> = _lastGeneratedId.asStateFlow()

    private val _downloadedFileNames = MutableStateFlow<List<String>>(emptyList())
    val downloadedFileNames: StateFlow<List<String>> = _downloadedFileNames.asStateFlow()

    // GOOGLE MAPS LINK CALCULATOR
    fun getGoogleMapsLink(): String {
        val start = departureDistrict.value.replace(" ", "+")
        val dest = if (serviceType.value == "Şehirler Arası Taşıma") {
            intercityDestinationCity.value.replace(" ", "+")
        } else {
            destinationDistrict.value.replace(" ", "+") + "+Istanbul"
        }
        return "https://www.google.com/maps/dir/$start+Istanbul/$dest/"
    }

    // TC / VERGI NUMBER VALIDATION
    fun validateInputs(): Boolean {
        if (customerName.value.trim().isEmpty()) {
            _toastMessage.value = "Hata: Ad Soyad alanı boş bırakılamaz."
            return false
        }
        if (customerPhone.value.trim().isEmpty()) {
            _toastMessage.value = "Hata: Telefon Numarası alanı boş bırakılamaz."
            return false
        }
        if (movingDate.value.trim().isEmpty()) {
            _toastMessage.value = "Hata: Taşıma Tarihi seçilmelidir."
            return false
        }

        // Customer type special validations
        if (customerType.value == "Bireysel") {
            val tc = tcOrTaxNo.value.trim()
            if (tc.isNotEmpty()) {
                if (tc.length != 11 || !tc.all { it.isDigit() }) {
                    _toastMessage.value = "Hata: TC Kimlik Numarası tam olarak 11 basamaklı ve sadece sayılardan oluşmalıdır."
                    return false
                }
            } else {
                _toastMessage.value = "Hata: T.C. Kimlik Numarası alanı zorunludur."
                return false
            }
        } else {
            // Kurumsal controls
            if (companyName.value.trim().isEmpty()) {
                _toastMessage.value = "Hata: Firma Ünvanı doldurulmalıdır."
                return false
            }
            if (authorizedPerson.value.trim().isEmpty()) {
                _toastMessage.value = "Hata: Yetkili Kişi alanı doldurulmalıdır."
                return false
            }
            val tax = tcOrTaxNo.value.trim()
            if (tax.isNotEmpty()) {
                if (tax.length != 10 || !tax.all { it.isDigit() }) {
                    _toastMessage.value = "Hata: Vergi Numarası tam olarak 10 basamaklı ve sadece sayılardan oluşmalıdır."
                    return false
                }
            } else {
                _toastMessage.value = "Hata: Vergi Numarası girilmesi kurumsal başvurularda zorunludur."
                return false
            }
            if (corporateReference.value.trim().isEmpty()) {
                _toastMessage.value = "Hata: Kurumsal referans/iş tecrübe bilgisi doldurulmalıdır."
                return false
            }
        }

        if (_itemsList.value.isEmpty()) {
            _toastMessage.value = "Uyarı: Lütfen taşınacak en az bir parça eşya ekleyiniz."
            return false
        }

        return true
    }

    // MAIN SUBMISSION ROUTINE (Canvas drawing, image export, Sheets push, database save, WA redirect trigger)
    fun processSubmission(context: Context, onSuccessLaunchWAWeb: (String, List<Uri>) -> Unit) {
        if (!validateInputs()) return

        _isLoading.value = true

        viewModelScope.launch {
            try {
                val formattedId = "KN-${SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date())}-${(1000..9999).random()}"
                _lastGeneratedId.value = formattedId

                val dateStr = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()).format(Date())
                val itemsStr = _itemsList.value.joinToString("; ") { "${it.first} (${it.second})" }

                // 1. GENERATE CONTRACTS (Canvas visual asset drawing)
                val bitmapsList = withContext(Dispatchers.Default) {
                    generateContractsAsBitmaps(context, formattedId, dateStr)
                }

                // 2. SAVE BITMAPS TO DEVICE STORAGE (Automatic PNG Export)
                val urisList = mutableListOf<Uri>()
                val fileNames = mutableListOf<String>()
                withContext(Dispatchers.IO) {
                    bitmapsList.forEachIndexed { idx, bitmap ->
                        val baseName = when (serviceType.value) {
                            "Kurumsal Taşıma" -> "kasimoglu-kurumsal-sozlesme"
                            "Eşya Depolama" -> "kasimoglu-depolama-sozlesmesi"
                            "Şehirler Arası Taşıma" -> "kasimoglu-sehirlerarasi-sozlesme"
                            else -> "kasimoglu-tasima-sozlesmesi"
                        }
                        val finalName = if (bitmapsList.size > 1) "${baseName}-sayfa-${idx + 1}.png" else "$baseName.png"
                        val uri = saveBitmapToExternalStorage(context, bitmap, finalName)
                        if (uri != null) {
                            urisList.add(uri)
                            fileNames.add(finalName)
                        }
                    }
                }
                _downloadedFileNames.value = fileNames

                // 3. STORE IN LOCAL SQLite CRM
                val newEntity = RequestEntity(
                    contractId = formattedId,
                    timestamp = System.currentTimeMillis(),
                    customerType = customerType.value,
                    serviceType = serviceType.value,
                    customerName = customerName.value,
                    customerPhone = customerPhone.value,
                    movingDate = movingDate.value,
                    departureDistrict = departureDistrict.value,
                    destinationDistrict = if (serviceType.value == "Şehirler Arası Taşıma") intercityDestinationCity.value else destinationDistrict.value,
                    departureFloor = departureFloor.value,
                    arrivalFloor = arrivalFloor.value,
                    elevatorStatus = elevatorStatus.value,
                    itemsSerialized = itemsStr,
                    tcOrTaxNo = tcOrTaxNo.value,
                    companyName = companyName.value,
                    taxOffice = taxOffice.value,
                    authorizedPerson = authorizedPerson.value,
                    companyPhone = companyPhone.value,
                    companyEmail = companyEmail.value,
                    invoicePreference = invoicePreference.value,
                    corporateReference = corporateReference.value,
                    storageDuration = if (serviceType.value == "Eşya Depolama") storageDuration.value else "",
                    storageType = if (serviceType.value == "Eşya Depolama") storageType.value else "",
                    intercityDestinationCity = if (serviceType.value == "Şehirler Arası Taşıma") intercityDestinationCity.value else "",
                    intercityEstimatedKm = if (serviceType.value == "Şehirler Arası Taşıma") 450 else 0, // Placeholder calculation
                    roadInsuranceStatus = roadInsuranceStatus.value,
                    whatsAppSent = false,
                    sheetsSent = false
                )

                val localId = repository.insert(newEntity)

                // 4. TRANSMIT TO GOOGLE SHEETS
                val sheetsSuccess = pushToGoogleSheetsSync(newEntity)
                if (sheetsSuccess) {
                    val updated = newEntity.copy(id = localId.toInt(), sheetsSent = true)
                    repository.update(updated)
                }

                _isLoading.value = false
                _showContractDialog.value = true // Launch the user verification popup before WhatsApp

            } catch (e: Exception) {
                Log.e("NakliyatViewModel", "Yürütme Hatası", e)
                _toastMessage.value = "İşlem sırasında hata oluştu: ${e.localizedMessage}"
                _isLoading.value = false
            }
        }
    }

    // COMPACT CONVERSION AND LAUNCH OF WHATSAPP CALL
    fun dispatchWhatsAppTransition(context: Context, onSuccess: () -> Unit) {
        val mapsLink = getGoogleMapsLink()
        val name = customerName.value
        val date = movingDate.value
        val stype = serviceType.value

        val message = """
Merhaba Kasımoğlu Nakliyat,

$name adına yeni bir taşıma başvurusu oluşturulmuştur.

Hizmet Türü:
$stype

Taşıma Tarihi:
$date

Rota:
$mapsLink

Sözleşme ID:
${_lastGeneratedId.value}

Sözleşme görselleri cihazıma başarıyla indirildi. Bir sonraki adımda bu görselleri mesaja ekleyerek ileteceğim.
        """.trimIndent()

        // Create the deep link URL with properly URL-encoded data
        val uriStr = "https://wa.me/905327146209?text=${Uri.encode(message)}"
        
        try {
            // Update WA status in SQLite
            viewModelScope.launch {
                val list = allRequests.value
                val item = list.firstOrNull { it.contractId == _lastGeneratedId.value }
                if (item != null) {
                    repository.update(item.copy(whatsAppSent = true))
                }
            }
            onSuccess()
            _toastMessage.value = "WhatsApp yönlendirmesi başlatılıyor..."
        } catch (e: Exception) {
            _toastMessage.value = "Hata: Yönlendirme başarısız oldu."
        }
    }

    // WEB DATA EXPORTER: POSTS to Apps Script Web App
    private suspend fun pushToGoogleSheetsSync(entity: RequestEntity): Boolean = withContext(Dispatchers.IO) {
        val url = googleScriptUrl.value
        if (url == "YOUR_GOOGLE_SCRIPT_URL" || url.trim().isEmpty() || !url.startsWith("http")) {
            Log.w("NakliyatViewModel", "Google Script URL placeholder remains untouched. Skipping POST.")
            return@withContext false
        }

        try {
            val jsonBody = JSONObject().apply {
                put("applyId", entity.contractId)
                put("timestamp", SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()).format(Date(entity.timestamp)))
                put("customerType", entity.customerType)
                put("serviceType", entity.serviceType)
                put("customerName", entity.customerName)
                put("customerPhone", entity.customerPhone)
                put("movingDate", entity.movingDate)
                put("tcOrTaxNo", entity.tcOrTaxNo)
                put("departure", entity.departureDistrict)
                put("destination", entity.destinationDistrict)
                put("departureFloor", entity.departureFloor)
                put("arrivalFloor", entity.arrivalFloor)
                put("elevator", entity.elevatorStatus)
                put("items", entity.itemsSerialized)
                put("companyName", entity.companyName)
                put("taxOffice", entity.taxOffice)
                put("invoicePreference", entity.invoicePreference)
                put("whatsappLink", getGoogleMapsLink())
            }

            val client = OkHttpClient()
            val reqBody = jsonBody.toString().toRequestBody("application/json; charset=utf-8".toMediaTypeOrNull())
            val request = Request.Builder()
                .url(url)
                .post(reqBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    Log.d("NakliyatViewModel", "Google Sheets Sync Successful!")
                    return@withContext true
                } else {
                    Log.e("NakliyatViewModel", "Google Sheets Sync Error: Code ${response.code}")
                    return@withContext false
                }
            }
        } catch (e: java.lang.Exception) {
            Log.e("NakliyatViewModel", "HTTP Post to Apps Script failed.", e)
            return@withContext false
        }
    }

    // MINI-CRM OPERATIONS CONTROLLERS (Updating dispatch status or assigning resources)
    fun assignVehicle(entity: RequestEntity, vehicle: String) {
        viewModelScope.launch {
            repository.update(entity.copy(assignedVehicle = vehicle))
            _toastMessage.value = "Başarılı: ${entity.contractId} için Araç güncellendi."
        }
    }

    fun assignPersonnel(entity: RequestEntity, staff: String) {
        viewModelScope.launch {
            repository.update(entity.copy(assignedPersonnel = staff))
            _toastMessage.value = "Başarılı: ${entity.contractId} için Personel güncellendi."
        }
    }

    fun updateOperationStatus(entity: RequestEntity, status: String) {
        viewModelScope.launch {
            repository.update(entity.copy(operationStatus = status))
            _toastMessage.value = "Başarılı: ${entity.contractId} durumu '$status' olarak güncellendi."
        }
    }

    fun deleteRequestLog(id: Int) {
        viewModelScope.launch {
            repository.deleteById(id)
            _toastMessage.value = "Kayıt başarıyla silindi."
        }
    }

    // HTML5 CANVAS-STYLE BITMAP GENERATOR (MULTIPLE PAGES INCLUDED FOR ARCHIVAL DEPTH)
    private fun generateContractsAsBitmaps(context: Context, contractId: String, createDate: String): List<Bitmap> {
        val list = mutableListOf<Bitmap>()

        // Page 1: Main Transport Contract ("Ana Sözleşme")
        val mainBitmap = drawContractPageOne(contractId, createDate)
        list.add(mainBitmap)

        // Page 2: Transport Inventory Manifest ("Eşya Keşif ve Sayım Cetveli")
        val manifestBitmap = drawContractPageTwo(contractId, createDate)
        list.add(manifestBitmap)

        return list
    }

    private fun drawContractPageOne(contractId: String, createDate: String): Bitmap {
        val width = 1000
        val height = 1500
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Canvas coloring rules: Pure White background (#FFFFFF)
        canvas.drawColor(PureWhite.toArgb())

        val paint = Paint().apply {
            isAntiAlias = true
        }

        // Draw outer borders with Pure Black (#000000) - No gray!
        paint.color = PureBlack.toArgb()
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 8f
        canvas.drawRect(25f, 25f, width - 25f, height - 25f, paint)

        paint.strokeWidth = 2f
        canvas.drawRect(35f, 35f, width - 35f, height - 35f, paint)

        // Section header division line
        paint.strokeWidth = 3f
        canvas.drawLine(35f, 150f, width - 35f, 150f, paint)
        canvas.drawLine(35f, 1100f, width - 35f, 1100f, paint)

        // Draw title in Pure Red (rgb(255, 0, 0)) and Black
        paint.style = Paint.Style.FILL
        paint.color = PureRed.toArgb()
        paint.textSize = 34f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("KASIMOĞLU NAKLİYAT", 50f, 85f, paint)

        paint.color = PureBlack.toArgb()
        paint.textSize = 24f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText("RESMİ TAŞIMACILIK VE LOJİSTİK SÖZLEŞMESİ", 50f, 125f, paint)

        // Print general parameters
        var yPos = 200f
        fun drawRow(label: String, value: String, isBold: Boolean = false) {
            paint.color = PureBlack.toArgb()
            paint.textSize = 20f
            paint.typeface = Typeface.create(Typeface.DEFAULT, if (isBold) Typeface.BOLD else Typeface.NORMAL)
            canvas.drawText(label, 60f, yPos, paint)

            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            val cleanVal = if (value.trim().isEmpty()) "-" else value
            canvas.drawText(cleanVal, 380f, yPos, paint)
            yPos += 45f
        }

        // Contract Header Meta
        paint.color = PureRed.toArgb()
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("I. GENEL BAŞVURU VE SÖZLEŞME DETAYLARI", 60f, yPos, paint)
        yPos += 50f

        drawRow("Sözleşme ID:", contractId, true)
        drawRow("Oluşturulma Saati:", createDate)
        drawRow("Operasyonel Hizmet:", serviceType.value, true)
        drawRow("Planlanan Taşıma Tarihi:", movingDate.value)
        drawRow("Müşteri Sınıfı:", customerType.value)

        // Section II: Customer Details
        yPos += 15f
        paint.color = PureRed.toArgb()
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("II. MÜŞTERİ YASAL BİLGİLERİ", 60f, yPos, paint)
        yPos += 50f

        drawRow("Müşteri Ad Soyad / Yetkili:", customerName.value)
        drawRow("Müşteri İletişim Hattı:", customerPhone.value)

        if (customerType.value == "Bireysel") {
            drawRow("T.C. Kimlik Numarası:", tcOrTaxNo.value)
        } else {
            drawRow("Kurumsal Şirket Ünvanı:", companyName.value, true)
            drawRow("Yasal Vergi Dairesi:", taxOffice.value)
            drawRow("Yasal Vergi Numarası:", tcOrTaxNo.value)
            drawRow("Firma İletişim Numarası:", companyPhone.value)
            drawRow("Firma E-Posta Adresi:", companyEmail.value)
            drawRow("E-Fatura Tercih Durumu:", invoicePreference.value)
        }

        // Section III: Move Location / Route Specs
        yPos += 15f
        paint.color = PureRed.toArgb()
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("III. LOJİSTİK VE ROTA PARAMETRELERİ", 60f, yPos, paint)
        yPos += 50f

        drawRow("Hizmet Çıkış Konumu (İstanbul):", departureDistrict.value)
        if (serviceType.value == "Şehirler Arası Taşıma") {
            drawRow("Hizmet Varış Konumu (İl Seçimi):", intercityDestinationCity.value, true)
            drawRow("Karayolu Yol Sigortası:", roadInsuranceStatus.value)
            drawRow("Tahmini Sefer Mesafesi:", "Hesaplanıyor (Uzun Yol)")
        } else {
            drawRow("Hizmet Varış Konumu (İstanbul):", destinationDistrict.value)
        }

        drawRow("Çıkış Noktası Kat Bilgisi:", "${departureFloor.value}. Kat")
        drawRow("Varış Noktası Kat Bilgisi:", "${arrivalFloor.value}. Kat")
        drawRow("Mobil Asansör Gereksinimi:", elevatorStatus.value, true)

        if (serviceType.value == "Eşya Depolama") {
            yPos += 15f
            paint.color = PureRed.toArgb()
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText("IV. DEPOLAMA ÖZEL PARAMETRELERİ", 60f, yPos, paint)
            yPos += 50f
            drawRow("Eşya Depolama Süresi:", storageDuration.value)
            drawRow("Depolama Güvence Türü:", storageType.value)
        }

        // Draw Legal Terms / Footer inside Page 1
        yPos = 1140f
        paint.color = PureBlack.toArgb()
        paint.textSize = 14f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText("HÜKÜM VE ŞARTLAR: Bu belge Kasımoğlu Nakliyat ile müşteri arasında ticari ve operasyonel", 60f, yPos, paint)
        yPos += 20f
        canvas.drawText("bir mutabakat oluşturulması amacıyla dinamik olarak tanzim edilmiştir. Taşıma sırasında", 60f, yPos, paint)
        yPos += 20f
        canvas.drawText("meydana gelebilecek durumlar için nakliye sigortası poliçesi taşıma günü ayrıca tanzim edilecektir.", 60f, yPos, paint)

        // Seals / Signatures section with Modern Minimal design (No grey!)
        yPos = 1270f
        paint.strokeWidth = 2f
        paint.color = PureBlack.toArgb()
        // Driver section divider
        canvas.drawLine(60f, yPos + 100f, 320f, yPos + 100f, paint)
        canvas.drawLine(width - 320f, yPos + 100f, width - 60f, yPos + 100f, paint)

        paint.style = Paint.Style.FILL
        paint.textSize = 18f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("ŞİRKET YETKİLİ KAŞE", 80f, yPos, paint)
        canvas.drawText("MÜŞTERİ ISLAK İMZA", width - 280f, yPos, paint)

        // Draw decorative minimal red stamps
        paint.color = PureRed.toArgb()
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 3f
        canvas.drawRect(70f, yPos + 15f, 290f, yPos + 85f, paint)
        paint.style = Paint.Style.FILL
        paint.textSize = 15f
        canvas.drawText("KASIMOĞLU LOJİSTİK A.Ş.", 80f, yPos + 45f, paint)
        canvas.drawText("ONAYLANDI", 130f, yPos + 75f, paint)

        return bitmap
    }

    private fun drawContractPageTwo(contractId: String, createDate: String): Bitmap {
        val width = 1000
        val height = 1500
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        canvas.drawColor(PureWhite.toArgb())

        val paint = Paint().apply {
            isAntiAlias = true
        }

        // Draw outer borders with Pure Black (#000000)
        paint.color = PureBlack.toArgb()
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 8f
        canvas.drawRect(25f, 25f, width - 25f, height - 25f, paint)

        paint.strokeWidth = 2f
        canvas.drawRect(35f, 35f, width - 35f, height - 35f, paint)

        // Section header division line
        paint.strokeWidth = 3f
        canvas.drawLine(35f, 150f, width - 35f, 150f, paint)

        // Draw title
        paint.style = Paint.Style.FILL
        paint.color = PureRed.toArgb()
        paint.textSize = 34f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("KASIMOĞLU NAKLİYAT", 50f, 85f, paint)

        paint.color = PureBlack.toArgb()
        paint.textSize = 24f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText("EK EKİPMAN & SEVKİYAT ENVANTERİ BEYANNAMESİ", 50f, 125f, paint)

        var yPos = 200f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textSize = 21f
        canvas.drawText("Sözleşme ID Ref: $contractId", 60f, yPos, paint)
        canvas.drawText("Kayıt Tarihi: $createDate", 500f, yPos, paint)

        yPos += 80f

        // Grid Title Table drawing
        paint.strokeWidth = 4f
        paint.color = PureBlack.toArgb()
        canvas.drawLine(60f, yPos, width - 60f, yPos, paint)
        canvas.drawLine(60f, yPos + 50f, width - 60f, yPos + 50f, paint)

        paint.textSize = 18f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Sıra No", 80f, yPos + 32f, paint)
        canvas.drawText("Taşınacak Eşya Tanımı / Tipi", 220f, yPos + 32f, paint)
        canvas.drawText("Miktar (Adet)", width - 210f, yPos + 32f, paint)

        yPos += 50f

        // Draw elements from State Item list
        _itemsList.value.forEachIndexed { i, item ->
            // Bottom rule for each row
            paint.strokeWidth = 1f
            paint.color = PureBlack.toArgb()
            canvas.drawLine(60f, yPos + 45f, width - 60f, yPos + 45f, paint)

            paint.textSize = 18f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            canvas.drawText("0${i + 1}", 95f, yPos + 30f, paint)
            canvas.drawText(item.first, 220f, yPos + 30f, paint)

            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.color = PureRed.toArgb()
            canvas.drawText("${item.second} Adet", width - 180f, yPos + 30f, paint)

            yPos += 45f
        }

        // Terms and guidelines under inventory list
        yPos += 100f
        paint.color = PureBlack.toArgb()
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textSize = 20f
        canvas.drawText("Dinamik Keşif ve Sayım Cetveli Yasal Hükümleri", 60f, yPos, paint)

        yPos += 45f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        paint.textSize = 16f
        canvas.drawText("1. Yukarıda listelenen tüm envanter kalemleri taşıma ekiplerince incelenmiştir.", 60f, yPos, paint)
        yPos += 30f
        canvas.drawText("2. Kırılacak veya paketleme gerektiren hassas eşyalar, şirket ambalajlarına sarılacaktır.", 60f, yPos, paint)
        yPos += 30f
        canvas.drawText("3. Sayım listesinde beyan edilmeyen diğer harici eşyalar yasal sorumluluk dışındadır.", 60f, yPos, paint)

        // Signature on manifest page too
        yPos = 1270f
        paint.strokeWidth = 2f
        canvas.drawLine(60f, yPos + 100f, 320f, yPos + 100f, paint)
        canvas.drawLine(width - 320f, yPos + 100f, width - 60f, yPos + 100f, paint)

        paint.textSize = 18f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("KASIMOĞLU DİREKTÖRÜ", 80f, yPos, paint)
        canvas.drawText("TAŞINAN ADINA İMZA", width - 280f, yPos, paint)

        return bitmap
    }

    private fun saveBitmapToExternalStorage(context: Context, bitmap: Bitmap, fileName: String): Uri? {
        var outputStream: OutputStream? = null
        var fileUri: Uri? = null

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                    put(MediaStore.MediaColumns.MIME_TYPE, "image/png")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }
                val contentResolver = context.contentResolver
                fileUri = contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                if (fileUri != null) {
                    outputStream = contentResolver.openOutputStream(fileUri)
                }
            } else {
                val directory = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                if (!directory.exists()) {
                    directory.mkdirs()
                }
                val file = File(directory, fileName)
                outputStream = FileOutputStream(file)
                fileUri = Uri.fromFile(file)
            }

            if (outputStream != null) {
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
            }
        } catch (e: Exception) {
            Log.e("NakliyatViewModel", "Görsel kaydetme hatası", e)
        } finally {
            outputStream?.flush()
            outputStream?.close()
        }
        return fileUri
    }
}
