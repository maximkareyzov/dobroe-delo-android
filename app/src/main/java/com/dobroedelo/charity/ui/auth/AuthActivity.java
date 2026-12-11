package com.dobroedelo.charity.ui.auth;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.dobroedelo.charity.R;
import com.dobroedelo.charity.data.AuthRepository;
import com.dobroedelo.charity.data.DataCallback;
import com.dobroedelo.charity.databinding.ActivityAuthBinding;
import com.dobroedelo.charity.model.UserProfile;

public class AuthActivity extends AppCompatActivity {

    private ActivityAuthBinding binding;
    private AuthRepository authRepository;
    private boolean registerMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAuthBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        authRepository = new AuthRepository(this);
        binding.btnBack.setOnClickListener(v -> finish());

        binding.toggleAuthMode.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) return;
            registerMode = (checkedId == R.id.btnModeRegister);
            binding.tilName.setVisibility(registerMode ? View.VISIBLE : View.GONE);
            binding.btnSubmitAuth.setText(registerMode ? "Создать аккаунт" : "Войти");
            binding.tvError.setVisibility(View.GONE);
        });

        binding.btnSubmitAuth.setOnClickListener(v -> submit());
    }

    private void submit() {
        binding.tvError.setVisibility(View.GONE);
        String name = binding.etName.getText() != null ? binding.etName.getText().toString() : "";
        String email = binding.etEmail.getText() != null ? binding.etEmail.getText().toString() : "";
        String password = binding.etPassword.getText() != null ? binding.etPassword.getText().toString() : "";

        binding.btnSubmitAuth.setEnabled(false);

        DataCallback<UserProfile> callback = new DataCallback<UserProfile>() {
            @Override
            public void onSuccess(UserProfile result) {
                setResult(RESULT_OK);
                finish();
            }

            @Override
            public void onError(String message) {
                binding.btnSubmitAuth.setEnabled(true);
                binding.tvError.setText(message);
                binding.tvError.setVisibility(View.VISIBLE);
            }
        };

        if (registerMode) {
            authRepository.register(name, email, password, callback);
        } else {
            authRepository.signIn(email, password, callback);
        }
    }
}
