package com.mhike.utils;

import android.text.TextUtils;
import android.widget.EditText;

public class ValidationUtils {

    public static boolean requireNotEmpty(EditText editText, String errorMessage) {
        if (TextUtils.isEmpty(editText.getText())) {
            editText.setError(errorMessage);
            editText.requestFocus();
            return false;
        }
        return true;
    }
}
