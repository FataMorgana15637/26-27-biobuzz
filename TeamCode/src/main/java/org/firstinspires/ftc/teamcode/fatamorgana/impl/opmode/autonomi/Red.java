package org.firstinspires.ftc.teamcode.fatamorgana.impl.opmode.autonomi;

import static com.pedropathing.api.Paths.*;
import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.actions.RobotActions.separateTransfer;
import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.drive.DriveSubsystem.drive;
import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.drive.DriveSubsystem.follower;
import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.flower.FlowerSubsystem.flower;
import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.intake.IntakeSubsystem.intake;
import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.yuri.YuriSubsystem.yuri;

import static utility.actionbase.actions.Actions.delay;
import static utility.actionbase.actions.Actions.simply;
import static utility.actionbase.actions.Actions.waitUntil;

import com.pedropathing.api.Paths;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.paths.interpolator.Interpolator;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.seattlesolvers.solverslib.drivebase.HDrive;

import org.firstinspires.ftc.teamcode.fatamorgana.FataMain;
import org.firstinspires.ftc.teamcode.fatamorgana.api.opmode.AllianceColour;
import org.firstinspires.ftc.teamcode.fatamorgana.api.opmode.FataOpMode;
import org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.actions.RobotActions;
import org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.drive.DriveConstants;
import org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.flower.FlowerPose;
import org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.intake.IntakeServoPose;
import org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.intake.actions.IntakeActions;
import org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.yuri.enums.YuriState;
import org.firstinspires.ftc.teamcode.pedroPathing.Constants;

@Autonomous(name = "Red", group = "auto")
public class Red extends FataOpMode {
    private Paths paths;

    @Override
    protected void onInit() {
        FataMain.setAllianceColor(AllianceColour.RED);
    }

    @Override
    protected void initLoop() {
    }

