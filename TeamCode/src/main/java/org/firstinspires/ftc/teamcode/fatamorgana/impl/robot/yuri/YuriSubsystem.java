package org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.yuri;

import com.pedropathing.math.Pose;
import com.pedropathing.math.Velocity;
import com.seattlesolvers.solverslib.hardware.motors.Motor;
import com.seattlesolvers.solverslib.hardware.motors.MotorEx;
import com.seattlesolvers.solverslib.hardware.motors.MotorGroup;
import com.seattlesolvers.solverslib.hardware.servos.ServoEx;
import com.seattlesolvers.solverslib.util.InterpLUT;

import org.firstinspires.ftc.teamcode.fatamorgana.FataMain;
import org.firstinspires.ftc.teamcode.fatamorgana.api.opmode.OpModeType;
import org.firstinspires.ftc.teamcode.fatamorgana.api.robot.hardware.Subsystem;
import org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.yuri.controllers.BangPFController;
import org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.yuri.enums.HoodPose;
import org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.yuri.enums.StopperPose;
import org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.yuri.enums.YuriState;

import utility.actionbase.Action;

import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.drive.DriveSubsystem.drive;
import static utility.actionbase.actions.Actions.simply;
import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.turret.TurretMode.*;
import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.turret.TurretSubsystem.turret;
import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.yuri.enums.StopperPose.STOP;
import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.yuri.enums.YuriState.*;
import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.yuri.YuriConstants.*;
import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.yuri.enums.HoodPose.*;

import java.util.function.Supplier;

public class YuriSubsystem extends Subsystem {
    private MotorEx yuriMotorOne;
    private MotorEx yuriMotorTwo;
    private MotorGroup yuriMotors;
    private ServoEx hood;
    private ServoEx stopper;
    private double power = 0.0;
    private HoodPose hoodPose = HOOD_CLOSED;
    private StopperPose stopperPose = STOP;
    private YuriState yuriState = SEPARATE;
    private double offset = 0.0;
    private double ENum = -1;
    private boolean shoot = true;
    private final InterpLUT motorLUT = new InterpLUT();
    private final InterpLUT hoodLUT = new InterpLUT();

    private final InterpLUT kvLUT = new InterpLUT();
//    private final FeedForwardController feedForwardController = new FeedForwardController(
//            () -> kS,
//            () -> kV,
//            () -> kP
//    );

    private final BangPFController bangPFController = new BangPFController(
            () -> kp,
            () -> kd,
            () -> alpha,
            () -> kv,
            () -> ks,
            () -> pidSwitch
    );

    private Supplier<Double> yuriTarget = () -> 0.0;

    private final static YuriSubsystem yuri = new YuriSubsystem();
    private double autoVelocity = -1;

    public static YuriSubsystem yuri() {
        return yuri;
    }

    private YuriSubsystem() {
//        motorLUT.add(32.3, 1900);
        motorLUT.add(46, 1980);
        motorLUT.add(54, 2020);
        motorLUT.add(55.5, 2050);
        motorLUT.add(60.25, 2090);
        motorLUT.add(62.71, 2075);
        motorLUT.add(64.7, 2080);
        motorLUT.add(75, 2100);
//        motorLUT.add(78.9, 2200);

        motorLUT.createLUT();
    }

    @Override
    public void hardwareInit() {
        yuriMotorOne = getDcMotorEx("yuri");
        yuriMotorTwo = getDcMotorEx("yuriTwo");
        yuriMotorOne.setCachingTolerance(0.005);
        yuriMotorTwo.setCachingTolerance(0.005);
        yuriMotors = getMotorGroup(yuriMotorOne, yuriMotorTwo);
//        hood = getServo("hood");
        stopper = getServo("stopper");
        yuriMotorOne.setInverted(false);
        yuriMotorTwo.setInverted(true);
        yuriMotorOne.setRunMode(Motor.RunMode.RawPower);
        yuriMotorOne.stopAndResetEncoder();
        stopper.setInverted(true);
//        hood.setInverted(false);
    }

