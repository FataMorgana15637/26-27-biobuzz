package org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.yuri;

import com.pedropathing.math.Pose;
import com.pedropathing.math.Velocity;
import com.qualcomm.robotcore.util.Range;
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
    private final InterpLUT distanceToMotorLUT = new InterpLUT();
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
        stopperUpdate().schedule();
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

    private Pose getShooterPose() {
        double theta = Math.toRadians(drive().getHeading());

        double x = drive().x() - shooterOffset * Math.cos(theta);
        double y = drive().y() - shooterOffset * Math.sin(theta);

        return new Pose(x, y, turret().getTurretAngle());
    }

    private double getTargetDist() {
        Pose hivePose = drive().getTarget();
//        Pose passPose = getPassPose();
        Pose shooterPose = getShooterPose();
//        boolean pass = turret().getTurretMode() == PASS;
//        Pose targetPose = pass ? passPose : hivePose;

        return Math.sqrt(Math.pow(hivePose.x() - shooterPose.x(), 2) +
                Math.pow(hivePose.y() - shooterPose.y(), 2));
    }


    private double getTargetDist(Pose pose) {
        Pose shooterPose = getShooterPose();

        return Math.sqrt(Math.pow(pose.x() - shooterPose.x(), 2) +
                Math.pow(pose.y() - shooterPose.y(), 2));
    }

    private double claulateAirtime(Pose pose) {
        double distance = getTargetDist(pose);
        double angle = /*hoodToAngle(hoodLUT.get(distance))*/ Math.toRadians(75);
        double heightDifference = hiveHeight - shooterHeight;

        double velocity = Math.sqrt(
                (g * distance * distance) /
                        (2 * Math.pow(Math.cos(angle), 2) *
                                (distance * Math.tan(angle) - heightDifference))
        );

        return  (
                velocity * Math.sin(angle)
                        + Math.sqrt(Math.pow(velocity * Math.sin(angle), 2)
                        - 2 * heightDifference * g)
        )/g;

    }

    private Pose velocityCompTarget(Pose target){
        double airtime = claulateAirtime(target);
        Pose shooterPose = getShooterPose();
        Velocity velocity = drive().getVelocity();

        double dx = target.x() - shooterPose.x();
        double dy = target.y() - shooterPose.y();
        double heading = Math.toRadians(drive().getHeading());

        double turretVx = velocity.vx
                /*+ velocity.omega * shooterOffset * Math.sin(heading)*/;

        double turretVy = velocity.vy
                /*- velocity.omega * shooterOffset * Math.cos(heading)*/;

        double compensatedX = target.x() - turretVx * airtime;
        double compensatedY = target.y() - turretVy * airtime;

        FataMain.getTelemetry().addData("Velocity X", velocity.vx);
        FataMain.getTelemetry().addData("Velocity Y", velocity.vy);
        FataMain.getTelemetry().addData("Angular Velocity", velocity.omega);
        FataMain.getTelemetry().addData("Airtime", airtime);
        FataMain.getTelemetry().addData("Turret Vx", turretVx);
        FataMain.getTelemetry().addData("Turret Vy", turretVy);
        FataMain.getTelemetry().addData("Compensation X", turretVx * airtime);
        FataMain.getTelemetry().addData("Compensation Y", turretVy * airtime);

        return new Pose(compensatedX, compensatedY, 0);
    }

    public Pose getCompPose(){
        Pose lastResult = velocityCompTarget(getHiveTarget());
        for (int i = 0; i<3; i++){
            lastResult = velocityCompTarget(lastResult);
        }


        return lastResult;
    }

    private Action stopperUpdate() {
        return simply(() -> stopper.set(stopperDebug == -1 ?
                stopperPose.get() : stopperDebug));
    }
    private Pose getPassPose() {
        return drive().getPassTarget();
    }

    public Pose getHiveTarget() {
        return drive().getHive().getTarget(drive().x());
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

    private double calcScoreBallVelocity() {
        boolean pass = turret().getTurretMode() == PASS;
        double targetHeight = pass ? passHeight : hiveHeight;
        double heightDiff = targetHeight - shooterHeight;
        double hoodAngle = calcHoodAngle();

        return (Math.sqrt((g * getTargetDist() * getTargetDist()) /
                (2 * Math.pow(Math.cos(hoodAngle), 2)
                        * (getTargetDist() * Math.tan(hoodAngle) - heightDiff))
        ));
    }

    private double ballVelocityToDistance(double velocity) {
        return (velocity * Math.cos(hoodMinAngle) / g) *
                (velocity * Math.sin(hoodMinAngle) +
                        Math.sqrt(
                                Math.pow(velocity * Math.sin(hoodMinAngle), 2)
                                        + 2 * g * shooterHeight
                        ));
    }

    private double ballToYuriVelocity(double ballVelocity) {
        return distanceToMotorLUT.get(Range.clip(ballVelocityToDistance(ballVelocity), 50 * cmToInches + 0.01, 300 * cmToInches - 0.01));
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
        }
        else target = () -> ENum;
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

    public boolean isInVelocity(double accurecy){
        if (getYuriTarget().get() == 0) return false;
        return Math.abs(getYuriTarget().get() - getYuriVelocity()) < accurecy;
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
