package com.example.libertieseventsandservicesapp.ui.login;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.libertieseventsandservicesapp.MainActivity;
import com.example.libertieseventsandservicesapp.R;
import com.example.libertieseventsandservicesapp.databinding.FragmentRegisterBinding;

public class RegisterFragment extends Fragment {
    private LoginViewModel loginViewModel;
    private FragmentRegisterBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentRegisterBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        loginViewModel = new ViewModelProvider(this, new LoginViewModel.Factory())
                .get(LoginViewModel.class);

        Button createAccountButton = view.findViewById(R.id.login_button);
        Button backButton = view.findViewById(R.id.register_button);

        loginViewModel.getLoginFormState().observe(getViewLifecycleOwner(), formState -> {
            if (formState == null) return;
            createAccountButton.setEnabled(formState.isDataValid());
            if (formState.getUsernameError() != null) {
                binding.username.setError(getString(formState.getUsernameError()));
            }
            if (formState.getPasswordError() != null) {
                binding.password.setError(getString(formState.getPasswordError()));
            }
        });

        loginViewModel.getLoginResult().observe(getViewLifecycleOwner(), result -> {
            if (result == null) return;
            binding.loading.setVisibility(View.GONE);
            if (result.getError() != null) {
                Toast.makeText(requireContext(), result.getError(), Toast.LENGTH_LONG).show();
            }
            if (result.getSuccess() != null) {
                String displayName = result.getSuccess().getDisplayName();
                Toast.makeText(requireContext(), getString(R.string.welcome) + displayName,
                        Toast.LENGTH_LONG).show();
                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).onLoginSucceeded(displayName);
                }
            }
        });

        TextWatcher inputWatcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
            @Override public void afterTextChanged(Editable s) {
                loginViewModel.loginDataChanged(binding.username.getText().toString(),
                        binding.password.getText().toString());
            }
        };
        binding.username.addTextChangedListener(inputWatcher);
        binding.password.addTextChangedListener(inputWatcher);

        createAccountButton.setOnClickListener(v -> {
            binding.loading.setVisibility(View.VISIBLE);
            loginViewModel.register(binding.username.getText().toString(),
                    binding.password.getText().toString());
        });

        backButton.setEnabled(true);
        backButton.setOnClickListener(v -> getParentFragmentManager().popBackStack());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
