package com.example.schoolschedulemanager.adapter;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.MimeTypeMap;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.RecyclerView;
import com.example.schoolschedulemanager.R;
import com.example.schoolschedulemanager.database.entity.StudyMaterial;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MaterialAdapter extends RecyclerView.Adapter<MaterialAdapter.MaterialViewHolder> {

    private final Context context;
    private final List<StudyMaterial> materials;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());

    public MaterialAdapter(Context context, List<StudyMaterial> materials) {
        this.context = context;
        this.materials = materials;
    }

    public StudyMaterial getItemAt(int position) {
        return materials.get(position);
    }

    public void updateData(List<StudyMaterial> newData) {
        if (newData != null) {
            materials.clear();
            materials.addAll(newData);
            notifyDataSetChanged();
        }
    }

    @NonNull
    @Override
    public MaterialViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_material, parent, false);
        return new MaterialViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MaterialViewHolder holder, int position) {
        StudyMaterial material = materials.get(position);
        holder.tvTitle.setText(material.title);
        holder.tvCourse.setText(material.courseName);
        holder.tvDate.setText(dateFormat.format(new Date(material.uploadDate)));

        holder.itemView.setOnClickListener(v -> {
            if (material.filePathOrUrl != null && !material.filePathOrUrl.isEmpty()) {
                try {
                    Uri contentUri;
                    String mimeType = null;

                    if (material.filePathOrUrl.startsWith("file://")) {
                        String path = Uri.parse(material.filePathOrUrl).getPath();
                        if (path == null) throw new Exception("Invalid file path");
                        
                        File file = new File(path);
                        contentUri = FileProvider.getUriForFile(context, context.getPackageName() + ".fileprovider", file);
                        
                        // Get MIME type from file extension
                        String extension = MimeTypeMap.getFileExtensionFromUrl(material.filePathOrUrl);
                        
                        // If the above fails (e.g. because of weird characters), try manual extraction
                        if (extension == null || extension.isEmpty()) {
                            if (path.contains(".")) {
                                extension = path.substring(path.lastIndexOf(".") + 1);
                            }
                        }

                        if (extension != null) {
                            mimeType = MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension.toLowerCase());
                        }
                    } else {
                        contentUri = Uri.parse(material.filePathOrUrl);
                    }

                    Intent intent = new Intent(Intent.ACTION_VIEW);
                    if (mimeType != null) {
                        intent.setDataAndType(contentUri, mimeType);
                    } else {
                        intent.setData(contentUri);
                    }
                    
                    intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    
                    if (mimeType != null) {
                        context.startActivity(intent);
                    } else {
                        context.startActivity(Intent.createChooser(intent, "Open with"));
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                    Toast.makeText(context, "Cannot open file. It may have been moved or deleted.", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return materials.size();
    }

    static class MaterialViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvCourse, tvDate;

        public MaterialViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tv_material_title);
            tvCourse = itemView.findViewById(R.id.tv_material_course);
            tvDate = itemView.findViewById(R.id.tv_material_date);
        }
    }
}
