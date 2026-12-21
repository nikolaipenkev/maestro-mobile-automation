package dev.portfolio.pocketledger;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.math.BigDecimal;
import java.util.Locale;

/** Fictional, offline ledger used exclusively as a deterministic test fixture. */
public class MainActivity extends Activity {
    private static final long INITIAL_CENTS = 10_000L;
    private SharedPreferences store;
    private long balance;
    private EditText amount;
    private TextView balanceView, message;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        store = getSharedPreferences("demo_ledger", MODE_PRIVATE);
        balance = store.getLong("balance", INITIAL_CENTS);
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(24), dp(28), dp(24), dp(24));
        root.setBackgroundColor(Color.rgb(244, 246, 242));
        root.setFocusableInTouchMode(true);
        scroll.addView(root);
        setContentView(scroll);

        root.addView(label("POCKET LEDGER", 13));
        TextView title = label("Your demo wallet", 30);
        title.setPadding(0, dp(18), 0, dp(10));
        root.addView(title);
        root.addView(label("Available balance", 16));
        balanceView = label("", 36);
        balanceView.setId(R.id.balance);
        balanceView.setPadding(0, dp(8), 0, dp(32));
        root.addView(balanceView);
        root.addView(label("Create a demo transfer", 22));
        TextView hint = label("Amount in EUR", 16);
        root.addView(hint);
        amount = new EditText(this);
        amount.setId(R.id.amount);
        amount.setHint("Amount in EUR");
        amount.setSingleLine(true);
        amount.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        root.addView(amount, new LinearLayout.LayoutParams(-1, dp(56)));
        Button submit = new Button(this);
        submit.setId(R.id.submit);
        submit.setText("Send demo transfer");
        submit.setAllCaps(false);
        submit.setOnClickListener(v -> submitTransfer());
        root.addView(submit, new LinearLayout.LayoutParams(-1, dp(56)));
        message = label("", 16);
        message.setId(R.id.message);
        message.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        root.addView(message);
        TextView footer = label("Offline demonstration only. No real money is moved.", 13);
        footer.setPadding(0, dp(40), 0, 0);
        root.addView(footer);
        updateBalance();
        root.requestFocus();
    }

    private TextView label(String content, int size) {
        TextView view = new TextView(this);
        view.setText(content);
        view.setTextSize(size);
        view.setTextColor(Color.rgb(29, 55, 45));
        view.setGravity(Gravity.START);
        return view;
    }
    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
    private void updateBalance() {
        balanceView.setText(String.format(Locale.US, "€%d.%02d", balance / 100, balance % 100));
    }
    private void submitTransfer() {
        long cents;
        try {
            cents = new BigDecimal(amount.getText().toString().trim()).movePointRight(2).longValueExact();
            if (cents <= 0) throw new ArithmeticException();
        } catch (NumberFormatException | ArithmeticException e) {
            message.setText("Enter a positive amount with up to two decimals.");
            return;
        }
        if (cents > balance) {
            message.setText("Insufficient funds.");
            return;
        }
        balance -= cents;
        store.edit().putLong("balance", balance).apply();
        amount.setText("");
        updateBalance();
        message.setText("Demo transfer accepted.");
        InputMethodManager keyboard = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        keyboard.hideSoftInputFromWindow(amount.getWindowToken(), 0);
        amount.clearFocus();
    }
}
