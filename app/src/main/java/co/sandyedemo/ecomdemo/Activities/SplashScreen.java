package co.sandyedemo.ecomdemo.Activities;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import co.sandyedemo.ecomdemo.Common;
import co.sandyedemo.ecomdemo.Config;
import co.sandyedemo.ecomdemo.DetectConnection;
import co.sandyedemo.ecomdemo.MVP.CategoryListResponse;
import co.sandyedemo.ecomdemo.MVP.Product;
import co.sandyedemo.ecomdemo.MVP.SliderListResponse;
import co.sandyedemo.ecomdemo.R;
import co.sandyedemo.ecomdemo.Retrofit.Api;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import retrofit.Callback;
import retrofit.RetrofitError;
import retrofit.client.Response;

public class SplashScreen extends Activity {

    public static List<CategoryListResponse> categoryListResponseData;
    public static List<SliderListResponse> sliderListResponsesData;
    public static List<Product> allProductsData;
    public static List<Product> imagesList1;
    String id = "";
    @BindView(R.id.errorText)
    TextView errorText;
    @BindView(R.id.internetNotAvailable)
    LinearLayout internetNotAvailable;
    @BindView(R.id.splashImage)
    ImageView splashImage;
    SharedPreferences sharedPreference, sharedPreferencesCache;
    SharedPreferences.Editor editor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash_screen);
        ButterKnife.bind(this);
        this.getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        sharedPreferencesCache = getSharedPreferences("cacheExist", 0);

        // check data from FCM
        try {
            Intent intent = getIntent();
            id = intent.getStringExtra("id");
            Log.d("notification Data", id);
        } catch (Exception e) {
            Log.d("error notification data", e.toString());
        }
        sharedPreference = getSharedPreferences("localData", 0);
        editor = sharedPreference.edit();
        // Check the internet and get response from API's
        if (DetectConnection.checkInternetConnection(getApplicationContext())) {
            getCategoryList();
        } else {
            loadDummyData();
        }
    }

    @OnClick(R.id.tryAgain)
    public void onClick() {
        if (DetectConnection.checkInternetConnection(getApplicationContext())) {
            internetNotAvailable.setVisibility(View.GONE);
            splashImage.setVisibility(View.VISIBLE);
            getCategoryList();
        } else {
            loadDummyData();
        }
    }

    public void getCategoryList() {
        Api.getClient().getCategoryList(new Callback<List<CategoryListResponse>>() {
            @Override
            public void success(List<CategoryListResponse> categoryListResponses, Response response) {
                try {
                    categoryListResponseData = categoryListResponses;
                    Gson gson = new Gson();
                    String json = gson.toJson(categoryListResponseData);
                    editor.putString("categoryList", json);
                    editor.commit();
                    getSliderList();
                } catch (Exception e) {
                    loadDummyData();
                }
            }

            @Override
            public void failure(RetrofitError error) {
                loadDummyData();
            }
        });
    }

    public void getSliderList() {
        Api.getClient().getSliderList(new Callback<List<SliderListResponse>>() {
            @Override
            public void success(List<SliderListResponse> sliderListResponses, Response response) {
                sliderListResponsesData = sliderListResponses;
                getAllProducts();
            }

            @Override
            public void failure(RetrofitError error) {
                loadDummyData();
            }
        });
    }

    public void getAllProducts() {
        Api.getClient().getAllProducts(new Callback<List<Product>>() {
            @Override
            public void success(List<Product> allProducts, Response response) {
                try {
                    allProductsData = allProducts;
                    Gson gson = new Gson();
                    String json = gson.toJson(allProductsData);
                    editor.putString("newslist", json);
                    editor.commit();
                    moveNext();
                } catch (Exception e) {
                    loadDummyData();
                }
            }

            @Override
            public void failure(RetrofitError error) {
                loadDummyData();
            }
        });
    }

    private void loadDummyData() {
        Log.d("SplashScreen", "Loading dummy data...");
        categoryListResponseData = new ArrayList<>();
        allProductsData = new ArrayList<>();
        sliderListResponsesData = new ArrayList<>();

        // Create Dummy Products
        for (int i = 1; i <= 5; i++) {
            Product p = new Product();
            p.setProductId(String.valueOf(i));
            p.setProductName("Demo Product " + i);
            List<String> images = new ArrayList<>();
            images.add("https://picsum.photos/400/400?random=" + i);
            p.setImages(images);
            p.setMrpprice("100");
            p.setSellprice("80");
            p.setCurrency("USD");
            p.setDescription("This is a demo product description for testing the UI components.");
            allProductsData.add(p);
        }

        // Create Dummy Categories
        for (int i = 1; i <= 4; i++) {
            CategoryListResponse c = new CategoryListResponse();
            c.setCat_id(String.valueOf(i));
            c.setCategory_name("Category " + i);
            c.setCategory_image("https://picsum.photos/200/200?random=" + (i + 10));
            c.setProducts(allProductsData);
            categoryListResponseData.add(c);
        }

        // Create Dummy Sliders
        for (int i = 1; i <= 3; i++) {
            SliderListResponse s = new SliderListResponse();
            s.setId(String.valueOf(i));
            s.setImage("https://picsum.photos/800/400?random=" + (i + 20));
            sliderListResponsesData.add(s);
        }

        moveNext();
    }

    private void moveNext() {
        boolean isFromNotification;
        try {
            imagesList1 = new ArrayList<>();
            if (id != null && id.length() > 0) {
                for (int j = 0; j < allProductsData.size(); j++) {
                    if (allProductsData.get(j).getProductId().trim().equalsIgnoreCase(id)) {
                        imagesList1.add(allProductsData.get(j));
                    }
                }
                isFromNotification = true;
            } else {
                isFromNotification = false;
            }
        } catch (Exception e) {
            isFromNotification = false;
        }
        
        if (Common.getSavedUserData(SplashScreen.this, "email").equalsIgnoreCase("") && !isFromNotification) {
            Config.moveTo(SplashScreen.this, Login.class);
            finishAffinity();
        } else {
            Intent intent = new Intent(SplashScreen.this, MainActivity.class);
            intent.putExtra("isFromNotification", isFromNotification);
            startActivity(intent);
            finishAffinity();
        }
    }
}
