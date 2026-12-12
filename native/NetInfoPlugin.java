package com.smarttechnology.cafecards;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.LinkAddress;
import android.net.LinkProperties;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.RouteInfo;

import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

import java.net.Inet4Address;
import java.net.InetAddress;

/* يرجّع عنوان الموبايل وعنوان الـ Gateway لشبكة الواي فاي الحالية (لاكتشاف الميكروتك) - المهندس أحمد غنام */
@CapacitorPlugin(name = "NetInfo")
public class NetInfoPlugin extends Plugin {

    @PluginMethod
    public void getNet(PluginCall call) {
        JSObject o = new JSObject();
        try {
            ConnectivityManager cm = (ConnectivityManager) getContext().getSystemService(Context.CONNECTIVITY_SERVICE);
            Network pick = null;
            for (Network n : cm.getAllNetworks()) {
                NetworkCapabilities c = cm.getNetworkCapabilities(n);
                if (c != null && c.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) { pick = n; break; }
            }
            if (pick == null) pick = cm.getActiveNetwork();
            if (pick != null) {
                LinkProperties lp = cm.getLinkProperties(pick);
                if (lp != null) {
                    for (LinkAddress la : lp.getLinkAddresses()) {
                        InetAddress a = la.getAddress();
                        if (a instanceof Inet4Address && !a.isLoopbackAddress()) {
                            o.put("ip", a.getHostAddress());
                            o.put("prefix", la.getPrefixLength());
                            break;
                        }
                    }
                    for (RouteInfo r : lp.getRoutes()) {
                        if (r.isDefaultRoute() && r.getGateway() instanceof Inet4Address) {
                            o.put("gateway", r.getGateway().getHostAddress());
                            break;
                        }
                    }
                }
            }
        } catch (Exception e) { /* نرجّع اللي وصلنا له */ }
        call.resolve(o);
    }
}