    @Override
    protected void onPlay() {
        drive().setPose(new Pose(55, DriveConstants.robotWidth / 2, Math.toRadians(180)));
        intake().setIntakePose(IntakeServoPose.INTAKE);

        intake().setIntakeStop(true)
                .then(IntakeActions.setTransfer(0))
                .then(IntakeActions.stop().also(waitUntil(() -> yuri().isInVelocity(20)).timeout(6000)
                        .also(flower().setTarget(FlowerPose.UP))))
                .then(delay(1000))
                .then(separateTransfer()).after(700)
                .then(drive().follow(intakeOne())
                        .also(RobotActions.autoIntakeAction())
                        .also(intake().setIntakeStop(false))
                        .also(yuri().setAutoVelocity(2000))
                )

                 .then(waitUntil(() -> follower.atParametricEnd()))
                 .then(drive().follow(path2()))
                 .then(waitUntil(() ->  drive().fastBusy()))
                 .then(delay(650))
                .then(drive().follow(reverse()))
                .then(waitUntil(() -> drive().fastBusy()))
                .then(drive().follow(path2()))
                .then(waitUntil(() -> follower.atParametricEnd()).timeout(400))
                .then(delay(200))
                .then(drive().follow(secShoot().with(
                        Constants.foresightConfig.maxVelocityConstraint.at(60.0)
                )).also(IntakeActions.setTransfer(0)).also(IntakeActions.setIntake(0)))
                .then(waitUntil(() -> follower.parametricCompletion() <= 0.5))
                .then(yuri().setAutoVelocity(-1))
                .then(waitUntil(() -> !follower.isBusy()))
                .then(waitUntil(() -> yuri().isInVelocity(20)))
                .then(separateTransfer()).after(500)
                .then(drive().follow(secIntake().with(
                        Constants.foresightConfig.maxPathSpeed.at(0.65)
                                ))
                        .also(IntakeActions.setIntakePose(IntakeServoPose.Flower))
                ).after(350)
//                .then(waitUntil(() -> follower.parametricCompletion() >= 0.3))
                .then(flower().setTarget(FlowerPose.INTAKE))
                .then(waitUntil(() -> follower.atParametricEnd()).timeout(1000))
                .then(delay(750))
                .then(IntakeActions.setIntakePose(IntakeServoPose.INTAKE))
                .then(delay(350))
                .then(waitUntil(() -> yuri().isInVelocity(20)))
                .then(separateTransfer()).after(400)
                .then(drive().follow(goToThirdIntake())
                        .also(yuri().setAutoVelocity(2000))
                ).after(250)
                .then(waitUntil(() -> drive().fastBusy()))
                .then(drive().follow(thirdIntake().with(
                        Constants.foresightConfig.brakeAggression.at(1.0),
                        Constants.foresightConfig.maxPathSpeed.at(1.0)
                )).also(IntakeActions.setIntakePose(IntakeServoPose.Flower)))
                .then(waitUntil(() -> !follower.isBusy()).timeout(1000))
                .then(delay(750))
                .then(IntakeActions.setIntakePose(IntakeServoPose.INTAKE))
                .then(delay(250))
//                .then(drive().follow(reverseFlower()))
//                .then(waitUntil(() -> drive().fastBusy()))
//                .then(drive().follow(thirdIntake()))
//                .then(waitUntil(()  -> follower.atParametricEnd()).timeout(400))
//                .then(delay(200))
                .then(drive().follow(thirdShoot()).also(IntakeActions.setIntake(0.3).also(IntakeActions.setTransfer(0))))
                .then(waitUntil(() -> follower.parametricCompletion() <= 0.5))
                .then(yuri().setAutoVelocity(-1))
                .then(flower().setTarget(FlowerPose.UP)).after(250)
                .then(waitUntil(() -> !follower.isBusy()))
                .then(waitUntil(() -> yuri().isInVelocity(20)))
                .then(separateTransfer())
                .then(yuri().setAutoVelocity(-1))
                .after(500)
                .then(flower().setTarget(FlowerPose.UP))

                .then(drive().follow(auraFarming()))
                .then(waitUntil(() -> follower.atParametricEnd()))
                .schedule();


//        // sec intake
//        drive().follow(secIntake());
//        waitUntil(() -> !drive().isBosy());


    }

    @Override
    protected void onLoop() {
    }

    @Override
    protected void onStop() {
    }


    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(55, DriveConstants.robotWidth / 2, 180);
    private final Pose intake = poseFactory.of(DriveConstants.robotWidth/2+ 3, 13, 270);
    private final Pose intakeControl1 = poseFactory.of(27.9232, 15.3043, 0);
    private final Pose intakeSegment1Start = poseFactory.of(5, 13.2889, 180);
    private final Pose intakeSegment1End = poseFactory.of(5, 13.2889, 180);
    private final Pose intakeSegment2Start = poseFactory.of(5, 13.2889, 180);
    private final Pose intakeSegment2End = poseFactory.of(5, 13.2889, 270);
    private final Pose point2 = poseFactory.of(DriveConstants.robotWidth/2 + 3, DriveConstants.robotLength/2 + 1, 270);
    private  final Pose secShoot = poseFactory.of(64, 141.5 - DriveConstants.robotLength / 2 -4, 90);
    private final Pose secShootControl1 = poseFactory.of(15.05, 12.84, 0);
    private final Pose secShootControl2 = poseFactory.of(34, 110.79, 0);
    private final Pose secShootSegment1Heading = poseFactory.of(60.7527, 135.5924, 180);
    private final Pose secShootSegment2Start = poseFactory.of(60.7527, 135.5924, 180);
    private final Pose secShootSegment2End = poseFactory.of(60.7527, 135.5924, 90);
    private final Pose secShootSegment4Start = poseFactory.of(60.7527, 135.5924, 54.3818);
    private final Pose secShootSegment4End = poseFactory.of(60.7527, 135.5924, 90);
    private final Pose secIntakeStart = poseFactory.of(60.7527, 135.5924, 90);
    private final Pose secIntake = poseFactory.of(47, 130, 90);
    private final Pose secIntakeControl1 = poseFactory.of(47, 103, 0);
    private final Pose goToThirdIntake = poseFactory.of(19, 47, 180);
    private final Pose goToThirdIntakeControl1 = poseFactory.of(35.6, 110, 0);
    private final Pose goToThirdIntakeSegment1Heading = poseFactory.of(17, 47, 90);
    private final Pose goToThirdIntakeSegment2Start = poseFactory.of(17, 47, 90);
    private final Pose goToThirdIntakeSegment2End = poseFactory.of(17, 47, 180);
    private final Pose thirdIntake = poseFactory.of(12, 47, 180);
    private  final Pose thirdShoot = poseFactory.of(61, 141.5 - DriveConstants.robotLength / 2 - 6, 270);
    private final Pose thirdShootControl1 = poseFactory.of(25.1, 45.8, 0);
    private final Pose thirdShootControl2 = poseFactory.of(30, 78.8, 0);
    private final Pose auraFarming = poseFactory.of(DriveConstants.robotWidth/2 + 6, 118, 90);
    private final Pose auraFarmingControl1 = poseFactory.of(59, 97, 0);
    private final Pose auraFarmingSegment1Start = poseFactory.of(6, 118, 0);
    private final Pose auraFarmingSegment1End = poseFactory.of(6, 118, 90);

