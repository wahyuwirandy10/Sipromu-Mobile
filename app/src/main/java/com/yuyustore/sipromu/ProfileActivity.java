package com.yuyustore.sipromu;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.widget.Toast;
import android.widget.TextView;
import android.widget.Button;

import com.bumptech.glide.Glide;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.io.File;
import java.io.IOException;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileActivity extends AppCompatActivity {

    private CircleImageView imgProfile;
    private TextView tvNamaLengkap, tvEmail, tvKategori, tvKecamatan, tvDesa;
    private Button btnGantiFoto, btnLogout, btnEditProfil;
    private BottomNavigationView bottomNavigationView;

    private static final int REQUEST_CAMERA = 101;
    private static final int REQUEST_GALLERY = 102;
    private Uri photoUri;

    private String emailUser = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        imgProfile = findViewById(R.id.imgProfile);
        tvNamaLengkap = findViewById(R.id.tvNamaLengkap);
        tvEmail = findViewById(R.id.tvEmail);
        tvKategori = findViewById(R.id.tvKategori);
        tvKecamatan = findViewById(R.id.tvKecamatan);
        tvDesa = findViewById(R.id.tvDesa);

        btnGantiFoto = findViewById(R.id.btnGantiFoto);
        btnEditProfil = findViewById(R.id.btnEditProfil);
        btnLogout = findViewById(R.id.btnLogout);
        bottomNavigationView = findViewById(R.id.bottomNavigationView);

        SharedPreferences prefs = getSharedPreferences("USER_SESSION", MODE_PRIVATE);
        emailUser = prefs.getString("email", "");

        if (emailUser.isEmpty()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        loadProfile();

        // ✅ GANTI FOTO
        btnGantiFoto.setOnClickListener(v -> pilihSumberGambar());

        // ✅ KE HALAMAN EDIT
        btnEditProfil.setOnClickListener(v ->
                startActivity(new Intent(ProfileActivity.this, EditProfileActivity.class)));

        // ✅ LOGOUT
        btnLogout.setOnClickListener(v -> {
            prefs.edit().clear().apply();
            startActivity(new Intent(this, LoginActivity.class));
            finishAffinity();
        });

        // ✅ BOTTOM NAV FIX
        bottomNavigationView.setSelectedItemId(R.id.nav_profile);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                startActivity(new Intent(this, MainActivity.class));
                overridePendingTransition(0, 0);
                return true;
            }
            else if (id == R.id.nav_rekomendasi) {
                startActivity(new Intent(this, RekomendasiActivity.class));
                overridePendingTransition(0, 0);
                return true;
            }
            else if (id == R.id.nav_diagram) {
                startActivity(new Intent(this, DiagramActivity.class));
                overridePendingTransition(0, 0);
                return true;
            }
            else if (id == R.id.nav_profile) {
                return true;
            }

            return false;
        });
    }

    // ================= PILIH FOTO =================
    private void pilihSumberGambar() {
        String[] options = {"📸 Kamera", "🖼️ Galeri"};
        new AlertDialog.Builder(this)
                .setItems(options, (dialog, which) -> {
                    if (which == 0) ambilFotoDariKamera();
                    else bukaGaleriLangsung();
                })
                .show();
    }

    private void ambilFotoDariKamera() {
        try {
            File photoFile = File.createTempFile(
                    "IMG_",
                    ".jpg",
                    getExternalFilesDir(Environment.DIRECTORY_PICTURES)
            );

            photoUri = FileProvider.getUriForFile(
                    this,
                    getPackageName() + ".provider",
                    photoFile
            );

            Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            intent.putExtra(MediaStore.EXTRA_OUTPUT, photoUri);
            startActivityForResult(intent, REQUEST_CAMERA);

        } catch (IOException e) {
            Toast.makeText(this, "Kamera gagal dibuka", Toast.LENGTH_SHORT).show();
        }
    }

    private void bukaGaleriLangsung() {
        Intent galleryIntent = new Intent(Intent.ACTION_GET_CONTENT);
        galleryIntent.setType("image/*");
        startActivityForResult(galleryIntent, REQUEST_GALLERY);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        Uri selectedUri = null;

        if (requestCode == REQUEST_GALLERY && data != null) {
            selectedUri = data.getData();
        }
        else if (requestCode == REQUEST_CAMERA) {
            selectedUri = photoUri;
        }

        if (selectedUri != null) {
            imgProfile.setImageURI(selectedUri);
            uploadPhoto(selectedUri);
        }
    }

    // ================= ✅ UPLOAD FOTO FIX FINAL =================
    private void uploadPhoto(Uri imageUri) {
        try {
            File file;

            // ✅ KAMERA (FileProvider)
            if (imageUri.equals(photoUri)) {
                file = new File(getExternalFilesDir(Environment.DIRECTORY_PICTURES),
                        photoUri.getLastPathSegment());
            }
            // ✅ GALERI (FileUtils)
            else {
                String path = FileUtils.getPath(this, imageUri);
                if (path == null) {
                    Toast.makeText(this, "Path galeri tidak ditemukan", Toast.LENGTH_SHORT).show();
                    return;
                }
                file = new File(path);
            }

            RequestBody emailBody =
                    RequestBody.create(MediaType.parse("text/plain"), emailUser);

            RequestBody fileBody =
                    RequestBody.create(MediaType.parse("image/*"), file);

            MultipartBody.Part fotoPart =
                    MultipartBody.Part.createFormData("foto", file.getName(), fileBody);

            ApiService api = ApiConfig.getClient().create(ApiService.class);
            api.uploadFoto(emailBody, fotoPart).enqueue(new Callback<Map<String, Object>>() {

                @Override
                public void onResponse(Call<Map<String, Object>> call,
                                       Response<Map<String, Object>> response) {
                    loadProfile();
                    Toast.makeText(ProfileActivity.this,
                            "Foto berhasil diupload", Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                    Toast.makeText(ProfileActivity.this,
                            "Upload gagal: " + t.getMessage(),
                            Toast.LENGTH_LONG).show();
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Upload foto gagal", Toast.LENGTH_SHORT).show();
        }
    }

    // ================= LOAD PROFIL =================
    private void loadProfile() {
        ApiService api = ApiConfig.getClient().create(ApiService.class);
        api.getProfile(emailUser).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call,
                                   Response<Map<String, Object>> response) {

                if (response.isSuccessful() && response.body() != null) {
                    Map<String, Object> user =
                            (Map<String, Object>) response.body().get("user");

                    tvNamaLengkap.setText(user.get("nama_lengkap").toString());
                    tvEmail.setText(user.get("email").toString());
                    tvKategori.setText(user.get("kategori_usaha").toString());
                    tvKecamatan.setText(user.get("lokasi_kecamatan").toString());
                    tvDesa.setText(user.get("lokasi_desa").toString());

                    String foto = user.get("foto_profil").toString();
                    if (!foto.isEmpty()) {
                        Glide.with(ProfileActivity.this)
                                .load(ApiConfig.BASE_URL + foto)
                                .into(imgProfile);
                    }
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {}
        });
    }

    // ✅ AUTO REFRESH SETELAH EDIT PROFIL
    @Override
    protected void onResume() {
        super.onResume();
        loadProfile();
    }
}
