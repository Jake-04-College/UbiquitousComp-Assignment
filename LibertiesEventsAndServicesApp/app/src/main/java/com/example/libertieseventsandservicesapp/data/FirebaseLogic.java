package com.example.libertieseventsandservicesapp.data;

import com.example.libertieseventsandservicesapp.data.model.LoggedInUser;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class FirebaseLogic {
    private static volatile FirebaseLogic instance;
    private final FirebaseAuth firebaseAuth;
    private LoggedInUser user;

    private FirebaseLogic() {
        firebaseAuth = FirebaseAuth.getInstance();
        user = readCurrentUser();
    }

    public static FirebaseLogic getInstance() {
        if (instance == null) {
            instance = new FirebaseLogic();
        }
        return instance;
    }

    public boolean isLoggedIn() {
        user = readCurrentUser();
        return user != null;
    }

    public void logout() {
        user = null;
        firebaseAuth.signOut();
    }

    private void setLoggedInUser(LoggedInUser user) {
        this.user = user;
    }

    public void login(String email, String password, LoginCallback callback) {
        firebaseAuth.signInWithEmailAndPassword(email.trim(), password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        LoggedInUser signedInUser = readCurrentUser();
                        if (signedInUser != null) {
                            setLoggedInUser(signedInUser);
                            callback.onComplete(new Result.Success<>(signedInUser));
                        } else {
                            callback.onComplete(new Result.Error<>(
                                    new IllegalStateException("Firebase returned no signed-in user.")));
                        }
                    } else {
                        Exception error = task.getException() != null
                                ? task.getException()
                                : new Exception("Sign-in failed.");
                        callback.onComplete(new Result.Error<>(error));
                    }
                });
    }

    public void createAccount(String email, String password, LoginCallback callback) {
        firebaseAuth.createUserWithEmailAndPassword(email.trim(), password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        LoggedInUser newUser = readCurrentUser();
                        if (newUser != null) {
                            setLoggedInUser(newUser);
                            callback.onComplete(new Result.Success<>(newUser));
                        } else {
                            callback.onComplete(new Result.Error<>(
                                    new IllegalStateException("Firebase created no signed-in user.")));
                        }
                    } else {
                        Exception error = task.getException() != null
                                ? task.getException()
                                : new Exception("Account creation failed.");
                        callback.onComplete(new Result.Error<>(error));
                    }
                });
    }

    private LoggedInUser readCurrentUser() {
        FirebaseUser firebaseUser = firebaseAuth.getCurrentUser();
        if (firebaseUser == null) {
            return null;
        }
        String displayName = firebaseUser.getDisplayName();
        if (displayName == null || displayName.trim().isEmpty()) {
            displayName = firebaseUser.getEmail();
        }
        return new LoggedInUser(firebaseUser.getUid(), displayName);
    }

    public interface LoginCallback {
        void onComplete(Result<LoggedInUser> result);
    }

    /** Represents either a successful login value or a login error. */
    public abstract static class Result<T> {
        private Result() { }

        public static final class Success<T> extends Result<T> {
            private final T data;

            public Success(T data) {
                this.data = data;
            }

            public T getData() {
                return data;
            }
        }

        public static final class Error<T> extends Result<T> {
            private final Exception error;

            public Error(Exception error) {
                this.error = error;
            }

            public Exception getError() {
                return error;
            }
        }
    }
}