    public Path intakeOne() {
        return Paths.curve(start, intakeControl1, intake).heading(Interpolator.piecewise().until(0.255, Interpolator.linear(intakeSegment1Start, intakeSegment1End)).until(1, Interpolator.linear(intakeSegment2Start, intakeSegment2End))).with(
                Constants.foresightConfig.headingDeviationTolerance.at(Math.toRadians(5))
        );
    }

    public Path path2() {
        return Paths.line(intake, point2).constant(point2).with(
                Constants.foresightConfig.maxPathSpeed.at(0.5)
        );
    }
    public Path reverse(){
        return Paths.line(point2, intake).constant(point2);
    }

    public Path secShoot() {
        return Paths.curve(point2, secShootControl1, secShootControl2, secShoot)
                .heading(Interpolator.piecewise()
                        .until(0.04, Interpolator.constant(secShootSegment1Heading))
                        .until(0.15, Interpolator.linear(secShootSegment2Start, secShootSegment2End))
                        .until(0.75, Interpolator.tangent)
                        .until(1, Interpolator.linear(secShootSegment4Start, secShootSegment4End)))
                .with(

                        Constants.foresightConfig.maxPathSpeed.at(1.0),
                        Constants.foresightConfig.headingDeviationTolerance.at(Math.toRadians(5))
                );
    }

    public Path secIntake() {
        return Paths.curve(secIntakeStart, secIntakeControl1, secIntake).linear(secIntakeStart, secIntake);
    }

    public Path goToThirdIntake() {
        return Paths.curve(secIntake, goToThirdIntakeControl1, goToThirdIntake).heading(Interpolator.piecewise().until(0.1075, Interpolator.constant(goToThirdIntakeSegment1Heading)).until(1, Interpolator.linear(goToThirdIntakeSegment2Start, goToThirdIntakeSegment2End)));
    }

    public Path thirdIntake() {
        return Paths.line(goToThirdIntake, thirdIntake).constant(thirdIntake);
    }

    public Path reverseFlower() {
        return Paths.line(thirdIntake, goToThirdIntake).constant(thirdIntake);
    }
    public Path thirdShoot() {
        return Paths.curve(thirdIntake, thirdShootControl1, thirdShootControl2, thirdShoot).linear(thirdIntake, thirdShoot);
    }


    public Path auraFarming() {
        return Paths.curve(thirdShoot, auraFarmingControl1, auraFarming).heading(Interpolator.piecewise().until(1, Interpolator.linear(auraFarmingSegment1Start, auraFarmingSegment1End).reverse()));
    }


}


