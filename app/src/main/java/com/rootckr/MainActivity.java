package com.rootckr;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileReader;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class MainActivity extends Activity {

    private static final String YOUTUBE_URL = "https://www.youtube.com/@rhk_tech";

    private static final String[] SU_PATHS = {
            "/system/xbin/su",
            "/system/bin/su",
            "/sbin/su",
            "/system/sd/xbin/su",
            "/system/bin/failsafe/su",
            "/data/local/xbin/su",
            "/data/local/bin/su",
            "/data/local/su",
            "/su/bin/su"
    };

    private static final String[] BUSYBOX_PATHS = {
            "/system/xbin/busybox",
            "/system/bin/busybox",
            "/sbin/busybox",
            "/data/local/xbin/busybox",
            "/data/local/bin/busybox"
    };

    private LinearLayout body;
    private final List<TextView> tabViews = new ArrayList<>();
    private final List<String> history = new ArrayList<>();

    private String activeTab = "VERIFY ROOT";
    private String rootSummary = "Not checked yet";
    private String busySummary = "Not checked yet";
    private boolean hasRootAccess = false;
    private String suOutputText = "Not run";
    private long lastCheckDurationMs = 0L;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#ECEFF1"));

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setBackgroundColor(Color.parseColor("#2196F3"));
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(14), dp(12), dp(14), dp(12));

        ImageView logoView = new ImageView(this);
        int logoResId = getResources().getIdentifier("rhk_tech_logo", "drawable", getPackageName());
        if (logoResId != 0) {
            logoView.setImageResource(logoResId);
        } else {
            int fallbackIcon = getResources().getIdentifier("ic_launcher", "mipmap", getPackageName());
            if (fallbackIcon != 0) {
                logoView.setImageResource(fallbackIcon);
            }
        }
        LinearLayout.LayoutParams logoParams = new LinearLayout.LayoutParams(dp(38), dp(38));
        logoParams.setMarginEnd(dp(10));
        logoView.setLayoutParams(logoParams);
        logoView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        header.addView(logoView);

        TextView titleView = new TextView(this);
        titleView.setText("RHK TECH Root Checker");
        titleView.setTextColor(Color.WHITE);
        titleView.setTextSize(19f);
        titleView.setTypeface(titleView.getTypeface(), Typeface.BOLD);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
        );
        titleView.setLayoutParams(titleParams);
        header.addView(titleView);

        TextView ytBadge = new TextView(this);
        ytBadge.setText("YouTube");
        ytBadge.setTextColor(Color.WHITE);
        ytBadge.setTextSize(12f);
        ytBadge.setTypeface(ytBadge.getTypeface(), Typeface.BOLD);
        ytBadge.setBackgroundColor(Color.parseColor("#D32F2F"));
        ytBadge.setPadding(dp(10), dp(6), dp(10), dp(6));
        ytBadge.setOnClickListener(v -> openUrl(YOUTUBE_URL));
        header.addView(ytBadge);

        root.addView(header);

        HorizontalScrollView tabScroll = new HorizontalScrollView(this);
        tabScroll.setHorizontalScrollBarEnabled(false);
        tabScroll.setBackgroundColor(Color.parseColor("#2196F3"));

        LinearLayout tabBar = new LinearLayout(this);
        tabBar.setOrientation(LinearLayout.HORIZONTAL);
        tabScroll.addView(tabBar);
        root.addView(tabScroll);

        String[] tabs = {
                "VERIFY ROOT",
                "VERIFY BUSYBOX",
                "RESULTS",
                "RANKINGS",
                "ROOT BASICS",
                "MORE ROOT TOOLS"
        };
        for (String t : tabs) {
            TextView tv = new TextView(this);
            tv.setText(t);
            tv.setTextSize(12.5f);
            tv.setTypeface(tv.getTypeface(), Typeface.BOLD);
            tv.setPadding(dp(14), dp(12), dp(14), dp(12));
            tv.setOnClickListener(v -> switchTab(t));
            tabViews.add(tv);
            tabBar.addView(tv);
        }

        ScrollView scrollBody = new ScrollView(this);
        scrollBody.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
        ));

        body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(10), dp(10), dp(10), dp(16));
        scrollBody.addView(body);
        root.addView(scrollBody);

        setContentView(root);

        runRootCheck(false);
        runBusyboxCheck(false);
        switchTab(activeTab);
    }

    private void switchTab(String tabName) {
        activeTab = tabName;
        for (TextView tv : tabViews) {
            boolean selected = tabName.equals(tv.getText().toString());
            tv.setTextColor(selected ? Color.WHITE : Color.parseColor("#E3F2FD"));
            tv.setBackgroundColor(selected ? Color.parseColor("#1976D2") : Color.TRANSPARENT);
        }

        body.removeAllViews();
        switch (tabName) {
            case "VERIFY ROOT":
                verifyRootTab();
                break;
            case "VERIFY BUSYBOX":
                verifyBusyboxTab();
                break;
            case "RESULTS":
                resultsTab();
                break;
            case "RANKINGS":
                rankingsTab();
                break;
            case "ROOT BASICS":
                basicsTab();
                break;
            case "MORE ROOT TOOLS":
            default:
                toolsTab();
                break;
        }
    }

    private void verifyRootTab() {
        LinearLayout c = baseColumn();

        LinearLayout statusCard = createCard();
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        TextView badge = new TextView(this);
        badge.setText(hasRootAccess ? "✓" : "!");
        badge.setTextColor(Color.WHITE);
        badge.setTextSize(22f);
        badge.setTypeface(badge.getTypeface(), Typeface.BOLD);
        badge.setGravity(Gravity.CENTER);
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(hasRootAccess ? Color.parseColor("#4CAF50") : Color.parseColor("#FF9800"));
        LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(dp(56), dp(56));
        badgeLp.setMarginEnd(dp(14));
        badge.setLayoutParams(badgeLp);
        badge.setBackground(circle);
        row.addView(badge);

        LinearLayout infoCol = new LinearLayout(this);
        infoCol.setOrientation(LinearLayout.VERTICAL);

        TextView head = new TextView(this);
        head.setText(hasRootAccess
                ? "Root access is granted on this device!"
                : "Root access is not confirmed on this device.");
        head.setTextColor(hasRootAccess ? Color.parseColor("#388E3C") : Color.parseColor("#E65100"));
        head.setTextSize(16f);
        head.setTypeface(head.getTypeface(), Typeface.BOLD);
        infoCol.addView(head);

        TextView sub = new TextView(this);
        sub.setText("Device: " + Build.MANUFACTURER + " " + Build.MODEL
                + "\nAndroid: " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")"
                + "\nStatus: " + rootSummary);
        sub.setTextColor(Color.parseColor("#455A64"));
        sub.setTextSize(13f);
        sub.setPadding(0, dp(4), 0, 0);
        infoCol.addView(sub);

        row.addView(infoCol);
        statusCard.addView(row);

        TextView btn = createActionButton("VERIFY ROOT");
        LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        btnLp.gravity = Gravity.END;
        btnLp.topMargin = dp(8);
        btn.setLayoutParams(btnLp);
        btn.setOnClickListener(v -> {
            runRootCheck(true);
            switchTab("VERIFY ROOT");
        });
        statusCard.addView(btn);
        c.addView(statusCard);

        StringBuilder binReport = new StringBuilder();
        for (String path : SU_PATHS) {
            File f = new File(path);
            binReport.append(path).append(" -> ")
                    .append(f.exists() ? "Found" : "Not found").append("\n");
        }
        binReport.append("su test output: ").append(suOutputText);
        addDetailCard(c, "Superuser & System Files Status", binReport.toString().trim());

        String envReport = "Root user id: " + (hasRootAccess ? "uid=0(root)" : "uid=" + android.os.Process.myUid())
                + "\nSELinux status: " + readSelinux()
                + "\nSystem PATH: " + (System.getenv("PATH") == null ? "Unavailable" : System.getenv("PATH"));
        addDetailCard(c, "User Account & System Environment", envReport);

        body.addView(c);
    }

    private void verifyBusyboxTab() {
        LinearLayout c = baseColumn();
        addDetailCard(c, "BusyBox Status", busySummary);

        StringBuilder sb = new StringBuilder();
        for (String path : BUSYBOX_PATHS) {
            File f = new File(path);
            sb.append(path).append(" -> ").append(f.exists() ? "Installed" : "Not found").append("\n");
        }
        addDetailCard(c, "Checked BusyBox Locations", sb.toString().trim());

        TextView btn = createActionButton("VERIFY BUSYBOX");
        btn.setOnClickListener(v -> {
            runBusyboxCheck(true);
            switchTab("VERIFY BUSYBOX");
        });
        c.addView(btn);
        body.addView(c);
    }

    private void resultsTab() {
        LinearLayout c = baseColumn();
        heading(c, "History of Root Check Results");

        if (history.isEmpty()) {
            addDetailCard(c, "No Saved Results Yet",
                    "Tap VERIFY ROOT or VERIFY BUSYBOX to record check results.");
        } else {
            for (int i = history.size() - 1; i >= 0; i--) {
                addDetailCard(c, "Check #" + (i + 1), history.get(i));
            }
        }
        body.addView(c);
    }

    private void rankingsTab() {
        LinearLayout c = baseColumn();
        heading(c, "Root Installation Statistics");
        addDetailCard(c, "Device Summary",
                "Manufacturer: " + Build.MANUFACTURER
                        + "\nModel: " + Build.MODEL
                        + "\nAndroid: " + Build.VERSION.RELEASE
                        + "\nSDK: " + Build.VERSION.SDK_INT);
        addDetailCard(c, "Global Root Statistics",
                "Live global rankings require a maintained online dataset. This local build does not invent device rankings or root difficulty scores.");
        addDetailCard(c, "Local Diagnostic Summary",
                "Root check: " + rootSummary
                        + "\nBusyBox check: " + busySummary
                        + "\nSaved checks: " + history.size());

        LinearLayout linkCard = createCard();
        TextView ytBtn = createActionButton("OPEN RHK TECH YOUTUBE  ↗");
        ytBtn.setOnClickListener(v -> openUrl(YOUTUBE_URL));
        linkCard.addView(ytBtn);
        c.addView(linkCard);

        body.addView(c);
    }

    private void basicsTab() {
        LinearLayout c = baseColumn();
        heading(c, "Root Basics");
        addDetailCard(c, "What is Android root?",
                "Root access is elevated administrator-level access to Android. It can allow advanced system changes, but it also increases the impact of mistakes and malicious apps.");
        addDetailCard(c, "Why do people root?",
                "Common reasons include system customization, advanced backups, development testing, and extra OS control. Compatibility varies by device and bootloader.");
        addDetailCard(c, "Rooting risks",
                "Rooting can affect device security, banking/DRM apps, OTA updates, and warranty coverage. Incorrect modifications can cause bootloops or data loss.");
        addDetailCard(c, "How does this checker work?",
                "It inspects common su binary paths, build tags, SELinux status, and whether an elevated su identity check responds.");
        body.addView(c);
    }

    private void toolsTab() {
        LinearLayout c = baseColumn();
        heading(c, "More Root Tools");
        addDetailCard(c, "Device Information",
                "Manufacturer: " + Build.MANUFACTURER
                        + "\nModel: " + Build.MODEL
                        + "\nDevice: " + Build.DEVICE
                        + "\nProduct: " + Build.PRODUCT
                        + "\nAndroid: " + Build.VERSION.RELEASE
                        + "\nSDK: " + Build.VERSION.SDK_INT
                        + "\nBuild: " + Build.DISPLAY);
        addDetailCard(c, "SELinux Status", readSelinux());
        addDetailCard(c, "System Environment",
                "PATH: " + (System.getenv("PATH") == null ? "Unavailable" : System.getenv("PATH"))
                        + "\nProcess UID: " + android.os.Process.myUid());
        addDetailCard(c, "App Information",
                "Package: " + getPackageName()
                        + "\nVersion: 1.2.1"
                        + "\nYouTube: " + YOUTUBE_URL);

        LinearLayout actionsCard = createCard();
        TextView yt = createActionButton("RHK TECH YOUTUBE (@rhk_tech)  ↗");
        yt.setOnClickListener(v -> openUrl(YOUTUBE_URL));
        actionsCard.addView(yt);
        c.addView(actionsCard);

        body.addView(c);
    }

    private void runRootCheck(boolean recordHistory) {
        long startNs = System.nanoTime();
        List<String> findings = new ArrayList<>();

        for (String path : SU_PATHS) {
            if (new File(path).exists()) {
                findings.add("Found binary: " + path);
            }
        }
        if (Build.TAGS != null && Build.TAGS.contains("test-keys")) {
            findings.add("Build tags contain test-keys");
        }

        boolean suGranted = false;
        String suOut = "";
        try {
            java.lang.Process proc = new ProcessBuilder("su", "-c", "id")
                    .redirectErrorStream(true)
                    .start();
            boolean done = proc.waitFor(1200, TimeUnit.MILLISECONDS);
            if (done) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                InputStream in = proc.getInputStream();
                byte[] b = new byte[256];
                int n;
                while ((n = in.read(b)) > 0) {
                    out.write(b, 0, n);
                }
                suOut = out.toString("UTF-8").trim();
                suGranted = proc.exitValue() == 0 && suOut.contains("uid=0");
                if (suGranted) {
                    findings.add("Elevated su command succeeded: " + suOut);
                } else if (!suOut.isEmpty()) {
                    findings.add("su command response: " + suOut);
                }
            } else {
                proc.destroy();
                findings.add("su check timed out");
            }
        } catch (Exception e) {
            suOut = "Unavailable / Denied";
        }

        hasRootAccess = suGranted;
        suOutputText = TextUtils.isEmpty(suOut) ? "No response" : suOut;
        lastCheckDurationMs = Math.max(1L, (System.nanoTime() - startNs) / 1_000_000L);

        if (suGranted) {
            rootSummary = "Root access confirmed (" + suOutputText + ")";
        } else if (!findings.isEmpty()) {
            rootSummary = "Indicators detected (" + findings.size() + " item(s))";
        } else {
            rootSummary = "No common root indicators found";
        }

        if (recordHistory) {
            String stamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
            history.add("Time: " + stamp
                    + "\nResult: " + rootSummary
                    + "\nDuration: " + lastCheckDurationMs + " ms"
                    + "\nDevice: " + Build.MODEL + " (Android " + Build.VERSION.RELEASE + ")");
        }
    }

    private void runBusyboxCheck(boolean recordHistory) {
        List<String> found = new ArrayList<>();
        for (String path : BUSYBOX_PATHS) {
            if (new File(path).exists()) {
                found.add(path);
            }
        }
        if (!found.isEmpty()) {
            busySummary = "BusyBox found at: " + TextUtils.join(", ", found);
        } else {
            busySummary = "BusyBox not found in common paths";
        }

        if (recordHistory) {
            String stamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
            history.add("Time: " + stamp
                    + "\nBusyBox: " + busySummary
                    + "\nDevice: " + Build.MODEL + " (Android " + Build.VERSION.RELEASE + ")");
        }
    }

    private String readSelinux() {
        File enforce = new File("/sys/fs/selinux/enforce");
        if (enforce.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(enforce))) {
                String val = br.readLine();
                if ("1".equals(val != null ? val.trim() : "")) {
                    return "Enforcing";
                }
                if ("0".equals(val != null ? val.trim() : "")) {
                    return "Permissive";
                }
            } catch (Exception ignored) {
            }
        }
        return "Unknown / Restricted";
    }

    private void openUrl(String url) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(intent);
        } catch (Exception ignored) {
        }
    }

    private LinearLayout baseColumn() {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        return c;
    }

    private void heading(LinearLayout container, String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(Color.parseColor("#263238"));
        tv.setTextSize(17f);
        tv.setTypeface(tv.getTypeface(), Typeface.BOLD);
        tv.setPadding(dp(4), dp(6), dp(4), dp(8));
        container.addView(tv);
    }

    private LinearLayout createCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundColor(Color.WHITE);
        card.setPadding(dp(14), dp(12), dp(14), dp(12));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        lp.bottomMargin = dp(10);
        card.setLayoutParams(lp);
        return card;
    }

    private void addDetailCard(LinearLayout parent, String title, String content) {
        LinearLayout card = createCard();
        TextView t = new TextView(this);
        t.setText(title);
        t.setTextColor(Color.parseColor("#388E3C"));
        t.setTextSize(15f);
        t.setTypeface(t.getTypeface(), Typeface.BOLD);
        card.addView(t);

        TextView bodyText = new TextView(this);
        bodyText.setText(content);
        bodyText.setTextColor(Color.parseColor("#37474F"));
        bodyText.setTextSize(13.5f);
        bodyText.setPadding(0, dp(4), 0, 0);
        card.addView(bodyText);

        parent.addView(card);
    }

    private TextView createActionButton(String label) {
        TextView btn = new TextView(this);
        btn.setText(label);
        btn.setTextColor(Color.parseColor("#1976D2"));
        btn.setTextSize(13.5f);
        btn.setTypeface(btn.getTypeface(), Typeface.BOLD);
        btn.setPadding(dp(10), dp(8), dp(10), dp(8));
        return btn;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