    @Override
    public void opModeInit() {

    }

    @Override
    public void initLoop() {
        setStopperPose(STOP);
        if (FataMain.getCurrentOpMode().getType() == OpModeType.AUTONOMOUS) stopperUpdate().schedule();
    }

    @Override
    public void play() {

    }

    @Override
    public void loop() {
        scoreCalc().schedule();
//        hoodUpdate().schedule();
        stopperUpdate().schedule();
        motorUpdate().schedule();
        telemetryUpdate().schedule();
    }

    @Override
    public void stop() {

    }

    public void setHoodPose(HoodPose hoodPose) {
        this.hoodPose = hoodPose;
    }

    public HoodPose getHoodPose() {
        return hoodPose;
    }

    public void setStopperPose(StopperPose stopperPose) {
        this.stopperPose = stopperPose;
    }

    public StopperPose getStopperPose() {
        return stopperPose;
    }

    private Action hoodUpdate() {
        return simply(() -> hood.set(hoodDebug == -1 ?
                hoodLUT.get(getTargetDist()) : hoodDebug
        ));
    }

    private double hoodToAngle(double servo) {
        double t = (servo - hoodMinTicks) /
                (hoodMaxTicks - hoodMinTicks);

        return hoodMinAngle + t * (hoodMaxAngle - hoodMinAngle);
    }

    private double[] getShooterOffsetField(double h) {
        double ox = -shooterOffsetX;
        double oy = shooterOffsetY;
        return new double[]{
                ox * Math.cos(h) - oy * Math.sin(h),   // rx
                ox * Math.sin(h) + oy * Math.cos(h)    // ry
        };
    }

    public Pose getShooterPose() {
        double[] r = getShooterOffsetField(drive().getHeadingRad());

        return new Pose(drive().x() + r[0], drive().y() + r[1], turret().getTurretAngle());

    }

    public double[] getShooterVel(Velocity vel, double heading) {
        double[] r = getShooterOffsetField(heading);

        return new double[]{
                vel.vx - vel.omega * r[1],
                vel.vy + vel.omega * r[0]
        };
    }

    private double getTargetDist() {
        Pose hivePose = drive().getTarget();
        Pose shooterPose = getShooterPose();

        return hivePose.distance(shooterPose);
    }

    private double getTargetDist(Pose pose, Pose target) {

        return target.distance(pose);
    }

    private double claulateAirtime(double distance) {
        double angle = /*hoodToAngle(hoodLUT.get(distance))*/ Math.toRadians(75);
        double heightDiff = hiveHeight - shooterHeight;

        double term = distance * Math.tan(angle) - heightDiff;
        if (term <= 0) return 0;

        return Math.sqrt(2 * term / g);

    }

    public Pose getVelCompPose() {
        Pose target = drive().getTarget();
        Pose shooter = getShooterPose();

        Pose guess = target;
        double airtime = 0;
        double[] sv = getShooterVel(drive().getVelocity(), drive().getHeadingRad());

        for (int i = 0; i < 3; i++) {
            airtime = claulateAirtime(getTargetDist(shooter, guess));
            double t = airtime + latency;
            guess = new Pose(
                    target.x() - sv[0] * t,
                    target.y() - sv[1] * t,
                    0
            );
        }

        FataMain.getTelemetry().addData("airtime", airtime);
        FataMain.getTelemetry().addData("compX", guess.x());
        FataMain.getTelemetry().addData("compY", guess.y());

        return guess;
    }

    public double getCompDist() {
        return getTargetDist(getShooterPose(), getVelCompPose());
    }

    private Action stopperUpdate() {
        return simply(() -> stopper.set(stopperDebug == -1 ?
                stopperPose.get() : stopperDebug));
    }

    private Pose getPassPose() {
        return drive().getPassTarget();
    }

