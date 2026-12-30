package com.civilizationsandbox.ui;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.TextView;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;

// Android owns the view tree and its hit rectangles. Unity owns world state and the XR pose.
public final class NativePages {
    private final Handler main = new Handler(Looper.getMainLooper());
    private final Activity activity;
    private volatile int generation;
    private volatile byte[] image;
    private int[] regions;
    private volatile int action = -1;
    private FrameLayout root;
    private int pageHeight;
    private final ArrayList<Integer> layout = new ArrayList<>();
    private static final int WHITE = 0xfff6f9ff, MUTED = 0xffb8c8da, AQUA = 0xff79e7dc;
    private static final int ROW = 0xff253346, PRIMARY = 0xff93eee1, INK = 0xff072d31;
    private static final int WIDTH = 1000;

    public NativePages(Activity activity) { this.activity = activity; }

    public void submit(String json) {
        final int token = ++generation;
        main.post(() -> {
            if (generation != token) return;
            try {
                JSONObject state = new JSONObject(json);
                layout.clear();
                root = new FrameLayout(activity);
                root.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
                root.setBackground(shape(0xff121c2b, 12, 0xff475668));
                String page = state.getString("page");
                if ("worlds".equals(page)) worlds(state);
                else if ("ground".equals(page) || "area".equals(page)) ground(state);
                else settings(state, "sizes".equals(page));
                root.measure(View.MeasureSpec.makeMeasureSpec(WIDTH, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(pageHeight, View.MeasureSpec.EXACTLY));
                root.layout(0, 0, WIDTH, pageHeight);
                Bitmap bitmap = Bitmap.createBitmap(WIDTH, pageHeight, Bitmap.Config.ARGB_8888);
                ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                try {
                    root.draw(new Canvas(bitmap));
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, bytes);
                } finally { bitmap.recycle(); }
                if (generation != token) return;
                regions = new int[layout.size()];
                for (int i = 0; i < regions.length; ++i) regions[i] = layout.get(i);
                image = bytes.toByteArray();
            } catch (Exception e) {
                Log.e("NativePages", "Could not render", e);
                if (generation == token) image = new byte[0];
            }
        });
    }

    public byte[] take() {
        byte[] data = image;
        if (data != null) image = null;
        return data;
    }
    public int[] bounds() { return regions; }

    public void click(int id) {
        final int token = generation;
        main.post(() -> {
            if (token != generation || root == null) return;
            View button = root.findViewWithTag(Integer.valueOf(id));
            if (button != null && button.isEnabled()) button.performClick();
        });
    }
    public int poll() {
        int value = action;
        if (value >= 0) action = -1;
        return value;
    }
    public void close() {
        ++generation;
        main.post(() -> { root = null; image = null; action = -1; });
    }

