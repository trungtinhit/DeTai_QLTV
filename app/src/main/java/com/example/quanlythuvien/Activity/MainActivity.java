package com.example.quanlythuvien.Activity;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;

import com.example.quanlythuvien.DAO.ThuThuDAO;
import com.example.quanlythuvien.Fragment.LoaiSachFragment;
import com.example.quanlythuvien.Fragment.PhieuMuonFragment;
import com.example.quanlythuvien.Fragment.SachFragment;
import com.example.quanlythuvien.Fragment.ThanhVienFragment;
import com.example.quanlythuvien.Model.ThuThu;
import com.example.quanlythuvien.R;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;
import com.google.android.material.navigation.NavigationView;

public class MainActivity extends AppCompatActivity {
    private DrawerLayout drawerLayout;
    private MaterialToolbar toolbar;
    private BottomNavigationView bottomNavigationView;
    private NavigationView navigationView;

    private ThuThuDAO thuThuDAO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        thuThuDAO = new ThuThuDAO(this);

        AddViews();

        SetupToolbarAndDrawer();

        SetupHeaderInfo();

        SetupBottomNavigation();

        SetupDrawerNavigation();

        if (savedInstanceState == null){
            replaceFragment(new PhieuMuonFragment(), "Quản Lý Phiếu Mượn");
        }
    }

    private void AddViews(){
        drawerLayout = findViewById(R.id.drawerLayout);
        toolbar = findViewById(R.id.toolbar);
        bottomNavigationView = findViewById(R.id.bottomNavigation);
        navigationView = findViewById(R.id.navigationView);
    }

    private void SetupToolbarAndDrawer(){
        setSupportActionBar(toolbar);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar, 0, 0);

        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();
    }

    private void SetupHeaderInfo(){
        SharedPreferences session = getSharedPreferences("SESSION", MODE_PRIVATE);
        String maTT = session.getString("CURRENT_MA_TT", "admin");

        View headerView = navigationView.getHeaderView(0);
        TextView tvTenThuThuHeader = headerView.findViewById(R.id.tvTenThuThuHeader);
        TextView tvMaThuThuHeader = headerView.findViewById(R.id.tvMaThuThuHeader);

        ThuThu tt = thuThuDAO.getThuThuByID(maTT);
        if (tt != null){
            tvTenThuThuHeader.setText(tt.getHoTen());
            tvMaThuThuHeader.setText(tt.getMaTT());
        }
        else{
            tvTenThuThuHeader.setText("Thủ Thư");
            tvMaThuThuHeader.setText("Tài Khoản: " + maTT);
        }
    }

    private void SetupBottomNavigation(){
        bottomNavigationView.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int itemId = item.getItemId();

                if (itemId == R.id.nav_bottom_phieu_muon){
                    replaceFragment(new PhieuMuonFragment(), "Quản Lý Phiếu Mượn");
                    return true;
                } else if (itemId == R.id.nav_bottom_sach) {
                    replaceFragment(new SachFragment(), "Quản Lý Sách");
                    return true;
                } else if (itemId == R.id.nav_bottom_loai_sach) {
                    replaceFragment(new LoaiSachFragment(), "Quản Lý Loại Sách");
                    return true;
                } else if (itemId == R.id.nav_bottom_thanh_vien) {
                    replaceFragment(new ThanhVienFragment(), "Quản Lý Thành Viên");
                    return true;
                }
                return false;
            }
        });
    }

    private void SetupDrawerNavigation(){
        navigationView.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int itemId = item.getItemId();

                if (itemId == R.id.nav_drawer_thong_ke) {
                    Toast.makeText(MainActivity.this, "Làm biếng chưa code", Toast.LENGTH_SHORT).show();
                } else if (itemId == R.id.nav_drawer_doi_mk) {
                    Toast.makeText(MainActivity.this, "Làm biếng chưa code", Toast.LENGTH_SHORT).show();
                } else if (itemId == R.id.nav_drawer_dang_xuat) {
                    // Hiện hộp thoại xác nhận đăng xuất
                    ShowDialogDangXuat();
                }
                drawerLayout.closeDrawer(GravityCompat.START);
                return true;
            }
        });
    }

    //Hàm tiện tích
    private void replaceFragment(Fragment fragment, String title){
        getSupportFragmentManager().beginTransaction().replace(R.id.container_fragment, fragment).commit();

        if (getSupportActionBar() != null){
            getSupportActionBar().setTitle(title);
        }
    }

    private void ShowDialogDangXuat(){
        new AlertDialog.Builder(this).setTitle("Đăng Xuất").setMessage("Bạn có muốn đăng xuất").setPositiveButton("Đồng ý", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                SharedPreferences session = getSharedPreferences("SESSION", MODE_PRIVATE);
                session.edit().clear().apply();

                Toast.makeText(MainActivity.this, "Đã đăng xuất", Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                startActivity(intent);
                finish();
            }
        }).setNegativeButton("Hủy", null).show();
    }
}