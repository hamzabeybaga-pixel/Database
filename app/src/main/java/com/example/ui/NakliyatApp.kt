package com.example.ui

import android.app.DatePickerDialog
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.RequestEntity
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureBlackOpaque
import com.example.ui.theme.PureRed
import com.example.ui.theme.PureRedOpaque
import com.example.ui.theme.PureWhite
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

// List of all Istanbul districts for address selects
val istanbulDistricts = listOf(
    "Ataşehir", "Avcılar", "Bağcılar", "Bahçelievler", "Bakırköy", "Başakşehir",
    "Bayrampaşa", "Beşiktaş", "Beykoz", "Beylikdüzü", "Beyoğlu", "Büyükçekmece",
    "Çatalca", "Çekmeköy", "Esenler", "Esenyurt", "Eyüpsultan", "Fatih",
    "Gaziosmanpaşa", "Göztepe", "Güngören", "Kadıköy", "Kağıthane", "Kartal",
    "Küçükçekmece", "Maltepe", "Pendik", "Sancaktepe", "Sarıyer", "Silivri",
    "Sultanbeyli", "Sultangazi", "Şile", "Şişli", "Tuzla", "Ümraniye", "Üsküdar",
    "Zeytinburnu"
)

// List of all Turkish Cities for intercity selects
val turkeyCities = listOf(
    "Ankara", "İzmir", "Adana", "Adıyaman", "Afyonkarahisar", "Ağrı", "Amasya", "Antalya", "Artvin", "Aydın", "Balıkesir",
    "Bilecik", "Bingöl", "Bitlis", "Bolu", "Burdur", "Bursa", "Çanakkale", "Çankırı", "Çorum", "Denizli",
    "Diyarbakır", "Edirne", "Elazığ", "Erzincan", "Erzurum", "Eskişehir", "Gaziantep", "Giresun", "Gümüşhane", "Hakkari",
    "Hatay", "Isparta", "Mersin", "İstanbul", "Kars", "Kastamonu", "Kayseri", "Kırklareli", "Kırşehir",
    "Kocaeli", "Konya", "Kütahya", "Malatya", "Manisa", "Kahramanmaraş", "Mardin", "Muğla", "Muş", "Nevşehir",
    "Niğde", "Ordu", "Rize", "Sakarya", "Samsun", "Siirt", "Sinop", "Sivas", "Tekirdağ", "Tokat",
    "Trabzon", "Tunceli", "Şanlıurfa", "Uşak", "Van", "Yozgat", "Zonguldak", "Aksaray", "Bayburt", "Karaman",
    "Kırıkkale", "Batman", "Şırnak", "Bartın", "Ardahan", "Iğdır", "Yalova", "Karabük", "Kilis", "Osmaniye",
    "Düzce"
).sorted()

