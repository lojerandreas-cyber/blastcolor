package com.flyecs.blastcolor;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

import java.util.function.Consumer;

/** Settings screen: hue / saturation / brightness sliders, HEX field, live preview. */
public class BlastColorScreen extends Screen {
    private final Screen parent;
    private float hue, sat, val; // hue 0..360, sat/val 0..1
    private boolean updating;

    private ValueSlider hueSlider, satSlider, valSlider;
    private TextFieldWidget hexField;
    private ButtonWidget toggleButton;

    public BlastColorScreen(Screen parent) {
        super(Text.literal("Blast Protection colour"));
        this.parent = parent;
        float[] hsv = rgbToHsv(BlastColorConfig.rgb);
        hue = hsv[0];
        sat = hsv[1];
        val = hsv[2];
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int y = this.height / 2 - 90;
        int w = 200;

        hueSlider = addDrawableChild(new ValueSlider(cx - 100, y, w, 20, "Hue", hue / 360.0, 360,
            v -> { hue = (float) (v * 360.0); fromHsv(); }));
        satSlider = addDrawableChild(new ValueSlider(cx - 100, y + 24, w, 20, "Saturation", sat, 100,
            v -> { sat = v.floatValue(); fromHsv(); }));
        valSlider = addDrawableChild(new ValueSlider(cx - 100, y + 48, w, 20, "Brightness", val, 100,
            v -> { val = v.floatValue(); fromHsv(); }));
        addDrawableChild(new ValueSlider(cx - 100, y + 72, w, 20, "Intensity", BlastColorConfig.intensity, 100,
            v -> BlastColorConfig.intensity = v.floatValue()));

        hexField = new TextFieldWidget(this.textRenderer, cx - 100, y + 100, 90, 20, Text.literal("HEX"));
        hexField.setMaxLength(7);
        hexField.setText(BlastColorConfig.hex());
        hexField.setChangedListener(this::onHexChanged);
        addDrawableChild(hexField);

        toggleButton = addDrawableChild(ButtonWidget.builder(toggleLabel(), b -> {
            BlastColorConfig.enabled = !BlastColorConfig.enabled;
            b.setMessage(toggleLabel());
        }).dimensions(cx - 6, y + 100, 106, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Reset"), b -> {
            BlastColorConfig.rgb = 0xFF3030;
            BlastColorConfig.intensity = 0.85f;
            this.clearAndInit();
        }).dimensions(cx - 100, y + 126, 98, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
            .dimensions(cx + 2, y + 126, 98, 20).build());
    }

    private Text toggleLabel() {
        return Text.literal("Highlight: " + (BlastColorConfig.enabled ? "ON" : "OFF"));
    }

    /** sliders -> rgb + hex field */
    private void fromHsv() {
        BlastColorConfig.rgb = hsvToRgb(hue, sat, val);
        if (hexField != null) {
            updating = true;
            hexField.setText(BlastColorConfig.hex());
            updating = false;
        }
    }

    /** hex field -> rgb + sliders */
    private void onHexChanged(String text) {
        if (updating) return;
        int parsed = BlastColorConfig.parseHex(text, -1);
        if (parsed < 0) return;
        BlastColorConfig.rgb = parsed;
        float[] hsv = rgbToHsv(parsed);
        hue = hsv[0];
        sat = hsv[1];
        val = hsv[2];
        updating = true;
        hueSlider.setFromOutside(hue / 360.0);
        satSlider.setFromOutside(sat);
        valSlider.setFromOutside(val);
        updating = false;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        int cx = this.width / 2;
        int top = this.height / 2 - 90;

        ctx.drawTextWithShadow(this.textRenderer, this.title,
            cx - this.textRenderer.getWidth(this.title) / 2, top - 22, 0xFFFFFFFF);

        // live preview: a sample "diamond armor" tint before / after
        int base = 0xFF5CDBD5;
        int after = BlastColorConfig.applyTo(base);
        int px = cx + 110;
        ctx.drawTextWithShadow(this.textRenderer, Text.literal("Preview"), px, top, 0xFFFFFFFF);
        ctx.fill(px, top + 14, px + 40, top + 54, base);
        ctx.fill(px, top + 58, px + 40, top + 98, BlastColorConfig.enabled ? after : base);
        ctx.drawTextWithShadow(this.textRenderer, Text.literal("normal"), px + 44, top + 30, 0xFFAAAAAA);
        ctx.drawTextWithShadow(this.textRenderer, Text.literal("Blast Prot"), px + 44, top + 74, 0xFFAAAAAA);
        ctx.fill(px, top + 102, px + 40, top + 114, 0xFF000000 | BlastColorConfig.rgb);
    }

    @Override
    public void close() {
        BlastColorConfig.save();
        if (this.client != null) this.client.setScreen(parent);
    }

    // ---- colour helpers ----

    public static float[] rgbToHsv(int rgb) {
        float r = ((rgb >> 16) & 0xFF) / 255f, g = ((rgb >> 8) & 0xFF) / 255f, b = (rgb & 0xFF) / 255f;
        float max = Math.max(r, Math.max(g, b)), min = Math.min(r, Math.min(g, b));
        float d = max - min, h;
        if (d == 0) h = 0;
        else if (max == r) h = 60f * (((g - b) / d) % 6f);
        else if (max == g) h = 60f * (((b - r) / d) + 2f);
        else h = 60f * (((r - g) / d) + 4f);
        if (h < 0) h += 360f;
        return new float[]{h, max == 0 ? 0 : d / max, max};
    }

    public static int hsvToRgb(float h, float s, float v) {
        float c = v * s;
        float x = c * (1 - Math.abs((h / 60f) % 2f - 1));
        float m = v - c;
        float r, g, b;
        int sector = (int) (h / 60f) % 6;
        switch (sector) {
            case 0 -> { r = c; g = x; b = 0; }
            case 1 -> { r = x; g = c; b = 0; }
            case 2 -> { r = 0; g = c; b = x; }
            case 3 -> { r = 0; g = x; b = c; }
            case 4 -> { r = x; g = 0; b = c; }
            default -> { r = c; g = 0; b = x; }
        }
        int ri = Math.round((r + m) * 255), gi = Math.round((g + m) * 255), bi = Math.round((b + m) * 255);
        return (ri << 16) | (gi << 8) | bi;
    }

    private static class ValueSlider extends SliderWidget {
        private final String label;
        private final int max;
        private final Consumer<Double> onChange;

        ValueSlider(int x, int y, int w, int h, String label, double value, int max, Consumer<Double> onChange) {
            super(x, y, w, h, Text.empty(), MathHelper.clamp(value, 0.0, 1.0));
            this.label = label;
            this.max = max;
            this.onChange = onChange;
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            if (label == null) return;
            setMessage(Text.literal(label + ": " + (int) Math.round(this.value * max)));
        }

        @Override
        protected void applyValue() {
            onChange.accept(this.value);
        }

        void setFromOutside(double v) {
            this.value = MathHelper.clamp(v, 0.0, 1.0);
            updateMessage();
        }
    }
}
