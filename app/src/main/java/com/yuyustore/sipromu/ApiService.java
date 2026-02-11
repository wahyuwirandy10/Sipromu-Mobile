package com.yuyustore.sipromu;

import java.util.Map;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.FieldMap;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.Query;

public interface ApiService {

    // ✅ REGISTER (JSON)
    @POST("register.php")
    Call<Map<String, Object>> registerUser(@Body Map<String, String> data);

    // ✅ LOGIN (JSON)
    @POST("login.php")
    Call<Map<String, Object>> loginUser(@Body Map<String, String> data);

    // ✅ TAMBAH TRANSAKSI (FORM DATA)
    @FormUrlEncoded
    @POST("tambah_transaksi.php")
    Call<Map<String, Object>> tambahTransaksi(@FieldMap Map<String, String> data);

    // ✅ GET REKOMENDASI (FILTER KECAMATAN)
    @GET("get_rekomendasi.php")
    Call<Map<String, Object>> getRekomendasi(@Query("kecamatan") String kecamatan);

    // ✅ GET PROFIL
    @GET("get_profile.php")
    Call<Map<String, Object>> getProfile(@Query("email") String email);

    // ✅ UPDATE PROFIL (EDIT DATA USER)
    @FormUrlEncoded
    @POST("edit_profile.php")
    Call<Map<String, Object>> updateProfile(@FieldMap Map<String, String> data);

    // ✅ UPLOAD FOTO PROFIL
    @Multipart
    @POST("upload_foto.php")
    Call<Map<String, Object>> uploadFoto(
            @Part("email") RequestBody email,
            @Part MultipartBody.Part foto
    );
}
