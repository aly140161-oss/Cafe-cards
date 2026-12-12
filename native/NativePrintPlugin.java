package com.smarttechnology.cafecards;

import android.content.Context;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.ParcelFileDescriptor;
import android.print.PageRange;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintDocumentInfo;
import android.print.PrintManager;

import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

/* طباعة مباشرة لملف PDF عبر خدمة الطباعة في أندرويد - المهندس أحمد غنام */
@CapacitorPlugin(name = "NativePrint")
public class NativePrintPlugin extends Plugin {

    @PluginMethod
    public void printPdf(final PluginCall call) {
        final String path = call.getString("path");
        if (path == null) {
            call.reject("no path");
            return;
        }
        getActivity().runOnUiThread(() -> {
            PrintManager pm = (PrintManager) getActivity().getSystemService(Context.PRINT_SERVICE);
            pm.print("cards", new PrintDocumentAdapter() {
                @Override
                public void onLayout(PrintAttributes oldA, PrintAttributes newA, CancellationSignal c,
                                     LayoutResultCallback cb, Bundle extras) {
                    if (c.isCanceled()) {
                        cb.onLayoutCancelled();
                        return;
                    }
                    PrintDocumentInfo info = new PrintDocumentInfo.Builder("cards.pdf")
                            .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT).build();
                    cb.onLayoutFinished(info, true);
                }

                @Override
                public void onWrite(PageRange[] pages, ParcelFileDescriptor dest, CancellationSignal c,
                                    WriteResultCallback cb) {
                    try (InputStream in = new FileInputStream(path);
                         OutputStream out = new FileOutputStream(dest.getFileDescriptor())) {
                        byte[] buf = new byte[16384];
                        int r;
                        while ((r = in.read(buf)) > 0) out.write(buf, 0, r);
                        cb.onWriteFinished(new PageRange[]{PageRange.ALL_PAGES});
                    } catch (Exception e) {
                        cb.onWriteFailed(e.toString());
                    }
                }
            }, null);
            call.resolve();
        });
    }
}
