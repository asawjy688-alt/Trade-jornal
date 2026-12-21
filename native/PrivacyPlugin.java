package com.tradr.journal;

import android.view.WindowManager;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

@CapacitorPlugin(name = "Privacy")
public class PrivacyPlugin extends Plugin {

  @PluginMethod
  public void setSecure(PluginCall call) {
    final boolean on = Boolean.TRUE.equals(call.getBoolean("on", false));
    getActivity().runOnUiThread(() -> {
      if (on) {
        getActivity().getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE);
      } else {
        getActivity().getWindow().clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
      }
      call.resolve();
    });
  }

  @PluginMethod
  public void available(PluginCall call) {
    int c = BiometricManager.from(getContext()).canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK);
    JSObject r = new JSObject();
    r.put("ok", c == BiometricManager.BIOMETRIC_SUCCESS);
    call.resolve(r);
  }

  @PluginMethod
  public void auth(PluginCall call) {
    getActivity().runOnUiThread(() -> {
      BiometricPrompt prompt = new BiometricPrompt(
        getActivity(),
        ContextCompat.getMainExecutor(getContext()),
        new BiometricPrompt.AuthenticationCallback() {
          @Override
          public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
            call.resolve();
          }

          @Override
          public void onAuthenticationError(int errorCode, CharSequence errString) {
            call.reject("err");
          }
        }
      );
      BiometricPrompt.PromptInfo info = new BiometricPrompt.PromptInfo.Builder()
        .setTitle("Tradr Journal")
        .setNegativeButtonText("PIN")
        .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_WEAK)
        .build();
      prompt.authenticate(info);
    });
  }
}
