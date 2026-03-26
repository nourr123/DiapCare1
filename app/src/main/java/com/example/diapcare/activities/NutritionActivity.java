package com.example.diapcare.activities;

import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import com.example.diapcare.R;
import com.example.diapcare.models.FoodResponse;
import com.example.diapcare.network.RetrofitClient;
import com.example.diapcare.utils.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class NutritionActivity extends AppCompatActivity {

    TextInputEditText etSearch;
    MaterialButton btnSearch;
    ProgressBar progressBar;
    CardView cardResult, cardNoResult;
    TextView tvProductName, tvRecommendation;
    TextView tvSugars, tvCalories, tvCarbs, tvFiber;
    SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nutrition);

        sessionManager = new SessionManager(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null)
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationOnClickListener(v -> finish());

        etSearch = findViewById(R.id.et_search);
        btnSearch = findViewById(R.id.btn_search);
        progressBar = findViewById(R.id.progress_bar);
        cardResult = findViewById(R.id.card_result);
        cardNoResult = findViewById(R.id.card_no_result);
        tvProductName = findViewById(R.id.tv_product_name);
        tvRecommendation = findViewById(R.id.tv_recommendation);
        tvSugars = findViewById(R.id.tv_sugars);
        tvCalories = findViewById(R.id.tv_calories);
        tvCarbs = findViewById(R.id.tv_carbs);
        tvFiber = findViewById(R.id.tv_fiber);

        btnSearch.setOnClickListener(v -> lancerRecherche());

        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                lancerRecherche();
                return true;
            }
            return false;
        });
    }

    private void lancerRecherche() {
        String query = etSearch.getText().toString().trim();

        if (query.isEmpty()) {
            Toast.makeText(this, "Entrez un aliment à rechercher",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        imm.hideSoftInputFromWindow(etSearch.getWindowToken(), 0);

        progressBar.setVisibility(View.VISIBLE);
        cardResult.setVisibility(View.GONE);
        cardNoResult.setVisibility(View.GONE);

        RetrofitClient.getFoodService().searchProducts(
                query, 1, "process", 1,
                "product_name,nutriments,nutrition_grades", 10
        ).enqueue(new Callback<FoodResponse>() {
            @Override
            public void onResponse(Call<FoodResponse> call,
                                   Response<FoodResponse> response) {
                progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    List<FoodResponse.Product> products = response.body().products;

                    if (products != null && !products.isEmpty()) {
                        // Chercher le premier produit avec nom ET nutriments valides
                        FoodResponse.Product produit = null;
                        for (FoodResponse.Product p : products) {
                            if (p.productName != null && !p.productName.isEmpty()
                                    && p.nutriments != null) {
                                produit = p;
                                break;
                            }
                        }
                        if (produit != null) {
                            afficherResultat(produit);
                        } else {
                            cardNoResult.setVisibility(View.VISIBLE);
                        }
                    } else {
                        cardNoResult.setVisibility(View.VISIBLE);
                    }
                } else {
                    cardNoResult.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onFailure(Call<FoodResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(NutritionActivity.this,
                        "Erreur: " + t.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private void afficherResultat(FoodResponse.Product product) {
        cardResult.setVisibility(View.VISIBLE);

        String nom = (product.productName != null && !product.productName.isEmpty())
                ? product.productName : "Produit inconnu";
        tvProductName.setText(nom);

        if (product.nutriments != null) {
            tvSugars.setText(String.format("%.1fg", product.nutriments.sugars));
            tvCalories.setText(String.format("%.0f kcal", product.nutriments.calories));
            tvCarbs.setText(String.format("%.1fg", product.nutriments.carbohydrates));
            tvFiber.setText(String.format("%.1fg", product.nutriments.fiber));

            String diabetesType = sessionManager.getDiabetesType();
            afficherRecommandation(
                    product.nutriments.sugars,
                    product.nutriments.carbohydrates,
                    product.nutriments.calories,
                    diabetesType
            );
        } else {
            tvSugars.setText("N/A");
            tvCalories.setText("N/A");
            tvCarbs.setText("N/A");
            tvFiber.setText("N/A");
            tvRecommendation.setText("ℹ️ Données non disponibles");
            tvRecommendation.setBackgroundResource(R.drawable.rounded_badge);
        }
    }

    private void afficherRecommandation(double sucres, double glucides,
                                        double calories, String diabetesType) {

        String message;
        int bgColor;
        int textColor = getColor(R.color.text_primary);

        if (diabetesType == null) diabetesType = "Type 2";

        switch (diabetesType) {
            case "Type 1":
                if (sucres <= 5 && glucides <= 15) {
                    message = "✅ Adapté — Diabète Type 1\nGlucides faibles, bien toléré";
                    bgColor = getColor(R.color.mint);
                } else if (sucres <= 10 && glucides <= 30) {
                    message = "⚠️ Modération — Diabète Type 1\nAjustez votre insuline";
                    bgColor = getColor(R.color.warning);
                } else {
                    message = "❌ Déconseillé — Diabète Type 1\nTrop de glucides/sucres";
                    bgColor = getColor(R.color.error_dark);
                    textColor = getColor(R.color.white);
                }
                break;

            case "Diabète gestationnel":
                if (sucres <= 3 && calories <= 150) {
                    message = "✅ Adapté — Diabète gestationnel\nFaible en sucres et calories";
                    bgColor = getColor(R.color.mint);
                } else if (sucres <= 8) {
                    message = "⚠️ Modération — Diabète gestationnel\nConsultez votre médecin";
                    bgColor = getColor(R.color.warning);
                } else {
                    message = "❌ Déconseillé — Diabète gestationnel\nTrop sucré pour vous";
                    bgColor = getColor(R.color.error_dark);
                    textColor = getColor(R.color.white);
                }
                break;

            case "Pré-diabète":
                if (sucres <= 8 && glucides <= 25) {
                    message = "✅ Adapté — Pré-diabète\nBon choix pour la prévention";
                    bgColor = getColor(R.color.mint);
                } else if (sucres <= 15) {
                    message = "⚠️ Modération — Pré-diabète\nLimitez la quantité";
                    bgColor = getColor(R.color.warning);
                } else {
                    message = "❌ Déconseillé — Pré-diabète\nRisque d'aggravation";
                    bgColor = getColor(R.color.error_dark);
                    textColor = getColor(R.color.white);
                }
                break;

            default: // Type 2
                if (sucres <= 5 && calories <= 200) {
                    message = "✅ Adapté — Diabète Type 2\nFaible en sucres et calories";
                    bgColor = getColor(R.color.mint);
                } else if (sucres <= 12) {
                    message = "⚠️ Modération — Diabète Type 2\nÀ consommer en petite quantité";
                    bgColor = getColor(R.color.warning);
                } else {
                    message = "❌ Déconseillé — Diabète Type 2\nTrop de sucres";
                    bgColor = getColor(R.color.error_dark);
                    textColor = getColor(R.color.white);
                }
                break;
        }

        tvRecommendation.setText(message);
        tvRecommendation.setBackgroundColor(bgColor);
        tvRecommendation.setTextColor(textColor);
    }
}