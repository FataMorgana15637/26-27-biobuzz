package org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.yuri.controllers;

import java.util.function.Supplier;

public class BangPFController {
    private final Supplier<Double> KP;
    private final Supplier<Double> KD;
    private final Supplier<Double> KV;
    private final Supplier<Double> KS;
    private final Supplier<Double> pidSwitch;
    private Supplier<Double> target = () -> 0.0;
    private double currentVelocity = 0.0;
    private long lastTimeNanos = 0;
    private double previousMeasurement = 0.0;
    double filteredDerivative;
    private final Supplier<Double> dFilterAlpha;
    private boolean firstRun = true;
    private double rawDerivative;
    private double velocityDifference = 0.0;

    public BangPFController(Supplier<Double> kp, Supplier<Double> kd, Supplier<Double> dFilterAlpha, Supplier<Double> kv, Supplier<Double> ks, Supplier<Double> pidSwitch) {
        KP = kp;
        KD = kd;
        this.dFilterAlpha = dFilterAlpha;
        KV = kv;
        KS = ks;
        this.pidSwitch = pidSwitch;
    }


    public void setTarget(Supplier<Double> target) {
        this.target = target;
    }


    public void setCurrentVelocity(double currentVelocity) {
        this.currentVelocity = currentVelocity;
    }

    public double update() {
        if (target.get() == 0) return 0;
        double error = target.get() - currentVelocity;
        double feedBack = (KV.get() * target.get()) + KP.get() * error + KS.get() * Math.signum(target.get()) + d();
        double bangBang = error > 0 ? 1 : 0;
        return Math.abs(error) > pidSwitch.get() ? bangBang : feedBack;
    }

    public double d(){
        long now = System.nanoTime();
        if (firstRun){
            lastTimeNanos = now;
            previousMeasurement = currentVelocity;
            firstRun = false;
            return 0;
        }
        double dt = (now - lastTimeNanos) / 1_000_000_000.0;
        lastTimeNanos = now;

        velocityDifference = currentVelocity - previousMeasurement;
        rawDerivative = -(currentVelocity - previousMeasurement) / dt;
        filteredDerivative = (dFilterAlpha.get() * rawDerivative) + ((1.0 - dFilterAlpha.get()) * filteredDerivative);
        previousMeasurement = currentVelocity;
        return KD.get() * filteredDerivative;
    }

    public void reset(){
        previousMeasurement = 0.0;
        filteredDerivative = 0.0;
        firstRun = true;
    }

    public double getFilteredDerivative() {
        return filteredDerivative;
    }

    public double getRawDerivative() {
        return rawDerivative;
    }

    public double getDt() {
        return (System.nanoTime() - lastTimeNanos) / 1_000_000_000.0;
    }

    public double getPreviousMeasurement() {
        return previousMeasurement;
    }

    public double getVelocityDifference() {
        return velocityDifference;
    }
}
