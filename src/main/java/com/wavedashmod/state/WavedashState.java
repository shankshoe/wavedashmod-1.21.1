package com.wavedashmod.state;

public class WavedashState {

    private boolean isWavedashing;
    private int wavedashWindow;
    private float wavedashTraction;
    private float wavedashBoost;

    public boolean isWavedashing() {
        return isWavedashing;
    }

    public void setWavedashing(boolean wavedashing) {
        isWavedashing = wavedashing;
    }

    public int getWavedashWindow() {
        return wavedashWindow;
    }

    public void setWavedashWindow(int wavedashWindow) {
        this.wavedashWindow = wavedashWindow;
    }

    public float getWavedashTraction() {
        return wavedashTraction;
    }

    public void setWavedashTraction(float wavedashTraction) {
        this.wavedashTraction = wavedashTraction;
    }

    public float getWavedashBoost() {
        return wavedashBoost;
    }

    public void setWavedashBoost(float wavedashBoost) {
        this.wavedashBoost = wavedashBoost;
    }

    public void reset() {
        isWavedashing = false;
        wavedashWindow = 0;
        wavedashTraction = 0.0f;
        wavedashBoost = 0.0f;
    }

    private int shiftLock = 0;

    public void startShiftLock() {
        shiftLock = 3;
    }

    public void tick() {
        if (shiftLock > 0) shiftLock--;
    }

    public boolean isShiftLocked() {
        return shiftLock > 0;
    }
}