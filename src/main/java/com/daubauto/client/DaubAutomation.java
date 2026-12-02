package com.daubauto.client;

import java.io.File;
import java.io.IOException;

/** Session state and tick-driven painting loop. Lives across screen openings. */
public final class DaubAutomation {
    public enum State { IDLE, READY, RUNNING, PAUSED, DONE, ERROR }

    public static final int MAX_BRUSH = 64;
    public static final int ACTIONS_PER_TICK = 1;

    private DaubImage image;
    private String imageName = "PNG не загружен";
    private int easelSize = 1;
    private int brushSize = 1;

    private DaubAdapter adapter = DaubAdapter.NOT_CONFIGURED;
    private DaubPlan plan;
    private int cursor;
    private int lastColor = -1;
    private State state = State.IDLE;
    private String message = "Выбери PNG, чтобы подготовить изображение";

    // ---- configuration ----

    public void setAdapter(DaubAdapter adapter) { this.adapter = adapter; }

    public void loadImage(File file) throws IOException {
        DaubImage loaded = DaubImage.load(file);
        image = loaded;
        imageName = file.getName();
        resetPlan();
        state = State.READY;
        message = "Загружено: " + loaded.width() + " × " + loaded.height()
            + ". Цвета сопоставлены с палитрой Daub.";
    }

    public void cycleEasel() {
        if (isActive()) { message = "Сначала останови рисование"; return; }
        easelSize = easelSize % 3 + 1;
        resetPlan();
        if (state == State.DONE) state = State.READY;
    }

    public void changeBrush(int delta) {
        brushSize = Math.max(1, Math.min(MAX_BRUSH, brushSize + delta));
    }

    // ---- controls ----

    public void start() {
        if (image == null) { message = "Сначала загрузи PNG"; return; }
        if (state == State.RUNNING) return;
        if (state == State.PAUSED) { state = State.RUNNING; message = "Рисование продолжается"; return; }
        if (!adapter.isReady()) {
            state = State.ERROR;
            message = "Мольберт Daub не подключён: " + adapter.describe();
            return;
        }
        if (plan == null || state == State.DONE) {
            resetPlan();
            plan = DaubPlan.build(image, easelSize);
        }
        state = State.RUNNING;
        message = "Рисование идёт: " + plan.size() + " пикселей";
    }

    public void togglePause() {
        if (state == State.RUNNING) {
            state = State.PAUSED;
            releaseAdapter();
            message = "Рисование приостановлено";
        } else if (state == State.PAUSED) {
            state = State.RUNNING;
            message = "Рисование продолжается";
        }
    }

    public void stop() {
        releaseAdapter();
        resetPlan();
        state = image == null ? State.IDLE : State.READY;
        message = "Рисование остановлено";
    }

    public void reportError(String text) {
        state = State.ERROR;
        message = text;
    }

    // ---- tick ----

    /** Called once per client tick on the render thread. */
    public void tick() {
        if (state != State.RUNNING || plan == null) return;

        if (!adapter.isReady()) {
            state = State.PAUSED;
            releaseAdapter();
            message = "Мольберт Daub недоступен — рисование приостановлено";
            return;
        }

        try {
            for (int i = 0; i < ACTIONS_PER_TICK && cursor < plan.size(); i++) {
                DaubPlan.Pixel p = plan.get(cursor);
                if (p.colorIndex() != lastColor) {
                    adapter.selectColor(p.colorIndex());
                    lastColor = p.colorIndex();
                }
                adapter.paint(p.x(), p.y(), plan.canvasSize(), brushSize);
                cursor++;
            }
        } catch (RuntimeException e) {
            state = State.ERROR;
            releaseAdapter();
            message = "Ошибка автоматики: " + e.getMessage();
            return;
        }

        if (cursor >= plan.size()) {
            state = State.DONE;
            releaseAdapter();
            message = "Готово: картина нарисована";
        }
    }

    // ---- queries ----

    public boolean isActive() { return state == State.RUNNING || state == State.PAUSED; }
    public boolean isPaused() { return state == State.PAUSED; }
    public State state() { return state; }
    public String message() { return message; }
    public DaubImage image() { return image; }
    public String imageName() { return imageName; }
    public int easelSize() { return easelSize; }
    public int brushSize() { return brushSize; }

    public int percent() {
        if (plan == null || plan.size() == 0) return 0;
        return (int) (cursor * 100L / plan.size());
    }

    public String statusLine() {
        return "Daub Auto: " + state + ", " + percent() + "%, " + message;
    }

    private void releaseAdapter() {
        try {
            adapter.release();
        } catch (RuntimeException ignored) {
            // adapter may be unconfigured; nothing to release
        }
    }

    private void resetPlan() {
        plan = null;
        cursor = 0;
        lastColor = -1;
    }
}
