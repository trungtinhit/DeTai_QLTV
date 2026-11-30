package com.example.quanlythuvien.Adapter;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quanlythuvien.Model.Sach;
import com.example.quanlythuvien.R;
import com.example.quanlythuvien.ViewHolder.SachViewHolder;

import java.util.ArrayList;

public class SachAdapter extends RecyclerView.Adapter<SachViewHolder>{
    ArrayList<Sach> listSach;
    Context context;
    OnSachClickListener listener;

    public interface OnSachClickListener {
        void onEdit(Sach sach);
        void onDelete(Sach sach);
    }

    public SachAdapter(ArrayList<Sach> listSach, Context context, OnSachClickListener listener) {
        this.listSach = listSach;
        this.context = context;
        this.listener = listener;
    }
    @NonNull
    @Override
    public SachViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        View itemView = inflater.inflate(R.layout.item_sach, parent, false);
        return new SachViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull SachViewHolder holder, int position) {
        Sach sach = listSach.get(position);
        // Đổ chữ: Tên sách và Mã sách
        holder.txtTenSach.setText(sach.getTenSach());
        holder.txtMaSach.setText("Mã sách: #" + sach.getMaSach());
        holder.txtLoaiSach.setText("Mã loại sách: #" + sach.getMaLoai());
        // XỬ LÝ HIỂN THỊ ẢNH BÌA SÁCH AN TOÀN
        String hinhAnh = sach.getHinhAnh();
        if (hinhAnh != null && !hinhAnh.trim().isEmpty()) {
            try {
                // Trường hợp 1: Ảnh chọn từ thư viện điện thoại (dạng content://...)
                if (hinhAnh.startsWith("content://") || hinhAnh.startsWith("file://")) {
                    holder.imgBiaSach.setImageURI(Uri.parse(hinhAnh));
                } else {
                    // Trường hợp 2: Tên ảnh có sẵn trong thư mục res/drawable
                    int resId = context.getResources().getIdentifier(hinhAnh, "drawable", context.getPackageName());
                    if (resId != 0) {
                        holder.imgBiaSach.setImageResource(resId);
                    } else {
                        holder.imgBiaSach.setImageResource(R.drawable.ic_menu_book);
                    }
                }
            } catch (Exception e) {
                // Nếu đường dẫn ảnh bị lỗi thì hiển thị icon mặc định
                holder.imgBiaSach.setImageResource(R.drawable.ic_menu_book);
            }
        } else {
            // Nếu sách chưa có ảnh thì hiển thị icon mặc định
            holder.imgBiaSach.setImageResource(R.drawable.ic_menu_book);
        }
        // Bắt sự kiện bấm nút Sửa
        holder.imgEditSach.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                listener.onEdit(sach);
            }
        });
        // Bắt sự kiện bấm nút Xóa
        holder.imgDeleteSach.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                listener.onDelete(sach);
            }
        });
    }

    @Override
    public int getItemCount() {
        return listSach.size();
    }
}
