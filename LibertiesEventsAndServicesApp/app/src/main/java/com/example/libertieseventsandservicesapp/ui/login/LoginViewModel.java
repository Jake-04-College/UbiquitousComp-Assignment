package com.example.libertieseventsandservicesapp.ui.login;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import androidx.annotation.NonNull;

import android.util.Patterns;

import com.example.libertieseventsandservicesapp.data.FirebaseLogic;
import com.example.libertieseventsandservicesapp.data.FirebaseLogic.Result;
import com.example.libertieseventsandservicesapp.data.model.LoggedInUser;
import com.example.libertieseventsandservicesapp.R;

public class LoginViewModel extends ViewModel {

    public static class Factory implements ViewModelProvider.Factory {
        @NonNull
        @Override
        @SuppressWarnings("unchecked")
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            if (modelClass.isAssignableFrom(LoginViewModel.class)) {
                return (T) new LoginViewModel(FirebaseLogic.getInstance());
            }
            throw new IllegalArgumentException("Unknown ViewModel class");
        }
    }

    private MutableLiveData<LoginFormState> loginFormState = new MutableLiveData<>();
    private MutableLiveData<LoginResult> loginResult = new MutableLiveData<>();
    private FirebaseLogic firebaseLogic;

    LoginViewModel(FirebaseLogic firebaseLogic) {
        this.firebaseLogic = firebaseLogic;
    }

    LiveData<LoginFormState> getLoginFormState() {
        return loginFormState;
    }

    LiveData<LoginResult> getLoginResult() {
        return loginResult;
    }

    public void login(String username, String password) {
        firebaseLogic.login(username, password, this::publishLoginResult);
    }

    public void register(String email, String password) {
        firebaseLogic.createAccount(email, password, this::publishLoginResult);
    }

    private void publishLoginResult(FirebaseLogic.Result<LoggedInUser> result) {
            if (result instanceof Result.Success) {
                LoggedInUser data = ((Result.Success<LoggedInUser>) result).getData();
                loginResult.postValue(new LoginResult(new LoggedInUserView(data.getDisplayName())));
            } else {
                loginResult.postValue(new LoginResult(R.string.login_failed));
            }
    }

    public void loginDataChanged(String username, String password) {
        if (!isUserNameValid(username)) {
            loginFormState.setValue(new LoginFormState(R.string.invalid_username, null));
        } else if (!isPasswordValid(password)) {
            loginFormState.setValue(new LoginFormState(null, R.string.invalid_password));
        } else {
            loginFormState.setValue(new LoginFormState(true));
        }
    }

    // Firebase email/password sign-in requires an email address.
    private boolean isUserNameValid(String username) {
        return username != null && Patterns.EMAIL_ADDRESS.matcher(username.trim()).matches();
    }

    // A placeholder password validation check
    private boolean isPasswordValid(String password) {
        return password != null && password.trim().length() > 5;
    }
}