    private Action feedForward(Supplier<Double> yuriTarget) {
        return simply(() -> {
            bangPFController.setCurrentVelocity(getYuriVelocity());
            bangPFController.setTarget(yuriTarget);

            double voltage = bangPFController.update();

            double batteryVoltage = FataMain.getCurrentOpMode()
                    .hardwareMap.voltageSensor.iterator().next().getVoltage();

            yuriMotors.set((voltage * 12) / batteryVoltage);
        });
    }


    private double calcHoodAngle() {
        boolean pass = turret().getTurretMode() == PASS;
        double targetHeight = pass ? passHeight : hiveHeight;
        double heightDiff = targetHeight - shooterHeight;

        return /*Math.toDegrees*/(Math.atan(2 * heightDiff / getTargetDist() -
                Math.tan(pass ? passTrajectoryAngle : scoreTrajectoryAngle))
        );
    }

    public double getCalcHoodAngle() {
        return calcHoodAngle();
    }

    private Action scoreCalc() {
        if (autoVelocity == -1)
            return setYuriTarget(
                    () -> motorLUT.get(getTargetDist())
            );
        else return setYuriTarget(
                FataMain.getCurrentOpMode().getType() == OpModeType.TELEOP ?
                        () -> motorLUT.get(getTargetDist()) :
                        () -> autoVelocity
        );
    }

    public Action setYuriState(YuriState yuriState) {
        return simply(() -> this.yuriState = yuriState);
    }

    public YuriState getYuriState() {
        return yuriState;
    }

    public void setShoot(boolean shoot) {
        this.shoot = shoot;
    }

    public boolean isShooting() {
        return shoot;
    }

    public Supplier<Double> getYuriTarget() {
        return yuriTarget;
    }

    public Action setYuriTarget(Supplier<Double> yuriTarget) {
        return simply(() -> this.yuriTarget = yuriTarget);
    }

    private Action motorUpdate() {
        Supplier<Double> target;

        if (ENum == -1) {
            target = overrideTarget == -1 ?
                    yuriTarget : () -> overrideTarget + offset;
        } else target = () -> ENum;
        return YuriConstants.power == 0 ?
                feedForward(target) /*pf(yuriTarget)*/ :
                simply(() -> yuriMotors.set(YuriConstants.power));
    }

    public double getYuriVelocity() {
        return yuriMotors.getVelocity();
    }

    private Action telemetryUpdate() {
        return simply(() -> {
            FataMain.getTelemetry().addData("target", yuriTarget.get());
            FataMain.getTelemetry().addData("currentVelocity", getYuriVelocity());
//            FataMain.getTelemetry().addData("stopper", stopper.get());
//            FataMain.getTelemetry().addData("hood", hood.get());
//            FataMain.getTelemetry().addData("ballVelocity", calcScoreBallVelocity());
//            FataMain.getTelemetry().addData("yuriVElocity", ballToYuriVelocity(calcScoreBallVelocity()));
            FataMain.getTelemetry().addData("targetDist", getTargetDist());
//            FataMain.getTelemetry().addData("natural hood angle", calcHoodAngle());
//            FataMain.getTelemetry().addData("angle hood", Math.toDegrees(calcHoodAngle()));
            FataMain.getTelemetry().addData("turret mode", turret().getTurretMode());
//            FataMain.getTelemetry().addData("error", getYuriTarget().get() - getYuriVelocity());
            FataMain.getTelemetry().addData("isInVelocity", isInVelocity(20));
        });
    }

    public boolean isInVelocity(double accuracy) {
        if (getYuriTarget().get() == 0) return false;
        return Math.abs(getYuriTarget().get() - getYuriVelocity()) < accuracy;
    }

    public Action setAutoVelocity(double autoVelocity) {
        return simply(() -> this.autoVelocity = autoVelocity);
    }

    public double getPower() {
        return power;
    }

    public Action setPower(double power) {
        return simply(() -> this.power = power);
    }

    public void setENum(double ENum) {
        this.ENum = ENum;
    }

    public Action offsetUp() {
        return simply(() -> offset += 20);
    }

    public Action offsetDown() {
        return simply(() -> offset -= 20);
    }
}
