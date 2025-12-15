package com.kelompok.pharmastock.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class MedicineResponse {

    @SerializedName("medicines")
    private List<MedicineItem> medicines;

    public List<MedicineItem> getMedicines() { return medicines; }

    public static class MedicineItem {
        @SerializedName("medicine_name")
        private String medicineName;

        // TAMBAHAN BARU: HARGA
        @SerializedName("price")
        private String price;

        public String getMedicineName() { return medicineName; }
        public String getPrice() { return price; } // Getter Harga
    }
}