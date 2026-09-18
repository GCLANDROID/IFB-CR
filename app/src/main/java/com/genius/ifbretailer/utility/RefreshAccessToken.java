package com.genius.ifbretailer.utility;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.util.Base64;
import android.util.Log;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.genius.ifbretailer.activity.LoginActivity;
import com.genius.ifbretailer.activity.SurveyActivity;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.UnsupportedEncodingException;

public class RefreshAccessToken {
    private static final String TAG = "RefreshAccessToken";
    static PrefManager prefManager;
    public static void apiCall(Context context, final OnResponse onResponse){
        onResponse.onPostCall();
        prefManager = new PrefManager(context);
        byte[] data = new byte[0];
        try {
            data = prefManager.getPassword().getBytes("UTF-8");
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        String base64 = Base64.encodeToString(data, Base64.DEFAULT).replaceAll("\\s+", "");

        String surl = AppController.APIV2URL+"api/RTLAuthenticateWithEncryptionV1?LoginID=" + prefManager.getMasterId() + "&password=" +base64+"&IMEI=1122&SecurityCode=" + prefManager.getSecurityCode() + "&DeviceID=1233&DeviceType="+AppController.appVersion;
        Log.d("inputLogin", surl);
        StringRequest stringRequest = new StringRequest(Request.Method.GET, surl,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d("responseLogin", response);
                        try {
                            JSONObject job1 = new JSONObject(response);
                            Log.e("response12", "@@@@@@" + job1);
                            String responseText = job1.optString("responseText");
                            boolean responseStatus = job1.optBoolean("responseStatus");
                            if (responseStatus) {
                                // Toast.makeText(getApplicationContext(),responseText,Toast.LENGTH_LONG).show();
                                JSONArray responseData = job1.optJSONArray("responseData");
                                for (int i = 0; i < responseData.length(); i++) {
                                    JSONObject obj = responseData.getJSONObject(i);
                                    prefManager.saveGeniusAccessToken(obj.optString("Access_Token"));
                                }
                                onResponse.onSuccess();
                            } else {
                                onResponse.onFailure(responseText);
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }

                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                onResponse.onFailure(error.toString());
                Log.e("ert", error.toString());
            }
        }) {

        };
        RequestQueue requestQueue = Volley.newRequestQueue(context,LoginActivity.getHurlStack());
        requestQueue.add(stringRequest);
    }

    public interface OnResponse{
        void onPostCall();
        void onSuccess();
        void onFailure(String message);
    }
}
