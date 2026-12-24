package org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.turret;

import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.drive.DriveSubsystem.drive;
import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.turret.TurretConstants.*;
import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.turret.TurretMode.PASS;
import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.turret.TurretMode.SCORE;

import static utility.actionbase.actions.Actions.simply;

import com.pedropathing.math.Pose;
import com.pedropathing.math.Velocity;
import com.qualcomm.robotcore.util.Range;
import com.seattlesolvers.solverslib.hardware.servos.ServoEx;
import com.seattlesolvers.solverslib.hardware.servos.ServoExGroup;

import org.firstinspires.ftc.teamcode.fatamorgana.FataMain;
import org.firstinspires.ftc.teamcode.fatamorgana.api.robot.hardware.Subsystem;
import org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.drive.Hive;
import org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.yuri.YuriConstants;

import java.util.function.Supplier;

import utility.actionbase.Action;

public class TurretSubsystem extends Subsystem {
    private static final TurretSubsystem turret = new TurretSubsystem();

    private ServoEx servoR;
    private ServoEx servoL;
    private double ENum = -1;
    private TurretMode turretMode = SCORE;
    private ServoExGroup turretServos;

    private Supplier<Double> target = () -> 0.0;

    public static TurretSubsystem turret() {
        return turret;
    }

    @Override
    public void hardwareInit() {
        servoR = getServo("servoR");
        servoL = getServo("servoL");
        servoR.setCachingTolerance(0.003);
        servoL.setCachingTolerance(0.003);
        servoR.setInverted(true);
        servoL.setInverted(true);

        turretServos = getServoGroup(servoR, servoL);
    }

    @Override
    public void opModeInit() {

    }

    @Override
    public void initLoop() {

    }

    @Override
    public void play() {

    }

    @Override
    public void loop() {
        if (turretMode == SCORE) aimToGoal().schedule();
        if (turretMode == PASS) pass().schedule();
        servoUpdate().schedule();
        telemetryUpdate().schedule();
    }

    @Override
    public void stop() {

    }
    private Action servoUpdate() {
        return simply(() -> {
            double offset = drive().getHive() == Hive.FRONT_RED ? frontOffset : backOffset;
            Supplier<Double> _target;
            if (ENum == -1) {
                _target =
                        () -> overrideTarget == -1 ?
                                angleToServo(target.get() + offset) :
                                angleToServo(overrideTarget);
            }
            else _target = () -> ENum;
            turretServos.set(debug == -1 ? _target.get() : debug);
        });
    }

    private double angleToServo(double angle) {
        double t = (((angle - 90 + 360) % 360) / 360) * maxTick;

        return Range.clip(t, 0.0, maxTick);
    }

    public double getTurretAngle() {
        return target.get();
    }

    private double getDegreesTo(Pose target) {
        double angle = Math.toDegrees(
                Math.atan2(
                        target.y() - drive().y(),
                        target.x() - drive().x()
                ) - drive().getHeadingRad()
        );

        angle = ((angle % 360) + 360) % 360;

        return angle;
    }

    private double getVelocityDegrees(){
        Pose comp = yuri().getVelCompPose();
        Pose shooter = yuri().getShooterPose();
        Velocity vel = drive().getVelocity();
        double heading = drive().getHeadingRad();
        double[] sv = yuri().getShooterVel(vel, heading);

        double predX = shooter.x() + sv[0] * servoDelay;
        double predY = shooter.y() + sv[1] * servoDelay;
        double predHeading = heading + vel.omega * servoDelay; // omega in rad/s

        double fieldAngle = Math.atan2(comp.y() - predY, comp.x() - predX);
        double robotAngle = Math.toDegrees(fieldAngle - predHeading);
        return ((robotAngle % 360) + 360) % 360;
    }

    public void setTarget(Supplier<Double> target) {
        this.target = target;
    }

    public double getTarget() {
        return target.get();
    }

    private Action aimToGoal() {
        return simply(() -> setTarget(
                () -> turret().getDegreesTo(
                        drive().getTarget()
                )
//                () -> getVelocityDegrees()
        ));
    }

    private Action pass() {
        return simply(() -> {});
    }

    public Action setTurretMode(TurretMode turretMode) {
        return simply(() -> this.turretMode = turretMode);
    }

    public TurretMode getTurretMode() {
        return turretMode;
    }

    public void setENum(double ENum) {
        this.ENum = ENum;
    }

    private Action telemetryUpdate(){
        return simply(() -> {
            FataMain.getTelemetry().addData("target", target.get());
            FataMain.getTelemetry().addData("target to servo", angleToServo(target.get()));
            FataMain.getTelemetry().addData("actual target", debug == -1 ? target.get()  : debug);
            FataMain.getTelemetry().addData("debug", debug);

        });
    }
}