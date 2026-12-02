package com.daubauto.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.GraphicsEnvironment;
import java.io.File;

public final class DaubScreen extends Screen {
    private final DaubAutomation automation = DaubAutoClient.AUTOMATION;

    public DaubScreen() {
        super(Component.literal("Daub Auto"));
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int top = Math.max(24, this.height / 2 - 105);
        int left = cx - 150;

        addRenderableWidget(Button.builder(
            Component.literal("Загрузить PNG"), b -> choosePng()
        ).bounds(left, top + 145, 145, 20).build());

        addRenderableWidget(Button.builder(
            Component.literal("Размер холста: " + easelLabel()), b -> {
                automation.cycleEasel();
                b.setMessage(Component.literal("Размер холста: " + easelLabel()));
            }
        ).bounds(cx + 5, top + 145, 145, 20).build());

        addRenderableWidget(Button.builder(
            Component.literal("Кисть −"), b -> automation.changeBrush(-1)
        ).bounds(left, top + 171, 70, 20).build());

        addRenderableWidget(Button.builder(
            Component.literal("Кисть +"), b -> automation.changeBrush(1)
        ).bounds(cx - 75, top + 171, 70, 20).build());

        addRenderableWidget(Button.builder(
            Component.literal("Начать"), b -> automation.start()
        ).bounds(cx + 5, top + 171, 70, 20).build());

        addRenderableWidget(Button.builder(
            Component.literal(pauseLabel()), b -> {
                automation.togglePause();
                b.setMessage(Component.literal(pauseLabel()));
            }
        ).bounds(cx + 80, top + 171, 70, 20).build());

        addRenderableWidget(Button.builder(
            Component.literal("Стоп"), b -> automation.stop()
        ).bounds(left, top + 198, 70, 20).build());

        addRenderableWidget(Button.builder(
            Component.literal("Закрыть"), b -> onClose()
        ).bounds(cx - 45, top + 198, 90, 20).build());
    }

    private String easelLabel() {
        return switch (automation.easelSize()) {
            case 1 -> "маленький 1×1";
            case 2 -> "средний 2×2";
            default -> "большой 3×3";
        };
    }

    private String pauseLabel() {
        return automation.isPaused() ? "Продолжить" : "Пауза";
    }

    private void choosePng() {
        if (GraphicsEnvironment.isHeadless()) {
            automation.reportError("Файловый диалог недоступен в этой среде");
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Выбери изображение для Daub Auto");
        chooser.setFileFilter(new FileNameExtensionFilter(
            "Изображения", "png", "jpg", "jpeg", "bmp", "gif"));

        if (chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
            File selected = chooser.getSelectedFile();
            try {
                automation.loadImage(selected);
            } catch (Exception exception) {
                automation.reportError("Ошибка изображения: " + exception.getMessage());
            }
        }
    }

    @Override
    public void extractRenderState(
        GuiGraphicsExtractor graphics,
        int mouseX,
        int mouseY,
        float delta
    ) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);

        int cx = this.width / 2;
        int top = Math.max(24, this.height / 2 - 105);

        graphics.centeredText(this.font, Component.literal("Daub Auto"), cx, top, 0xFFFFD84A);
        graphics.centeredText(this.font,
            Component.literal("Автоматическое рисование PNG на серверном мольберте"),
            cx, top + 14, 0xFFFFFFFF);

        graphics.text(this.font, Component.literal(automation.imageName()),
            cx - 150, top + 38, 0xFFE8E8E8);
        graphics.text(this.font, Component.literal("Холст: " + easelLabel()),
            cx - 150, top + 52, 0xFFCCCCCC);
        graphics.text(this.font, Component.literal("Размер кисти: " + automation.brushSize()),
            cx - 150, top + 66, 0xFFCCCCCC);
        graphics.text(this.font,
            Component.literal("Прогресс: " + automation.percent() + "% · " + automation.state()),
            cx - 150, top + 80, 0xFFCCCCCC);

        drawPreview(graphics, cx + 35, top + 35, 96, 96);

        graphics.text(this.font, Component.literal(automation.message()),
            cx - 150, top + 112, 0xFFFFD36A);
    }

    private void drawPreview(GuiGraphicsExtractor graphics, int x, int y, int w, int h) {
        graphics.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xFF777777);
        graphics.fill(x, y, x + w, y + h, 0xFF202020);

        DaubImage image = automation.image();
        if (image == null) {
            graphics.centeredText(this.font, Component.literal("PNG"), x + w / 2, y + h / 2 - 4, 0xFFFFFFFF);
            return;
        }

        int iw = image.width();
        int ih = image.height();
        int scale = Math.max(1, Math.min(w / iw, h / ih));
        int dw = iw * scale;
        int dh = ih * scale;
        int ox = x + (w - dw) / 2;
        int oy = y + (h - dh) / 2;

        if (scale == 1 && (iw > w || ih > h)) {
            for (int py = 0; py < h; py++) {
                for (int px = 0; px < w; px++) {
                    int c = image.colorAt(px * iw / w, py * ih / h);
                    if (c == DaubImage.TRANSPARENT) continue;
                    graphics.fill(x + px, y + py, x + px + 1, y + py + 1,
                        0xFF000000 | DaubPalette.RGB[c]);
                }
            }
        } else {
            for (int py = 0; py < ih; py++) {
                for (int px = 0; px < iw; px++) {
                    int c = image.colorAt(px, py);
                    if (c == DaubImage.TRANSPARENT) continue;
                    graphics.fill(ox + px * scale, oy + py * scale,
                        ox + (px + 1) * scale, oy + (py + 1) * scale,
                        0xFF000000 | DaubPalette.RGB[c]);
                }
            }
        }
    }
}
