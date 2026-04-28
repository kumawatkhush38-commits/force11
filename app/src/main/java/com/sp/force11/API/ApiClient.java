package com.sp.force11.API;

import com.sp.force11.Utils.AppUtils;
import com.sp.force11.Utils.Constant;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {

    public static final String BASE_URL = Constant.base_url;

    private static Retrofit retrofit = null;

    public static ApiClient getInstance() {
        ApiClient projectRepository = null;
        ApiClient instance;
        if (projectRepository == null) {
            if (projectRepository == null) {
                projectRepository = new ApiClient();
            }
        }

        return projectRepository;
    }

    public static Retrofit getClient() {
        HttpLoggingInterceptor interceptor = new HttpLoggingInterceptor();
        interceptor.setLevel(HttpLoggingInterceptor.Level.BODY);
        OkHttpClient.Builder httpClient = new OkHttpClient.Builder();
        httpClient.connectTimeout(30, TimeUnit.SECONDS) // connect timeout
                .writeTimeout(30, TimeUnit.SECONDS) // write timeout
                .readTimeout(30, TimeUnit.SECONDS); // read timeout
        httpClient.addInterceptor(interceptor);
        httpClient.addInterceptor(new Interceptor() {
            @Override
            public okhttp3.Response intercept(Chain chain) throws IOException {
                Request original = chain.request();
                Request.Builder builder = original.newBuilder()
                        .addHeader("Content-type", "application/json");
                Request request = builder.build();
                AppUtils.showLog("requestCall--", request + "");
                okhttp3.Response response = chain.proceed(request);
                try {
                    AppUtils.showLog("requestRes--", request + "");
                    AppUtils.showLog("requestRes--", response.body().toString());
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return response;
            }
        });

        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .client(httpClient.build())
                    .build();
        }
        return retrofit;
    }
}