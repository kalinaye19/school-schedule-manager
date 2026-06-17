package com.example.schoolschedulemanager.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.schoolschedulemanager.database.AppDatabase;
import com.example.schoolschedulemanager.database.dao.StudyMaterialDao;
import com.example.schoolschedulemanager.database.entity.StudyMaterial;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import android.net.Uri;
import android.webkit.MimeTypeMap;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

public class StudyMaterialRepository {

    private final StudyMaterialDao materialDao;
    private final ExecutorService executorService;
    private final Application application;

    public StudyMaterialRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        this.materialDao = db.studyMaterialDao();
        this.executorService = Executors.newSingleThreadExecutor();
        this.application = application;
    }

    // Live data for UI observation
    public LiveData<List<StudyMaterial>> getAllMaterialsLive(String username) {
        return materialDao.getAllMaterialsLive(username);
    }

    public LiveData<List<StudyMaterial>> getMaterialsByCourseLive(String username, String courseName) {
        return materialDao.getMaterialsByCourseLive(username, courseName);
    }

    public LiveData<List<StudyMaterial>> searchMaterialsLive(String username, String query) {
        return materialDao.searchMaterialsLive(username, query);
    }

    // Regular queries for internal operations
    public List<StudyMaterial> getAllMaterials(String username) {
        return materialDao.getAllMaterials(username);
    }

    public List<StudyMaterial> getMaterialsPaged(String username, int limit, int offset) {
        return materialDao.getMaterialsPaged(username, limit, offset);
    }

    public List<StudyMaterial> getMaterialsByCourse(String username, String courseName) {
        return materialDao.getMaterialsByCourse(username, courseName);
    }

    public List<StudyMaterial> searchMaterials(String username, String query) {
        return materialDao.searchMaterials(username, query);
    }

    public StudyMaterial getMaterialById(int id) {
        return materialDao.getMaterialById(id);
    }

    public void insert(StudyMaterial material) {
        executorService.execute(() -> materialDao.insert(material));
    }

    /**
     * Insert a StudyMaterial and copy provided Uri file into app internal storage.
     * This method runs on the repository executor to avoid UI threading.
     */
    public void insertWithFile(Uri fileUri, String title, String description, String course, String username) {
        executorService.execute(() -> {
            String finalPath = fileUri != null ? fileUri.toString() : null;
            if (fileUri != null) {
                try {
                    String extension = MimeTypeMap.getSingleton().getExtensionFromMimeType(
                            application.getContentResolver().getType(fileUri));

                    String fileName = "material_" + System.currentTimeMillis();
                    if (extension != null && !extension.isEmpty()) {
                        fileName += "." + extension;
                    } else {
                        String segment = fileUri.getLastPathSegment();
                        if (segment != null && segment.contains(".")) {
                            fileName += segment.substring(segment.lastIndexOf('.'));
                        }
                    }

                    File internalFile = new File(application.getFilesDir(), fileName);
                    InputStream is = application.getContentResolver().openInputStream(fileUri);
                    OutputStream os = new FileOutputStream(internalFile);
                    byte[] buffer = new byte[1024];
                    int length;
                    while (is != null && (length = is.read(buffer)) > 0) {
                        os.write(buffer, 0, length);
                    }
                    if (is != null) is.close();
                    os.close();
                    finalPath = android.net.Uri.fromFile(internalFile).toString();
                } catch (Exception e) {
                    e.printStackTrace();
                    // fallback to storing original uri string
                    finalPath = fileUri.toString();
                }
            }

            long ts = System.currentTimeMillis();
            StudyMaterial material = new StudyMaterial(title, description, finalPath, course, ts);
            material.username = username;
            materialDao.insert(material);
        });
    }

    public void update(StudyMaterial material) {
        executorService.execute(() -> materialDao.update(material));
    }

    public void delete(StudyMaterial material) {
        executorService.execute(() -> materialDao.delete(material));
    }
}

