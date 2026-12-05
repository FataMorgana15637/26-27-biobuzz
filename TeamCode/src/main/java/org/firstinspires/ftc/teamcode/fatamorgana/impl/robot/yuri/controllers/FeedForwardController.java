package org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.yuri.controllers;

import com.qualcomm.robotcore.util.Range;

import java.util.function.Supplier;

public class FeedForwardController {

    private final Supplier<Double> kS;
    private final Supplier<Double> kV;
    private final Supplier<Double> kP;
    private final Supplier<Double> kI;
    private final Supplier<Double> kD;

    private Supplier<Double> currentVelocity = () -> 0.0;

    private double integralLimit = 100000;
    private double maxPower = 1;

    private double integral = 0;
    private double lastVelocity = 0;
    private long lastTime;
    private boolean firstUpdate = true;

    public FeedForwardController(
            Supplier<Double> ks,
            Supplier<Double> kv,
            Supplier<Double> kp,
            Supplier<Double> ki,
            Supplier<Double> kd

    ) {
        kS = ks;
        kV = kv;
        kP = kp;
        kI = ki;
        kD = kd;
    }

    public double update(Supplier<Double> targetVelocity) {

        long now = System.nanoTime();
        double dt = (now - lastTime) / 1e9;
        lastTime = now;

        if (firstUpdate || dt <= 0) {
            firstUpdate = false;
            lastVelocity = currentVelocity.get();
            return 0;
        }

        double target = targetVelocity.get();
        double velocity = currentVelocity.get();

        double error = target - velocity;

        // Integral
        integral += error * dt;
        integral = Range.clip(integral, -integralLimit, integralLimit);

        // Derivative on measurement
        double acceleration = (velocity - lastVelocity) / dt;
        lastVelocity = velocity;

        // Feedforward
        double feedForward =
                kS.get() * Math.signum(target)
                        + kV.get() * target;

        // Feedback
        double p = kP.get() * error;
        double i = kI.get() * integral;
        double d = -kD.get() * acceleration;

        double output = feedForward + p + i + d;

        return Range.clip(output, -maxPower, maxPower);
    }

    public void setCurrentVelocity(Supplier<Double> currentVelocity) {
        this.currentVelocity = currentVelocity;
    }

    public void resetIntegral() {
        integral = 0;
    }

    public void reset() {
        integral = 0;
        lastVelocity = currentVelocity.get();
        lastTime = System.nanoTime();
        firstUpdate = false;
    }

    public double getIntegral() {
        return integral;
    }
}