package com.example.passwordpro;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.security.SecureRandom;

public class MainActivity extends AppCompatActivity {

    private TextInputEditText passwordInput;
    private View strengthBar;
    private TextView strengthText;
    private LinearLayout strengthDetails;
    private TextView lengthCheck, uppercaseCheck, lowercaseCheck, numberCheck, symbolCheck;
    
    private SeekBar lengthSeekBar;
    private TextView lengthText;
    private CheckBox uppercaseCheckBox, lowercaseCheckBox, numbersCheckBox, symbolsCheckBox;
    private TextInputEditText generatedPasswordInput;
    private MaterialButton generateButton, copyButton;
    
    private SecureRandom secureRandom;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            EdgeToEdge.enable(this);
            setContentView(R.layout.activity_main);
            
            // Initialize SecureRandom for password generation
            secureRandom = new SecureRandom();
            
            // Initialize views
            initializeViews();
            setupListeners();
            setupInitialState();
            
            ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
                try {
                    Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                } catch (Exception e) {
                    // Fallback padding if edge-to-edge fails
                    v.setPadding(0, 0, 0, 0);
                }
                return insets;
            });
            
        } catch (Exception e) {
            // Show error and close activity if initialization fails
            Toast.makeText(this, "Failed to start app", Toast.LENGTH_LONG).show();
            finish();
        }
    }
    
    private void initializeViews() {
        try {
            // Password strength checker views
            passwordInput = findViewById(R.id.passwordInput);
            strengthBar = findViewById(R.id.strengthBar);
            strengthText = findViewById(R.id.strengthText);
            strengthDetails = findViewById(R.id.strengthDetails);
            lengthCheck = findViewById(R.id.lengthCheck);
            uppercaseCheck = findViewById(R.id.uppercaseCheck);
            lowercaseCheck = findViewById(R.id.lowercaseCheck);
            numberCheck = findViewById(R.id.numberCheck);
            symbolCheck = findViewById(R.id.symbolCheck);
            
            // Password generator views
            lengthSeekBar = findViewById(R.id.lengthSeekBar);
            lengthText = findViewById(R.id.lengthText);
            uppercaseCheckBox = findViewById(R.id.uppercaseCheckBox);
            lowercaseCheckBox = findViewById(R.id.lowercaseCheckBox);
            numbersCheckBox = findViewById(R.id.numbersCheckBox);
            symbolsCheckBox = findViewById(R.id.symbolsCheckBox);
            generatedPasswordInput = findViewById(R.id.generatedPasswordInput);
            generateButton = findViewById(R.id.generateButton);
            copyButton = findViewById(R.id.copyButton);
            
            // Validate that all views were found
            if (passwordInput == null || strengthBar == null || strengthText == null || 
                strengthDetails == null || lengthCheck == null || uppercaseCheck == null || 
                lowercaseCheck == null || numberCheck == null || symbolCheck == null ||
                lengthSeekBar == null || lengthText == null || uppercaseCheckBox == null ||
                lowercaseCheckBox == null || numbersCheckBox == null || symbolsCheckBox == null ||
                generatedPasswordInput == null || generateButton == null || copyButton == null) {
                throw new IllegalStateException("One or more views not found");
            }
            
        } catch (Exception e) {
            // Log the error and show a user-friendly message
            Toast.makeText(this, "Failed to initialize app", Toast.LENGTH_LONG).show();
            finish(); // Close the activity if initialization fails
        }
    }
    
    private void setupListeners() {
        // Password input listener for real-time strength checking
        passwordInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            
            @Override
            public void afterTextChanged(Editable s) {
                try {
                    checkPasswordStrength(s.toString());
                } catch (Exception e) {
                    // Fallback if strength checking fails
                    strengthText.setText("Error checking password");
                    strengthDetails.setVisibility(View.GONE);
                }
            }
        });
        
        // Length seekbar listener
        lengthSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                try {
                    if (progress < 8) progress = 8;
                    lengthText.setText("Password Length: " + progress);
                } catch (Exception e) {
                    // Fallback if there's an issue updating the text
                    lengthText.setText("Password Length: 12");
                }
            }
            
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        
        // Generate button listener
        generateButton.setOnClickListener(v -> {
            try {
                generatePassword();
            } catch (Exception e) {
                Toast.makeText(MainActivity.this, "Failed to generate password", Toast.LENGTH_SHORT).show();
            }
        });
        
        // Copy button listener
        copyButton.setOnClickListener(v -> {
            try {
                copyToClipboard();
            } catch (Exception e) {
                Toast.makeText(MainActivity.this, "Failed to copy password", Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void setupInitialState() {
        try {
            // Set initial length text
            lengthText.setText("Password Length: " + lengthSeekBar.getProgress());
            
            // Generate initial password
            generatePassword();
        } catch (Exception e) {
            // Fallback initialization
            lengthText.setText("Password Length: 12");
            generatedPasswordInput.setText("Password123!");
        }
    }
    
    private void checkPasswordStrength(String password) {
        if (password.isEmpty()) {
            strengthText.setText("Enter a password");
            // Reset strength bar to 0 width
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT);
            strengthBar.setLayoutParams(params);
            strengthDetails.setVisibility(View.GONE);
            return;
        }
        
        int score = 0;
        int maxScore = 5;
        
        // Check length (minimum 8 characters)
        boolean hasLength = password.length() >= 8;
        if (hasLength) {
            score++;
            if (password.length() >= 12) score++; // Bonus for longer passwords
        }
        
        // Check character types
        boolean hasUppercase = password.matches(".*[A-Z].*");
        boolean hasLowercase = password.matches(".*[a-z].*");
        boolean hasNumber = password.matches(".*\\d.*");
        boolean hasSymbol = password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?].*");
        
        if (hasUppercase) score++;
        if (hasLowercase) score++;
        if (hasNumber) score++;
        if (hasSymbol) score++;
        
        // Update strength bar with proper weight calculation
        float strengthPercentage = Math.min((float) score / maxScore, 1.0f);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, strengthPercentage);
        strengthBar.setLayoutParams(params);
        
        // Update strength text and color
        String strengthDescription;
        int strengthColor;
        
        if (score <= 2) {
            strengthDescription = "Very Weak";
            strengthColor = getColor(R.color.strength_weak);
        } else if (score <= 3) {
            strengthDescription = "Weak";
            strengthColor = getColor(R.color.strength_weak);
        } else if (score <= 4) {
            strengthDescription = "Medium";
            strengthColor = getColor(R.color.strength_medium);
        } else if (score <= 5) {
            strengthDescription = "Strong";
            strengthColor = getColor(R.color.strength_strong);
        } else {
            strengthDescription = "Very Strong";
            strengthColor = getColor(R.color.strength_very_strong);
        }
        
        strengthText.setText(strengthDescription);
        strengthText.setTextColor(strengthColor);
        
        // Update strength bar color
        strengthBar.setBackgroundTintList(android.content.res.ColorStateList.valueOf(strengthColor));
        
        // Show/hide strength details
        strengthDetails.setVisibility(View.VISIBLE);
        
        // Update requirement checks
        updateRequirementChecks(hasLength, hasUppercase, hasLowercase, hasNumber, hasSymbol);
    }
    
    private void updateRequirementChecks(boolean hasLength, boolean hasUppercase, boolean hasLowercase, boolean hasNumber, boolean hasSymbol) {
        try {
            lengthCheck.setTextColor(hasLength ? getColor(R.color.strength_strong) : getColor(R.color.strength_weak));
            uppercaseCheck.setTextColor(hasUppercase ? getColor(R.color.strength_strong) : getColor(R.color.strength_weak));
            lowercaseCheck.setTextColor(hasLowercase ? getColor(R.color.strength_strong) : getColor(R.color.strength_weak));
            numberCheck.setTextColor(hasNumber ? getColor(R.color.strength_strong) : getColor(R.color.strength_weak));
            symbolCheck.setTextColor(hasSymbol ? getColor(R.color.strength_strong) : getColor(R.color.strength_weak));
        } catch (Exception e) {
            // Fallback to default colors if there's an issue
            int defaultColor = getColor(R.color.text_secondary);
            lengthCheck.setTextColor(defaultColor);
            uppercaseCheck.setTextColor(defaultColor);
            lowercaseCheck.setTextColor(defaultColor);
            numberCheck.setTextColor(defaultColor);
            symbolCheck.setTextColor(defaultColor);
        }
    }
    
    private void generatePassword() {
        try {
            int length = lengthSeekBar.getProgress();
            if (length < 8) length = 8;
            
            StringBuilder password = new StringBuilder();
            String chars = "";
            
            // Build character set based on selected options
            if (uppercaseCheckBox.isChecked()) chars += "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
            if (lowercaseCheckBox.isChecked()) chars += "abcdefghijklmnopqrstuvwxyz";
            if (numbersCheckBox.isChecked()) chars += "0123456789";
            if (symbolsCheckBox.isChecked()) chars += "!@#$%^&*()_+-=[]{}|;:,.<>?";
            
            // Ensure at least one character type is selected
            if (chars.isEmpty()) {
                chars = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
            }
            
            // Generate password
            for (int i = 0; i < length; i++) {
                int randomIndex = secureRandom.nextInt(chars.length());
                password.append(chars.charAt(randomIndex));
            }
            
            generatedPasswordInput.setText(password.toString());
            
            // Check strength of generated password
            checkPasswordStrength(password.toString());
            
        } catch (Exception e) {
            // Fallback to a simple password if generation fails
            generatedPasswordInput.setText("Password123!");
            Toast.makeText(this, "Password generation failed, using fallback", Toast.LENGTH_SHORT).show();
        }
    }
    
    private void copyToClipboard() {
        try {
            String password = generatedPasswordInput.getText().toString();
            if (!password.isEmpty()) {
                ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                if (clipboard != null) {
                    ClipData clip = ClipData.newPlainText("Generated Password", password);
                    clipboard.setPrimaryClip(clip);
                    Toast.makeText(this, "Password copied to clipboard", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Clipboard service not available", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "No password to copy", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Failed to copy password", Toast.LENGTH_SHORT).show();
        }
    }
}