package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "nakliyat_requests")
data class RequestEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val contractId: String,
    val timestamp: Long,
    val customerType: String, // "Bireysel" or "Kurumsal"
    val serviceType: String, // "Ev Taşıma", "Ofis Taşıma", "Kurumsal Taşıma", "Şehirler Arası Taşıma", "Eşya Depolama", "Parça Eşya Taşıma"
    val customerName: String,
    val customerPhone: String,
    val movingDate: String,
    val departureDistrict: String,
    val destinationDistrict: String,
    val departureFloor: String,
    val arrivalFloor: String,
    val elevatorStatus: String, // "Var" or "Yok"
    val itemsSerialized: String, // e.g. "Buzdolabı (2); L Koltuk (1)"
    val tcOrTaxNo: String,
    
    // Corporate fields
    val companyName: String = "",
    val taxOffice: String = "",
    val authorizedPerson: String = "",
    val companyPhone: String = "",
    val companyEmail: String = "",
    val invoicePreference: String = "", // "E-Fatura", "E-Arşiv", "Fiziksel Fatura"
    val corporateReference: String = "",
    
    // Storage fields
    val storageDuration: String = "", // e.g., "3 Ay"
    val storageType: String = "", // "Oda Depolama", "Full Depo", "Parça Depolama"
    
    // Intercity fields
    val intercityDestinationCity: String = "",
    val intercityEstimatedKm: Int = 0,
    val roadInsuranceStatus: String = "Var", // "Var" or "Yok"
    
    // Transmission flags
    val whatsAppSent: Boolean = false,
    val sheetsSent: Boolean = false,
    
    // CRM & Operations Panel Fields
    val assignedVehicle: String = "Sınıflandırılmadı", // e.g. "Kamyon", "Cam Panelvan", "Midi Kamyon"
    val assignedPersonnel: String = "Sıralandırılmadı", // e.g. "Mehmet Usta + 2 Taşıyıcı", "4 Taşıyıcı"
    val operationStatus: String = "Sıra Bekliyor" // "Sıra Bekliyor", "Yolda", "Tamamlandı", "Depoda"
) : Serializable
