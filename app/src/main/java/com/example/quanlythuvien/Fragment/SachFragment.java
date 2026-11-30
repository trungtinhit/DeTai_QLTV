package com.example.quanlythuvien.Fragment;

import android.app.AlertDialog;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quanlythuvien.Adapter.SachAdapter;
import com.example.quanlythuvien.DAO.LoaiSachDAO;
import com.example.quanlythuvien.DAO.SachDAO;
import com.example.quanlythuvien.Model.LoaiSach;
import com.example.quanlythuvien.Model.Sach;
import com.example.quanlythuvien.R;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;

public class SachFragment extends Fragment {

    RecyclerView rvSach;
    FloatingActionButton fabAddSach;
    SachDAO sachDAO;
    LoaiSachDAO loaiSachDAO;
    SachAdapter adapter;
    ArrayList<Sach> listSach;
    ArrayList<LoaiSach> listLoaiSach;

    // Biến lưu tạm ảnh bìa khi thủ thư chọn ảnh mới từ điện thoại
    Uri selectedImageUri = null;
    ImageView imgDialogPreview = null;

    // BỘ MỞ BỘ SƯU TẬP ẢNH TỪ ĐIỆN THOẠI (Chuẩn mới nhất của Android)
    private final ActivityResultLauncher<String> pickImageLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    selectedImageUri = uri; // Lưu lại URI của ảnh vừa chọn
                    if (imgDialogPreview != null) {
                        imgDialogPreview.setImageURI(uri); // Hiển thị ngay lên hộp thoại
                    }
                }
            }
    );

    public SachFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_sach, container, false);

        // 2. Ánh xạ View từ fragment_sach.xml
        rvSach = view.findViewById(R.id.rvSach);
        fabAddSach = view.findViewById(R.id.fabAddSach);

        sachDAO = new SachDAO(getContext());
        loaiSachDAO = new LoaiSachDAO(getContext());

        rvSach.setLayoutManager(new LinearLayoutManager(getContext()));

        // 3. Tải danh sách Sách lên màn hình
        loadData();

        // 4. Bắt sự kiện bấm nút dấu cộng để THÊM SÁCH
        fabAddSach.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDialogThemSua(null); // null = Thêm mới
            }
        });

        return view;
    }

    // Hàm đọc dữ liệu Sách từ SQLite và gán vào Adapter
    private void loadData() {
        listSach = (ArrayList<Sach>) sachDAO.getAllSach();

        adapter = new SachAdapter(listSach, getContext(), new SachAdapter.OnSachClickListener() {
            @Override
            public void onEdit(Sach sach) {
                // Bấm Sửa trên 1 cuốn sách
                showDialogThemSua(sach);
            }

            @Override
            public void onDelete(Sach sach) {
                // Bấm Xóa trên 1 cuốn sách
                xacNhanXoa(sach);
            }
        });

        rvSach.setAdapter(adapter);
    }

    // Hộp thoại dùng chung cho cả THÊM MỚI và CẬP NHẬT SÁCH
    private void showDialogThemSua(@Nullable Sach currentSach) {
        // Kiểm tra: Nếu chưa có Thể Loại Sách nào trong DB thì bắt phải tạo Loại Sách trước
        listLoaiSach = (ArrayList<LoaiSach>) loaiSachDAO.getAllLoaiSach();
        if (listLoaiSach == null || listLoaiSach.isEmpty()) {
            Toast.makeText(getContext(), "Vui lòng thêm Loại Sách trước khi thêm Sách!", Toast.LENGTH_LONG).show();
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_sach, null);
        builder.setView(dialogView);

        // Ánh xạ View trong dialog_sach.xml
        TextView tvDialogTitle = dialogView.findViewById(R.id.tvDialogTitleSach);
        imgDialogPreview = dialogView.findViewById(R.id.imgDialogBiaSach);
        TextInputEditText edtTenSach = dialogView.findViewById(R.id.edtTenSach);
        Spinner spnLoaiSach = dialogView.findViewById(R.id.spnLoaiSach);

        selectedImageUri = null; // Đặt lại ảnh tạm thời

        // Đổ danh sách Loại Sách vào Spinner
        ArrayAdapter<LoaiSach> spinnerAdapter = new ArrayAdapter<>(
                getContext(),
                android.R.layout.simple_spinner_dropdown_item,
                listLoaiSach
        );
        spnLoaiSach.setAdapter(spinnerAdapter);

        // BẤM VÀO KHUNG ẢNH ĐỂ CHỌN ẢNH TỪ MÁY
        imgDialogPreview.setOnClickListener(v -> pickImageLauncher.launch("image/*"));

        // Phân loại: SỬA hay THÊM MỚI
        if (currentSach != null) {
            // ĐANG SỬA SÁCH: Điền thông tin cũ vào
            tvDialogTitle.setText("CẬP NHẬT SÁCH");
            edtTenSach.setText(currentSach.getTenSach());

            // Nạp ảnh cũ lên preview nếu có
            if (currentSach.getHinhAnh() != null && !currentSach.getHinhAnh().isEmpty()) {
                try {
                    imgDialogPreview.setImageURI(Uri.parse(currentSach.getHinhAnh()));
                } catch (Exception e) {
                    imgDialogPreview.setImageResource(R.drawable.ic_menu_book);
                }
            }

            // Tự động chọn đúng thể loại cũ của sách trên Spinner
            for (int i = 0; i < listLoaiSach.size(); i++) {
                if (listLoaiSach.get(i).getMaLoai() == currentSach.getMaLoai()) {
                    spnLoaiSach.setSelection(i);
                    break;
                }
            }
        } else {
            // ĐANG THÊM MỚI
            tvDialogTitle.setText("THÊM SÁCH MỚI");
        }

        builder.setPositiveButton(currentSach == null ? "Thêm" : "Cập nhật", (dialog, which) -> {
            String tenSach = edtTenSach.getText() != null ? edtTenSach.getText().toString().trim() : "";

            if (tenSach.isEmpty()) {
                Toast.makeText(getContext(), "Tên sách không được để trống!", Toast.LENGTH_SHORT).show();
                return;
            }

            // Lấy mã loại sách từ Spinner đang chọn
            LoaiSach loaiDangChon = (LoaiSach) spnLoaiSach.getSelectedItem();
            int maLoai = loaiDangChon.getMaLoai();

            // Xác định chuỗi đường dẫn ảnh bìa
            String hinhAnhStr = "";
            if (selectedImageUri != null) {
                hinhAnhStr = selectedImageUri.toString(); // Nếu có chọn ảnh mới
            } else if (currentSach != null && currentSach.getHinhAnh() != null) {
                hinhAnhStr = currentSach.getHinhAnh(); // Nếu đang sửa và giữ nguyên ảnh cũ
            }

            if (currentSach == null) {
                // INSERT SÁCH MỚI
                Sach sachMoi = new Sach(tenSach, maLoai, hinhAnhStr);
                if (sachDAO.insertSach(sachMoi) > 0) {
                    Toast.makeText(getContext(), "Thêm sách thành công!", Toast.LENGTH_SHORT).show();
                    loadData();
                } else {
                    Toast.makeText(getContext(), "Thêm sách thất bại!", Toast.LENGTH_SHORT).show();
                }
            } else {
                // UPDATE SÁCH CŨ
                currentSach.setTenSach(tenSach);
                currentSach.setMaLoai(maLoai);
                currentSach.setHinhAnh(hinhAnhStr);
                if (sachDAO.updateSach(currentSach) > 0) {
                    Toast.makeText(getContext(), "Cập nhật sách thành công!", Toast.LENGTH_SHORT).show();
                    loadData();
                } else {
                    Toast.makeText(getContext(), "Cập nhật thất bại!", Toast.LENGTH_SHORT).show();
                }
            }
        });

        builder.setNegativeButton("Hủy", null);
        builder.create().show();
    }

    // Hộp thoại xác nhận xóa sách
    private void xacNhanXoa(Sach sach) {
        new AlertDialog.Builder(getContext())
                .setTitle("Xác Nhận Xóa")
                .setMessage("Bạn có chắc muốn xóa cuốn sách: " + sach.getTenSach() + "?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    if (sachDAO.deleteSach(sach.getMaSach()) > 0) {
                        Toast.makeText(getContext(), "Đã xóa sách!", Toast.LENGTH_SHORT).show();
                        loadData();
                    } else {
                        Toast.makeText(getContext(), "Xóa sách thất bại!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
}