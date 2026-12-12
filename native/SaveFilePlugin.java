package com.smarttechnology.cafecards;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.provider.DocumentsContract;

import androidx.activity.result.ActivityResult;

import com.getcapacitor.JSArray;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.ActivityCallback;
import com.getcapacitor.annotation.CapacitorPlugin;

import org.json.JSONObject;

import java.io.FileInputStream;
import java.io.InputStream;
import java.io.OutputStream;

/* حفظ ملف (أو عدة ملفات) في مكان يختاره المستخدم على الجهاز - المهندس أحمد غنام */
@CapacitorPlugin(name = "SaveFile")
public class SaveFilePlugin extends Plugin {

    @PluginMethod
    public void save(PluginCall call) {
        try {
            JSArray files = call.getArray("files");
            if (files == null || files.length() == 0) { call.reject("no files"); return; }
            if (files.length() == 1) {
                JSONObject f = files.getJSONObject(0);
                Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                i.addCategory(Intent.CATEGORY_OPENABLE);
                i.setType(f.optString("mime", "application/octet-stream"));
                i.putExtra(Intent.EXTRA_TITLE, f.getString("name"));
                startActivityForResult(call, i, "onSingle");
            } else {
                startActivityForResult(call, new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE), "onTree");
            }
        } catch (Exception e) {
            call.reject(String.valueOf(e.getMessage()));
        }
    }

    private void copy(String path, Uri dest) throws Exception {
        try (InputStream in = new FileInputStream(path);
             OutputStream out = getContext().getContentResolver().openOutputStream(dest)) {
            byte[] buf = new byte[16384];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
        }
    }

    @ActivityCallback
    private void onSingle(PluginCall call, ActivityResult result) {
        if (call == null) return;
        if (result.getResultCode() != Activity.RESULT_OK || result.getData() == null || result.getData().getData() == null) {
            call.reject("cancelled");
            return;
        }
        try {
            JSONObject f = call.getArray("files").getJSONObject(0);
            copy(f.getString("path"), result.getData().getData());
            call.resolve();
        } catch (Exception e) {
            call.reject(String.valueOf(e.getMessage()));
        }
    }

    @ActivityCallback
    private void onTree(PluginCall call, ActivityResult result) {
        if (call == null) return;
        if (result.getResultCode() != Activity.RESULT_OK || result.getData() == null || result.getData().getData() == null) {
            call.reject("cancelled");
            return;
        }
        try {
            Uri tree = result.getData().getData();
            Uri dir = DocumentsContract.buildDocumentUriUsingTree(tree, DocumentsContract.getTreeDocumentId(tree));
            JSArray files = call.getArray("files");
            for (int k = 0; k < files.length(); k++) {
                JSONObject f = files.getJSONObject(k);
                Uri nu = DocumentsContract.createDocument(getContext().getContentResolver(), dir,
                        f.optString("mime", "application/octet-stream"), f.getString("name"));
                if (nu == null) throw new Exception("تعذر إنشاء الملف");
                copy(f.getString("path"), nu);
            }
            call.resolve();
        } catch (Exception e) {
            call.reject(String.valueOf(e.getMessage()));
        }
    }
}