@Composable
fun NakliyatApp(
    viewModel: NakliyatViewModel = viewModel(),
    innerPadding: PaddingValues
) {
    val context = LocalContext.current
    val activeTab by viewModel.activeTab.collectAsState()
    val toastMessage by viewModel.toastMessage.collectAsState()
    val showContractDialog by viewModel.showContractDialog.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    // Handle incoming Toast alerts
    LaunchedEffect(toastMessage) {
        toastMessage?.let {
            // We can show simple Snackbar or Toast
            android.widget.Toast.makeText(context, it, android.widget.Toast.LENGTH_LONG).show()
            viewModel.clearToast()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite)
            .padding(innerPadding)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // BRANDING CORPORATE HEADER (Thick bottom border, ultra-bold, red-and-black style matching Brutalist instructions)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PureWhite)
                    .border(BorderStroke(3.dp, PureBlack))
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "KASIMOĞLU",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            color = PureRed,
                            lineHeight = 24.sp,
                            letterSpacing = (-1.5).sp
                        )
                    }
                    Text(
                        text = "NAKLİYAT",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = PureBlack,
                        lineHeight = 24.sp,
                        letterSpacing = (-1.5).sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "PROFESYONEL TAŞIMACILIK SİSTEMİ",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = PureBlack,
                        letterSpacing = 1.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .background(PureRed)
                        .border(BorderStroke(2.dp, PureBlack))
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "OPERASYON PANELİ",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        color = PureWhite,
                        letterSpacing = 0.5.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // MAIN SYSTEM SEGMENTED HEADER (No grays, extremely sharp brutalist red-and-black style, 3.dp borders)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .border(BorderStroke(3.dp, PureBlack)),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(if (activeTab == "Form") PureBlack else PureWhite)
                        .clickable { viewModel.setActiveTab("Form") }
                        .testTag("tab_customer_portal"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "MÜŞTERİ PORTALI",
                        color = if (activeTab == "Form") PureWhite else PureBlack,
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp,
                        letterSpacing = 0.5.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(3.dp)
                        .background(PureBlack)
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(if (activeTab == "Operations") PureBlack else PureWhite)
                        .clickable { viewModel.setActiveTab("Operations") }
                        .testTag("tab_operations_portal"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "OPERASYON PANELİ (CRM)",
                        color = if (activeTab == "Operations") PureWhite else PureBlack,
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp,
                        letterSpacing = 0.5.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Tabs Visibility Rendering (Responsive & clean spacing)
            if (activeTab == "Form") {
                CustomerFormView(viewModel = viewModel, context = context)
            } else {
                OperationsCRMView(viewModel = viewModel, context = context)
            }
        }

        // LOADING GRAPHICAL BLANKET
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PureBlackOpaque)
                    .clickable(enabled = false) {}, // Blocks interactions while processing
                contentAlignment = Alignment.Center
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(4.dp, PureBlack),
                    shape = RoundedCornerShape(0.dp), // Sharpened look
                    modifier = Modifier
                        .width(280.dp)
                        .padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(
                            color = PureRed,
                            strokeWidth = 6.dp,
                            modifier = Modifier.size(50.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "SÖZLEŞMELER HAZIRLANIYOR",
                            fontWeight = FontWeight.ExtraBold,
                            color = PureBlack,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Lütfen bekleyiniz, yasal evraklar ve sayım dökümleri tanzim ediliyor...",
                            color = PureBlack,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // DESIGN VERIFICATION MODAL / DIALOG POPUP PRE-WHATSAPP
        if (showContractDialog) {
            Dialog(onDismissRequest = { viewModel.dismissContractDialog() }) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(4.dp, PureBlack),
                    shape = RoundedCornerShape(0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .testTag("contract_ready_popup")
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = "Sözleşme Hazırlık Başarılı",
                            tint = PureRed,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "SÖZLEŞME HAZIRLANDI",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = PureBlack,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Taşıma sözleşmeniz başarıyla oluşturuldu.",
                            fontWeight = FontWeight.Bold,
                            color = PureBlack,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Aşağıdaki 2 sayfa PNG tanzim edilerek cihazınızın İndirilenler (Downloads) klasörüne kaydedilmiştir:\n" +
                                    "• kasimoglu-tasima-sozlesmesi.png (Ana Yasal Sözleşme)\n" +
                                    "• kasimoglu-tasima-sozlesmesi-sayfa-2.png (Envanter Cetveli)",
                            color = PureBlack,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                        Divider(color = PureBlack, thickness = 1.dp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Lütfen bir sonraki adımda yönlendirileceğiniz WhatsApp chat ekranında bu indirilen görselleri mesaja ekleyerek temsilcimize iletiniz.",
                            color = PureBlack,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = {
                                viewModel.dispatchWhatsAppTransition(context) {
                                    val launchIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/905327146209"))
                                    context.startActivity(launchIntent)
                                }
                                viewModel.dismissContractDialog()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PureRed),
                            border = BorderStroke(2.dp, PureBlack),
                            shape = RoundedCornerShape(0.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("continue_to_whatsapp_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Default.Share, contentDescription = "Sözleşme Paylaş", tint = PureWhite)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "WHATSAPP'A DEVAM ET",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp,
                                    color = PureWhite
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------------------------------------------
// CUSTOMER FORM VIEW (The main public front-end section)
// -------------------------------------------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerFormView(
    viewModel: NakliyatViewModel,
    context: Context
) {
    val customerType by viewModel.customerType.collectAsState()
    val serviceType by viewModel.serviceType.collectAsState()
    val customerName by viewModel.customerName.collectAsState()
    val customerPhone by viewModel.customerPhone.collectAsState()
    val movingDate by viewModel.movingDate.collectAsState()
    val departureDistrict by viewModel.departureDistrict.collectAsState()
    val destinationDistrict by viewModel.destinationDistrict.collectAsState()
    val departureFloor by viewModel.departureFloor.collectAsState()
    val arrivalFloor by viewModel.arrivalFloor.collectAsState()
    val elevatorStatus by viewModel.elevatorStatus.collectAsState()
    val tcOrTaxNo by viewModel.tcOrTaxNo.collectAsState()

    // Corporate info states
    val companyName by viewModel.companyName.collectAsState()
    val taxOffice by viewModel.taxOffice.collectAsState()
    val authorizedPerson by viewModel.authorizedPerson.collectAsState()
    val companyPhone by viewModel.companyPhone.collectAsState()
    val companyEmail by viewModel.companyEmail.collectAsState()
    val invoicePreference by viewModel.invoicePreference.collectAsState()
    val corporateReference by viewModel.corporateReference.collectAsState()

    // Storage states
    val storageDuration by viewModel.storageDuration.collectAsState()
    val storageType by viewModel.storageType.collectAsState()

    // Intercity states
    val intercityDestinationCity by viewModel.intercityDestinationCity.collectAsState()
    val roadInsuranceStatus by viewModel.roadInsuranceStatus.collectAsState()

    // Dynamic item states
    val itemsList by viewModel.itemsList.collectAsState()
    val customItemInput by viewModel.customItemInput.collectAsState()

    // Configuration url
    val googleScriptUrl by viewModel.googleScriptUrl.collectAsState()

    // Select lists drop states
    var showDepartureDrop by remember { mutableStateOf(false) }
    var showDestinationDrop by remember { mutableStateOf(false) }
    var showServiceDrop by remember { mutableStateOf(false) }
    var showStorageDurationDrop by remember { mutableStateOf(false) }
    var showStorageTypeDrop by remember { mutableStateOf(false) }
    var showIntercityCityDrop by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // HERO BRAND TITLE (Large executive styling)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(BorderStroke(4.dp, PureBlack))
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "KASIMOĞLU NAKLİYAT",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    color = PureRed,
                    textAlign = TextAlign.Center,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "ŞEHİR İÇİ VE ŞEHİRLER ARASI PROFESYONEL TAŞIMACILIK",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = PureBlack,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                Divider(color = PureBlack, thickness = 2.dp)
                Spacer(modifier = Modifier.height(16.dp))

                // Company contacts list
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Müşteri Temsilcisi / Tel:", fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                        Text("+90 216 339 33 28", color = PureRed, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                        Text("WhatsApp Destek Hattı:", fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                        Text("+90 532 714 62 09", color = PureRed, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Merkez: Göztepe, Damak Sokağı No: 3-5, 34730 Kadıköy/İstanbul",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = PureBlack
                )
                Text(
                    text = "Web: www.kasimoglunakliyat.com",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = PureRed,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.clickable {
                        val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://kasimoglunakliyat.com"))
                        context.startActivity(browserIntent)
                    }
                )
            }
        }

        // CUSTOMER TYPE SELECTOR (Bireysel vs Kurumsal)
        item {
            Column {
                Text(
                    text = "1. MÜŞTERİ TÜRÜ SEÇİMİ",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    color = PureBlack,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                 Row(
                     modifier = Modifier
                         .fillMaxWidth()
                         .height(50.dp)
                         .border(BorderStroke(3.dp, PureBlack))
                 ) {
                     Box(
                         modifier = Modifier
                             .weight(1.0f)
                             .fillMaxHeight()
                             .background(if (customerType == "Bireysel") PureBlack else PureWhite)
                             .clickable { viewModel.customerType.value = "Bireysel" }
                             .testTag("customer_type_bireysel"),
                         contentAlignment = Alignment.Center
                     ) {
                         Text(
                             text = "Bireysel Müşteri",
                             fontWeight = FontWeight.ExtraBold,
                             color = if (customerType == "Bireysel") PureWhite else PureBlack,
                             fontSize = 13.sp
                         )
                     }
                     Box(
                         modifier = Modifier
                             .fillMaxHeight()
                             .width(3.dp)
                             .background(PureBlack)
                     )
                     Box(
                         modifier = Modifier
                             .weight(1.0f)
                             .fillMaxHeight()
                             .background(if (customerType == "Kurumsal") PureBlack else PureWhite)
                             .clickable { viewModel.customerType.value = "Kurumsal" }
                             .testTag("customer_type_kurumsal"),
                         contentAlignment = Alignment.Center
                     ) {
                         Text(
                             text = "Kurumsal Müşteri",
                             fontWeight = FontWeight.ExtraBold,
                             color = if (customerType == "Kurumsal") PureWhite else PureBlack,
                             fontSize = 13.sp
                         )
                     }
                 }
            }
        }

        // SERVICE TYPE SELECTOR (Hizmet Seçimi)
        item {
            Column {
                Text(
                    text = "2. OPERASYONEL HİZMET TÜRÜ",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    color = PureBlack,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(BorderStroke(3.dp, PureBlack))
                        .clickable { showServiceDrop = true }
                        .padding(16.dp)
                        .testTag("service_type_selector")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = serviceType,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            color = PureBlack
                        )
                        Icon(Icons.Default.ArrowDropDown, contentDescription = "Hizmet Listesi Aç", tint = PureBlack)
                    }

                    DropdownMenu(
                        expanded = showServiceDrop,
                        onDismissRequest = { showServiceDrop = false },
                        modifier = Modifier.background(PureWhite).border(BorderStroke(2.dp, PureBlack))
                    ) {
                        val types = listOf(
                            "Ev Taşıma", "Ofis Taşıma", "Kurumsal Taşıma",
                            "Şehirler Arası Taşıma", "Eşya Depolama", "Parça Eşya Taşıma"
                        )
                        types.forEach { t ->
                            DropdownMenuItem(
                                text = { Text(t, fontWeight = FontWeight.Bold, color = PureBlack) },
                                onClick = {
                                    viewModel.serviceType.value = t
                                    showServiceDrop = false
                                }
                            )
                        }
                    }
                }
            }
        }

        // CENTRAL INFO FORM (Ad Soyad, Telefon, Tarih, TC/Vergi No)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "3. BAŞVURU SAHİBİ KİMLİK / İLETİŞİM BİLGİLERİ",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    color = PureBlack
                )

                // Name Surname Input
                OutlinedTextField(
                    value = customerName,
                    onValueChange = { viewModel.customerName.value = it },
                    label = { Text("Ad Soyad ", fontWeight = FontWeight.Bold, color = PureBlack) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PureRed,
                        unfocusedBorderColor = PureBlack,
                        focusedLabelColor = PureRed,
                        unfocusedLabelColor = PureBlack,
                        focusedTextColor = PureBlack,
                        unfocusedTextColor = PureBlack,
                        focusedContainerColor = PureWhite,
                        unfocusedContainerColor = PureWhite
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_customer_name"),
                    shape = RoundedCornerShape(0.dp)
                )

                // Phone Input
                OutlinedTextField(
                    value = customerPhone,
                    onValueChange = { viewModel.customerPhone.value = it },
                    label = { Text("Telefon Numarası", fontWeight = FontWeight.Bold, color = PureBlack) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PureRed,
                        unfocusedBorderColor = PureBlack,
                        focusedLabelColor = PureRed,
                        unfocusedLabelColor = PureBlack,
                        focusedTextColor = PureBlack,
                        unfocusedTextColor = PureBlack,
                        focusedContainerColor = PureWhite,
                        unfocusedContainerColor = PureWhite
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_customer_phone"),
                    shape = RoundedCornerShape(0.dp)
                )

                // Date Picker Interaction
                OutlinedTextField(
                    value = movingDate,
                    onValueChange = { },
                    readOnly = true,
                    label = { Text("Taşıma Tarihi", fontWeight = FontWeight.Bold, color = PureBlack) },
                    trailingIcon = {
                        IconButton(onClick = {
                            val calendar = Calendar.getInstance()
                            val datePickerDialog = DatePickerDialog(
                                context,
                                { _, year, month, dayOfMonth ->
                                    val picked = Calendar.getInstance().apply {
                                        set(Calendar.YEAR, year)
                                        set(Calendar.MONTH, month)
                                        set(Calendar.DAY_OF_MONTH, dayOfMonth)
                                    }
                                    val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                                    viewModel.movingDate.value = formatter.format(picked.time)
                                },
                                calendar.get(Calendar.YEAR),
                                calendar.get(Calendar.MONTH),
                                calendar.get(Calendar.DAY_OF_MONTH)
                            )
                            datePickerDialog.show()
                        }) {
                            Icon(Icons.Default.CalendarToday, contentDescription = "Tarih Seç", tint = PureRed)
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PureRed,
                        unfocusedBorderColor = PureBlack,
                        focusedLabelColor = PureRed,
                        unfocusedLabelColor = PureBlack,
                        focusedTextColor = PureBlack,
                        unfocusedTextColor = PureBlack,
                        focusedContainerColor = PureWhite,
                        unfocusedContainerColor = PureWhite
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_moving_date"),
                    shape = RoundedCornerShape(0.dp)
                )

                // Dynamic Tax / TC display depending on Client choice
                if (customerType == "Bireysel") {
                    OutlinedTextField(
                        value = tcOrTaxNo,
                        onValueChange = { if (it.length <= 11) viewModel.tcOrTaxNo.value = it },
                        label = { Text("T.C. Kimlik Numarası (Zorunlu)", fontWeight = FontWeight.Bold, color = PureBlack) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        placeholder = { Text("11 Haneli T.C. No girin", color = Color.Gray) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PureRed,
                            unfocusedBorderColor = PureBlack,
                            focusedLabelColor = PureRed,
                            unfocusedLabelColor = PureBlack,
                            focusedTextColor = PureBlack,
                            unfocusedTextColor = PureBlack,
                            focusedContainerColor = PureWhite,
                            unfocusedContainerColor = PureWhite
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_tc_no"),
                        shape = RoundedCornerShape(0.dp)
                    )
                }
            }
        }

        // CORPORATE FIELDS SUB-CARD (Shows only if Kurumsal is active)
        if (customerType == "Kurumsal") {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(BorderStroke(3.dp, PureBlack))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "KURUMSAL ŞİRKET DETAYLARI",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = PureRed
                    )

                    OutlinedTextField(
                        value = companyName,
                        onValueChange = { viewModel.companyName.value = it },
                        label = { Text("Firma Resmi Ünvanı", fontWeight = FontWeight.Bold, color = PureBlack) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PureRed,
                            unfocusedBorderColor = PureBlack,
                            focusedLabelColor = PureRed,
                            unfocusedLabelColor = PureBlack
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(0.dp)
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = taxOffice,
                            onValueChange = { viewModel.taxOffice.value = it },
                            label = { Text("Vergi Dairesi", fontWeight = FontWeight.Bold, color = PureBlack) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PureRed,
                                unfocusedBorderColor = PureBlack,
                                focusedLabelColor = PureRed,
                                unfocusedLabelColor = PureBlack
                            ),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(0.dp)
                        )

                        OutlinedTextField(
                            value = tcOrTaxNo,
                            onValueChange = { if (it.length <= 10) viewModel.tcOrTaxNo.value = it },
                            label = { Text("Vergi No", fontWeight = FontWeight.Bold, color = PureBlack) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PureRed,
                                unfocusedBorderColor = PureBlack,
                                focusedLabelColor = PureRed,
                                unfocusedLabelColor = PureBlack
                            ),
                            modifier = Modifier.weight(1.5f),
                            shape = RoundedCornerShape(0.dp)
                        )
                    }

                    OutlinedTextField(
                        value = authorizedPerson,
                        onValueChange = { viewModel.authorizedPerson.value = it },
                        label = { Text("Yasal Temsilci / Yetkili Kişi", fontWeight = FontWeight.Bold, color = PureBlack) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PureRed,
                            unfocusedBorderColor = PureBlack,
                            focusedLabelColor = PureRed,
                            unfocusedLabelColor = PureBlack
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(0.dp)
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = companyPhone,
                            onValueChange = { viewModel.companyPhone.value = it },
                            label = { Text("Firma Telefonu", fontWeight = FontWeight.Bold, color = PureBlack) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PureRed,
                                unfocusedBorderColor = PureBlack,
                                focusedLabelColor = PureRed,
                                unfocusedLabelColor = PureBlack
                            ),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(0.dp)
                        )

                        OutlinedTextField(
                            value = companyEmail,
                            onValueChange = { viewModel.companyEmail.value = it },
                            label = { Text("E-Posta", fontWeight = FontWeight.Bold, color = PureBlack) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PureRed,
                                unfocusedBorderColor = PureBlack,
                                focusedLabelColor = PureRed,
                                unfocusedLabelColor = PureBlack
                            ),
                            modifier = Modifier.weight(1.2f),
                            shape = RoundedCornerShape(0.dp)
                        )
                    }

                    // Invoice Preferences Toggle List
                    Column {
                        Text("E-Fatura / Belge Tercihi", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(40.dp)
                                .border(BorderStroke(3.dp, PureBlack))
                        ) {
                            val prefs = listOf("E-Fatura", "E-Arşiv", "Fiziksel")
                            prefs.forEachIndexed { index, p ->
                                if (index > 0) {
                                    Box(modifier = Modifier.fillMaxHeight().width(3.dp).background(PureBlack))
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .background(if (invoicePreference == p) PureBlack else PureWhite)
                                        .clickable { viewModel.invoicePreference.value = p },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        p,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.sp,
                                        color = if (invoicePreference == p) PureWhite else PureBlack
                                    )
                                }
                            }
                        }
                    }

                    // Mandatory Reference details textarea
                    OutlinedTextField(
                        value = corporateReference,
                        onValueChange = { viewModel.corporateReference.value = it },
                        label = { Text("Çalışılan Referans Şirketler / Taşınma Notu *", fontWeight = FontWeight.Bold, color = PureBlack) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PureRed,
                            unfocusedBorderColor = PureBlack,
                            focusedLabelColor = PureRed,
                            unfocusedLabelColor = PureBlack
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
                        shape = RoundedCornerShape(0.dp)
                    )
                }
            }
        }

        // STORAGE SPECIFIC FIELDS CARD
        if (serviceType == "Eşya Depolama") {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(BorderStroke(3.dp, PureBlack))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "EŞYA DEPOLAMA PARAMETRELERİ",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = PureRed
                    )

                    // Storage Type selector
                    Column {
                        Text("Depolama Şekli", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(BorderStroke(2.dp, PureBlack))
                                .clickable { showStorageTypeDrop = true }
                                .padding(12.dp)
                        ) {
                            Text(storageType, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            DropdownMenu(
                                expanded = showStorageTypeDrop,
                                onDismissRequest = { showStorageTypeDrop = false },
                                modifier = Modifier.background(PureWhite).border(BorderStroke(2.dp, PureBlack))
                            ) {
                                val sTypes = listOf("Oda Depolama", "Full Depo", "Parça Depolama")
                                sTypes.forEach { s ->
                                    DropdownMenuItem(
                                        text = { Text(s, color = PureBlack) },
                                        onClick = {
                                            viewModel.storageType.value = s
                                            showStorageTypeDrop = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Storage Duration selector
                    Column {
                        Text("Depolama Süre Sözleşmesi", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(BorderStroke(2.dp, PureBlack))
                                .clickable { showStorageDurationDrop = true }
                                .padding(12.dp)
                        ) {
                            Text(storageDuration, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            DropdownMenu(
                                expanded = showStorageDurationDrop,
                                onDismissRequest = { showStorageDurationDrop = false },
                                modifier = Modifier.background(PureWhite).border(BorderStroke(2.dp, PureBlack))
                            ) {
                                val durs = listOf("1 Ay", "3 Ay", "6 Ay", "1 Yıl", "Uzun Süreli (Belirsiz)")
                                durs.forEach { d ->
                                    DropdownMenuItem(
                                        text = { Text(d, color = PureBlack) },
                                        onClick = {
                                            viewModel.storageDuration.value = d
                                            showStorageDurationDrop = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // INTERCITY LOGISTICS CARD
        if (serviceType == "Şehirler Arası Taşıma") {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(BorderStroke(3.dp, PureBlack))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "ŞEHİRLER ARASI SEVKİYAT AYARLARI",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = PureRed
                    )

                    // Target Turkey City select dropdown
                    Column {
                        Text("Varış Noktası (Türkiye İl Seçimi)*", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(BorderStroke(2.dp, PureBlack))
                                .clickable { showIntercityCityDrop = true }
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(intercityDestinationCity, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Icon(Icons.Default.ArrowDropDown, contentDescription = "İller listesini aç")
                            }

                            DropdownMenu(
                                expanded = showIntercityCityDrop,
                                onDismissRequest = { showIntercityCityDrop = false },
                                modifier = Modifier.size(width = 240.dp, height = 300.dp).background(PureWhite).border(BorderStroke(2.dp, PureBlack))
                            ) {
                                turkeyCities.forEach { city ->
                                    DropdownMenuItem(
                                        text = { Text(city, color = PureBlack) },
                                        onClick = {
                                            viewModel.intercityDestinationCity.value = city
                                            showIntercityCityDrop = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // SIGORTA (Long route road sigortasi) toggle selection
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Karayolları Yol Sigortası", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("Eşya değer dökümüne göre poliçe tanzim edilir.", fontSize = 10.sp, color = PureBlack)
                        }

                        Switch(
                            checked = roadInsuranceStatus == "Var",
                            onCheckedChange = { viewModel.roadInsuranceStatus.value = if (it) "Var" else "Yok" },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = PureWhite,
                                checkedTrackColor = PureRed,
                                uncheckedThumbColor = PureBlack,
                                uncheckedTrackColor = PureWhite
                            )
                        )
                    }
                }
            }
        }

        // COMPREHENSIVE ADDRESS FIELDS SECTION
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "4. LOJİSTİK ADRESLER (MANUEL YAZIM YASAKTIR)",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    color = PureBlack
                )

                // Departure Drop Picker
                Column {
                    Text("Nereden (Hizmet Çıkış İlçesi)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(BorderStroke(2.dp, PureBlack))
                            .clickable { showDepartureDrop = true }
                            .padding(12.dp)
                            .testTag("departure_district_box")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(departureDistrict, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Icon(Icons.Default.ArrowDropDown, contentDescription = "Aç")
                        }

                        DropdownMenu(
                            expanded = showDepartureDrop,
                            onDismissRequest = { showDepartureDrop = false },
                            modifier = Modifier.size(width = 240.dp, height = 300.dp).background(PureWhite).border(BorderStroke(2.dp, PureBlack))
                        ) {
                            istanbulDistricts.forEach { dist ->
                                DropdownMenuItem(
                                    text = { Text(dist, color = PureBlack) },
                                    onClick = {
                                        viewModel.departureDistrict.value = dist
                                        showDepartureDrop = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Destination Drop Picker (Enabled only if not under Intercity mode)
                if (serviceType != "Şehirler Arası Taşıma") {
                    Column {
                        Text("Nereye (Hizmet Varış İlçesi)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(BorderStroke(2.dp, PureBlack))
                                .clickable { showDestinationDrop = true }
                                .padding(12.dp)
                                .testTag("destination_district_box")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(destinationDistrict, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Icon(Icons.Default.ArrowDropDown, contentDescription = "Aç")
                            }

                            DropdownMenu(
                                expanded = showDestinationDrop,
                                onDismissRequest = { showDestinationDrop = false },
                                modifier = Modifier.size(width = 240.dp, height = 300.dp).background(PureWhite).border(BorderStroke(2.dp, PureBlack))
                            ) {
                                istanbulDistricts.forEach { dist ->
                                    DropdownMenuItem(
                                        text = { Text(dist, color = PureBlack) },
                                        onClick = {
                                            viewModel.destinationDistrict.value = dist
                                            showDestinationDrop = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // FLOORS AND ELEVATOR MANAGER
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "5. KAT VE ASANSÖR DURUMU",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    color = PureBlack
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = departureFloor,
                        onValueChange = { viewModel.departureFloor.value = it },
                        label = { Text("Çıkış Katı", fontWeight = FontWeight.Bold, color = PureBlack) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PureRed,
                            unfocusedBorderColor = PureBlack,
                            focusedLabelColor = PureRed,
                            unfocusedLabelColor = PureBlack
                        ),
                        modifier = Modifier.weight(1.0f),
                        shape = RoundedCornerShape(0.dp)
                    )

                    OutlinedTextField(
                        value = arrivalFloor,
                        onValueChange = { viewModel.arrivalFloor.value = it },
                        label = { Text("Varış Katı", fontWeight = FontWeight.Bold, color = PureBlack) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PureRed,
                            unfocusedBorderColor = PureBlack,
                            focusedLabelColor = PureRed,
                            unfocusedLabelColor = PureBlack
                        ),
                        modifier = Modifier.weight(1.0f),
                        shape = RoundedCornerShape(0.dp)
                    )
                }

                // Mobile Elevator Status options Row (Var vs Yok)
                Column {
                    Text("Mobil Dış Cephe Asansörü İstiyor musunuz?", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .border(BorderStroke(2.dp, PureBlack))
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .background(if (elevatorStatus == "Var") PureBlack else PureWhite)
                                .clickable { viewModel.elevatorStatus.value = "Var" },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "ASANSÖR VAR",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp,
                                color = if (elevatorStatus == "Var") PureWhite else PureBlack
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .width(2.dp)
                                .background(PureBlack)
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .background(if (elevatorStatus == "Yok") PureBlack else PureWhite)
                                .clickable { viewModel.elevatorStatus.value = "Yok" },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "ASANSÖR YOK",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp,
                                color = if (elevatorStatus == "Yok") PureWhite else PureBlack
                            )
                        }
                    }
                }
            }
        }

        // DYNAMIC transport item matrices (EŞYA LİSTEM)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "6. DİNAMİK EŞYA ENVENTER YÖNETİMİ",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    color = PureBlack
                )

                // Item input and red "Eşya Ekle" button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = customItemInput,
                        onValueChange = { viewModel.customItemInput.value = it },
                        label = { Text("Taşınacak Eşya Adı girin...", fontWeight = FontWeight.Bold, color = PureBlack) },
                        placeholder = { Text("Buzdolabı, Koltuk, vb", color = Color.Gray) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PureRed,
                            unfocusedBorderColor = PureBlack,
                            focusedLabelColor = PureRed,
                            unfocusedLabelColor = PureBlack
                        ),
                        modifier = Modifier
                            .weight(1.0f)
                            .testTag("item_input"),
                        shape = RoundedCornerShape(0.dp)
                    )

                    Button(
                        onClick = { viewModel.addItem() },
                        colors = ButtonDefaults.buttonColors(containerColor = PureRed),
                        border = BorderStroke(2.dp, PureBlack),
                        shape = RoundedCornerShape(0.dp),
                        modifier = Modifier
                            .height(56.dp)
                            .testTag("item_add_button")
                    ) {
                        Text(
                            "Eşya Ekle",
                            color = PureWhite,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Displaying items cards
                if (itemsList.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(BorderStroke(2.dp, PureBlack))
                            .background(PureWhite)
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Henüz eşya eklenmedi. Lütfen taşınmasını istediğiniz eşyaları yukarıdan ekleyiniz.",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = PureBlack,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        itemsList.forEachIndexed { idx, item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(BorderStroke(2.dp, PureBlack))
                                    .background(PureWhite)
                                    .padding(vertical = 8.dp, horizontal = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Inventory, contentDescription = null, tint = PureRed, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = item.first,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = PureBlack
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    // Decrement [-] button
                                    Button(
                                        onClick = { viewModel.decrementItem(idx) },
                                        colors = ButtonDefaults.buttonColors(containerColor = PureWhite),
                                        contentPadding = PaddingValues(0.dp),
                                        border = BorderStroke(2.dp, PureBlack),
                                        shape = RoundedCornerShape(0.dp),
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Text("-", color = PureBlack, fontWeight = FontWeight.Bold)
                                    }

                                    Box(
                                        modifier = Modifier
                                            .size(width = 44.dp, height = 32.dp)
                                            .border(BorderStroke(2.dp, PureBlack)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = item.second.toString(),
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 13.sp,
                                            color = PureBlack
                                        )
                                    }

                                    // Increment [+] button
                                    Button(
                                        onClick = { viewModel.incrementItem(idx) },
                                        colors = ButtonDefaults.buttonColors(containerColor = PureRed),
                                        contentPadding = PaddingValues(0.dp),
                                        border = BorderStroke(2.dp, PureBlack),
                                        shape = RoundedCornerShape(0.dp),
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Text("+", color = PureWhite, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // GOOGLE MAPS PREVIEW & CLOUD GOOGLE SCRIPT CONFIGURATION
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(BorderStroke(3.dp, PureBlack))
                    .background(PureWhite)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "GOOGLE MAPS ROTA OLUŞTURUCU",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = PureRed
                )
                Text(
                    text = "Seçilen ilçelere göre otomatik lojistik mesafe rotası çıkarılmıştır:",
                    fontSize = 12.sp,
                    color = PureBlack
                )

                Text(
                    text = viewModel.getGoogleMapsLink(),
                    fontSize = 11.sp,
                    color = PureRed,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable {
                        val mapsIntent = Intent(Intent.ACTION_VIEW, Uri.parse(viewModel.getGoogleMapsLink()))
                        context.startActivity(mapsIntent)
                    }
                )

                Spacer(modifier = Modifier.height(4.dp))
                Divider(color = PureBlack, thickness = 1.dp)
                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "GOOGLE SHEETS API AYARI",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = PureBlack
                )
                OutlinedTextField(
                    value = googleScriptUrl,
                    onValueChange = { viewModel.googleScriptUrl.value = it },
                    label = { Text("Google Apps Script Web App URL", color = PureBlack) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PureRed,
                        unfocusedBorderColor = PureBlack
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(0.dp)
                )
            }
        }

        // GRAND FINAL: PREPARE AND DISPATCH SÖZLEŞMEYI HAZIRLA Buton
        item {
            Button(
                onClick = { viewModel.processSubmission(context) { _, _ -> } },
                colors = ButtonDefaults.buttonColors(containerColor = PureRed),
                border = BorderStroke(3.dp, PureBlack),
                shape = RoundedCornerShape(0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .testTag("submit_application_button")
            ) {
                Text(
                    "Sözleşmeyi Hazırla ve Gönder",
                    color = PureWhite,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp
                )
            }
        }
    }
}

// -------------------------------------------------------------------------------------------------
// OPERATIONS / CRM VIEW (Tab page 2 containing previous records SQLite lists)
// -------------------------------------------------------------------------------------------------
@Composable
fun OperationsCRMView(
    viewModel: NakliyatViewModel,
    context: Context
) {
    val allRecords by viewModel.allRequests.collectAsState()

    if (allRecords.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PureWhite)
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.Storage, contentDescription = null, modifier = Modifier.size(48.dp), tint = PureRed)
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "OPERASYON GEÇMİŞİ BULUNMADI",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    color = PureBlack,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Sistem üzerinde henüz bir nakliyat başvurusu tanzim edilmemiştir. Lütfen öncelikle yeni bir başvuru formu doldurunuz.",
                    fontSize = 12.sp,
                    color = PureBlack,
                    textAlign = TextAlign.Center
                )
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(PureWhite),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(BorderStroke(2.dp, PureBlack))
                        .padding(16.dp)
                ) {
                    Text(
                        text = "AKILLI OPERASYON PANELİ & MINI-CRM",
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        color = PureRed
                    )
                    Text(
                        text = "Toplam tescilli başvuru dökümü: ${allRecords.size} Nakliye Evrakı. Burası üzerinden saha ekiplerini ve sevkiyat araçlarını planlayabilirsiniz.",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = PureBlack
                    )
                }
            }

            items(allRecords) { rec ->
                CRMRequestCard(record = rec, viewModel = viewModel, context = context)
            }
        }
    }
}

@Composable
fun CRMRequestCard(
    record: RequestEntity,
    viewModel: NakliyatViewModel,
    context: Context
) {
    // State indicators details
    var carMenuOpen by remember { mutableStateOf(false) }
    var staffMenuOpen by remember { mutableStateOf(false) }
    var statusMenuOpen by remember { mutableStateOf(false) }

    val formattedDate = remember(record.timestamp) {
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
        sdf.format(Date(record.timestamp))
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(2.dp, PureBlack),
        shape = RoundedCornerShape(0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("crm_record_card_${record.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Document code and State header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = record.contractId,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    color = PureRed
                )

                // Dispatch badge
                Box(
                    modifier = Modifier
                        .background(if (record.operationStatus == "Tamamlandı") Color.Black else PureRed)
                        .border(BorderStroke(1.dp, PureBlack))
                        .clickable { statusMenuOpen = true }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = record.operationStatus.uppercase(Locale.getDefault()),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = PureWhite
                        )
                        Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(12.dp), tint = PureWhite)
                    }

                    // Operation state options dropdown
                    DropdownMenu(
                        expanded = statusMenuOpen,
                        onDismissRequest = { statusMenuOpen = false },
                        modifier = Modifier.background(PureWhite).border(BorderStroke(2.dp, PureBlack))
                    ) {
                        val stats = listOf("Sıra Bekliyor", "Yolda", "Tamamlandı", "Depoda")
                        stats.forEach { s ->
                            DropdownMenuItem(
                                text = { Text(s, color = PureBlack, fontWeight = FontWeight.Bold) },
                                onClick = {
                                    viewModel.updateOperationStatus(record, s)
                                    statusMenuOpen = false
                                }
                            )
                        }
                    }
                }
            }

            Divider(color = PureBlack)

            // General meta fields
            CRMDetailRow(label = "Tarih / Saat:", value = formattedDate)
            CRMDetailRow(label = "Hizmet Tipi:", value = record.serviceType, isBoldValue = true)
            CRMDetailRow(label = "Müşteri Sınıfı:", value = "${record.customerType} (${record.customerName})")
            CRMDetailRow(label = "İletişim Tel:", value = record.customerPhone)

            if (record.customerType == "Bireysel") {
                CRMDetailRow(label = "TC Kimlik No:", value = record.tcOrTaxNo)
            } else {
                CRMDetailRow(label = "Firma Ünvanı:", value = record.companyName, isBoldValue = true)
                CRMDetailRow(label = "Vergi Detay:", value = "${record.taxOffice} D. / No: ${record.tcOrTaxNo}")
                CRMDetailRow(label = "E-Fatura Tercih:", value = record.invoicePreference)
                CRMDetailRow(label = "Kurumsal Referans:", value = record.corporateReference)
            }

            // Route specifics
            CRMDetailRow(
                label = "Güzergah / Plan:",
                value = "${record.departureDistrict} ➔ ${record.destinationDistrict}"
            )
            CRMDetailRow(
                label = "Müşteri Katlar:",
                value = "Çıkış Floor: ${record.departureFloor}. Kat | Varış: ${record.arrivalFloor}. Kat"
            )
            CRMDetailRow(label = "Asansör Gerekli mi:", value = record.elevatorStatus)

            if (record.storageDuration.isNotEmpty()) {
                CRMDetailRow(label = "Depolama Süre / Tip:", value = "${record.storageDuration} / ${record.storageType}")
            }

            // Transport items list
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PureRedOpaque)
                    .border(BorderStroke(1.dp, PureBlack))
                    .padding(8.dp)
            ) {
                Text(
                    text = "BEYAN EDİLEN EŞYA LİSTESİ:",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = PureRed
                )
                Text(
                    text = record.itemsSerialized,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = PureBlack
                )
            }

            // Dispatch transmissions state indicators
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (record.sheetsSent) Icons.Default.CloudQueue else Icons.Default.CloudOff,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = if (record.sheetsSent) PureRed else PureBlack
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (record.sheetsSent) "Sheets'e Çekildi" else "Sheets Kaydı Yok",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = PureBlack
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (record.whatsAppSent) Icons.Default.ThumbUp else Icons.Default.SmsFailed,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = if (record.whatsAppSent) PureRed else PureBlack
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (record.whatsAppSent) "Müşteri WA Açtı" else "WA Yönlenmedi",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = PureBlack
                    )
                }
            }

            Divider(color = PureBlack, thickness = 1.dp)

            // OPERATIONS SCHEDULER (Truck assignation & crew sizing dropdown)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Vehicle assign picker
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .border(BorderStroke(1.dp, PureBlack))
                        .clickable { carMenuOpen = true }
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "🚚 " + record.assignedVehicle,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = PureBlack
                        )
                        Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(12.dp))
                    }

                    DropdownMenu(
                        expanded = carMenuOpen,
                        onDismissRequest = { carMenuOpen = false },
                        modifier = Modifier.background(PureWhite).border(BorderStroke(1.dp, PureBlack))
                    ) {
                        val cars = listOf("Kamyon (10 Teker)", "Büyük Kamyonet", "Midi Kamyon", "Cam Panelvan")
                        cars.forEach { c ->
                            DropdownMenuItem(
                                text = { Text(c, color = PureBlack) },
                                onClick = {
                                    viewModel.assignVehicle(record, c)
                                    carMenuOpen = false
                                }
                            )
                        }
                    }
                }

                // Crews size picker
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .border(BorderStroke(1.dp, PureBlack))
                        .clickable { staffMenuOpen = true }
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "👥 " + record.assignedPersonnel,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = PureBlack
                        )
                        Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(12.dp))
                    }

                    DropdownMenu(
                        expanded = staffMenuOpen,
                        onDismissRequest = { staffMenuOpen = false },
                        modifier = Modifier.background(PureWhite).border(BorderStroke(1.dp, PureBlack))
                    ) {
                        val crew = listOf("1 Şoför + 2 Eleman", "1 Şoför + 4 Eleman", "2 Şoför + 5 Eleman (Kurumsal)", "Yalnız Araç (Sürücülü)")
                        crew.forEach { cr ->
                            DropdownMenuItem(
                                text = { Text(cr, color = PureBlack) },
                                onClick = {
                                    viewModel.assignPersonnel(record, cr)
                                    staffMenuOpen = false
                                }
                            )
                        }
                    }
                }
            }

            // QUICK SYSTEM ACTION CHEEK (Delete buttons and maps links)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Outlined Map button
                OutlinedButton(
                    onClick = {
                        val mapsLink = if (record.serviceType == "Şehirler Arası Taşıma") {
                            "https://www.google.com/maps/dir/${record.departureDistrict}+Istanbul/${record.destinationDistrict}/"
                        } else {
                            "https://www.google.com/maps/dir/${record.departureDistrict}+Istanbul/${record.destinationDistrict}+Istanbul/"
                        }
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(mapsLink)))
                    },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PureRed),
                    border = BorderStroke(1.dp, PureRed),
                    shape = RoundedCornerShape(0.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                    modifier = Modifier.height(32.dp)
                ) {
                    Icon(Icons.Default.Directions, contentDescription = null, modifier = Modifier.size(12.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("HARİTA ROTASI", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }

                // Delete Button
                IconButton(
                    onClick = { viewModel.deleteRequestLog(record.id) },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteForever,
                        contentDescription = "Kaydı sil ve iptal et",
                        tint = PureRed,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun CRMDetailRow(label: String, value: String, isBoldValue: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = PureBlack
        )
        Text(
            text = if (value.trim().isEmpty()) "-" else value,
            fontSize = 12.sp,
            fontWeight = if (isBoldValue) FontWeight.ExtraBold else FontWeight.Bold,
            color = if (isBoldValue) PureRed else PureBlack,
            textAlign = TextAlign.End
        )
    }
}

// -------------------------------------------------------------------------------------------------
// EXTRA RENDER HELPERS - Size layout extractor
// -------------------------------------------------------------------------------------------------
fun Modifier.size(sizeSize: androidx.compose.ui.unit.Dp): Modifier = this.size(sizeSize, sizeSize)
