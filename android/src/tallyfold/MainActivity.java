package tallyfold;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.Rect;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.graphics.drawable.StateListDrawable;
import android.widget.ImageView;
import com.xinlym.tallyfold.R;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import static android.view.ViewGroup.LayoutParams.*;
import static tallyfold.Words.Key.*;

public final class MainActivity extends Activity {
    private static final int INK = 0xff16191d, BLUE = 0xff0f62fe, MUTED = 0xff4d5358,
            LIGHT = 0xffe5efff, DARK = 0xff0043ce, WHITE = Color.WHITE, LINE = 0xff697077, FIELD = 0xfff2f4f8;
    private Slip slip;
    private Words words;
    private String preference;
    private ListView page;
    private EditText expected, received;
    private TextView status, matched, missingCount, extraCount;
    private Button missing, extra, copy;
    private LinearLayout columns;
    private Rows rows;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (android.os.Build.VERSION.SDK_INT >= 30) getWindow().setDecorFitsSystemWindows(false);
        slip = (Slip) getLastNonConfigurationInstance();
        if (slip == null) slip = new Slip();
        preference = getPreferences(MODE_PRIVATE).getString("language", "");
        display();
    }

    // Keep lists in RAM across rotation. Only language is written to disk.
    @Override public Object onRetainNonConfigurationInstance() { return slip; }

    private void display() {
        words = Words.resolve(preference, getResources().getConfiguration().getLocales().get(0));
        page = new ListView(this);
        page.setBackgroundColor(WHITE);
        page.setSaveEnabled(false);
        page.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS);
        page.setOverscrollHeader(null);
        page.setOverScrollMode(View.OVER_SCROLL_NEVER);
        page.setSelector(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
        page.setOnApplyWindowInsetsListener((view, insets) -> {
            if (android.os.Build.VERSION.SDK_INT >= 30) {
                int types = android.view.WindowInsets.Type.systemBars() | android.view.WindowInsets.Type.ime()
                        | android.view.WindowInsets.Type.displayCutout();
                android.graphics.Insets safe = insets.getInsets(types);
                view.setPadding(safe.left,safe.top,safe.right,safe.bottom);
            } else {
                view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                        insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            }
            return insets;
        });
        page.setItemsCanFocus(true);
        page.setDivider(null);
        page.setVerticalFadingEdgeEnabled(false);
        page.setScrollBarFadeDuration(0);
        LinearLayout top = new LinearLayout(this);
        top.setBackgroundColor(WHITE);
        top.setOrientation(LinearLayout.VERTICAL);
        top.setFocusableInTouchMode(true);
        top.setPadding(dp(16), dp(16), dp(16), 0);
        page.addHeaderView(top, null, true);
        LinearLayout title = line();
        ImageView mark = new ImageView(this);
        mark.setImageResource(R.drawable.icon);
        title.addView(mark,dp(32),dp(32));
        LinearLayout.LayoutParams heading = fill();
        heading.leftMargin = dp(8);
        title.addView(label("TallyFold", 22, true), heading);
        Button language = button(words.text(LANGUAGE));
        language.setOnClickListener(v -> languages());
        title.addView(language);
        top.addView(title);
        TextView hint = label(words.text(HINT), 16, false);
        hint.setTextColor(MUTED);
        top.addView(hint, gap(16));
        LinearLayout left = top, right = top;
        if (getResources().getConfiguration().screenWidthDp >= 600) {
            LinearLayout pair = line();
            left = new LinearLayout(this);
            right = new LinearLayout(this);
            left.setOrientation(LinearLayout.VERTICAL);
            right.setOrientation(LinearLayout.VERTICAL);
            pair.addView(left,fill());
            LinearLayout.LayoutParams second = fill();
            second.leftMargin = dp(24);
            pair.addView(right,second);
            top.addView(pair);
        }
        expected = editor(left, words.text(EXPECTED), slip.expected());
        received = editor(right, words.text(RECEIVED), slip.received());
        Button compare = button(words.text(COMPARE));
        compare.setBackground(states(BLUE,DARK,BLUE,WHITE));
        compare.setTextColor(WHITE);
        compare.setOnClickListener(v -> {
            getSystemService(InputMethodManager.class).hideSoftInputFromWindow(v.getWindowToken(), 0);
            top.requestFocus();
            slip.compare();
            update();
            page.post(() -> page.setSelectionFromTop(0, -Math.max(0, compare.getTop()-dp(8))));
        });
        top.addView(compare, gap(16));
        LinearLayout totals = line();
        matched = total(totals,MATCHED);
        missingCount = total(totals,MISSING);
        extraCount = total(totals,EXTRA);
        top.addView(totals,gap(16));
        LinearLayout filters = line();
        missing = button("");
        extra = button("");
        missing.setOnClickListener(v -> { slip.select(false); update(); });
        extra.setOnClickListener(v -> { slip.select(true); update(); });
        filters.addView(missing, fill());
        LinearLayout.LayoutParams last = fill();
        last.leftMargin = dp(8);
        filters.addView(extra, last);
        top.addView(filters, gap(16));
        status = label("", 16, false);
        status.setMinLines(2);
        status.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        top.addView(status, gap(16));
        copy = button("");
        copy.setOnClickListener(v -> copy());
        top.addView(copy, gap(8));
        columns = line();
        columns.setPadding(dp(12), dp(8), dp(12), dp(8));
        columns.setBackgroundColor(FIELD);
        columns.addView(label(words.text(QTY), 16, true),dp(72),WRAP_CONTENT);
        columns.addView(label(words.text(ITEM), 16, true), fill());
        top.addView(columns, gap(16));
        rows = new Rows();
        page.setAdapter(rows);
        update();
        setContentView(page);
        top.requestFocus();
    }

    private void languages() {
        new AlertDialog.Builder(this).setTitle(words.text(LANGUAGE))
                .setSingleChoiceItems(words.choices(), Words.index(preference), (dialog, index) -> {
                    dialog.dismiss();
                    preference = Words.id(index);
                    SharedPreferences.Editor edit = getPreferences(MODE_PRIVATE).edit();
                    boolean saved = edit.putString("language", preference).commit();
                    display();
                    if (!saved) status.setText(words.text(SAVE_FAILED));
                }).show();
    }

    private EditText editor(LinearLayout top, String name, String initial) {
        TextView title = label(name, 16, true);
        top.addView(title, gap(16));
        EditText field = new EditText(this);
        field.setId(View.generateViewId());
        title.setLabelFor(field.getId());
        field.setSaveEnabled(false);
        field.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS);
        field.setImeOptions(android.view.inputmethod.EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING);
        field.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        field.setGravity(Gravity.TOP);
        field.setTextSize(16);
        field.setBreakStrategy(android.text.Layout.BREAK_STRATEGY_SIMPLE);
        revealFocus(field);
        field.setTextColor(INK);
        field.setBackground(states(FIELD, FIELD, LINE, BLUE));
        field.setPadding(dp(16), dp(8), dp(16), dp(8));
        field.setLines(4);
        field.setVerticalScrollBarEnabled(true);
        field.setOnTouchListener((v, event) -> {
            if (event.getActionMasked() == MotionEvent.ACTION_DOWN &&
                    (v.canScrollVertically(-1) || v.canScrollVertically(1))) {
                v.getParent().requestDisallowInterceptTouchEvent(true);
            }
            return false;
        });
        field.setText(initial);
        field.setFilters(new InputFilter[] { (source, start, end, dest, from, to) -> {
            if (dest.length() - (to - from) + (end - start) <= Slip.LIMIT) return null;
            // A replacement may still trigger a text watcher even when unchanged.
            field.post(() -> { slip.reject(); update(); });
            return dest.subSequence(from, to);
        }});
        field.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence text, int from, int count, int after) {}
            public void onTextChanged(CharSequence text, int from, int before, int count) {}
            public void afterTextChanged(Editable value) {
                boolean refresh = slip.status() != READY;
                slip.edit(expected.getText().toString(), received.getText().toString());
                if (refresh) update();
            }
        });
        top.addView(field, gap(8));
        return field;
    }

    private void copy() {
        if (slip.rows().isEmpty()) return;
        try {
            getSystemService(ClipboardManager.class).setPrimaryClip(
                    ClipData.newPlainText("TallyFold", slip.copy()));
            slip.copied(true);
        } catch (RuntimeException error) {
            slip.copied(false);
        }
        status.setText(words.text(slip.status()));
    }

    private TextView total(LinearLayout group, Words.Key key) {
        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        column.addView(label(words.text(key),16,false));
        TextView count = label("",22,true);
        count.setTypeface(Typeface.MONOSPACE,Typeface.BOLD);
        column.addView(count,gap(8));
        group.addView(column,fill());
        return count;
    }

    private void update() {
        status.setText(words.text(slip.status()));
        matched.setText(slip.ready() ? Integer.toString(slip.matched()) : "—");
        missingCount.setText(slip.ready() ? Integer.toString(slip.missing()) : "—");
        extraCount.setText(slip.ready() ? Integer.toString(slip.extraCount()) : "—");
        missing.setText(words.text(MISSING));
        extra.setText(words.text(EXTRA));
        highlight(extra, slip.ready() && slip.extra());
        highlight(missing, slip.ready() && !slip.extra());
        missing.setEnabled(slip.ready());
        extra.setEnabled(slip.ready());
        copy.setText(words.text(slip.extra() ? COPY_EXTRA : COPY_MISSING));
        copy.setEnabled(!slip.rows().isEmpty());
        rows.items = new ArrayList<>(slip.rows().entrySet());
        rows.notifyDataSetChanged();
    }

    private final class Rows extends BaseAdapter {
        List<Map.Entry<String,Integer>> items = new ArrayList<>();
        @Override public int getCount() { return items.size(); }
        @Override public Map.Entry<String,Integer> getItem(int pos) { return items.get(pos); }
        @Override public long getItemId(int pos) { return pos; }
        @Override public boolean isEnabled(int pos) { return false; }
        @Override public boolean areAllItemsEnabled() { return false; }
        @Override public View getView(int pos, View previous, ViewGroup parent) {
            LinearLayout row = (LinearLayout) previous;
            if (row == null) {
                row = line();
                row.setPadding(dp(28), dp(12), dp(28), dp(12));
                row.setGravity(Gravity.TOP);
                TextView qty = label("",16,true);
                qty.setTypeface(Typeface.MONOSPACE,Typeface.BOLD);
                row.addView(qty,dp(72),WRAP_CONTENT);
                TextView item = label("",16,false);
                item.setBreakStrategy(android.text.Layout.BREAK_STRATEGY_SIMPLE);
                row.addView(item, fill());
            }
            row.setBackgroundColor(pos % 2 == 0 ? WHITE : FIELD);
            ((TextView) row.getChildAt(1)).setText(getItem(pos).getKey());
            ((TextView) row.getChildAt(0)).setText(getItem(pos).getValue().toString());
            return row;
        }
    }

    private int dp(int value) { return Math.round(getResources().getDisplayMetrics().density * value); }
    private LinearLayout line() {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        return row;
    }
    private LinearLayout.LayoutParams fill() { return new LinearLayout.LayoutParams(0, WRAP_CONTENT, 1); }
    private LinearLayout.LayoutParams gap(int size) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT);
        p.topMargin = dp(size);
        return p;
    }
    private TextView label(String text, int size, boolean bold) {
        TextView v = new TextView(this);
        v.setText(text);
        v.setTextColor(INK);
        v.setTextSize(size);
        if (bold) v.setTypeface(Typeface.DEFAULT_BOLD);
        return v;
    }
    private StateListDrawable states(int base, int pressed, int border, int focus) {
        StateListDrawable states = new StateListDrawable();
        states.addState(new int[]{-android.R.attr.state_enabled},box(FIELD,0xffdde1e6,1));
        states.addState(new int[]{android.R.attr.state_pressed},box(pressed,border,1));
        states.addState(new int[]{android.R.attr.state_focused},box(base,focus,2));
        states.addState(new int[]{},box(base,border,1));
        return states;
    }
    private GradientDrawable box(int fill, int stroke, int thickness) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setStroke(dp(thickness), stroke);
        return g;
    }
    private void highlight(Button b, boolean active) {
        b.setBackground(states(active ? LIGHT : WHITE,0xffdde1e6,active ? BLUE : LINE,DARK));
        b.setTextColor(new android.content.res.ColorStateList(
                new int[][]{{-android.R.attr.state_enabled},{}},new int[]{MUTED,active ? DARK : INK}));
        b.setTypeface(active ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
        b.setSelected(active);
    }
    private void revealFocus(View control) {
        control.setOnFocusChangeListener((v, focused) -> {
            if (focused) v.post(() -> {
                if (!v.isFocused()) return;
                int y = v.getScrollY();
                v.requestRectangleOnScreen(new Rect(0,y,v.getWidth(),y+v.getHeight()),true);
            });
        });
    }

    private Button button(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        revealFocus(b);
        b.setTextSize(16);
        b.setMinWidth(dp(48));
        b.setMinimumWidth(dp(48));
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setStateListAnimator(null);
        b.setPadding(dp(8), dp(8), dp(8), dp(8));
        b.setMinHeight(dp(48));
        highlight(b, false);
        return b;
    }
}
