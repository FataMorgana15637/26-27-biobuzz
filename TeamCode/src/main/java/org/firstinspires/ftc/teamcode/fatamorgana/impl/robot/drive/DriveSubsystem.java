package org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.drive;

import static utility.actionbase.actions.Actions.simply;

import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.math.Pose;
import com.pedropathing.math.Velocity;
import com.pedropathing.paths.Path;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.IMU;
import com.seattlesolvers.solverslib.hardware.motors.MotorEx;
import com.skeletonarmy.marrow.zones.Point;
import com.skeletonarmy.marrow.zones.PolygonZone;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.fatamorgana.FataMain;
import org.firstinspires.ftc.teamcode.fatamorgana.api.opmode.AllianceColour;
import org.firstinspires.ftc.teamcode.fatamorgana.api.opmode.OpModeType;
import org.firstinspires.ftc.teamcode.fatamorgana.api.robot.hardware.Subsystem;
import org.firstinspires.ftc.teamcode.pedroPathing.Constants;

import utility.actionbase.Action;

public class DriveSubsystem extends Subsystem {
    private static final DriveSubsystem drive = new DriveSubsystem();
    public static DriveSubsystem drive() {
        return drive;
    }

    public static Follower follower;
    private Pose lastPose;
    double denominator;
    private MotorEx bl;
    private MotorEx br;
    private MotorEx fl;
    private MotorEx fr;

    private Pose currentPose;
    private GoBildaPinpointDriver pinpoint;
    private IMU imu;
    private double resetOffset = Math.toRadians(0);

    IMU.Parameters parameters = new IMU.Parameters(new RevHubOrientationOnRobot(
            RevHubOrientationOnRobot.LogoFacingDirection.RIGHT,
            RevHubOrientationOnRobot.UsbFacingDirection.UP
    ));
    private final PolygonZone audienceLaunchZone = new PolygonZone(
            new Point(24, 48),
            new Point(24, 24),
            new Point(0, 24),
            new Point(0, 0),
            new Point(144, 0),
            new Point(144 - 24, 24),
            new Point(144 - 24, 48),
            new Point(144, 0)
    );
    private final PolygonZone scoringLaunchZone = new PolygonZone(
            new Point(24, 144 - 48),
            new Point(24, 144 - 24),
            new Point(0, 144 - 24),
            new Point(0, 144),
            new Point(144, 144),
            new Point(144 - 24, 144 - 24),
            new Point(144 - 24, 144 - 48),
            new Point(144, 144)
    );

    private final PolygonZone aim = new PolygonZone(
            new Point(47, 34),
            new Point(96, 34),
            new Point(96, 23),
            new Point(107, 23),
            new Point(107, 0),
            new Point(22, 0),
            new Point(22, 23),
            new Point(47, 23)
    );

    private final PolygonZone aimTEB = new PolygonZone(
            new Point(47, 141.5 - 34),
            new Point(96, 141.5 - 34),
            new Point(96, 141.5 - 23),
            new Point(107, 141.5 - 23),
            new Point(107, 141.5),
            new Point(22, 141.5),
            new Point(22, 141.5 - 23),
            new Point(47, 141.5 - 23)
    );
    private final PolygonZone robotZone = new PolygonZone(10.3937, 14);
    private boolean isFieldOriented = true;

    @Override
    public void hardwareInit() {

    }

    @Override
    public void opModeInit() {
        follower = Constants.createFollower(FataMain.getCurrentOpMode().hardwareMap);
        pinpoint = getPinpoint();
        imu = FataMain.getCurrentOpMode().hardwareMap.get(IMU.class, "imu");
        imu.initialize(parameters);
        bl = getDcMotorEx("bl");
        br = getDcMotorEx("br");
        fl = getDcMotorEx("fl");
        fr = getDcMotorEx("fr");

        if (FataMain.getCurrentOpMode().getType() == OpModeType.AUTONOMOUS) pinpoint.resetPosAndIMU();
    }

    @Override
    public void initLoop() {
        imu.resetYaw();
    }