    private GradientDrawable shape(int fill, int radius, int line) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fill);
        d.setCornerRadius(radius);
        if (line != 0) d.setStroke(2, line);
        return d;
    }

    private void add(View view, int x, int y, int w, int h) {
        FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(w, h);
        p.leftMargin = x;
        p.topMargin = y;
        root.addView(view, p);
    }

    private void style(TextView v, String text, int size, int color, int gravity) {
        v.setText(text);
        v.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, size);
        v.setTextColor(color);
        v.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        v.setGravity(Gravity.CENTER_VERTICAL | gravity);
        v.setPadding(0, 0, 0, 0);
        // Unattached TextViews have no pre-draw scroll pass. Keep the layout width bounded.
        v.setHorizontallyScrolling(false);
        v.setMaxLines(1);
        v.setEllipsize(TextUtils.TruncateAt.END);
    }

    private void label(String text, int x, int y, int w, int h, int size, int color, int align) {
        TextView v = new TextView(activity);
        style(v, text, size, color, align);
        add(v, x, y, w, h);
    }

    private void checkbox(int id, String caption, boolean checked, int x, int y, int w, int h) {
        button(id, "", x, y, w, h, false);
        int box = 32, bx = x + 18, by = y + (h - box) / 2;
        TextView mark = new TextView(activity);
        style(mark, checked ? "✓" : "", 24, checked ? INK : MUTED, Gravity.CENTER);
        mark.setBackground(shape(checked ? PRIMARY : 0xff121c2b, 5, checked ? PRIMARY : MUTED));
        add(mark, bx, by, box, box);
        label(caption, bx + box + 16, y, 520, h, 28, WHITE, Gravity.LEFT);
        label(checked ? "已启用" : "已禁用", 720, y, 200, h, 25, checked ? AQUA : MUTED, Gravity.RIGHT);
    }

    private void button(int id, String caption, int x, int y, int w, int h, boolean primary) {
        Button b = new Button(activity);
        b.setAllCaps(false);
        b.setMinimumWidth(0);
        b.setMinimumHeight(0);
        b.setStateListAnimator(null);
        b.setBackgroundTintList(null);
        b.setBackground(shape(primary ? PRIMARY : ROW, Math.min(Math.min(w, h) / 8, 8), 0));
        style(b, caption, 31, primary ? INK : WHITE, Gravity.CENTER);
        add(b, x, y, w, h);
        if (id < 0) { b.setEnabled(false); return; }
        b.setTag(Integer.valueOf(id));
        b.setOnClickListener(v -> action = id);
        layout.add(id); layout.add(x); layout.add(y); layout.add(w); layout.add(h);
    }

    private void worlds(JSONObject state) throws Exception {
        JSONArray names = state.getJSONArray("names");
        JSONArray details = state.getJSONArray("details");
        boolean busy = state.optBoolean("busy");
        pageHeight = 306 + 116 * names.length();
        label("选择世界", 44, 22, 400, 64, 44, WHITE, Gravity.LEFT);
        label(state.optString("hint"), 455, 26, 500, 56, 25, MUTED, Gravity.RIGHT);
        label(state.optString("status"), 46, 86, 910, 48, 27, AQUA, Gravity.LEFT);
        for (int i = 0; i < names.length(); i++) {
            int y = 151 + 116 * i;
            button(busy ? -1 : i, "", 36, y, 928, 102, false);
            String detail = details.getString(i);
            boolean far = detail.startsWith("位置异常");
            label(names.getString(i), 70, y + 6, 744, 48, 32, WHITE, Gravity.LEFT);
            label(detail, 70, y + 52, 780, 40, 25, far ? 0xffffc28a : MUTED, Gravity.LEFT);
            label(far ? "!" : "›", 870, y, 64, 100, 44, far ? 0xffffc28a : AQUA, Gravity.CENTER);
        }
        button(busy ? -1 : names.length(), busy ? "正在载入…" : "＋  新建世界",
            36, pageHeight - 143, 928, 104, !busy);
    }

    // 栏位和可用操作与 Unity 面板共用。不可用的操作没有触摸区域。
    private void brushButton(int id, String title, int x, int count, boolean busy) {
        String caption = title + "   ·   " + count + " 笔";
        if (count > 0 && !busy) button(id, caption, x, 346, 450, 90, false);
        else label(caption, x, 346, 450, 90, 28, MUTED, Gravity.CENTER);
    }

    private void ground(JSONObject state) throws Exception {
        pageHeight = 770;
        boolean area = "area".equals(state.optString("page"));
        label(area ? "地形工具" : "重扫地基", 44, 24, 360, 78, 44, WHITE, Gravity.LEFT);
        label(state.optString("hint"), 414, 28, 416, 68, 28, MUTED, Gravity.RIGHT);
        button(0, "×", 874, 22, 86, 86, false);
        JSONArray lines = state.getJSONArray("values");
        int pages = state.optInt("groundPages"), page = state.optInt("groundPage");
        boolean details = pages > 1 && page > 0;
        for (int i = 0; i < Math.min(lines.length(), 6); ++i) {
            boolean heading = i == 0 || (details && i == 3);
            label(lines.optString(i,""), 51, 114 + 55*i, 904, 54, heading ? 32 : 28,
                heading ? WHITE : (details && i%3 == 2 ? AQUA : MUTED), Gravity.LEFT);
        }
        if (area && state.optBoolean("brushHistory", false)) {
            boolean busy = state.optBoolean("brushBusy", false);
            brushButton(85, "撤销", 40, state.optInt("brushUndo"), busy);
            brushButton(86, "重做", 510, state.optInt("brushRedo"), busy);
        }
        label(state.optString("status"), 48, 462, 904, 67, 27, 0xffffc28a, Gravity.LEFT);
        if (pages > 1 && page > 0) button(26, "上一页", 40, 548, 248, 72, false);
        if (page+1 < pages) button(27, "下一页", 712, 548, 248, 72, false);
        if (pages > 1) label(page == 0 ? "重置与保留" : "落位清单",
            300, 548, 400, 72, 27, MUTED, Gravity.CENTER);
        if (area && state.optBoolean("canResetArea", false)) button(83, "恢复全区", 40, 548, 920, 72, false);
        String back = state.optString("groundBack", "");
        if (!back.isEmpty()) button(28, back, 40, 644, 450, 88, false);
        int action = state.optInt("groundAction",0);
        if (area ? action == 82 || action == 84 : action == 29 || action == 80) button(action, state.optString("groundButton"), 510, 644, 450, 88, true);
    }

    private void settings(JSONObject s, boolean sizes) throws Exception {
        pageHeight = 770;
        label(sizes ? "生物体型" : "设置", 44, 24, 360, 78, 44, WHITE, Gravity.LEFT);
        if (sizes) button(22, s.optString("hint"), 510, 26, 320, 76, false);
        else label(s.optString("hint"), 404, 28, 426, 68, 25, MUTED, Gravity.RIGHT);
        button(0, "×", 874, 22, 86, 86, false);
        if (sizes) {
            JSONArray values = s.getJSONArray("values");
            int held = s.optInt("heldStep", -1);
            String[] titles = {"模型", "个体", "当前身高", "生成下限", "生成上限"};
            for (int i = 0; i < 5; i++) {
                int y = 134 + 92 * i;
                label(titles[i], 48, y, 200, 78, 30, MUTED, Gravity.LEFT);
                button(6 + i * 2, i < 2 ? "‹" : "−", 306, y, 112, 76, held == 6 + i * 2);
                if (i < 2) label(values.getString(i), 428, y, 406, 76, 31, WHITE, Gravity.CENTER);
                else button(19 + i - 2, values.getString(i), 434, y, 394, 76, false);
                button(7 + i * 2, i < 2 ? "›" : "＋", 844, y, 112, 76, held == 7 + i * 2);
            }
            button(16, "返回", 40, 644, 450, 88, false);
            button(17, "应用", 510, 644, 450, 88, true);
        } else {
            label("当前世界", 48, 133, 186, 65, 29, MUTED, Gravity.LEFT);
            label(s.optString("world"), 242, 133, 710, 65, 30, WHITE, Gravity.RIGHT);
            boolean changed = s.optBoolean("groundChanged", false);
            boolean partial = s.optBoolean("partialArea", false);
            button(3, "切换世界", 40, 218, 218, 102, !changed && !partial);
            button(25, changed ? "地基有变化" : "重扫地基", 274, 218, 218, 102, changed);
            button(81, partial ? "地形 · 局部" : "地形工具", 508, 218, 218, 102, partial);
            button(5, "生物体型", 742, 218, 218, 102, false);
            boolean calibrate = s.optBoolean("canCalibrate", false);
            button(18, s.optString("handLabel", "惯用手 · 右手"), 40, 338, calibrate ? 450 : 920, 84, false);
            if (calibrate) button(23, "校准房间", 510, 338, 450, 84, false);
            label("PC 服务", 48, 430, 220, 66, 29, MUTED, Gravity.LEFT);
            label(s.optString("endpoint"), 280, 430, 672, 66, 32, WHITE, Gravity.RIGHT);
            button(1, "PC 连接设置", 40, 510, 450, 96, false);
            button(2, "恢复默认", 510, 510, 450, 96, false);
            checkbox(24, "手背菜单按钮", s.optBoolean("handBackButton", true), 40, 698, 920, 58);
        }
        label(s.optString("status"), 40, sizes ? 592 : 631, 920, sizes ? 44 : 60, 26, AQUA, Gravity.CENTER);
    }
}
