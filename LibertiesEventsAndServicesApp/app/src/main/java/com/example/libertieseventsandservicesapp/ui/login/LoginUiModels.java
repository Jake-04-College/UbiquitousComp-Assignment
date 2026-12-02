package com.example.libertieseventsandservicesapp.ui.login;

import androidx.annotation.Nullable;

class LoginFormState {
    @Nullable private final Integer usernameError;
    @Nullable private final Integer passwordError;
    private final boolean dataValid;

    LoginFormState(@Nullable Integer usernameError, @Nullable Integer passwordError) {
        this.usernameError = usernameError;
        this.passwordError = passwordError;
        this.dataValid = false;
    }

    LoginFormState(boolean dataValid) {
        this.usernameError = null;
        this.passwordError = null;
        this.dataValid = dataValid;
    }

    @Nullable Integer getUsernameError() { return usernameError; }
    @Nullable Integer getPasswordError() { return passwordError; }
    boolean isDataValid() { return dataValid; }
}

class LoginResult {
    @Nullable private final LoggedInUserView success;
    @Nullable private final Integer error;

    LoginResult(@Nullable Integer error) {
        this.success = null;
        this.error = error;
    }

    LoginResult(@Nullable LoggedInUserView success) {
        this.success = success;
        this.error = null;
    }

    @Nullable LoggedInUserView getSuccess() { return success; }
    @Nullable Integer getError() { return error; }
}

class LoggedInUserView {
    private final String displayName;

    LoggedInUserView(String displayName) {
        this.displayName = displayName;
    }

    String getDisplayName() { return displayName; }
}