    @Override
    public void play() {
        FataMain.getTelemetry().addData("pose", follower.pose());
    }

    @Override
    public void loop() {
        if (FataMain.getCurrentOpMode().getType() == OpModeType.AUTONOMOUS
                || isFieldOriented) follower.update();
        currentPose = follower.pose();
        lastPose = currentPose;
        robotZone.setPosition(x(), y());
        robotZone.setRotation(getHeading());
        FataMain.getTelemetry().addData("pose", currentPose);
        FataMain.getTelemetry().addData("hive Pose", getTarget());
        FataMain.getTelemetry().addData("hive", getHive().name());
        FataMain.getTelemetry().addData("heading", getHeading());
        FataMain.getTelemetry().addData("zone", aim());
        FataMain.getTelemetry().addData("is busy", follower.atParametricEnd());
//        FataMain.getTelemetry().addData("endHeading", Math.toDegrees(follower.currentPath().get(1).heading()));
    }

    @Override
    public void stop() {

    }

    public double getHeading() {
        return Math.toDegrees(currentPose.heading());
    }

    public double getHeadingRad() {
        return currentPose.heading();
    }

    public Pose getPose() {
        return currentPose;
    }

    public double x() {
        return currentPose.x();
    }

    public double y() {
        return currentPose.y();
    }

    public void TeleOpDrive(double forward, double lateral, double turn) {
        DrivePowers powers;
        if (isFieldOriented) {
            powers = ManualDrive.fieldCentric(forward, lateral, turn, Math.toRadians(getHeading()));
            follower.manual(powers);
        }
        else {
            denominator = Math.max(Math.abs(forward) + Math.abs(lateral) + Math.abs(turn), 1);
            double frontLeftPower = (forward + lateral + turn) / denominator;
            double backLeftPower = (forward - lateral + turn) / denominator;
            double frontRightPower = (forward - lateral - turn) / denominator;
            double backRightPower = (forward + lateral - turn) / denominator;

            fl.set(frontLeftPower);
            bl.set(backLeftPower);
            fr.set(frontRightPower);
            br.set(backRightPower);
        }
    }

    public Hive getHive() {
        if (y() <= 72) return FataMain.getAllianceColour() ==
                AllianceColour.RED ? Hive.FRONT_RED : Hive.BACK_BLUE;

        if (y() > 72) return FataMain.getAllianceColour() ==
                AllianceColour.RED ? Hive.BACK_RED : Hive.FRONT_BLUE;

        return null;
    }

    public boolean canSeeHive() {
        return robotZone.isFullyInside(audienceLaunchZone) ||
                robotZone.isFullyInside(scoringLaunchZone);
    }

    public Pose getPassTarget() {
        return null; //TODO
    }

    public void setPose(Pose pose) {
        follower.setPose(pose);
    }

    public Action resetHeading(double heading) {
         if(isFieldOriented) return simply(() -> follower.setHeading(heading));
         else return simply(() -> {
             imu.resetYaw();
             resetOffset = heading;
         });
    }

    public Pose getLastPose() {
        return lastPose;
    }

    public Action follow(Path path) {
        return simply(() -> {
            follower.follow(path);
        });
    }

    public Action hold(Pose pose){
        return simply(() -> {
            follower.hold(pose);
        });
    }

    public boolean aim(){
        return robotZone.isFullyInside(aim) || robotZone.isFullyInside(aimTEB);
    }

    public boolean isBosy() {
        return follower.isBusy();
    }

    public void setFieldOriented(boolean fieldOriented) {
        isFieldOriented = fieldOriented;
    }

    public boolean fastBusy(){
        return follower.tangentialVelocity() < Constants.foresightConfig.velocityConstraint.get()
                && follower.distanceToEndpoint() < 4;
    }
    public Velocity getVelocity() {
        return follower.velocity();
    }

    private double getYaw(){
        return resetOffset + imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.RADIANS);
    }

    public Pose getTarget(){
        return drive.getHive().getTarget(x());
    }

    public boolean stationery(){
        return getVelocity().vy < 2 && getVelocity().vx < 2 && getVelocity().omega < 2;
    };
}
