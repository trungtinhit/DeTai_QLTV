package com.example.quanlythuvien.Fragment;

import android.app.AlertDialog;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.example.quanlythuvien.Adapter.LoaiSachAdapter;
import com.example.quanlythuvien.DAO.LoaiSachDAO;
import com.example.quanlythuvien.Model.LoaiSach;
import com.example.quanlythuvien.R;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;

public class LoaiSachFragment extends Fragment {
    RecyclerView recyclerLoaiSach;
    FloatingActionButton fabAddLoaiSach;
    LoaiSachDAO loaiSachDAO;
    LoaiSachAdapter loaiSachAdapter;
    ArrayList<LoaiSach> listLoaiSach;

    public LoaiSachFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState){
        View view = inflater.inflate(R.layout.fragment_loai_sach, container, false);

        recyclerLoaiSach = view.findViewById(R.id.rvLoaiSach);
        fabAddLoaiSach = view.findViewById(R.id.fabAddLoaiSach);

        loaiSachDAO = new LoaiSachDAO(getContext());

        recyclerLoaiSach.setLayoutManager(new LinearLayoutManager(getContext()));

        loadData();

        fabAddLoaiSach.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDialogThemSua(null); // null = Chế độ Thêm mới
            }
        });

        return view;
    }

    private void loadData(){
        listLoaiSach = (ArrayList<LoaiSach>) loaiSachDAO.getAllLoaiSach();

        loaiSachAdapter = new LoaiSachAdapter(listLoaiSach, getContext(), new LoaiSachAdapter.OnLoaiSachClickListener() {
            @Override
            public void onEdit(LoaiSach loaiSach) {
                // Khi người dùng bấm nút Sửa trên 1 dòng
                showDialogThemSua(loaiSach);
            }
            @Override
            public void onDelete(LoaiSach loaiSach) {
                // Khi người dùng bấm nút Xóa trên 1 dòng
                xacNhanXoa(loaiSach);
            }
        });

        recyclerLoaiSach.setAdapter(loaiSachAdapter);
    }

    // Hộp thoại nhập liệu dùng chung cho cả THÊM MỚI và CẬP NHẬT
    private void showDialogThemSua(@Nullable LoaiSach currentLoaiSach) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_loai_sach, null);
        builder.setView(dialogView);

        // Ánh xạ View trong dialog_loai_sach.xml
        TextView tvDialogTitle = dialogView.findViewById(R.id.tvDialogTitle);
        TextInputEditText edtTenLoai = dialogView.findViewById(R.id.edtTenLoai);
        if (currentLoaiSach != null) {
            // Chế độ SỬA
            tvDialogTitle.setText("CẬP NHẬT LOẠI SÁCH");
            edtTenLoai.setText(currentLoaiSach.getTenLoai());
        } else {
            // Chế độ THÊM MỚI
            tvDialogTitle.setText("THÊM LOẠI SÁCH MỚI");
        }
        builder.setPositiveButton(currentLoaiSach == null ? "Thêm" : "Cập nhật", (dialog, which) -> {
            String tenLoai = edtTenLoai.getText() != null ? edtTenLoai.getText().toString().trim() : "";
            if (tenLoai.isEmpty()) {
                Toast.makeText(getContext(), "Tên loại sách không được để trống!", Toast.LENGTH_SHORT).show();
                return;
            }
            if (currentLoaiSach == null) {
                // Thêm mới vào SQLite
                LoaiSach lsMoi = new LoaiSach(tenLoai);
                if (loaiSachDAO.insertLoaiSach(lsMoi) > 0) {
                    Toast.makeText(getContext(), "Thêm thành công!", Toast.LENGTH_SHORT).show();
                    loadData(); // Tải lại danh sách
                } else {
                    Toast.makeText(getContext(), "Thêm thất bại!", Toast.LENGTH_SHORT).show();
                }
            } else {
                // Cập nhật vào SQLite
                currentLoaiSach.setTenLoai(tenLoai);
                if (loaiSachDAO.updateLoaiSach(currentLoaiSach) > 0) {
                    Toast.makeText(getContext(), "Cập nhật thành công!", Toast.LENGTH_SHORT).show();
                    loadData(); // Tải lại danh sách
                } else {
                    Toast.makeText(getContext(), "Cập nhật thất bại!", Toast.LENGTH_SHORT).show();
                }
            }
        });
        builder.setNegativeButton("Hủy", null);
        builder.create().show();
    }
    // Hộp thoại xác nhận trước khi xóa
    private void xacNhanXoa(LoaiSach loaiSach) {
        new AlertDialog.Builder(getContext())
                .setTitle("Xác Nhận Xóa")
                .setMessage("Bạn có chắc chắn muốn xóa: " + loaiSach.getTenLoai() + "?\n(Lưu ý: Tất cả các cuốn sách thuộc loại này cũng sẽ bị xóa)")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    if (loaiSachDAO.deleteLoaiSach(loaiSach.getMaLoai()) > 0) {
                        Toast.makeText(getContext(), "Đã xóa thành công!", Toast.LENGTH_SHORT).show();
                        loadData(); // Tải lại danh sách
                    } else {
                        Toast.makeText(getContext(), "Xóa thất bại!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
}