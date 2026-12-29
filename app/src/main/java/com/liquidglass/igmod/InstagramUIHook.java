package com.liquidglass.igmod;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class InstagramUIHook implements IXposedHookLoadPackage {

    private static final String TAG = "IGLiquidGlass";
    private static final String TARGET_PACKAGE = "com.instagram.android";

    private static final float CORNER_RADIUS_DP = 20f;
    private static final int PILL_BG_COLOR = Color.parseColor("#33FFFFFF");
    private static final int PILL_PADDING_DP = 8;

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) {
        if (!TARGET_PACKAGE.equals(lpparam.packageName)) return;

        XposedBridge.log(TAG + ": загружен в " + lpparam.packageName);

        XposedHelpers.findAndHookMethod(Activity.class, "onResume", new XC_MethodHook() {
            @Override
            protected void afterHookedMethod(MethodHookParam param) {
                Activity activity = (Activity) param.thisObject;
                View root = activity.getWindow().getDecorView();
                root.postDelayed(() -> applyLiquidGlassToToolbar(root), 300);
            }
        });
    }

    private void applyLiquidGlassToToolbar(View root) {
        try {
            ViewGroup toolbarCandidate = findToolbarLikeContainer(root, 0);
            if (toolbarCandidate == null) {
                return;
            }

            XposedBridge.log(TAG + ": найден кандидат на шапку чата, детей: "
                    + toolbarCandidate.getChildCount());

            float density = root.getResources().getDisplayMetrics().density;
            int paddingPx = (int) (PILL_PADDING_DP * density);

            for (int i = 0; i < toolbarCandidate.getChildCount(); i++) {
                View child = toolbarCandidate.getChildAt(i);
                if (!(child instanceof ImageView)) continue;

                if (Boolean.TRUE.equals(child.getTag(0x7f777777))) continue;
                child.setTag(0x7f777777, true);

                GradientDrawable pill = new GradientDrawable();
                pill.setShape(GradientDrawable.OVAL);
                pill.setColor(PILL_BG_COLOR);

                child.setBackground(pill);
                child.setPadding(paddingPx, paddingPx, paddingPx, paddingPx);
                child.setClipToOutline(true);

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    child.setRenderEffect(
                            RenderEffect.createBlurEffect(6f, 6f, Shader.TileMode.CLAMP));
                }

                ViewGroup.MarginLayoutParams lp =
                        (ViewGroup.MarginLayoutParams) child.getLayoutParams();
                if (lp != null) {
                    lp.leftMargin += (int) (4 * density);
                    lp.rightMargin += (int) (4 * density);
                    child.setLayoutParams(lp);
                }
            }
        } catch (Throwable t) {
            XposedBridge.log(TAG + ": ошибка применения стиля — " + t);
        }
    }

    private ViewGroup findToolbarLikeContainer(View view, int depth) {
        if (depth > 25 || !(view instanceof ViewGroup)) return null;
        ViewGroup group = (ViewGroup) view;

        int imageChildren = 0;
        for (int i = 0; i <
